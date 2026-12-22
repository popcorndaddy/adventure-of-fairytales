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
    /** How far the lower half of each side steps in under the rail (22 Dec: the rail reads as a flange, with depth). */
    static final double STEP = 0.5;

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
    private static void leather(List<Quad> o, BeltPath path, boolean straight, double up) { leather(o, path, straight, up, 0, path.steps); }
    private static void leather(List<Quad> o, BeltPath path, boolean straight, double up, int u0, int u1) {
        int step = straight ? 8 : 2;
        for (int u = u0; u < u1; u += step) {
            int e = Math.min(u + step, u1); Spot a = path.at(u), b = path.at(e); double[] n = sum(a.n(), b.n(), 0.5); double v = u % 8;
            quad(o, true, n, off(a, -HALF, up), off(a, HALF, up), off(b, HALF, up), off(b, -HALF, up), v, 2, v + e - u, 14);
        }
    }
    private static void under(List<Quad> o, BeltPath path, boolean straight) { under(o, path, straight, 0, path.steps); }
    private static void under(List<Quad> o, BeltPath path, boolean straight, int u0, int u1) {
        int step = straight ? u1 - u0 : 2;
        double e = EDGE - STEP;
        for (int u = u0; u < u1; u += step) { Spot a = path.at(u), b = path.at(Math.min(u + step, u1)); double[] n = times(sum(a.n(), b.n(), 0.5), -1); double v = u % 16; quad(o, false, n, off(a, -e, -3), off(a, e, -3), off(b, e, -3), off(b, -e, -3), v, METAL + 3, v + Math.min(Math.min(step, u1 - u), 16 - v), METAL + 4); }
    }
    private static void rail(List<Quad> o, BeltPath path, int side, boolean straight) { rail(o, path, side, straight, 0, path.steps); }
    private static void rail(List<Quad> o, BeltPath path, int side, boolean straight, int u0, int u1) {
        int step = straight ? 16 : 2;
        for (int u = u0; u < u1; u += step) {
            int e = Math.min(u + step, u1); Spot a = path.at(u), b = path.at(e); double v = u % 16, v1 = v + (e - u); double in = HALF * side, ex = EDGE * side;
            quad(o, false, sum(a.n(), b.n(), 0.5), off(a, ex, 1), off(a, in, 1), off(b, in, 1), off(b, ex, 1), v, RAIL, v1, RAIL + 2);
            double[] wo = times(sum(a.w(), b.w(), 0.5), side); double low = ex - STEP * side;
            quad(o, false, wo, off(a, ex, 1), off(a, ex, -1), off(b, ex, -1), off(b, ex, 1), v, SIDE, v1, SIDE + 2);                 // the rail's flange
            quad(o, false, times(sum(a.n(), b.n(), 0.5), -1), off(a, ex, -1), off(a, low, -1), off(b, low, -1), off(b, ex, -1), v, METAL + 3, v1, METAL + 4);   // its underside
            quad(o, false, wo, off(a, low, -1), off(a, low, -3), off(b, low, -3), off(b, low, -1), v, SIDE + 2, v1, SIDE + 4);       // the side under it
            quad(o, false, times(sum(a.w(), b.w(), 0.5), -side), off(a, in, 1), off(a, in, 0), off(b, in, 0), off(b, in, 1), v, LIP, v1, LIP + 1);
        }
    }
    private static double[] at(Spot s, double w, double n, double t) { double[] o = off(s, w, n); for (int c = 0; c < 3; c++) o[c] += s.t()[c] * t; return o; }
    /** A box set along the belt at {@code s}: across w0..w1, up n0..n1, along t0..t1; faces from the texture at u0, v0 (one pixel a pixel). */
    private static void boxAt(List<Quad> o, Spot s, double w0, double w1, double n0, double n1, double t0, double t1, double u0, double v0) {
        double dw = w1 - w0, dn = n1 - n0, dt = t1 - t0;
        quad(o, false, times(s.w(), -1), at(s, w0, n1, t0), at(s, w0, n0, t0), at(s, w0, n0, t1), at(s, w0, n1, t1), u0, v0, u0 + dt, v0 + dn);
        quad(o, false, s.w(), at(s, w1, n1, t0), at(s, w1, n0, t0), at(s, w1, n0, t1), at(s, w1, n1, t1), u0, v0, u0 + dt, v0 + dn);
        quad(o, false, s.n(), at(s, w0, n1, t0), at(s, w0, n1, t1), at(s, w1, n1, t1), at(s, w1, n1, t0), u0, v0, u0 + dw, v0 + dt);
        quad(o, false, times(s.n(), -1), at(s, w0, n0, t0), at(s, w0, n0, t1), at(s, w1, n0, t1), at(s, w1, n0, t0), u0, v0, u0 + dw, v0 + dt);
        quad(o, false, times(s.t(), -1), at(s, w0, n1, t0), at(s, w0, n0, t0), at(s, w1, n0, t0), at(s, w1, n1, t0), u0, v0, u0 + dw, v0 + dn);
        quad(o, false, s.t(), at(s, w0, n1, t1), at(s, w0, n0, t1), at(s, w1, n0, t1), at(s, w1, n1, t1), u0, v0, u0 + dw, v0 + dn);
    }
    private static void roller(List<Quad> o, Spot s, int way) {
        double e = EDGE - STEP;                                                                     // the end follows the stepped sides
        quad(o, false, times(s.t(), way), off(s, -EDGE, 0), off(s, -EDGE, -1), off(s, EDGE, -1), off(s, EDGE, 0), 0, ROLL, 16, ROLL + 1);
        quad(o, false, times(s.t(), way), off(s, -e, -1), off(s, -e, -3), off(s, e, -3), off(s, e, -1), STEP, ROLL + 1, 16 - STEP, ROLL + 3);
        // the roller's bearing caps: Emberbrass bosses in the step under each rail, a little in from the end
        for (int d = -1; d <= 1; d += 2) boxAt(o, s, d < 0 ? -EDGE : e, d < 0 ? -e : EDGE, -2.6, -1.2, way > 0 ? -2.4 : 1, way > 0 ? -1 : 2.4, 4, ROLL);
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
        } else hub(o, in, out);
        return o;
    }
    /** For a level piece with something under it. */
    public static List<Quad> feet() {                       // 22 Dec: two iron legs on wide pads, tied together under the belt
        List<Quad> o = new ArrayList<>();
        for (int x : new int[]{1, 13}) { box(o, x - 0.5, 0, 5.5, x + 2.5, 0.75, 10.5); box(o, x + 0.25, 0.75, 6.75, x + 1.75, 3, 9.25); }
        box(o, 2.75, 1.25, 7.5, 13.25, 2.25, 8.5);
        return o;
    }
    /** Where ways meet (a split or a join): a short straight of belt from each open side to an iron turntable in the middle, so no two
     *  belts cross. Items ride the curves over the plate. */
    static final int STUB = 5;
    private static BeltPath stub(int side, boolean in) {
        return side == BACK || side == AHEAD ? of(0, BACK, AHEAD) : of(0, (side == LEFT) == in ? LEFT : RIGHT, (side == LEFT) == in ? RIGHT : LEFT);
    }
    private static boolean open(int in, int out, int side) { return side == AHEAD ? (out & 1) != 0 : side == BACK ? (in & 1) != 0 : ((in | out) >> side & 1) != 0; }
    private static boolean ways(int in, int side) { return side != AHEAD && (in >> side & 1) != 0; }
    private static void hub(List<Quad> o, int in, int out) {
        for (int s = 0; s < 4; s++) {
            if (!open(in, out, s)) { wall(o, s); continue; }
            boolean comes = s == BACK || s != AHEAD && ways(in, s); BeltPath p = stub(s, comes); int u0 = comes ? 0 : 16 - STUB, u1 = comes ? STUB : 16;
            leather(o, p, true, 0, u0, u1); under(o, p, true, u0, u1); rail(o, p, -1, true, u0, u1); rail(o, p, 1, true, u0, u1);
        }
        box(o, 2, 3, 2, 14, TOP - 0.05, 14);
        box(o, 4.5, 3, 4.5, 11.5, TOP + 0.4, 11.5); box(o, 6.5, TOP + 0.4, 6.5, 9.5, TOP + 0.7, 9.5);                      // the turntable and its boss
        for (int[] c : new int[][]{{0, 0}, {14, 0}, {0, 14}, {14, 14}}) box(o, c[0], 3, c[1], c[0] + 2, 7, c[1] + 2);
    }

    /** The slats, {@code phase} steps (0 to 8) further on. */
    public static List<Quad> slats(int s, double phase) {
        List<Quad> o = new ArrayList<>(); int in = in(s) == 0 ? 1 : in(s), out = out(s) == 0 ? 1 : out(s);
        if (Integer.bitCount(in) == 1 && Integer.bitCount(out) == 1) { slats(o, of(s, firstIn(s), firstOut(s)), phase, 0, length(s)); return o; }
        if (!flat(s)) return o;
        for (int k = 0; k < 4; k++) if (open(in, out, k)) { boolean comes = k == BACK || k != AHEAD && ways(in, k); slats(o, stub(k, comes), phase, comes ? 0 : 16 - STUB, comes ? STUB : 16); }
        return o;
    }
    private static void slats(List<Quad> o, BeltPath p, double phase, double u0, double u1) {
        for (double u = phase; u < u1; u += 8) {
            if (u < u0 || u + 1 > u1) continue;
            Spot a = p.at(u), b = p.at(u + 1);
            quad(o, false, a.n(), off(a, -HALF, 0.9), off(b, -HALF, 0.9), off(b, HALF, 0.9), off(a, HALF, 0.9), 2, SLAT, 14, SLAT + 1);
            quad(o, false, times(a.t(), -1), off(a, -HALF, 0.9), off(a, -HALF, 0), off(a, HALF, 0), off(a, HALF, 0.9), 2, SLAT_F, 14, SLAT_F + 1);
            quad(o, false, b.t(), off(b, -HALF, 0.9), off(b, -HALF, 0), off(b, HALF, 0), off(b, HALF, 0.9), 2, SLAT_F, 14, SLAT_F + 1);
        }
    }
}
