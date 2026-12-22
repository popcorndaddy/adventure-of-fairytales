package com.aof.industry.anim;

/**
 * The Transfer Arm's motion (look approved 20 Dec, preview tools/industry_art/arm/). One cycle moves one item from the block
 * behind to the block in front. Beat sheet, in ticks:
 *    0- 3  anticipation: turns 8 degrees the other way and dips, winding up
 *    3-14  swings round to the back, the hand lifted on the arc; overshoots 6 degrees at 14
 *   14-17  settles onto 180 degrees while reaching out
 *   17-20  reaches down into the block behind; the jaws open wide as it arrives
 *   20-22  grips: the jaws snap shut, squeeze a little past closed, ease back, the hand sinking a little with the
 *          effort      ({@link #GRIP}: the item is taken)
 *   22-25  lifts with the load
 *   25-35  swings to the front carrying it; overshoots 5 degrees at 35
 *   35-37  settles and lowers onto what's in front
 *   37-39  opens: the item is let go at {@link #RELEASE}
 *   39-42  recovers to the rest pose, where tick 0 starts
 * Follow-through (22 Dec redo): the wrist hangs from the forearm, so it lags. It swings out sideways against each turn
 * ({@code sway}, from the turret's speed a moment earlier, with a smaller swing back after it stops) and tips back and
 * forth as the hand rises and falls ({@code tilt}).
 * Lengths are pixels; angles are degrees. Pure Java so it can be tested without Minecraft.
 */
public final class ArmMotion {
    private ArmMotion() {}
    public static final int CYCLE = 42, GRIP = 21, RELEASE = 38, WAIT = 37;
    public static final double SHOULDER_Y = 8, UPPER = 10, FORE = 9, HAND = 3.5;
    static final double[] REST = {7.0, 16.5}, BACK = {10.0, 20.5}, BACK_DOWN = {11.0, 21.5}, LIFT = {10.0, 23.0}, FRONT_DOWN = {11.5, 16.5};
    static final double OPEN = 18, WIDE = 40, SHUT = 0;

    /** One moment: turret yaw, shoulder and elbow pitch (up from level), how far each jaw is swung open, and the wrist point. */
    public record Pose(double yaw, double shoulder, double elbow, double jaws, double reach, double height, double sway, double tilt) {}
    static final double SWAY = 0.3, SWAY_BACK = 0.1, LAG = 1.5, LAG_BACK = 3, TILT = 1.6, MAX_SWAY = 12;

    static double ease(double t) { return t * t * (3 - 2 * t); }
    static double seg(double t, double a, double b) { return Math.min(1, Math.max(0, (t - a) / (b - a))); }
    static double lerp(double a, double b, double k) { return a + (b - a) * k; }

