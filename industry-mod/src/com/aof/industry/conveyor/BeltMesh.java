package com.aof.industry.conveyor;

import static com.aof.industry.conveyor.BeltPath.*;

import java.util.ArrayList;
import java.util.List;

/** The conveyor's shape as flat pieces, worked out from {@link BeltPath}: the belt, its rails, feet and rollers, and the slats that
 *  move along it. For a belt running south, in pixels. No Minecraft classes. */
public final class BeltMesh {
    private BeltMesh() {}
    /** Four corners, counter-clockwise from outside, each with its place on the texture (pixels). {@code belt}: the moving leather, not the frame. */
    public record Quad(double[][] p, double[][] uv, double[] n, boolean belt) {}
    /** Rows of the frame's texture: rail top, outer side, inner lip, roller, slat top and face, and plain metal. */
    private static final int RAIL = 0, SIDE = 2, LIP = 6, ROLL = 7, SLAT = 10, SLAT_F = 11, METAL = 12;

    private static double[] off(Spot s, double w, double n) { double[] o = new double[3]; for (int c = 0; c < 3; c++) o[c] = s.p()[c] + s.w()[c] * w + s.n()[c] * n; return o; }
    private static double[] sum(double[] a, double[] b, double k) { return new double[]{a[0] * k + b[0] * k, a[1] * k + b[1] * k, a[2] * k + b[2] * k}; }
    private static double[] times(double[] a, double k) { return new double[]{a[0] * k, a[1] * k, a[2] * k}; }
    /** a-b is one edge, d-c the one across from it; u runs a to d, v runs a to b. */
    private static void quad(List<Quad> out, boolean belt, double[] n, double[] a, double[] b, double[] c, double[] d, double u0, double v0, double u1, double v1) {
        double[][] p = {a, b, c, d}, uv = {{u0, v0}, {u0, v1}, {u1, v1}, {u1, v0}};
        double[] x = {c[0] - a[0], c[1] - a[1], c[2] - a[2]}, y = {d[0] - b[0], d[1] - b[1], d[2] - b[2]};
        double f = (x[1] * y[2] - x[2] * y[1]) * n[0] + (x[2] * y[0] - x[0] * y[2]) * n[1] + (x[0] * y[1] - x[1] * y[0]) * n[2];
        if (f < 0) { p = new double[][]{d, c, b, a}; uv = new double[][]{uv[3], uv[2], uv[1], uv[0]}; }
        out.add(new Quad(p, uv, n, belt));
    }
    private static void box(List<Quad> o, double x0, double y0, double z0, double x1, double y1, double z1) {
        double h = Math.min(4, y1 - y0), w = Math.min(16, x1 - x0), l = Math.min(16, z1 - z0);
        quad(o, false, new double[]{0, 1, 0}, new double[]{x0, y1, z0}, new double[]{x0, y1, z1}, new double[]{x1, y1, z1}, new double[]{x1, y1, z0}, 0, METAL, w, METAL + Math.min(1, l));
        quad(o, false, new double[]{0, 0, -1}, new double[]{x0, y1, z0}, new double[]{x0, y0, z0}, new double[]{x1, y0, z0}, new double[]{x1, y1, z0}, 0, METAL, w, METAL + h);
        quad(o, false, new double[]{0, 0, 1}, new double[]{x0, y1, z1}, new double[]{x0, y0, z1}, new double[]{x1, y0, z1}, new double[]{x1, y1, z1}, 0, METAL, w, METAL + h);
        quad(o, false, new double[]{-1, 0, 0}, new double[]{x0, y1, z0}, new double[]{x0, y0, z0}, new double[]{x0, y0, z1}, new double[]{x0, y1, z1}, 0, METAL, l, METAL + h);
        quad(o, false, new double[]{1, 0, 0}, new double[]{x1, y1, z0}, new double[]{x1, y0, z0}, new double[]{x1, y0, z1}, new double[]{x1, y1, z1}, 0, METAL, l, METAL + h);
        if (y0 > 0) quad(o, false, new double[]{0, -1, 0}, new double[]{x0, y0, z0}, new double[]{x0, y0, z1}, new double[]{x1, y0, z1}, new double[]{x1, y0, z0}, 0, METAL + 3, w, METAL + 4);
    }
    /** One way through: the leather, {@code up} a hair above any other way through the same piece. */
    private static void leather(List<Quad> o, BeltPath path, boolean straight, double up) {
        int step = straight ? 8 : 2;
        for (int u = 0; u < path.steps; u += step) {
            Spot a = path.at(u), b = path.at(u + step); double[] n = sum(a.n(), b.n(), 0.5); double v = u % 8;
            quad(o, true, n, off(a, -HALF, up), off(a, HALF, up), off(b, HALF, up), off(b, -HALF, up), v, 2, v + step, 14);
        }
    }
    private static void under(List<Quad> o, BeltPath path, boolean straight) {
        int step = straight ? path.steps : 2;
        for (int u = 0; u < path.steps; u += step) { Spot a = path.at(u), b = path.at(u + step); double[] n = times(sum(a.n(), b.n(), 0.5), -1); double v = u % 16; quad(o, false, n, off(a, -EDGE, -3), off(a, EDGE, -3), off(b, EDGE, -3), off(b, -EDGE, -3), v, METAL + 3, v + Math.min(step, 16 - v), METAL + 4); }
    }
    private static void rail(List<Quad> o, BeltPath path, int side, boolean straight) {
        int step = straight ? 16 : 2;
        for (int u = 0; u < path.steps; u += step) {
            Spot a = path.at(u), b = path.at(u + step); double v = u % 16, v1 = v + step; double in = HALF * side, ex = EDGE * side;
            quad(o, false, sum(a.n(), b.n(), 0.5), off(a, ex, 1), off(a, in, 1), off(b, in, 1), off(b, ex, 1), v, RAIL, v1, RAIL + 2);
            quad(o, false, times(sum(a.w(), b.w(), 0.5), side), off(a, ex, 1), off(a, ex, -3), off(b, ex, -3), off(b, ex, 1), v, SIDE, v1, SIDE + 4);
            quad(o, false, times(sum(a.w(), b.w(), 0.5), -side), off(a, in, 1), off(a, in, 0), off(b, in, 0), off(b, in, 1), v, LIP, v1, LIP + 1);
        }
    }
    private static void roller(List<Quad> o, Spot s, int way) {
        quad(o, false, times(s.t(), way), off(s, -EDGE, 0), off(s, -EDGE, -3), off(s, EDGE, -3), off(s, EDGE, 0), 0, ROLL, 16, ROLL + 3);
        for (int d = -1; d <= 1; d += 2) quad(o, false, times(s.t(), way), off(s, d * EDGE, 1), off(s, d * EDGE, 0), off(s, d * HALF, 0), off(s, d * HALF, 1), 0, LIP, 2, LIP + 1);
    }
    /** A closed edge of a piece with several ways through. */
    private static void wall(List<Quad> o, int side) {
        switch (side) { case BACK -> box(o, 2, 3, 0, 14, 7, 2); case AHEAD -> box(o, 2, 3, 14, 14, 7, 16); case LEFT -> box(o, 14, 3, 2, 16, 7, 14); default -> box(o, 0, 3, 2, 2, 7, 14); }
    }

