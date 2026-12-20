package com.aof.industry.conveyor;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Where a piece of conveyor runs (owner, 20 Dec: right when flat, sloped, upright, turning and splitting). Every piece is one
 * curve from the edge it's entered by to the edge it leaves by, and neighbours meet at the same height and angle. Belt, rails,
 * slats and items all follow it. Written for a belt running south (+z), in pixels; left is +x. No Minecraft classes: unit-tested
 * by ConveyorTest, and drawn by tools/industry_art/conveyor/preview.py from the same code.
 */
public final class BeltPath {
    /** Sides of a piece as seen riding it. */
    public static final int BACK = 0, LEFT = 1, RIGHT = 2, AHEAD = 3;
    /** Shapes: 0-63 flat (entrances back 1, left 2, right 4; exits ahead 8, left 16, right 32), then the climbing ones. Slopes
     *  add 1 when the piece before is level and 2 when the piece after is. */
    public static final int SLOPE_UP = 64, SLOPE_DOWN = 68, FOOT = 72, RISE = 73, HEAD = 74, DROP = 75, FALL = 76, LAND = 77, SHAPES = 78;
    /** The belt's surface, and how far it is across. */
    public static final double TOP = 6, HALF = 6, EDGE = 8;

    public static boolean flat(int s) { return s < SLOPE_UP; }
    public static boolean slopeUp(int s) { return s >= SLOPE_UP && s < SLOPE_DOWN; }
    public static boolean slopeDown(int s) { return s >= SLOPE_DOWN && s < FOOT; }
    /** Standing pieces: 1 going up, -1 coming down, 0 for everything else. */
    public static int climb(int s) { return s == RISE || s == HEAD ? 1 : s == DROP || s == FALL ? -1 : 0; }
    public static int in(int s) { return flat(s) ? s & 7 : 1; }
    public static int out(int s) { return flat(s) ? s >> 3 : 1; }
    public static int flatShape(int in, int out) { return in | out << 3; }
    public static boolean splits(int s) { return Integer.bitCount(out(s)) > 1; }
    /** The side an entrance bit or exit bit stands for. */
    public static int firstIn(int s) { int i = in(s); return (i & 1) != 0 || i == 0 ? BACK : (i & 2) != 0 ? LEFT : RIGHT; }
    public static int firstOut(int s) { int o = out(s); return (o & 1) != 0 || o == 0 ? AHEAD : (o & 2) != 0 ? LEFT : RIGHT; }
    public static boolean hasIn(int s, int side) { return side < AHEAD && (in(s) >> side & 1) != 0; }
    public static boolean hasOut(int s, int side) { return side == AHEAD ? (out(s) & 1) != 0 : side != BACK && (out(s) >> side & 1) != 0; }
    /** Steps to ride from one end to the other, one a tick. Always a whole number of slats (8 apart), so slats never jump at a joint. */
    public static int length(int s) { return slopeUp(s) || slopeDown(s) ? 24 : 16; }

    /** A spot on the belt: where it is, the way it runs, to its right, and out of its surface. */
    public record Spot(double[] p, double[] t, double[] w, double[] n) {}

    private static final int FINE = 256;
    private static final Map<Integer, BeltPath> ALL = new ConcurrentHashMap<>();
    public static BeltPath of(int shape, int from, int to) {
        if (!flat(shape)) { from = BACK; to = AHEAD; }
        final int f = from, o = to;
        return ALL.computeIfAbsent(shape >= SLOPE_UP ? shape << 4 : f | o << 2, k -> new BeltPath(shape, f, o));
    }

    private final double[][] at = new double[FINE + 1][];
    private final double[] len = new double[FINE + 1];
    private final double[] a, ta, b, tb;
    private final boolean turns;
    public final int steps;

