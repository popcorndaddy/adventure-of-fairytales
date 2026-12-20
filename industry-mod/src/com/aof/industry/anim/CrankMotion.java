package com.aof.industry.anim;

/**
 * The Hand Crank (redesign v2, Ch 3; owner, 19 Dec 22:02: "one full smooth rotation as you're using it").
 * While right-click is held (Minecraft repeats it every 4 ticks) the crank turns continuously at one full turn a
 * second. Beat sheet: it starts gently as the hand takes the weight, builds speed over about a quarter of a second,
 * holds a steady turn, and when you let go it coasts down over about half a second rather than stopping dead.
 * The client advances {@link #next} once a tick and interpolates the angle every frame. No Minecraft classes.
 */
public final class CrankMotion {
    private CrankMotion() {}

    public static final double FULL = 18;          // degrees a tick: one turn a second
    public static final int POWER_TICKS = 10;      // how long one use keeps the machine going
    public static final double SPEED = 0.75;       // turned work speed against fuelled speed
    public static final int HELD_WINDOW = 5;       // a use within this many ticks means the button is still held

    /** Whether the crank is still being held, {@code sinceUse} ticks after the latest use. */
    public static boolean held(long sinceUse) { return sinceUse >= 0 && sinceUse <= HELD_WINDOW; }

    /** The next tick's speed (degrees a tick) from this tick's. Speeding up gathers pace; slowing down eases off. */
    public static double next(double speed, boolean held) {
        if (held) return Math.min(FULL, speed + 1.5 + speed * 0.5);
        double s = speed * 0.72 - 0.3;
        return s > 0 ? s : 0;
    }
}
