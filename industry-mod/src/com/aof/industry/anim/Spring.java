package com.aof.industry.anim;

/**
 * Spring-damper motion, the "weight" in a settle: a part that stops with a small overshoot and comes back.
 * Two forms:
 * - {@link #settle}: the closed-form step response (0 at t=0, heading to 1), for keyed motion such as the press ram's
 *   recovery. Same input, same output, so every client draws the same pose.
 * - {@link Follower}: a stateful follower for procedural motion (a part chasing a moving target frame by frame).
 */
public final class Spring {
    private Spring() {}

    /**
     * Step response of a damped spring. {@code zeta} below 1 overshoots (0.5 is a lively settle, 0.8 a firm one);
     * {@code omega} is how fast it moves, in radians per tick. Returns 0 for t <= 0.
     */
    public static double settle(double t, double zeta, double omega) {
        if (t <= 0) return 0;
        if (zeta >= 1) {                                   // critically damped: no overshoot
            double e = Math.exp(-omega * t);
            return 1 - e * (1 + omega * t);
        }
        double wd = omega * Math.sqrt(1 - zeta * zeta);
        double e = Math.exp(-zeta * omega * t);
        return 1 - e * (Math.cos(wd * t) + zeta / Math.sqrt(1 - zeta * zeta) * Math.sin(wd * t));
    }

    /** Peak overshoot of {@link #settle} above 1, for checking a tuning against the design (e.g. "slight overshoot"). */
    public static double overshoot(double zeta) {
        return zeta >= 1 ? 0 : Math.exp(-Math.PI * zeta / Math.sqrt(1 - zeta * zeta));
    }

    /** A value that chases a target like a weighted part on a spring. Call {@link #step} once per tick or frame. */
    public static final class Follower {
        public final double zeta, omega;
        private double x, v;

        public Follower(double zeta, double omega, double start) { this.zeta = zeta; this.omega = omega; this.x = start; }

        /** Advance by dt ticks toward target (semi-implicit Euler, split into small steps so large dt stays stable). */
        public double step(double target, double dt) {
            int n = Math.max(1, (int) Math.ceil(dt * omega / 0.25));
            double h = dt / n;
            for (int i = 0; i < n; i++) {
                double a = omega * omega * (target - x) - 2 * zeta * omega * v;
                v += a * h;
                x += v * h;
            }
            return x;
        }

        public double value() { return x; }
        public double velocity() { return v; }
        /** Kick the part (an impact jolt): adds velocity without moving the target. */
        public void kick(double dv) { v += dv; }
        public void snap(double value) { x = value; v = 0; }
    }
}
