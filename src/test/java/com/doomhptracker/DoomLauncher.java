package com.doomhptracker;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public final class DoomLauncher
{
    @SuppressWarnings("unchecked") // RuneLite's loadBuiltin accepts generic Class varargs.
    public static void main(String[] args) throws Exception
    {
        ExternalPluginManager.loadBuiltin(DoomHpTrackerPlugin.class);
        RuneLite.main(args);
    }
}
