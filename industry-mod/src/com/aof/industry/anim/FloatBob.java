package com.aof.industry.anim;

/**
 * The idle drift of a floating part (graspers, floating tools): +-1.5 px, two slow waves so it never looks like a
 * metronome, and a per-part phase from a seed so neighbours never move in lockstep.
 */
public final class FloatBob {
    private FloatBob() {}

    public static final double AMPLITUDE = 1.5;

    /** Vertical offset in pixels at time t (ticks) for the part with this seed (e.g. its block position's hash). */
    public static double bob(double t, long seed) {
        double p1 = phase(seed), p2 = phase(seed * 31 + 7);
        return AMPLITUDE * (0.7 * Math.sin(2 * Math.PI * t / 40 + p1) + 0.3 * Math.sin(2 * Math.PI * t / 23 + p2));
    }

    /** A stable phase 0..2pi for a seed (SplitMix64 mixing, so close seeds still get unrelated phases). */
    public static double phase(long seed) {
        long z = seed + 0x9E3779B97F4A7C15L;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        z = z ^ (z >>> 31);
        return (z >>> 11) * 0x1.0p-53 * 2 * Math.PI;
    }
}