    /** The pose at tick {@code t} (fractional) of a cycle. */
    public static Pose at(double t) {
        double[] r = raw(t), a = reach(r[1], r[2]);
        double sway = -SWAY * yawSpeed(t - LAG) + SWAY_BACK * yawSpeed(t - LAG_BACK);
        double tilt = -TILT * (raw(Math.max(0, t - 1))[2] - raw(Math.max(0, t - 2.5))[2]) / 1.5;   // the hand's rise a moment ago
        return new Pose(((r[0] % 360) + 360) % 360, a[0], a[1], Math.max(-3, r[3]), r[1], r[2],
                Math.max(-MAX_SWAY, Math.min(MAX_SWAY, sway)), Math.max(-MAX_SWAY, Math.min(MAX_SWAY, tilt)));
    }
    /** The turret's speed (degrees a tick) at {@code t}; still before the cycle starts. */
    static double yawSpeed(double t) { return t <= 1 ? 0 : (raw(t)[0] - raw(t - 1)[0]); }
    /** Unwrapped yaw, wrist reach and height, and jaw opening at tick {@code t}. */
    static double[] raw(double t) {
        double yaw, x, y, j;
        if (t < 3) { double k = ease(seg(t, 0, 3)); yaw = -8 * Math.sin(k * Math.PI / 2); x = REST[0]; y = REST[1] - k; j = OPEN; }
        else if (t < 14) { double k = seg(t, 3, 14), e = ease(k); yaw = lerp(-8, 186, e); x = lerp(REST[0], BACK[0], e); y = lerp(REST[1] - 1, BACK[1], e) + 2.5 * Math.sin(k * Math.PI); j = lerp(OPEN, WIDE, k); }
        else if (t < 17) { double k = ease(seg(t, 14, 17)); yaw = lerp(186, 180, k); x = lerp(BACK[0], BACK_DOWN[0], k * .5); y = BACK[1]; j = WIDE; }
        else if (t < 20) { double k = ease(seg(t, 17, 20)); yaw = 180; x = lerp(BACK[0], BACK_DOWN[0], .5 + k * .5); y = lerp(BACK[1], BACK_DOWN[1], k); j = WIDE; }
        else if (t < 22) { double k = seg(t, 20, 22); yaw = 180; x = BACK_DOWN[0]; y = BACK_DOWN[1] - .6 * ease(k); j = k < .7 ? lerp(WIDE, SHUT - 2, k / .7) : lerp(SHUT - 2, SHUT, ease((k - .7) / .3)); }
        else if (t < 25) { double k = ease(seg(t, 22, 25)); yaw = 180; x = lerp(BACK_DOWN[0], LIFT[0], k); y = lerp(BACK_DOWN[1] - .6, LIFT[1], k); j = SHUT; }
        else if (t < 35) { double k = seg(t, 25, 35), e = ease(k); yaw = lerp(180, 365, e); x = lerp(LIFT[0], FRONT_DOWN[0], e * .4); y = lerp(LIFT[1], FRONT_DOWN[1] + 4, e) + 1.5 * Math.sin(k * Math.PI); j = SHUT; }
        else if (t < 37) { double k = ease(seg(t, 35, 37)); yaw = lerp(365, 360, k); x = lerp(lerp(LIFT[0], FRONT_DOWN[0], .4), FRONT_DOWN[0], k); y = lerp(FRONT_DOWN[1] + 4, FRONT_DOWN[1], k); j = SHUT; }
        else if (t < 39) { double k = seg(t, 37, 39); yaw = 360; x = FRONT_DOWN[0]; y = FRONT_DOWN[1]; j = lerp(SHUT, OPEN + 10, ease(k)); }
        else { double k = ease(seg(t, 39, 42)); yaw = 360; x = lerp(FRONT_DOWN[0], REST[0], k); y = lerp(FRONT_DOWN[1], REST[1], k); j = lerp(OPEN + 10, OPEN, k); }
        return new double[]{yaw, x, y, j};
    }
    /** At rest (nothing to move): the rest pose, the jaws breathing a degree now and then so it never looks frozen. */
    public static Pose idle(long gameTime, float pt) {
        Pose p = at(0); double b = Math.sin((gameTime + pt) * 0.05) * 1.2;
        return new Pose(p.yaw(), p.shoulder(), p.elbow(), p.jaws() + b, p.reach(), p.height(), 0, 0);
    }
    /** Shoulder and elbow angles that put the wrist at (out, up): a two-link reach, elbow up. */
    static double[] reach(double x, double y) {
        double dx = x, dy = y - SHOULDER_Y, d = Math.min(UPPER + FORE - 1e-3, Math.hypot(dx, dy));
        double a = Math.acos((UPPER * UPPER + d * d - FORE * FORE) / (2 * UPPER * d)), sh = Math.atan2(dy, dx) + a;
        double el = sh - (Math.PI - Math.acos((UPPER * UPPER + FORE * FORE - d * d) / (2 * UPPER * FORE)));
        return new double[]{Math.toDegrees(sh), Math.toDegrees(el)};
    }
}
