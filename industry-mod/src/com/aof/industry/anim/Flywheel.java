package com.aof.industry.anim;

/**
 * A heavy wheel with inertia: spins up over 16 ticks when driven, coasts down over 30 when not, and stutters briefly
 * when the machine strikes something. Client-side state; call {@link #tick} once per client tick and draw
 * {@link #angle(float)} so it turns smoothly between ticks.
 */
public final class Flywheel {
    public static final int SPIN_UP = 16, COAST = 30, STUTTER = 4;

    private double u;                 // 0 = stopped, 1 = full speed
    private double angle, prevAngle;  // degrees, unbounded but kept small
    private double speed;             // degrees per tick, last tick
    private int stutter;

    public void tick(boolean driven, double topSpeed) {
        prevAngle = angle;
        u = driven ? u + 1.0 / SPIN_UP : u - 1.0 / COAST;
        if (u > 1 - 1e-9) u = 1; else if (u < 1e-9) u = 0;          // land exactly on stopped / full speed
        speed = topSpeed * Ease.smoothstep(u);
        if (stutter > 0) { speed *= 1 - 0.6 * stutter / STUTTER; stutter--; }   // the wheel catches, then recovers
        angle += speed;
        if (angle > 3600) { angle -= 3600; prevAngle -= 3600; }
    }

    /** The machine struck: the wheel loses most of its speed for a moment. */
    public void stutter() { stutter = STUTTER; }

    public double angle(float partial) { return Ease.lerp(prevAngle, angle, partial); }
    public double speed() { return speed; }
    public double spin() { return u; }
    public boolean stopped() { return u == 0; }
}
