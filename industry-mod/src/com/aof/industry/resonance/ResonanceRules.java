package com.aof.industry.resonance;

/**
 * Chapter 9's numbers, kept apart from Minecraft so the bench can check them: how fast the Resonance Compass hums, how the
 * crystals on a Budding Resonance grow, and how long that takes on average.
 */
public final class ResonanceRules {
    private ResonanceRules() {}

    /** Ticks between chimes: every 2 seconds at the edge of the compass's reach, down to every 4 ticks (5 a second) on top of
     *  a pocket. Eases in, so the change is felt most in the last stretch, the way a metal detector speeds up. -1 out of reach. */
    public static int humInterval(double distance, double reach) {
        if (reach <= 0 || distance > reach || distance < 0) return -1;
        double k = distance / reach;                       // 0 on top of it, 1 at the edge
        return (int) Math.round(4 + 36 * k * k);
    }

    /** The chime's pitch: 0.8 at the edge of reach, rising to 1.4 on top of a pocket. */
    public static float humPitch(double distance, double reach) {
        double k = reach <= 0 ? 1 : Math.max(0, Math.min(1, distance / reach));
        return (float) (1.4 - 0.6 * k);
    }

    /** The three stages a crystal grows through on a Budding Resonance; NONE is an empty face. */
    public enum Stage { NONE, SLIVER, BLOOM, CLUSTER;
        /** What one growth step turns this into: an empty face sprouts a sliver, a cluster stays a cluster. */
        public Stage next() { return this == CLUSTER ? CLUSTER : values()[ordinal() + 1]; }
    }

    /** Average seconds between growth steps on one Budding Resonance face: a block gets a random tick on average every
     *  4096 / randomTickSpeed ticks; each tick grows one of its six faces (chosen at random) with the given chance. */
    public static double secondsPerStep(double chance, int randomTickSpeed) {
        if (chance <= 0 || randomTickSpeed <= 0) return Double.POSITIVE_INFINITY;
        return 4096.0 / randomTickSpeed / chance * 6 / 20.0;
    }

    /** Shards a ripe cluster drops: 2 to 4 with a pickaxe (Fortune adds on top in the loot table), one without. */
    public static int shards(boolean pickaxe, int roll) { return pickaxe ? 2 + Math.floorMod(roll, 3) : 1; }

    /** Plain words for a wait in seconds ("about 40 seconds", "about 3 minutes"). */
    public static String roughly(double seconds) {
        if (Double.isInfinite(seconds)) return "never";
        if (seconds < 90) return "about " + Math.max(1, Math.round(seconds / 10) * 10) + " seconds";
        long m = Math.round(seconds / 60);
        return m < 90 ? "about " + m + " minutes" : "about " + Math.round(seconds / 3600.0) + " hours";
    }
}
