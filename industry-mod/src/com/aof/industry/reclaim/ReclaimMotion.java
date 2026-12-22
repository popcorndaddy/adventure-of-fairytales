package com.aof.industry.reclaim;

/**
 * The Reclaimer's hammer, third pass (22 Dec, owner: "redo the animations"), planned beat by beat under
 * docs/animation-directive.md, in ticks from the moment an item is laid down. Model pixels, front at z = 0, the anvil's top at
 * y = 13.5. The handle runs along x, the head stands upright at its -x end. At rest the hammer lies on its side on the back
 * of the anvil top.
 * <ol>
 *   <li>Wake (0-4): it rocks up onto its edge and back, as if something stirred it.</li>
 *   <li>Lift and roll (4-12): it rises clear with a little overshoot and rolls upright.</li>
 *   <li>Two taps (12-48): it floats over the item and swings round its grip like a real hammer: wind-up, tap with a one-tick
 *       hold on contact, rebound; a higher wind-up and a harder tap.</li>
 *   <li>The last blow (48-71): the big wind-up keeps creeping back while it gathers itself, a fast blow, a three-tick hold
 *       as the item breaks (the weight of the hit), then the recoil.</li>
 *   <li>Home (71-98): it floats back, rolls onto its side, lowers and settles with a small rock before lying still.</li>
 * </ol>
 * Swing turns about z through the grip (negative raises the head up and over toward the grip); roll turns about x through the
 * grip (90 = on its side); only one of them at a time. No Minecraft classes: tested by ReclaimMotionTest.
 */
public final class ReclaimMotion {
    private ReclaimMotion() {}
    public static final double TOP = 13.5, IX = 5.6, IZ = 5.7, PX = 0.32, ARM = 7, HEAD = 2, W = 1.2;
    /** The anvil top's edges (x from the horn's root to the heel, z front to back), for checks. */
    public static final double X0 = 3, X1 = 15, Z0 = 3.5, Z1 = 12.5;
    /** The three blows land at TAP1, TAP2 and BREAK ticks; the hammer is lying down again at END. */
    public static final double TAP1 = 27, TAP2 = 43, BREAK = 64, END = 98;

    public record Pose(double x, double y, double z, double swing, double roll) {}
    private record Key(double t, Pose p, int ease) {}
    private static final int IO = 0, IN = 1, OUT = 2;
    private static final double RX = 14.2, RZ = 10.45;
    /** Lying on its side, the hammer tips toward its handle until the handle's end rests on the anvil too (as a real one does). */
    public static final double REST_TILT = -5.9;
    private static final double REST_Y = TOP + 0.6;
    private static final Pose LYING = new Pose(RX, REST_Y, RZ, 0, 90), ROCKED = new Pose(RX, REST_Y + 0.35, RZ, 0, 84),
            SETTLE = new Pose(RX, REST_Y + 0.15, RZ, 0, 93), LOW = new Pose(RX, REST_Y + 0.6, RZ, 0, 90),
            RAISED = new Pose(RX, TOP + HEAD + 1.8, RZ, 0, 90), UP = new Pose(RX, TOP + HEAD + 1.5, RZ, 0, 0);
    private static Pose at(double lift, double swing) { return new Pose(IX + ARM, TOP + PX + HEAD + lift, IZ, swing, 0); }
    private static final Key[] KEYS = {
            new Key(0, LYING, IO), new Key(2, ROCKED, OUT), new Key(4, LYING, IN),
            new Key(8, RAISED, OUT), new Key(12, UP, IO),
            new Key(22, at(0, -85), IO), new Key(TAP1, at(0, 0), IN), new Key(28, at(0, 0), IO), new Key(32, at(0, -22), OUT),
            new Key(39, at(0, -100), IO), new Key(TAP2, at(0, 0), IN), new Key(44, at(0, 0), IO), new Key(48, at(0, -18), OUT),
            new Key(57, at(1.5, -128), IO), new Key(61, at(1.8, -136), IO), new Key(BREAK, at(0, 0), IN), new Key(67, at(0, 0), IO),
            new Key(71, at(0.5, -35), OUT), new Key(82, UP, IO), new Key(88, RAISED, IO), new Key(93, LOW, IN), new Key(95, SETTLE, OUT),
            new Key(END, LYING, IO)};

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
    /** The handle's tip toward the anvil while it lies on its side, about z through the grip, applied after the roll: full when
     *  lying, none once it has rolled two thirds of the way upright. */
    public static double tilt(Pose p) { return REST_TILT * clamp((Math.abs(p.roll()) - 60) / 30); }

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
            if (Math.abs(p.roll()) > 1e-6) {
                double r = Math.toRadians(p.roll()), ty = dy * Math.cos(r) - dz * Math.sin(r), tz = dy * Math.sin(r) + dz * Math.cos(r);
                double k = Math.toRadians(tilt(p));
                out[n++] = new double[]{p.x() + dx * Math.cos(k) - ty * Math.sin(k), p.y() + dx * Math.sin(k) + ty * Math.cos(k), p.z() + tz};
            }
            else { double s = Math.toRadians(p.swing()); out[n++] = new double[]{p.x() + dx * Math.cos(s) - dy * Math.sin(s), p.y() + dx * Math.sin(s) + dy * Math.cos(s), z}; }
        }
        return out;
    }
}
