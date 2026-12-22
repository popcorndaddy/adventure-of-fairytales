package com.aof.industry.reclaim;

/**
 * The Reclaimer's hammer (owner approved the preview, 21 Dec 20:23; beat sheet in tools/industry_art/reclaimer/anim.py, there
 * in frames at 15 a second, here in ticks from the moment an item is laid down). Model pixels, front at z = 0. At rest the
 * hammer lies on its side on the back of the anvil. It lifts clear, rolls upright, floats over the item and swings round its
 * grip like a real hammer: wind-up, tap, a bigger wind-up, a harder tap, the big wind-up with a held beat, the last blow
 * (the item breaks), then it floats back and lies down. No Minecraft classes: unit-tested by ReclaimMotionTest.
 */
public final class ReclaimMotion {
    private ReclaimMotion() {}
    public static final double TOP = 13, ITEM_Z = 6.6, ARM = 10.5, HEAD = 3, LIE = 1.6, PX = 0.42;
    /** Ticks: the three blows land at TAP1, TAP2 and BREAK; the hammer is lying down again at END. */
    public static final double TAP1 = 24, TAP2 = 39, BREAK = 61, END = 89;

    /** grip x, y, z; swing (0 = handle level and head down, negative raises the head up and over); roll (90 = on its side). */
    public record Pose(double x, double y, double z, double swing, double roll) {}
    private record Key(double t, Pose p, int ease) {}
    private static final int IO = 0, IN = 1, OUT = 2;
    private static final Pose LYING = new Pose(8, TOP + LIE, 12.2 + ARM, 0, 90), RAISED = new Pose(8, TOP + HEAD + 1.5, 12.2 + ARM, 0, 90),
            UP = new Pose(8, TOP + HEAD + 1.5, 12.2 + ARM, 0, 0);
    private static Pose at(double lift, double swing) { return new Pose(8, TOP + PX + HEAD + lift, ITEM_Z + ARM, swing, 0); }
    private static final Key[] KEYS = {
            new Key(0, LYING, IO), new Key(3, RAISED, OUT), new Key(8, UP, IO), new Key(19, at(0, -85), IO),
            new Key(TAP1, at(0, 0), IN), new Key(28, at(0, -22), OUT),
            new Key(35, at(0, -95), IO), new Key(TAP2, at(0, 0), IN), new Key(43, at(0, -18), OUT),
            new Key(53, at(1.5, -125), IO), new Key(57, at(1.5, -125), IO), new Key(BREAK, at(0, 0), IN), new Key(65, at(0, -30), OUT),
            new Key(77, UP, IO), new Key(83, RAISED, IO), new Key(END, LYING, IO)};

    static double clamp(double v) { return v < 0 ? 0 : v > 1 ? 1 : v; }
    static double ease(double t, int e) {
        return switch (e) { case IN -> t * t * t; case OUT -> 1 - (1 - t) * (1 - t) * (1 - t); default -> t * t * (3 - 2 * t); };
    }
    /** The hammer at {@code t} ticks after an item is laid down (negative or past END: lying at rest). */
    public static Pose hammer(double t) {
        if (t <= 0 || t >= END) return LYING;
        for (int i = 1; i < KEYS.length; i++) {
            Key a = KEYS[i - 1], b = KEYS[i];
            if (t <= b.t()) {
                double k = ease(clamp((t - a.t()) / (b.t() - a.t())), b.ease());
                Pose p = a.p(), q = b.p();
                return new Pose(p.x() + (q.x() - p.x()) * k, p.y() + (q.y() - p.y()) * k, p.z() + (q.z() - p.z()) * k,
                        p.swing() + (q.swing() - p.swing()) * k, p.roll() + (q.roll() - p.roll()) * k);
            }
        }
        return LYING;
    }
    /** How high the item jumps from a blow, and how far it shakes sideways after the second. */
    public static double jump(double t) {
        if (t >= TAP1 && t < TAP1 + 5) return 0.7 * Math.sin(Math.PI * (t - TAP1) / 5);
        if (t >= TAP2 && t < TAP2 + 5) return 1.1 * Math.sin(Math.PI * (t - TAP2) / 5);
        return 0;
    }
    public static double shake(double t) { return t >= TAP2 && t < TAP2 + 8 ? 0.3 * Math.sin(t * 2.3) * (1 - (t - TAP2) / 8) : 0; }
    /** The lowest point of the hammer's head (model y) and its z span, for checks. */
    public static double[] head(Pose p) {
        double lo = Double.MAX_VALUE, z0 = Double.MAX_VALUE, z1 = -Double.MAX_VALUE;
        double t = Math.toRadians(-p.swing()), r = Math.toRadians(p.roll());
        for (double dx : new double[]{-1.6, 1.6}) for (double dy : new double[]{-HEAD, HEAD}) for (double dz : new double[]{-ARM - 1.6, -ARM + 1.6}) {
            double y, z;
            if (Math.abs(p.roll()) > 1e-6) { y = p.y() + dx * Math.sin(r) + dy * Math.cos(r); z = p.z() + dz; }
            else { y = p.y() + dy * Math.cos(t) - dz * Math.sin(t); z = p.z() + dy * Math.sin(t) + dz * Math.cos(t); }
            lo = Math.min(lo, y); z0 = Math.min(z0, z); z1 = Math.max(z1, z);
        }
        return new double[]{lo, z0, z1};
    }
}
