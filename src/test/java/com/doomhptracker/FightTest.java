package com.doomhptracker;

import org.junit.Test;
import static org.junit.Assert.*;

public class FightTest
{
    @Test
    public void automaticPredictionAndConfirmation()
    {
        Fight f = new Fight();
        f.spawn();
        f.damage(444);
        f.predict(80);
        assertFalse(f.lethal());
        f.predict(81);
        assertTrue(f.lethal());
        f.predict(79);
        assertFalse(f.lethal());
        f.damage(1);
        f.predict(80);
        assertTrue(f.lethal());
        f.damage(79);
        assertFalse(f.lethal());
        f.damage(1);
        assertTrue(f.lethal());
    }

    @Test
    public void phasesAndMissedDespawn()
    {
        Fight f = new Fight();
        f.spawn();
        f.damage(524);
        f.spawn();
        f.damage(1);
        assertTrue(f.lethal());
        f.spawn();
        f.damage(549);
        assertFalse(f.lethal());
        f.damage(1);
        assertTrue(f.lethal());
    }

    @Test
    public void acidStartsAtThirdDelveAndSurvivesPhaseChanges()
    {
        Fight fight = new Fight();
        for (int delve = 1; delve <= 12; delve++)
        {
            fight.spawn();
            fight.damage(20);
            fight.spawn();
            assertEquals(delve >= 3, fight.hasAcid());
            assertEquals(fight.startHp() - 20, fight.remainingHp());
            fight.finish();
        }
    }

    @Test
    public void depths()
    {
        Fight f = new Fight();
        for (int hp : new int[]{525, 550, 575, 600, 625, 650, 650, 675, 625, 625})
        {
            f.spawn();
            f.damage(hp - 1);
            assertFalse(f.lethal());
            f.damage(1);
            assertTrue(f.lethal());
            f.finish();
        }
    }

    @Test
    public void predictionDoesNotChangeDisplayedHp()
    {
        Fight f = new Fight();
        f.spawn();
        f.damage(475);
        f.predict(55);
        assertEquals(50, f.remainingHp());
        assertTrue(f.lethal());
        f.clearPrediction();
        assertFalse(f.lethal());
        f.predict(49);
        assertFalse(f.lethal());
        f.damage(55);
        assertEquals(0, f.remainingHp());
    }

    @Test
    public void xpBaselineAndResets()
    {
        HitpointsXp xp = new HitpointsXp();
        assertEquals(0, xp.update(10000));
        assertEquals(130, xp.update(10130));
        assertEquals(0, xp.update(10130));
        assertEquals(0, xp.update(10000));
        xp.reset();
        assertEquals(0, xp.update(50000));
    }

    @Test
    public void damageAcrossDepths()
    {
        int[] steps = {65, 66, 66, 67, 67, 68, 68};
        for (int i = 0; i < steps.length; i++)
        {
            int hp = 525 + 25 * i;
            for (int hit = 1; hit <= 100; hit++)
            {
                double xp = hit * steps[i] / 30.0;
                assertEquals(hit, HitpointsXp.damage((int) Math.floor(xp), hp, 525));
                assertEquals(hit, HitpointsXp.damage((int) Math.ceil(xp), 0, hp));
            }
        }
        assertEquals(60, HitpointsXp.damage(130, 100, 525));
        assertEquals(0, HitpointsXp.damage(20000000, 525, 525));
        assertEquals(0, HitpointsXp.damage(0, 525, 525));
        assertFalse(DoomHpTrackerPlugin.vulnerable(14708));
    }

    @Test
    public void waveEightShieldTransitionAndCarKill()
    {
        Fight fight = new Fight();
        for (int i = 1; i < 8; i++)
        {
            fight.spawn();
            fight.finish();
        }
        fight.spawn();
        fight.damage(240);
        fight.endTick(true, 675, 435);
        assertTrue(fight.countHit(false, 500));
        fight.damage(71);
        fight.endTick(false, 500, 500);
        assertFalse(fight.countHit(false, 500));
        assertFalse(fight.countHit(false, 495));
        assertEquals(364, fight.remainingHp());
        fight.endTick(true, 675, 364);
        for (int hit : new int[]{25, 64, 6, 1, 25, 65, 68, 60})
        {
            fight.damage(hit);
        }
        assertEquals(50, fight.remainingHp());
        fight.predict(HitpointsXp.damage(113, 675, 675));
        assertTrue(fight.lethal());
        fight.damage(50);
        fight.finish();
        fight.spawn();
        assertEquals(625, fight.remainingHp());
    }

    @Test
    public void resyncOnlyFromMatchingBossBar()
    {
        Fight fight = new Fight();
        fight.spawn();
        fight.damage(404);
        fight.endTick(false, 500, 50);
        fight.endTick(true, 500, 50);
        fight.endTick(true, 525, 0);
        assertEquals(121, fight.remainingHp());
        fight.endTick(true, 525, 50);
        assertEquals(50, fight.remainingHp());
    }

    @Test
    public void waveEightDriftAndWaveNineCarryover()
    {
        Fight fight = new Fight();
        fight.spawn();
        assertTrue(fight.endTick(true, 675, 121));
        assertTrue(fight.syncBar(true, 675, 50));
        fight.predict(HitpointsXp.damage(113, 675, 675));
        assertTrue(fight.lethal());
        assertTrue(fight.endTick(true, 675, 50));
        assertTrue(fight.lethal());
        fight.endTick(true, 675, 71);
        fight.spawn();
        assertFalse(fight.syncBar(true, 675, 0));
        assertTrue(fight.syncBar(true, 625, 625));
        fight.predict(82);
        assertFalse(fight.lethal());
        assertEquals(625, fight.startHp());
        fight.finish();
        fight.spawn();
        assertEquals(625, fight.startHp());
    }

    @Test
    public void shieldAndInvalidReadingsFallBack()
    {
        Fight fight = new Fight();
        fight.spawn();
        assertFalse(fight.syncBar(false, 675, 400));
        assertFalse(fight.syncBar(true, 500, 430));
        assertFalse(fight.syncBar(true, 0, 0));
        assertFalse(fight.syncBar(true, 625, 630));
        assertFalse(fight.syncBar(true, 625, -1));
        assertEquals(525, fight.remainingHp());
        fight.damage(525);
        assertTrue(fight.syncBar(true, 625, 543));
        assertFalse(fight.lethal());
        assertEquals(543, fight.remainingHp());
    }

    @Test
    public void multiHitHealingAndConfirmedDeath()
    {
        Fight fight = new Fight();
        fight.spawn();
        fight.endTick(true, 625, 543);
        for (int amount : new int[]{62, 20})
        {
            if (!fight.syncBar(true, 625, 461))
            {
                fight.damage(amount);
            }
        }
        assertEquals(461, fight.remainingHp());
        fight.endTick(true, 625, 470);
        assertEquals(470, fight.remainingHp());
        assertTrue(fight.syncBar(true, 625, 0));
        assertTrue(fight.lethal());
    }
}
