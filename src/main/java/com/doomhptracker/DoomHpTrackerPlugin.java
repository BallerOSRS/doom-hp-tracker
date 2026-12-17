package com.doomhptracker;

import com.google.inject.Provides;
import java.util.Arrays;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.HitsplatID;
import net.runelite.api.NPC;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.FakeXpDrop;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.GraphicsObjectCreated;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.NpcChanged;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.events.ProjectileMoved;
import net.runelite.api.events.StatChanged;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.infobox.InfoBoxManager;

@PluginDescriptor(
    name = "Doom HP Tracker",
    description = "Tracks Doom of Mokhaiotl HP, predicts lethal hits from XP and shows the opening acid direction.",
    tags = {"doom", "mokhaiotl", "hp", "highlight", "pvm"}
)
public class DoomHpTrackerPlugin extends Plugin
{
    private static final int ARENA = 5268;
    private static final int PREDICTION_TICKS = 5;

    @Inject private Client client;
    @Inject private OverlayManager overlays;
    @Inject private DoomHpTrackerOverlay overlay;
    @Inject private DoomHpTrackerConfig config;
    @Inject private InfoBoxManager boxes;

    private final HitpointsXp xp = new HitpointsXp();
    private int predictionTick;
    private AcidBox acidBox;
    private String openingDirection;

    private Fight fight = new Fight();
    private NPC boss;
    private boolean inArena;

    @Provides
    DoomHpTrackerConfig provideConfig(ConfigManager manager)
    {
        return manager.getConfig(DoomHpTrackerConfig.class);
    }

    @Override
    protected void startUp()
    {
        overlays.add(overlay);
    }

    @Override
    protected void shutDown()
    {
        overlays.remove(overlay);
        reset();
    }

    private void reset()
    {
        boss = null;
        clearAcid();
        fight = new Fight();
        inArena = false;
        xp.reset();
    }

    @Subscribe
    public void onGameStateChanged(GameStateChanged event)
    {
        if (event.getGameState() == GameState.LOGIN_SCREEN || event.getGameState() == GameState.HOPPING)
        {
            reset();
        }
    }

    @Subscribe
    public void onGameTick(GameTick event)
    {
        if (client.getGameState() != GameState.LOGGED_IN || client.getLocalPlayer() == null)
        {
            return;
        }
        if (!inArena && boss == null && openingDirection == null && fight.remainingHp() < 0)
        {
            return;
        }
        refreshAcid();
        if (boss != null)
        {
            readBossBar(true);
        }
        if (client.getTickCount() - predictionTick >= PREDICTION_TICKS)
        {
            fight.clearPrediction();
        }
        if (client.getTopLevelWorldView() == null)
        {
            return;
        }
        int[] regions = client.getTopLevelWorldView().getMapRegions();
        if (regions != null && Arrays.stream(regions).anyMatch(id -> id == ARENA))
        {
            inArena = true;
        }
        else if (inArena && regions != null && regions.length > 0)
        {
            reset();
        }
    }

    private boolean readBossBar(boolean endOfTick)
    {
        boolean active = vulnerable(boss.getId());
        int max = client.getVarbitValue(VarbitID.HPBAR_HUD_BASEHP);
        int current = client.getVarbitValue(VarbitID.HPBAR_HUD_HP);
        int oldHp = fight.remainingHp();
        boolean accepted = endOfTick ? fight.endTick(active, max, current) : fight.syncBar(active, max, current);
        if (accepted && current == 0 && oldHp != 0)
        {
            clearAcid();
        }
        return accepted;
    }

    static boolean vulnerable(int id)
    {
        return id == NpcID.DOM_BOSS || id == NpcID.DOM_BOSS_BURROWED;
    }

    @Subscribe
    public void onNpcSpawned(NpcSpawned event)
    {
        NPC npc = event.getNpc();
        if (vulnerable(npc.getId()) || npc.getId() == NpcID.DOM_BOSS_SHIELDED)
        {
            boss = npc;
            if (fight.remainingHp() <= 0)
            {
                clearAcid();
            }
            fight.spawn();
            xp.seed(client.getSkillExperience(Skill.HITPOINTS));
        }
    }

