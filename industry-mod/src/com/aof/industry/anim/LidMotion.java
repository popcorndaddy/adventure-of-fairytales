package com.aof.industry.anim;

/**
 * The Sorting Crate lid: it lifts 20 degrees when items come in (with a spring settle), stays up for 10 ticks, then
 * drops shut with a small bounce. A function of ticks since the last delivery, so it needs no per-tick state.
 */
public final class LidMotion {
    private LidMotion() {}

    public static final double OPEN_ANGLE = 20, OPEN_END = 4, HOLD_END = 14, CLOSE_END = 20, BOUNCE_END = 24;

    /** Lid angle in degrees, s = ticks since items last entered. */
    public static double angle(double s) {
        if (s <= 0) return 0;
        if (s < OPEN_END) return OPEN_ANGLE * Ease.outBack(s / OPEN_END, 1.2);
        if (s < HOLD_END) return OPEN_ANGLE;
        if (s < CLOSE_END) return OPEN_ANGLE * (1 - Ease.inQuad((s - HOLD_END) / (CLOSE_END - HOLD_END)));
        if (s < BOUNCE_END) {
            double k = (s - CLOSE_END) / (BOUNCE_END - CLOSE_END);
            return 1.5 * Math.abs(Math.sin(k * Math.PI * 2)) * (1 - k);
        }
        return 0;
    }

    /** More items arrived at tick s: the clock to use from now on. An open lid just stays open; a closing or shut lid
     *  opens again from where it is, so it never jumps. */
    public static double retrigger(double s) {
        if (s >= OPEN_END && s < HOLD_END) return OPEN_END;          // already up: hold longer
        double a = angle(s);
        if (a <= 0.001 || s < OPEN_END) return s < OPEN_END ? s : 0; // shut, or still opening
        // closing: find the point on the opening curve at the same angle (the curve rises monotonically to its peak)
        double lo = 0, hi = OPEN_END * 0.75;
        for (int i = 0; i < 30; i++) { double m = (lo + hi) / 2; if (angle(m) < a) lo = m; else hi = m; }
        return hi;
    }
}
