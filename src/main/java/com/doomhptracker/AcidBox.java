package com.doomhptracker;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import net.runelite.api.coords.WorldArea;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.ui.overlay.infobox.InfoBox;

final class AcidBox extends InfoBox
{
    AcidBox(DoomHpTrackerPlugin plugin, String direction)
    {
        super(icon(direction), plugin);
        setTooltip("Opening acid direction: " + direction);
    }

    static String direction(WorldArea area, WorldPoint target)
    {
        if (target == null || area.distanceTo(target) > 5 || area.contains(target))
        {
            return null;
        }
        int x = target.getX() - area.getX();
        int y = target.getY() - area.getY();
        if (x >= 0 && x < area.getWidth())
        {
            return y < 0 ? "S" : "N";
        }
        if (y >= 0 && y < area.getHeight())
        {
            return x < 0 ? "W" : "E";
        }
        return null;
    }

    private static BufferedImage icon(String letter)
    {
        BufferedImage image = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try
        {
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 25));
            int x = (32 - g.getFontMetrics().stringWidth(letter)) / 2;
            g.setColor(Color.BLACK);
            g.drawString(letter, x + 1, 26);
            g.setColor(new Color(190, 255, 95));
            g.drawString(letter, x, 25);
        }
        finally
        {
            g.dispose();
        }
        return image;
    }

    @Override
    public String getText()
    {
        return "";
    }

    @Override
    public Color getTextColor()
    {
        return Color.WHITE;
    }
}
