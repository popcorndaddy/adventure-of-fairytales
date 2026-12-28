package com.aof.mysticalbees.decor.work;

/**
 * Small, frame-rate independent motion helpers for the working pieces (owner's animation directive: eased starts and
 * stops, weight, overshoot and settle, no snapping). A {@link Spring} chases a target with a little overshoot, as a tap
 * handle does when you turn it hard; a {@link Pendulum} swings with gravity and damping, as a hanging chime or a candle
 * on a wick does. Both step in ticks (dt = ticks since the last frame) so they look the same at any frame rate.
 */
public final class Motion {
    private Motion() {}

    /** A damped spring: value chases target. stiffness ~0.2-0.6 per tick squared, damping ratio ~0.6 (a little overshoot). */
    public static final class Spring {
        public float value, speed;
        final float stiffness, damping;
        public Spring(float stiffness, float dampingRatio) {
            this.stiffness = stiffness;
            this.damping = 2 * dampingRatio * (float) Math.sqrt(stiffness);
        }
        public float step(float target, float dt) {
            // small sub-steps so a long frame never makes it explode
            int n = Math.max(1, (int) Math.ceil(dt / 0.25f));
            float h = dt / n;
            for (int i = 0; i < n; i++) {
                float a = stiffness * (target - value) - damping * speed;
                speed += a * h;
                value += speed * h;
            }
            return value;
        }
        /** For angles: chase the target the short way round. */
        public float stepAngle(float target, float dt) {
            float d = ((target - value) % 360 + 540) % 360 - 180;
            return step(value + d, dt);
        }
    }

    /** A swinging weight on a string: angle in radians, pushed by a force each tick (wind, a tap of the hand). */
    public static final class Pendulum {
        public float angle, speed;
        final float pull, damping;
        /** pull = g/L per tick squared (a 6-pixel string swings about once a second at ~0.04); damping per tick. */
        public Pendulum(float pull, float damping) { this.pull = pull; this.damping = damping; }
        public float step(float force, float dt) {
            int n = Math.max(1, (int) Math.ceil(dt / 0.25f));
            float h = dt / n;
            for (int i = 0; i < n; i++) {
                float a = -pull * (float) Math.sin(angle) - damping * speed + force;
                speed += a * h;
                angle += speed * h;
            }
            return angle;
        }
    }

    /** Smooth 0..1 easing (ease in and out). */
    public static float smooth(float x) {
        x = Math.max(0, Math.min(1, x));
        return x * x * (3 - 2 * x);
    }
}
