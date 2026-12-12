package com.aof.industry.anim;

/**
 * Client-side clock for one machine's {@link AnimState}: how long the current state has run and how far the cross-fade
 * from the previous state has come. The server only sends (state, start tick); because both are game-time ticks,
 * every client that receives them draws the same pose, including players who arrive mid-stroke.
 */
public final class StateClock {
    /** Default cross-fade length in ticks (design bible: 6-10). */
    public static final int DEFAULT_BLEND = 8;

    private AnimState state = AnimState.IDLE, previous = AnimState.IDLE;
    private long start, previousStart, blendStart = Long.MIN_VALUE / 2;
    private int blendTicks = DEFAULT_BLEND;

    /** Apply a state change. A repeat of the same state and tick is ignored (packets can arrive twice). */
    public void set(AnimState next, long startTick, int blend) {
        if (next == state && startTick == start) return;
        previous = state;
        previousStart = start;
        state = next;
        start = startTick;
        blendStart = startTick;
        blendTicks = Math.max(0, blend);
    }
    public void set(AnimState next, long startTick) { set(next, startTick, DEFAULT_BLEND); }

    /** Jump straight to a state with no cross-fade (chunk load, world join). */
    public void snap(AnimState next, long startTick) {
        state = previous = next;
        start = previousStart = startTick;
        blendStart = Long.MIN_VALUE / 2;
    }

    public AnimState state() { return state; }
    public AnimState previous() { return previous; }

    /** Ticks since the current state began, smooth between ticks. Never negative (a start tick slightly ahead of the
     *  client's clock, from lag, reads as 0 rather than playing backwards). */
    public double elapsed(long now, float partial) { return Math.max(0, now - start + partial); }
    public double previousElapsed(long now, float partial) { return Math.max(0, now - previousStart + partial); }

    /** Weight of the current state's pose, 0..1, eased. 1 once the cross-fade is over. */
    public double weight(long now, float partial) {
        if (blendTicks <= 0) return 1;
        return Ease.inOutSine((now - blendStart + partial) / blendTicks);
    }

    /** Blend a value: evaluate it for the previous and the current state, then mix by {@link #weight}. */
    public double blend(double previousValue, double currentValue, long now, float partial) {
        return Ease.lerp(previousValue, currentValue, weight(now, partial));
    }
}
