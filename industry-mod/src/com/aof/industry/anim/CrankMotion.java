package com.aof.industry.anim;

/**
 * The Hand Crank (redesign v2, Ch 3). Holding right-click repeats a use every 4 ticks; each use is one quarter turn.
 * Beat sheet for one turn (4 ticks): it starts slowly as the hand takes the weight (tick 0–1), swings through (1–3),
 * runs 5% past the step on its momentum (3), and settles back onto it (3–4). Held, turns chain end to start, so the
 * crank keeps a steady rhythm with a small surge on each push. No Minecraft classes: unit-tested by CrankTest.
 */
public final class CrankMotion {
    private CrankMotion() {}

    public static final double STEP = 90;          // degrees per turn
    public static final int TICKS = 4;             // one turn's length
    public static final int POWER_TICKS = 10;      // how long one turn keeps the machine going
    public static final double SPEED = 0.75;       // cranked work speed against fuelled speed
    private static final double OVER = 1.05, SWING = 0.75;

    /** One turn's progress, 0 to 1 (with a small overshoot), {@code t} ticks after it started. */
    public static double turn(double t) {
        double k = Ease.clamp01(t / TICKS);
        if (k < SWING) return OVER * Ease.inOutSine(k / SWING);
        return OVER - (OVER - 1) * Ease.inOutSine((k - SWING) / (1 - SWING));
    }
}