    private BeltPath(int s, int from, int to) {
        steps = length(s);
        double r = Math.sqrt(0.5); double[] z = {0, 0, 1}, up = {0, 1, 0}, down = {0, -1, 0}, back = {8, TOP, 0}, ahead = {8, TOP, 16};
        turns = flat(s) && !(from == BACK && to == AHEAD);
        if (flat(s)) {
            a = from == LEFT ? new double[]{16, TOP, 8} : from == RIGHT ? new double[]{0, TOP, 8} : back; ta = from == LEFT ? new double[]{-1, 0, 0} : from == RIGHT ? new double[]{1, 0, 0} : z;
            b = to == LEFT ? new double[]{16, TOP, 8} : to == RIGHT ? new double[]{0, TOP, 8} : ahead; tb = to == LEFT ? new double[]{1, 0, 0} : to == RIGHT ? new double[]{-1, 0, 0} : z;
        } else if (slopeUp(s)) { double[] k = {0, r, r}; a = back; b = new double[]{8, TOP + 16, 16}; ta = (s & 1) != 0 ? z : k; tb = (s & 2) != 0 ? z : k; }
        else if (slopeDown(s)) { double[] k = {0, -r, r}; a = new double[]{8, TOP + 16, 0}; b = ahead; ta = (s & 1) != 0 ? z : k; tb = (s & 2) != 0 ? z : k; }
        else switch (s) {
            case FOOT -> { a = back; ta = z; b = new double[]{8, 16, 8}; tb = up; }
            case RISE -> { a = new double[]{8, 0, 8}; ta = up; b = new double[]{8, 16, 8}; tb = up; }
            case HEAD -> { a = new double[]{8, 0, 8}; ta = up; b = ahead; tb = z; }
            case DROP -> { a = back; ta = z; b = new double[]{8, 0, 8}; tb = down; }
            case FALL -> { a = new double[]{8, 16, 8}; ta = down; b = new double[]{8, 0, 8}; tb = down; }
            default -> { a = new double[]{8, 16, 8}; ta = down; b = ahead; tb = z; }
        }
        double k = 0.55 * Math.sqrt(sq(b[0] - a[0]) + sq(b[1] - a[1]) + sq(b[2] - a[2]));
        for (int i = 0; i <= FINE; i++) {
            double u = i / (double) FINE, v = 1 - u; at[i] = new double[3];
            for (int c = 0; c < 3; c++) at[i][c] = v * v * v * a[c] + 3 * v * v * u * (a[c] + ta[c] * k) + 3 * v * u * u * (b[c] - tb[c] * k) + u * u * u * b[c];
            if (i > 0) len[i] = len[i - 1] + Math.sqrt(sq(at[i][0] - at[i - 1][0]) + sq(at[i][1] - at[i - 1][1]) + sq(at[i][2] - at[i - 1][2]));
        }
    }
    private static double sq(double d) { return d * d; }

    /** The spot {@code step} steps along (0 to {@link #steps}); a little before or after runs straight on into the neighbour. */
    public Spot at(double step) {
        double[] p = new double[3], t;
        if (step <= 0) { t = ta; for (int c = 0; c < 3; c++) p[c] = a[c] + ta[c] * step; }
        else if (step >= steps) { t = tb; for (int c = 0; c < 3; c++) p[c] = b[c] + tb[c] * (step - steps); }
        else {
            double want = step / steps * len[FINE]; int lo = 0, hi = FINE;
            while (hi - lo > 1) { int m = lo + hi >> 1; if (len[m] <= want) lo = m; else hi = m; }
            double f = (want - len[lo]) / (len[hi] - len[lo]); int i0 = Math.max(0, lo - 2), i1 = Math.min(FINE, hi + 2);
            t = new double[3]; double l = 0;
            for (int c = 0; c < 3; c++) { p[c] = at[lo][c] + (at[hi][c] - at[lo][c]) * f; t[c] = at[i1][c] - at[i0][c]; l += t[c] * t[c]; }
            for (int c = 0; c < 3; c++) t[c] /= Math.sqrt(l);
        }
        double[] w = {-1, 0, 0};                                       // to the right of +z; only a turn swings it
        if (turns) { double l = Math.hypot(t[0], t[2]); w = new double[]{-t[2] / l, 0, t[0] / l}; }
        double[] n = {w[1] * t[2] - w[2] * t[1], w[2] * t[0] - w[0] * t[2], w[0] * t[1] - w[1] * t[0]};
        return new Spot(p, t, w, n);
    }
    /** The step nearest to a point. */
    public double nearest(double x, double y, double z) {
        double best = 0, d = Double.MAX_VALUE;
        for (int i = 0; i <= FINE; i += 8) { double q = sq(at[i][0] - x) + sq(at[i][1] - y) + sq(at[i][2] - z); if (q < d) { d = q; best = len[i] / len[FINE] * steps; } }
        return best;
    }
}
