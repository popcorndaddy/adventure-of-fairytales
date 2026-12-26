package com.aof.mysticalbees.frost;

/**
 * The Frost Chakram's flight, planned beat by beat (docs/animation-directive.md). Pure, tested on its own.
 *
 * <pre>
 * tick 0       release: the arm's swing throws it flat, spinning fast, at 2 blocks a tick
 * ticks 0-12   out: it slows as it reaches 12 blocks (ease-out: momentum spent), the spin slowing with it
 * ticks 12-14  hang: it stops at the far point for a beat, still turning, so the turn reads
 * then         back: it speeds up toward the thrower's chest (ease-in, top speed by 8 ticks), the spin winding up again
 * catch        within 1.2 blocks of the chest it is back in the hand
 * ricochet     between targets it flies at a steady 1.4 blocks a tick, homing on each one
 * </pre>
 * Spin is fastest at speed and never stops; the ring banks 12 degrees into its flight, so it reads as thrown, not floating.
 */
public final class ChakramMotion {
    public static final int OUT_TICKS = 12, HANG_TICKS = 2, RETURN_RAMP = 8;
    public static final double RETURN_MAX = 1.5, RICOCHET_SPEED = 1.4, CATCH = 1.2;
    public static final float SPIN_MIN = 28f, SPIN_MAX = 68f, BANK = 12f;
    /** Safety: a chakram still away after this long comes straight back, and after twice this it is put back in the hand. */
    public static final int MAX_AWAY = 200;

    /** Distance from the hand along the throw, {@code t} ticks after release (ease-out to the full range). */
    public static double outDistance(double t, double range) {
        double u = Math.max(0, Math.min(1, t / OUT_TICKS));
        return range * (1 - (1 - u) * (1 - u));
    }

    /** Speed on the way out, blocks a tick. */
    public static double outSpeed(double t, double range) {
        double u = Math.max(0, Math.min(1, t / OUT_TICKS));
        return 2 * range / OUT_TICKS * (1 - u);
    }

    /** Speed on the way back, {@code k} ticks after it turned (ease-in to top speed). */
    public static double returnSpeed(double k) {
        double u = Math.max(0, Math.min(1, k / RETURN_RAMP));
        return Math.max(0.15, RETURN_MAX * u * u * (3 - 2 * u));
    }

    /** Degrees it turns in one tick at this speed (blocks a tick). */
    public static float spinRate(double speed) {
        double f = Math.max(0, Math.min(1, speed / 2.0));
        return (float) (SPIN_MIN + (SPIN_MAX - SPIN_MIN) * f);
    }

    private ChakramMotion() {}
}
