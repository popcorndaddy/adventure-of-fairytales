package com.aof.industry.quarry;

/**
 * The Arcane Quarry's rules, pure Java so they can be tested (Chapter 14, owner approved 23 Dec).
 *
 * The Quarry is a Quarry Controller and four Quarry Pillars. The controller sets the size (width, length and depth, or down to
 * bedrock); the pillars stand one block outside each corner of the area. Pillar A is the one the controller touches. The pillars
 * point out of the surface they stand on, so the Quarry digs down from a floor, sideways into a wall, or up from a ceiling.
 *
 * Its real pickaxe floats and swings at each block. A block takes a number of swings set by its hardness and the pickaxe's speed:
 * with a diamond pickaxe stone takes 3, deepslate 4 and obsidian about 17; unbreakable blocks (bedrock) stop it. Each swing is the
 * approved strike (tools/industry_art/quarry/strike.py): wind-up 0-6, strike 6-8, recoil 8-10, recovery 10-16 ticks, and the
 * block breaks on the last strike's impact, with no extra wind-up first.
 */
public final class QuarryRules {
    private QuarryRules() {}

    /** One swing, in ticks, and the tick of its impact. */
    public static final int SWING = 16, IMPACT = 8;
    /** Owner, 25 Dec: three upgrades, up to four of each: Speed (each pickaxe works faster), Pickaxe (more pickaxes) and Efficiency
     *  (less Resonance). The most pickaxes at once: three, plus two per Pickaxe Upgrade (owner, 24 Dec: one was far too slow). */
    public static final int MOST_EACH = 4, FIRST_PICKS = 3, PICKS_PER_UPGRADE = 2, MOST_PICKS = FIRST_PICKS + PICKS_PER_UPGRADE * MOST_EACH;

    /** The pickaxe's speed with Efficiency, the way vanilla adds it (level squared plus one). */
    public static double speed(double toolSpeed, int efficiencyLevel) {
        return toolSpeed + (efficiencyLevel > 0 ? efficiencyLevel * efficiencyLevel + 1 : 0);
    }

    /** Swings a block takes; -1 for a block that can't be broken. A diamond pickaxe (speed 8) is the measure. */
    public static int strikes(double hardness, double speed) {
        if (hardness < 0) return -1;
        if (hardness == 0) return 1;
        double s = 1 + 1.57 * Math.pow(hardness, 0.6) * (8.0 / Math.max(1, speed));
        return Math.max(1, (int) Math.round(s));
    }

    /** Ticks from the first wind-up to the block breaking (it breaks on the last impact). */
    public static int ticksToBreak(int strikes) { return SWING * (strikes - 1) + IMPACT; }

    /** Crack stage (0 to 9) shown on the block after {@code done} of {@code strikes} impacts. */
    public static int crack(int done, int strikes) { return strikes <= 1 ? -1 : Math.min(9, done * 10 / strikes); }

    /** Pickaxes working: 3, plus 2 per Pickaxe Upgrade, at most 11. */
    public static int picks(int pickaxeUpgrades) { return Math.min(MOST_PICKS, FIRST_PICKS + PICKS_PER_UPGRADE * Math.max(0, pickaxeUpgrades)); }
    /** How much faster each pickaxe breaks blocks: half again per Speed Upgrade, so three times as fast with four. */
    public static double speedFactor(int speedUpgrades) { return 1 + 0.5 * Math.min(MOST_EACH, Math.max(0, speedUpgrades)); }

    /** Resonance a block costs: the base, less 15% for each Efficiency Upgrade (up to 4). */
    public static long cost(int base, int efficiencyUpgrades) {
        return Math.max(1, Math.round(base * (1 - 0.15 * Math.min(MOST_EACH, Math.max(0, efficiencyUpgrades)))));
    }

    /** The size clamped to what the config allows. */
    public static int clampSize(int v, int most) { return Math.max(1, Math.min(most, v)); }

    /**
     * The area. Every vector is three ints {x, y, z}; {@code a} is pillar A, {@code dig} points into the ground (the way the Quarry
     * digs), {@code u} runs along the width, {@code v} along the length. All four are perpendicular unit steps.
     */
    public record Area(int[] a, int[] u, int[] v, int[] dig, int width, int length) {
        /** The four pillars: A, then one along the width, one along the length, and the far one. */
        public int[][] pillars() {
            return new int[][]{a, add(a, u, width + 1, v, 0), add(a, u, 0, v, length + 1), add(a, u, width + 1, v, length + 1)};
        }
        /** The block at column (i, j) of the area (1-based, like the blocks between the pillars) on layer k (0 = the first). */
        public int[] block(int i, int j, int k) { return add(add(a, u, i, v, j), dig, k + 1, dig, 0); }
        /** The middle of the area, on its surface (blocks; the half steps land on block middles). */
        public double[] centre() {
            double[] c = new double[3];
            for (int n = 0; n < 3; n++) c[n] = a[n] + .5 + u[n] * (width + 1) / 2.0 + v[n] * (length + 1) / 2.0;
            return c;
        }
    }
    static int[] add(int[] p, int[] x, int nx, int[] y, int ny) {
        return new int[]{p[0] + x[0] * nx + y[0] * ny, p[1] + x[1] * nx + y[1] * ny, p[2] + x[2] * nx + y[2] * ny};
    }

    /** The order the Quarry works in: layer by layer, and on each layer row by row, turning back each row (like a plough). */
    public static int[] next(int i, int j, int k, int width, int length) {
        boolean forward = (j % 2 == 1) == (k % 2 == 0);
        int ni = forward ? i + 1 : i - 1;
        if (ni >= 1 && ni <= width) return new int[]{ni, j, k};
        if (j < length) return new int[]{i, j + 1, k};
        return first(k + 1, width);
    }
    /** Where a cell comes in the digging order (layer by layer, row by row, each row the way {@link #next} runs it), so a stopped
     *  Quarry can go back to the earliest block a pickaxe hadn't finished (owner, 25 Dec: it skipped blocks in rows). */
    public static long order(int i, int j, int k, int width, int length) {
        boolean forward = (j % 2 == 1) == (k % 2 == 0);
        return ((long) k * length + (j - 1)) * width + (forward ? i - 1 : width - i);
    }
    /** The first block of a layer. */
    public static int[] first(int k, int width) { return new int[]{k % 2 == 0 ? 1 : width, 1, k}; }

    /** Experience in liquid experience: 20 mB a point, as Mekanism, EnderIO and Sophisticated Backpacks count it. */
    public static final int MB_PER_POINT = 20;
}