    @Subscribe
    public void onNpcChanged(NpcChanged event)
    {
        if (event.getNpc() == boss)
        {
            fight.clearPrediction();
        }
    }

    @Subscribe
    public void onNpcDespawned(NpcDespawned event)
    {
        if (boss != null && event.getNpc() == boss)
        {
            readBossBar(false);
            if (fight.remainingHp() == 0 || (vulnerable(boss.getId()) && boss.getHealthRatio() == 0))
            {
                clearAcid();
                fight.finish();
            }
            boss = null;
        }
    }

    @Subscribe
    public void onHitsplatApplied(HitsplatApplied event)
    {
        if (boss != null && event.getActor() == boss
            && fight.countHit(vulnerable(boss.getId()), client.getVarbitValue(VarbitID.HPBAR_HUD_HP)))
        {
            // The bar already includes all hits for this tick, even on multi-hits.
            if (readBossBar(false))
            {
                return;
            }
            int amount = event.getHitsplat().getAmount();
            if (event.getHitsplat().getHitsplatType() == HitsplatID.HEAL)
            {
                fight.heal(amount);
            }
            else
            {
                fight.damage(amount);
                if (fight.remainingHp() == 0)
                {
                    clearAcid();
                }
            }
        }
    }

    @Subscribe
    public void onStatChanged(StatChanged event)
    {
        if (event.getSkill() == Skill.HITPOINTS && boss != null)
        {
            predict(xp.update(event.getXp()));
        }
    }

    @Subscribe
    public void onFakeXpDrop(FakeXpDrop event)
    {
        if (event.getSkill() == Skill.HITPOINTS && boss != null)
        {
            predict(event.getXp());
        }
    }

    private void predict(int gained)
    {
        if (gained <= 0 || trackedBoss() == null || client.getLocalPlayer() == null
            || client.getLocalPlayer().getInteracting() != boss)
        {
            return;
        }
        readBossBar(false);
        int base = client.getVarbitValue(VarbitID.HPBAR_HUD_BASEHP);
        int damage = HitpointsXp.damage(gained, base, fight.startHp());
        if (damage > 0)
        {
            fight.predict(damage);
            predictionTick = client.getTickCount();
        }
    }

    private void clearAcid()
    {
        openingDirection = null;
        refreshAcid();
    }

    private void refreshAcid()
    {
        if (openingDirection != null && config.showAcid())
        {
            if (acidBox == null)
            {
                acidBox = new AcidBox(this, openingDirection);
                boxes.addInfoBox(acidBox);
            }
        }
        else if (acidBox != null)
        {
            boxes.removeInfoBox(acidBox);
            acidBox = null;
        }
    }

    private void observeAcid(WorldPoint target)
    {
        if (openingDirection == null && boss != null && fight.remainingHp() > 0 && fight.hasAcid())
        {
            openingDirection = AcidBox.direction(boss.getWorldArea(), target);
            refreshAcid();
        }
    }

    @Subscribe
    public void onProjectileMoved(ProjectileMoved event)
    {
        if (event.getProjectile().getId() == SpotanimID.VFX_DOOM_BOSS_BLOOD_PROJECTILE)
        {
            observeAcid(event.getProjectile().getTargetPoint());
        }
    }

    @Subscribe
    public void onGraphicsObjectCreated(GraphicsObjectCreated event)
    {
        int id = event.getGraphicsObject().getId();
        if (boss != null && openingDirection == null
            && id >= SpotanimID.VFX_DOOM_BOSS_BLOOD_SPLAT_N && id <= SpotanimID.VFX_DOOM_BOSS_BLOOD_SPLAT_SW)
        {
            observeAcid(WorldPoint.fromLocal(client, event.getGraphicsObject().getLocation()));
        }
    }

    NPC trackedBoss()
    {
        return boss != null && vulnerable(boss.getId()) ? boss : null;
    }

    int remainingHp()
    {
        return fight.remainingHp();
    }

    boolean highlight()
    {
        return config.highlightKills() && fight.lethal();
    }
}
