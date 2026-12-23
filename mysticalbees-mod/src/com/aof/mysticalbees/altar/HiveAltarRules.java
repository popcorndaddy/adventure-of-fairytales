package com.aof.mysticalbees.altar;

/** How many infusions the Hive Altar runs at once. Pure, tested on its own. */
public final class HiveAltarRules {
    public static final int MAX_BATCH = 8;
    public static final int CRAFT_TICKS = 100;   // the same time as Mystical Agriculture's altar, however many at once

    /**
     * The smallest of: the centre stack, each used pedestal's stack divided by what one craft takes from it, and 8.
     * {@code needed[i]} is how many one craft takes from pedestal i (0 for a pedestal the recipe doesn't use).
     */
    public static int batch(int centreCount, int[] pedestalCounts, int[] needed) {
        int n = Math.min(MAX_BATCH, Math.max(0, centreCount));
        for (int i = 0; i < pedestalCounts.length && i < needed.length; i++)
            if (needed[i] > 0) n = Math.min(n, Math.max(0, pedestalCounts[i]) / needed[i]);
        return n;
    }

    /** The batch cut down to what fits in the output slot; 0 when the slot is full, so the altar waits for it to be emptied. */
    public static int fit(int n, int outputCount, int resultCount, int maxStack) {
        if (resultCount <= 0) return n;
        return Math.max(0, Math.min(n, (maxStack - outputCount) / resultCount));
    }

    private HiveAltarRules() {}
}
