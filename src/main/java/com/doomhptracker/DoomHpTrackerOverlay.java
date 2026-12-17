package com.doomhptracker;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Polygon;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.Perspective;
import net.runelite.api.coords.LocalPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

final class DoomHpTrackerOverlay extends Overlay
{
    private final Client client;
    private final DoomHpTrackerPlugin plugin;
    private final DoomHpTrackerConfig config;

    @Inject
    DoomHpTrackerOverlay(Client client, DoomHpTrackerPlugin plugin, DoomHpTrackerConfig config)
    {
        this.client = client;
        this.plugin = plugin;
        this.config = config;
        setPosition(OverlayPosition.DYNAMIC);
        setLayer(OverlayLayer.ABOVE_SCENE);
    }

    @Override
    public Dimension render(Graphics2D graphics)
    {
        NPC boss = plugin.trackedBoss();
        if (boss == null)
        {
            return null;
        }
        if (config.showHp())
        {
            String label = plugin.remainingHp() + " HP";
            net.runelite.api.Point anchor = boss.getCanvasTextLocation(graphics, label, boss.getLogicalHeight() + 20);
            if (anchor != null)
            {
                OverlayUtil.renderTextLocation(graphics, anchor, label, Color.WHITE);
            }
        }
        if (!plugin.highlight())
        {
            return null;
        }
        LocalPoint point = boss.getLocalLocation();
        if (point == null || boss.getComposition() == null)
        {
            return null;
        }
        Polygon area = Perspective.getCanvasTileAreaPoly(client, point, boss.getComposition().getSize());
        if (area == null)
        {
            return null;
        }
        Graphics2D g = (Graphics2D) graphics.create();
        try
        {
            Color color = config.killHighlightColor();
            if (config.fillHighlight())
            {
                g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 80));
                g.fill(area);
            }
            g.setColor(color);
            g.setStroke(new BasicStroke(Math.max(1, config.tileHighlightWidth())));
            g.draw(area);
        }
        finally
        {
            g.dispose();
        }
        return null;
    }
}
