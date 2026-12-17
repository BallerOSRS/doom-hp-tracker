package com.doomhptracker;

final class Fight
{
    private static final int[] START_HP = {525, 550, 575, 600, 625, 650, 650, 675, 625};
    private static final int FULL_SHIELD_HP = 500;

    private int depth;
    private int hp = -1;
    private boolean predictedKill;
    private boolean vulnerableLastTick;
    private boolean seenBossBar;

    boolean countHit(boolean vulnerable, int hudHp)
    {
        // The triggering hit can be delivered after Doom changes to a fresh shield.
        return vulnerable || (vulnerableLastTick && hudHp == FULL_SHIELD_HP);
    }

    boolean endTick(boolean vulnerable, int hudMax, int hudHp)
    {
        vulnerableLastTick = vulnerable;
        return syncBar(vulnerable, hudMax, hudHp);
    }

    boolean syncBar(boolean vulnerable, int hudMax, int hudHp)
    {
        if (!vulnerable || hp < 0 || hudHp < 0 || hudHp > hudMax)
        {
            return false;
        }
        // A previous kill can leave an empty bar while the next boss spawns.
        if (hudHp == 0 && (!seenBossBar || hudMax != startHp()))
        {
            return false;
        }
        if (hudMax != startHp())
        {
            int matched = -1;
            for (int i = 0; i < START_HP.length; i++)
            {
                // Prefer the nearest depth for repeated values (625 and 650).
                if (START_HP[i] == hudMax && (matched < 0 || Math.abs(i - depth) < Math.abs(matched - depth)))
                {
                    matched = i;
                }
            }
            if (matched < 0)
            {
                return false;
            }
            depth = matched;
            clearPrediction();
        }
        seenBossBar = true;
        if (hp != hudHp)
        {
            hp = hudHp;
            clearPrediction();
        }
        return true;
    }

    int startHp()
    {
        return START_HP[depth];
    }

    boolean hasAcid()
    {
        // Depth is zero-based. Sprays begin on the third delve.
        return depth >= 2;
    }

    void spawn()
    {
        seenBossBar = false;
        // Recover if a lethal hitsplat was seen but the death despawn was missed.
        if (hp == 0)
        {
            finish();
        }
        if (hp < 0)
        {
            hp = startHp();
        }
        predictedKill = false;
    }

    void finish()
    {
        depth = Math.min(depth + 1, START_HP.length - 1);
        seenBossBar = false;
        vulnerableLastTick = false;
        hp = -1;
        predictedKill = false;
    }

    void heal(int amount)
    {
        if (hp > 0 && amount > 0)
        {
            hp = Math.min(startHp(), hp + amount);
            clearPrediction();
        }
    }

    void damage(int amount)
    {
        if (hp > 0 && amount > 0)
        {
            hp = Math.max(0, hp - amount);
            predictedKill = false;
        }
    }

    void predict(int amount)
    {
        predictedKill = hp > 0 && amount >= hp;
    }

    void clearPrediction()
    {
        predictedKill = false;
    }

    int remainingHp()
    {
        return hp;
    }

    boolean lethal()
    {
        return hp == 0 || predictedKill;
    }
}
