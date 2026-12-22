package com.aof.industry.reclaim;

/**
 * The Reclaimer's hammer (owner approved, 21 Dec 20:33; beat sheet and geometry in tools/industry_art/reclaimer/anim.py, there in
 * frames at 15 a second, here in ticks from the moment an item is laid down). Model pixels, front at z = 0, the anvil's top at
 * y = 13. The handle runs along x, the head stands upright at its -x end. At rest the hammer lies on its side, wholly on the back
 * of the anvil top. It lifts clear, rolls upright, floats over the item and swings round its grip like a real hammer: wind-up,
 * tap, a higher wind-up, a harder tap, the big wind-up with a held beat, the last blow (the item breaks), then it floats back,
 * rolls and lies down. Swing turns about z through the grip (negative raises the head up and over toward the grip); roll turns
 * about x through the grip (90 = on its side); only one of them at a time. No Minecraft classes: tested by ReclaimMotionTest.
 */
public final class ReclaimMotion {
    private ReclaimMotion() {}
    public static final double TOP = 13, IX = 6, IZ = 5.6, PX = 0.36, ARM = 7, HEAD = 2, W = 1.2;
    /** The three blows land at TAP1, TAP2 and BREAK ticks; the hammer is lying down again at END. */
    public static final double TAP1 = 24, TAP2 = 39, BREAK = 61, END = 89;

    public record Pose(double x, double y, double z, double swing, double roll) {}
    private record Key(double t, Pose p, int ease) {}
    private static final int IO = 0, IN = 1, OUT = 2;
    private static final Pose LYING = new Pose(12.6, TOP + W, 11.6, 0, 90), RAISED = new Pose(12.6, TOP + HEAD + 1.5, 11.6, 0, 90),
            UP = new Pose(12.6, TOP + HEAD + 1.5, 11.6, 0, 0);
    private static Pose at(double lift, double swing) { return new Pose(IX + ARM, TOP + PX + HEAD + lift, IZ, swing, 0); }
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
    public static double jump(double t) {
        if (t >= TAP1 && t < TAP1 + 5) return 0.7 * Math.sin(Math.PI * (t - TAP1) / 5);
        if (t >= TAP2 && t < TAP2 + 5) return 1.1 * Math.sin(Math.PI * (t - TAP2) / 5);
        return 0;
    }
    public static double shake(double t) { return t >= TAP2 && t < TAP2 + 8 ? 0.3 * Math.sin(t * 2.3) * (1 - (t - TAP2) / 8) : 0; }

    /** Every corner of the head (first 8) and the handle, as drawn, for checks. */
    public static double[][] corners(Pose p) {
        double hx = p.x() - ARM; double[][] boxes = {{hx - W, p.y() - HEAD, p.z() - W, hx + W, p.y() + HEAD, p.z() + W},
                {hx + W, p.y() - .5, p.z() - .5, p.x() + .5, p.y() + .5, p.z() + .5}};
        double[][] out = new double[16][]; int n = 0;
        for (double[] b : boxes) for (int i = 0; i < 8; i++) {
            double x = (i & 1) == 0 ? b[0] : b[3], y = (i & 2) == 0 ? b[1] : b[4], z = (i & 4) == 0 ? b[2] : b[5];
            double dx = x - p.x(), dy = y - p.y(), dz = z - p.z();
            if (Math.abs(p.roll()) > 1e-6) { double r = Math.toRadians(p.roll()); out[n++] = new double[]{x, p.y() + dy * Math.cos(r) - dz * Math.sin(r), p.z() + dy * Math.sin(r) + dz * Math.cos(r)}; }
            else { double s = Math.toRadians(p.swing()); out[n++] = new double[]{p.x() + dx * Math.cos(s) - dy * Math.sin(s), p.y() + dx * Math.sin(s) + dy * Math.cos(s), z}; }
        }
        return out;
    }
}
