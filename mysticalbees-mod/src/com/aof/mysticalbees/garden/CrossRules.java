package com.aof.mysticalbees.garden;

import java.util.Set;

/**
 * The rules for what the Garden Post's charms reach, kept free of Minecraft classes so they are unit-tested in
 * tools/bench/javatest/CrossRulesTest.java. (Field crossing went in rework batch 2: every hybrid seed is now made on the
 * Infusion Altar.)
 */
public final class CrossRules {
    private CrossRules() {}

    /** The Garden Post reaches 7x7 around its bottom piece, from one layer below to one above. */
    public static boolean reaches(int postX, int postY, int postZ, int x, int y, int z) {
        return Math.abs(x - postX) <= 3 && Math.abs(z - postZ) <= 3 && y - postY >= -1 && y - postY <= 1;
    }

    /** The extra-essence chance from Essence Charms in range: the highest tier times {@code perTier}. */
    public static double essenceBonus(Set<Integer> essenceCharmTiers, double perTier) {
        int best = 0;
        for (int t : essenceCharmTiers) best = Math.max(best, t);
        return best * perTier;
    }
}
