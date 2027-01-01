package com.aof.industry.anim;

/**
 * How shafts, gearboxes and the Flywheel turn. Every part reads its angle from the game's clock, so parts side by side are
 * always in step. They start and stop on a quarter turn (a shaft looks the same every quarter), easing in and out over half
 * a turn. No Minecraft classes: unit-tested by TurnTest.
 */
public final class TurnMotion {
    private TurnMotion() {}
    /** Degrees a tick, and ticks in a quarter turn. */
    public static final double SPEED = 6;
    public static final int QUARTER = 15, EASE = 30;

    /** The next quarter turn at or after {@code t}. */
    public static double quarter(double t) { return Math.ceil(t / QUARTER - 1e-9) * QUARTER; }
    /** @param since when it last started or stopped; @param on whether it's turning now. Degrees at time {@code t}. */
    public static double angle(double t, double since, boolean on) {
        double q = quarter(since), x = (t - q) / EASE;
        if (on) {
            if (x <= 0) return 0;
            if (x < 1) return base(q) + 180 * (2 * x * x - x * x * x);
            return t * SPEED;
        }
        if (x <= 0) return t * SPEED;
        if (x < 1) return base(q) + 180 * (x + x * x - x * x * x);
        return 0;                                                     // a quarter turn looks the same as none
    }
    /** Degrees a tick at {@code t}. */
    public static double speed(double t, double since, boolean on) {
        double x = Math.max(0, Math.min(1, (t - quarter(since)) / EASE));
        return on ? SPEED * (4 * x - 3 * x * x) : SPEED * (1 + 2 * x - 3 * x * x);
    }
    private static double base(double q) { return q * SPEED; }
}
