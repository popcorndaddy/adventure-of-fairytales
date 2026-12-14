package com.aof.industry.anim;

/**
 * The Sorting Crate's front latch, hinged where it meets the lid. Beats (ticks since items arrived):
 * 0-2 it flips out with a slight overshoot; it holds while the lid is up; over the 2 ticks before the lid lands it
 * falls back with weight (ease in); then it snaps home with one small bounce, which is the closing click.
 * Under a block the lid only rattles, so the latch's hold is shorter and it lands at {@link LidMotion#RATTLE_END}.
 */
public final class LatchMotion {
    private LatchMotion() {}

    public static final double OPEN = 70, FLIP_END = 2, FALL = 2, BOUNCE = 6;

    /** The tick the latch lands home (and the closing sound plays). */
    public static double shutTick(boolean blocked) { return blocked ? LidMotion.RATTLE_END : LidMotion.CLOSE_END; }

    /** Latch angle in degrees (outward from the front face), s = ticks since items last arrived. */
    public static double angle(double s, boolean blocked) {
        if (s <= 0) return 0;
        double shut = shutTick(blocked);
        if (s < FLIP_END) return OPEN * Ease.outBack(s / FLIP_END, 0.8);
        if (s < shut - FALL) return OPEN;
        if (s < shut) return OPEN * (1 - Ease.inQuad((s - (shut - FALL)) / FALL));
        if (s < shut + 1) { double k = s - shut; return BOUNCE * Math.sin(k * Math.PI) * (1 - k); }
        return 0;
    }
}