    /** Everything that stands still (the leather's texture moves by itself). */
    public static List<Quad> still(int s) {
        List<Quad> o = new ArrayList<>(); boolean straight = flat(s) || s == RISE || s == FALL;
        int in = in(s) == 0 ? 1 : in(s), out = out(s) == 0 ? 1 : out(s);
        if (Integer.bitCount(in) == 1 && Integer.bitCount(out) == 1) {
            int f = firstIn(s), t = firstOut(s); BeltPath p = of(s, f, t); straight &= !flat(s) || f == BACK && t == AHEAD || f == LEFT && t == RIGHT || f == RIGHT && t == LEFT;
            leather(o, p, straight, 0); under(o, p, straight); rail(o, p, -1, straight); rail(o, p, 1, straight);
            if (flat(s) && in(s) == 0) roller(o, p.at(0), -1);
            if (flat(s) && out(s) == 0 || !flat(s) && !(s == FOOT || s == RISE || s == DROP || s == FALL || slopeUp(s) || slopeDown(s))) roller(o, p.at(p.steps), 1);
        } else {
            int k = 0;
            for (int f = 0; f < 3; f++) for (int t = 1; t <= 3; t++) if ((in >> f & 1) != 0 && (t == AHEAD ? (out & 1) != 0 : (out >> t & 1) != 0)) {
                boolean st = f == BACK && t == AHEAD || f == LEFT && t == RIGHT || f == RIGHT && t == LEFT; leather(o, of(0, f, t), st, st ? 0.03 : 0.01 * ++k);
            }
            box(o, 2, 3, 2, 14, TOP - 0.05, 14);                                                // what shows between two ways
            for (int[] c : new int[][]{{0, 0}, {14, 0}, {0, 14}, {14, 14}}) box(o, c[0], 3, c[1], c[0] + 2, 7, c[1] + 2);
            boolean l = (in & 2 | out & 2) != 0, r = (in & 4 | out & 4) != 0, b = (in & 1) != 0, a = (out & 1) != 0;
            if (!l) wall(o, LEFT); if (!r) wall(o, RIGHT); if (!b) wall(o, BACK); if (!a) wall(o, AHEAD);
            if (b && in(s) == 0) roller(o, of(0, BACK, AHEAD).at(0), -1);
            if (l && r && a != b) {                                                              // a Y: the wedge that parts the ways (or joins them)
                if (b) { box(o, 4.5, 6, 12.6, 11.5, 8, 14); box(o, 6, 6, 11.2, 10, 8.6, 12.6); box(o, 7, 6, 9.9, 9, 9, 11.2); }
                else { box(o, 4.5, 6, 2, 11.5, 8, 3.4); box(o, 6, 6, 3.4, 10, 8.6, 4.8); box(o, 7, 6, 4.8, 9, 9, 6.1); }
            }
        }
        return o;
    }
    /** For a level piece with something under it. */
    public static List<Quad> feet() { List<Quad> o = new ArrayList<>(); for (int x : new int[]{1, 13}) box(o, x, 0, 6, x + 2, 3, 10); return o; }
    /** The slats, {@code phase} steps (0 to 8) further on. */
    public static List<Quad> slats(int s, double phase) {
        List<Quad> o = new ArrayList<>(); int in = in(s) == 0 ? 1 : in(s), out = out(s) == 0 ? 1 : out(s);
        for (int f = 0; f < 3; f++) for (int t = 1; t <= 3; t++) {
            if ((in >> f & 1) == 0 || (t == AHEAD ? (out & 1) == 0 : (out >> t & 1) == 0)) continue;
            BeltPath p = of(s, f, t);
            for (double u = phase; u < p.steps; u += 8) {
                Spot a = p.at(u), b = p.at(u + 1);
                quad(o, false, a.n(), off(a, -HALF, 0.9), off(b, -HALF, 0.9), off(b, HALF, 0.9), off(a, HALF, 0.9), 2, SLAT, 14, SLAT + 1);
                quad(o, false, times(a.t(), -1), off(a, -HALF, 0.9), off(a, -HALF, 0), off(a, HALF, 0), off(a, HALF, 0.9), 2, SLAT_F, 14, SLAT_F + 1);
                quad(o, false, b.t(), off(b, -HALF, 0.9), off(b, -HALF, 0), off(b, HALF, 0), off(b, HALF, 0.9), 2, SLAT_F, 14, SLAT_F + 1);
            }
        }
        return o;
    }
}
