package com.doomhptracker;

import java.awt.Color;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

@ConfigGroup("doomhptracker")
public interface DoomHpTrackerConfig extends Config
{
    @ConfigItem(position = 1, keyName = "killHighlightColor", name = "Kill Highlight Color",
        description = "Color of the lethal hit indicator")
    default Color killHighlightColor()
    {
        return Color.RED;
    }

    @Range(min = 1, max = 20)
    @ConfigItem(position = 2, keyName = "tileHighlightWidth", name = "Tile Highlight Width",
        description = "Outline width in pixels")
    default int tileHighlightWidth()
    {
        return 2;
    }

    @ConfigItem(position = 3, keyName = "fillHighlight", name = "Fill Tile",
        description = "Add a translucent fill inside the outline")
    default boolean fillHighlight()
    {
        return false;
    }

    @ConfigItem(position = 4, keyName = "showHp", name = "Show Remaining HP",
        description = "Show boss bar HP above Doom, using hitsplats if the bar is unavailable")
    default boolean showHp()
    {
        return false;
    }

    @ConfigItem(position = 5, keyName = "highlightKills", name = "Highlight Dead NPC",
        description = "Highlight Doom's tiles on lethal hits, including automatic XP predictions")
    default boolean highlightKills()
    {
        return true;
    }

    @ConfigItem(position = 6, keyName = "showAcid", name = "Show Opening Acid Direction",
        description = "Remember the first cardinal acid spray in a small infobox for this fight")
    default boolean showAcid()
    {
        return true;
    }
}
