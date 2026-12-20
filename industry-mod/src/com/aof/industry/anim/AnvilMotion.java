package com.aof.industry.anim;

/**
 * One strike on the Artificer's Anvil, planned beat by beat (tools/industry_art/ch1/strike.py, the approved preview;
 * docs/animation-directive.md). t = ticks since the hammer landed.
 *   t=0     IMPACT   the metal squashes to 0.72 of its height, the anvil and metal drop 0.3 px, a white-hot flash
 *   t=0-3   REBOUND  the metal springs back past rest (to 1.08); the flash fades fast
 *   t=0-4   WORK     the metal eases into its next, flatter shape (no pop)
 *   t=3-7   SETTLE   the overshoot settles; the anvil rises back by t=3
 * Between strikes the coals glow for 4 ticks in every 16: the beat.
 */
public final class AnvilMotion {
    private AnvilMotion() {}

    private static double outQuad(double k) { return 1 - (1 - k) * (1 - k); }
    private static double clamp(double v) { return v < 0 ? 0 : v > 1 ? 1 : v; }

    /** Height multiplier of the metal (1 at rest). */
    public static double squash(double t) {
        if (t < 0) return 1;
        if (t < 1) return 0.72;
        if (t < 3) return 0.72 + (1.08 - 0.72) * outQuad((t - 1) / 2);
        if (t < 7) return 1.08 - 0.08 * outQuad((t - 3) / 4);
        return 1;
    }

    /** How far below rest (pixels) the anvil's top and the metal sit. */
    public static double drop(double t) { return t < 0 ? 0 : 0.3 * (1 - outQuad(clamp(t / 3))); }

    /** Flash brightness 0..1. */
    public static double flash(double t, boolean beat) {
        if (t < 0) return 0;
        return (beat ? 1.0 : 0.75) * (1 - outQuad(clamp(t / (beat ? 3 : 2))));
    }

    /** 0..1 from the old shape to the new one. */
    public static double work(double t) { return outQuad(clamp(t / 4)); }

    /** The coals' beat glow 0..1. */
    public static double glow(double tick) {
        double k = tick - Math.floor(tick / AnvilWork.BEAT) * AnvilWork.BEAT;
        return k < AnvilWork.GLOW_TICKS ? 1 - outQuad(k / AnvilWork.GLOW_TICKS) : 0;
    }

    /** How hot the metal is at a (possibly fractional) step: off the fire at 1, cooling 0.2 a step. */
    public static double heat(double step) { return Math.max(0, 1 - 0.2 * step); }
}
