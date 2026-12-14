package com.aof.mysticalbees.garden;

import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * The rules for crossing two Thriving crops into a hybrid seed, and for what the Garden Post's charms reach,
 * kept free of Minecraft classes so they are unit-tested in tools/bench/javatest/CrossRulesTest.java.
 */
public final class CrossRules {
    private CrossRules() {}

    /** A hybrid and its two parent crops. A parent starting with {@code #} means "any crop in this tag". */
    public record Hybrid(String result, String parentA, String parentB) {}

    private static boolean is(String parent, String crop, Set<String> tags) {
        return parent.startsWith("#") ? tags.contains(parent.substring(1)) : parent.equals(crop);
    }

    /** The hybrid two crops make, in either order, or null when no pair matches or both are the same kind. */
    public static Hybrid match(List<Hybrid> table, String cropA, Set<String> tagsA, String cropB, Set<String> tagsB) {
        if (cropA == null || cropB == null || cropA.equals(cropB)) return null;
        Set<String> ta = tagsA == null ? Collections.emptySet() : tagsA;
        Set<String> tb = tagsB == null ? Collections.emptySet() : tagsB;
        for (Hybrid h : table) {
            if ((is(h.parentA(), cropA, ta) && is(h.parentB(), cropB, tb))
                    || (is(h.parentA(), cropB, tb) && is(h.parentB(), cropA, ta))) return h;
        }
        return null;
    }

    /** Two crops are side by side when at most {@code maxGap} blocks lie between them on x/z and |dy| ≤ 1. */
    public static boolean sideBySide(int ax, int ay, int az, int bx, int by, int bz, int maxGap) {
        return Math.max(Math.abs(ax - bx), Math.abs(az - bz)) <= maxGap + 1 && Math.abs(ay - by) <= 1;
    }

    /** Whether the second visit came no more than {@code window} ticks after the first. */
    public static boolean inWindow(long firstTick, long secondTick, long window) {
        return secondTick >= firstTick && secondTick - firstTick <= window;
    }

    /** The chance one qualifying visit crosses, multiplied by the matching Hybrid Pollen charm, capped at 1. */
    public static double crossChance(double base, boolean matchingPollenCharm, double pollenMultiplier) {
        return Math.min(1.0, matchingPollenCharm ? base * pollenMultiplier : base);
    }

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
