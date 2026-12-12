package com.aof.industry.anim;

/**
 * The Mechanical Press stroke from the design bible (§10), as pure functions of "stroke ticks".
 *
 * One stroke is 24 ticks: rise and anticipation (0-7, ease-out) -> strike (7-10, cubic ease-in) -> impact hold
 * (10-13, the frame shakes 1 px) -> recovery (13-24, spring settle with a slight overshoot). The ram rests at the top.
 *
 * A recipe cycle is usually longer than 24 ticks, so the stroke is placed at the END of each cycle: the hold ends
 * exactly when the item is pressed (progress reaches 1), and the recovery runs into the first 11 ticks of the next
 * cycle. Fast cycles (Speed upgrades) shorter than 24 ticks squeeze the whole stroke to fit.
 */
public final class PressStroke {
    private PressStroke() {}

    public static final double LENGTH = 24, RISE_END = 7, STRIKE_END = 10, HOLD_END = 13;
    /** How far the ram lifts above its rest before it strikes, in pixels (anticipation). */
    public static final double LIFT = 1.5;
    /** Recovery spring: zeta 0.55 overshoots about 12% (the ram pops slightly past rest), omega in rad/tick. */
    public static final double ZETA = 0.55, OMEGA = 0.8;

    /** Ram travel below rest, in pixels (positive = down), at stroke tick s. {@code travel} is the distance to the bed. */
    public static double ram(double s, double travel) {
        if (s <= 0 || s >= LENGTH) return 0;
        if (s < RISE_END) return -LIFT * Ease.outQuad(s / RISE_END);
        if (s < STRIKE_END) return Ease.lerp(-LIFT, travel, Ease.inCubic((s - RISE_END) / (STRIKE_END - RISE_END)));
        if (s < HOLD_END) return travel;
        return travel * (1 - Spring.settle(s - HOLD_END, ZETA, OMEGA));
    }

    /** Frame shake in pixels during the impact hold: alternating, fading out by the end of the hold. */
    public static double shake(double s) {
        if (s < STRIKE_END || s >= HOLD_END) return 0;
        double k = (s - STRIKE_END) / (HOLD_END - STRIKE_END);
        return Math.sin(k * Math.PI * 4) * (1 - k);
    }

    /** True when stroke time moved across the moment of impact (fire the dust, sparks and thud once). */
    public static boolean impactBetween(double from, double to) {
        return from < STRIKE_END && to >= STRIKE_END && to - from < LENGTH;
    }

    /** Stroke ticks per world tick: 1, or more when a fast cycle squeezes the stroke. */
    public static double squeeze(double cycleTicks) {
        return cycleTicks >= LENGTH || cycleTicks <= 0 ? 1 : LENGTH / cycleTicks;
    }

    /**
     * Where in the stroke a cycle is. {@code progress} is the recipe's 0..1 progress, {@code cycleTicks} its length in
     * world ticks (after upgrades). {@code firstCycle}: no stroke came before, so nothing is recovering yet.
     * Returns 0..13 for rise/strike/hold, 13..24 for the previous stroke's recovery, and 24 for "resting at the top".
     */
    public static double strokeTick(double progress, double cycleTicks, boolean firstCycle) {
        double cyc = cycleTicks * squeeze(cycleTicks);       // the cycle measured in stroke ticks (>= 24)
        double u = Ease.clamp01(progress) * cyc;
        double strokeStart = cyc - HOLD_END;
        if (u >= strokeStart) return u - strokeStart;
        if (!firstCycle && u < LENGTH - HOLD_END) return HOLD_END + u;
        return LENGTH;
    }
}
