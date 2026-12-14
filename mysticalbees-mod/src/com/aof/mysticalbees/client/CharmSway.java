package com.aof.mysticalbees.client;

/**
 * How a charm swings on the Garden Post's hook, free of Minecraft classes so it is sampled and tested in
 * tools/bench/javatest/CharmSwayTest.java. Beat sheet (ticks):
 * <pre>
 *  0      hung: the charm starts pulled 14° to one side (the hand that hung it), released
 *  0-10   first swing through the rest point and out the other side (the action)
 *  10-60  follow-through: each swing smaller, a damped pendulum with a 21-tick period (a 1/4-block cord)
 *  60+    recovery into idle: a breeze sway of up to 2.5°, its strength drifting with a slow gust envelope
 *         (160 ticks) so no two swings look the same, plus a slow twist of up to 5° (secondary motion)
 * </pre>
 * Every post has its own phase (from its position), so a row of posts never swings in step.
 */
public final class CharmSway {
    public static final double PERIOD = 21, HANG_ANGLE = 14, SETTLE = 18, IDLE = 2.5, GUST = 160, TWIST = 5, TWIST_PERIOD = 97;

    private CharmSway() {}

    /** Swing angle in degrees (in the charm's own plane) {@code t} ticks into idle, {@code sinceHung} ticks after hanging. */
    public static double swing(double t, double sinceHung, double phase) {
        double gust = 0.7 + 0.3 * Math.sin(2 * Math.PI * t / GUST + phase * 1.7);
        double idle = IDLE * gust * Math.sin(2 * Math.PI * t / PERIOD + phase);
        if (sinceHung < 0 || sinceHung > 200) return idle;
        double settle = HANG_ANGLE * Math.exp(-sinceHung / SETTLE) * Math.cos(2 * Math.PI * sinceHung / PERIOD);
        // the idle sway fades in as the hang swing dies away, so the two never pop between each other
        double blend = 1 - Math.exp(-sinceHung / SETTLE);
        return settle + idle * blend;
    }

    /** Twist in degrees around the cord. */
    public static double twist(double t, double phase) {
        return TWIST * Math.sin(2 * Math.PI * t / TWIST_PERIOD + phase * 2.3);
    }

    /** A steady 0..2π phase per post from its block position. */
    public static double phase(long blockPosAsLong) {
        long h = blockPosAsLong * 0x9E3779B97F4A7C15L;
        return ((h >>> 11) % 10000) / 10000.0 * 2 * Math.PI;
    }
}
