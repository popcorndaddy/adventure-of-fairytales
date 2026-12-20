package com.aof.industry.anim;

/**
 * The Water Wheel (redesign v2, Ch 4). It's heavy and the water is patient: it leans into the first push, takes about
 * two seconds to reach its steady turn, and surges slightly as each of its 8 paddles takes the water and leaves it.
 * When the water stops it coasts, slows, and rocks back to rest with a paddle hanging straight down.
 * Angles are degrees, clockwise as seen from in front. No Minecraft classes: unit-tested by WheelTest.
 */
public final class WheelMotion {
    private WheelMotion() {}

    public static final double FULL = 4.5;         // degrees a tick: one turn every 4 seconds
    public static final int PADDLES = 8, POWER_TICKS = 15, CHECK_TICKS = 10;
    private static final double GRIP = 0.07;       // how quickly the water brings it up to speed
    private static final double DRAG = 0.045;      // slowing on its own
    private static final double WEIGHT = 0.16;     // the pull of each paddle towards hanging straight down

    /** Speed for the next tick. {@code turn}: 1 clockwise, -1 the other way, 0 no moving water. */
    public static double next(double speed, double angle, int turn) { return next(speed, angle, turn, 1); }
    /** The same, with the water giving {@code share} of its full turn (still water, or many machines on it). */
    public static double next(double speed, double angle, int turn, double share) {
        double pull = -WEIGHT * Math.sin(Math.toRadians(angle * PADDLES));
        double v = turn != 0 ? speed + (turn * FULL * share - speed) * GRIP + pull : speed * (1 - DRAG) + pull;
        if (turn == 0 && Math.abs(v) < 0.02 && Math.abs(Math.sin(Math.toRadians(angle * PADDLES))) < 0.12) return 0;
        return v;
    }

    /** Water in one of the four blocks round the wheel: where it is and how it moves, as seen from in front
     *  (right, up). Falling water moves down. */
    public record Water(int right, int up, double flowRight, double flowUp) {}

    /** Which way the water turns the wheel: 1 clockwise, -1 the other way, 0 not at all (still water, water running
     *  straight past the hub, or two streams that cancel out). Water falling on the very top turns it clockwise. */
    public static int turn(Iterable<Water> round) {
        double torque = 0; boolean onTop = false;
        for (Water w : round) {
            torque += w.up * w.flowRight - w.right * w.flowUp;
            if (w.up == 1 && w.flowUp < -0.5) onTop = true;
        }
        if (Math.abs(torque) > 0.15) return torque > 0 ? 1 : -1;
        return onTop ? 1 : 0;
    }
}
