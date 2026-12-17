package com.doomhptracker;

import net.runelite.api.coords.WorldArea;
import net.runelite.api.coords.WorldPoint;
import org.junit.Test;
import static org.junit.Assert.*;

public class AcidTest
{
    @Test
    public void cardinalTargets()
    {
        WorldArea area = new WorldArea(100, 100, 5, 5, 0);
        assertEquals("N", AcidBox.direction(area, new WorldPoint(102, 109, 0)));
        assertEquals("E", AcidBox.direction(area, new WorldPoint(105, 102, 0)));
        assertEquals("S", AcidBox.direction(area, new WorldPoint(104, 97, 0)));
        assertEquals("W", AcidBox.direction(area, new WorldPoint(99, 103, 0)));
        assertNull(AcidBox.direction(area, new WorldPoint(100, 100, 0)));
        assertNull(AcidBox.direction(area, new WorldPoint(99, 99, 0)));
        assertNull(AcidBox.direction(area, new WorldPoint(100, 111, 0)));
    }

    @Test
    public void healingAndDepths()
    {
        Fight f = new Fight();
        int[] hp = {525, 550, 575, 600, 625, 650, 650, 675, 625, 625};
        int[] xpFor60 = {130, 132, 132, 134, 134, 136, 136, 136, 134, 134};
        for (int i = 0; i < hp.length; i++)
        {
            f.spawn();
            assertEquals(hp[i], f.startHp());
            assertEquals(60, HitpointsXp.damage(xpFor60[i], 0, f.startHp()));
            f.damage(10);
            f.heal(6);
            assertEquals(hp[i] - 4, f.remainingHp());
            f.heal(10);
            assertEquals(hp[i], f.remainingHp());
            f.finish();
        }
    }
}
