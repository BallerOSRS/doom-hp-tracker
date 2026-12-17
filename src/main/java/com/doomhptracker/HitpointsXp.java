package com.doomhptracker;

final class HitpointsXp
{
    private int previous = -1;

    void reset()
    {
        previous = -1;
    }

    void seed(int total)
    {
        previous = total > 0 ? total : -1;
    }

    int update(int total)
    {
        int gained = previous > 0 ? total - previous : 0;
        seed(total);
        return Math.max(0, gained);
    }

    static int damage(int gained, int hudMax, int fallbackMax)
    {
        // Ignore shield HP and empty or unrelated HUD values.
        int hp = hudMax >= 525 && hudMax <= 675 && hudMax % 25 == 0 ? hudMax : fallbackMax;
        // Doom has 300 Attack, 190 Strength, 90 Defence, 220 average
        // melee defence bonus and 210 + 45 offensive bonuses.
        int averageLevel = (hp + 300 + 190 + 90) / 4;
        int bonusSteps = 39 * averageLevel * (220 + 210 + 45) / 200000;
        double multiplier = 1 + bonusSteps * 0.025;
        // Normal combat awards 4/3 Hitpoints XP per point of damage.
        int hit = (int) Math.round(gained * 0.75 / multiplier);
        return hit > 0 && hit <= hp ? hit : 0;
    }
}
