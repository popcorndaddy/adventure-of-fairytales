package com.aof.industry.gear;

/** The Grapple's timings, pure Java (docs/animation-directive.md): the claw flies, bites, the rope snaps taut, then you're hauled. */
public final class GrappleMotion {
    private GrappleMotion() {}
    /** Blocks a tick the claw flies; ticks between the bite and the haul (the rope goes taut); ticks the haul takes to reach speed. */
    public static final double FLY = 2.4; public static final int BITE = 4, RAMP = 8;
    /** Blocks a tick at full speed: a quarter faster for each level of Swift Reel. */
    public static double top(int swift) { return 0.95 * (1 + 0.25 * swift); }
    /** The haul's speed {@code t} ticks after the bite, {@code left} blocks from the end: eases in, and eases off over the last blocks. */
    public static double haul(double t, double left, int swift) {
        double k = Math.max(0, Math.min(1, (t - BITE) / RAMP)); k = k * k * (3 - 2 * k);
        return top(swift) * k * Math.max(0.35, Math.min(1, left / 3));
    }
    /** How far the rope waves (blocks, at its middle): loose behind the flying claw, gone {@code BITE} ticks after the bite but for a shiver. */
    public static double wave(double t, double bit, double length) {
        double loose = Math.min(0.5, 0.04 * length);
        if (bit < 0) return loose * Math.min(1, t / 3);
        double k = Math.max(0, 1 - bit / BITE);
        return loose * k * k + 0.06 * Math.exp(-bit / 3) * Math.sin(bit * 2.4);
    }
}
