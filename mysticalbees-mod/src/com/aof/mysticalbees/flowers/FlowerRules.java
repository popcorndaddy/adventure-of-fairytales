package com.aof.mysticalbees.flowers;

/** Phase 4's flower behaviours, kept free of Minecraft so they can be tested alone. */
public final class FlowerRules {
    /** Echo Blooms this many blocks from a sculk sensor (in each direction, and within this straight-line distance) sway when it fires. */
    public static final int SWAY_RANGE = 8;
    /** Game ticks between the sway's steps: left, right, left, right, then upright again. */
    public static final int SWAY_STEP_TICKS = 4;
    /** The sway's last step before it comes back to rest. */
    public static final int SWAY_STEPS = 4;
    /** About this share of the Frost Bloom's display ticks give off a wisp of cold mist. */
    public static final double MIST_CHANCE = 1.0 / 3;

    private FlowerRules() {}

    public static int swayStart() { return 1; }

    public static int nextSway(int phase) { return phase <= 0 || phase >= SWAY_STEPS ? 0 : phase + 1; }

    public static boolean leansLeft(int phase) { return phase % 2 == 1; }

    public static boolean inSwayRange(int dx, int dy, int dz) {
        return dx * dx + dy * dy + dz * dz <= SWAY_RANGE * SWAY_RANGE;
    }

    public static boolean mists(double roll) { return roll < MIST_CHANCE; }
}
