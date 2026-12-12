package com.aof.industry.anim;

/**
 * Easing curves for machine motion. Every function takes t in 0..1 (clamped) and returns 0 at t=0 and 1 at t=1,
 * except {@link #outBack}, which overshoots past 1 on purpose. Pure maths: no Minecraft classes, so it runs on both
 * sides and in plain-Java tests (tools/bench/javatest/AnimTest.java).
 */
public final class Ease {
    private Ease() {}

    public static double clamp01(double t) { return t < 0 ? 0 : t > 1 ? 1 : t; }
    public static double lerp(double a, double b, double t) { return a + (b - a) * t; }

    public static double linear(double t) { return clamp01(t); }
    public static double inQuad(double t) { t = clamp01(t); return t * t; }
    public static double outQuad(double t) { t = clamp01(t); return 1 - (1 - t) * (1 - t); }
    public static double inOutQuad(double t) { t = clamp01(t); return t < 0.5 ? 2 * t * t : 1 - 2 * (1 - t) * (1 - t); }
    public static double inCubic(double t) { t = clamp01(t); return t * t * t; }
    public static double outCubic(double t) { t = clamp01(t); double u = 1 - t; return 1 - u * u * u; }
    public static double inOutCubic(double t) { t = clamp01(t); return t < 0.5 ? 4 * t * t * t : 1 - 4 * (1 - t) * (1 - t) * (1 - t); }
    public static double inOutSine(double t) { t = clamp01(t); return 0.5 - 0.5 * Math.cos(Math.PI * t); }
    public static double smoothstep(double t) { t = clamp01(t); return t * t * (3 - 2 * t); }

    /** Ease-out that overshoots by about {@code s * 0.1} before settling (s = 1.70158 is the classic 10%). */
    public static double outBack(double t, double s) {
        t = clamp01(t) - 1;
        return 1 + t * t * ((s + 1) * t + s);
    }

    /** Where t sits between a and b, clamped to 0..1 (0 when the span is empty). */
    public static double progress(double x, double a, double b) { return b <= a ? (x >= b ? 1 : 0) : clamp01((x - a) / (b - a)); }
}
