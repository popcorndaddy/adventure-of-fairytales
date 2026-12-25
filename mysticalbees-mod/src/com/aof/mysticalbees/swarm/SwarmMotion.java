package com.aof.mysticalbees.swarm;

/**
 * Where each bee on a swarm is and which way it faces, frame by frame, ported from the approved preview
 * (tools/quality/batch3_swarm_art.py, owner 22 Dec: "swarm looks right"). Five crawlers each turn first, walk a short
 * leg with an eased start and stop and a small bob, then pause (sometimes flicking their wings); one bee crouches,
 * takes off, darts between a few points with hovers, then eases in and lands where it started. No Minecraft classes:
 * tested in plain Java (run_swarm.sh); SwarmRenderer draws Productive Bees' bee model at each pose, a third of its size.
 *
 * Units are block pixels with the origin at the bottom centre of the swarm's block; one loop is {@link #T} frames of
 * 70 ms (1.4 ticks).
 */
public final class SwarmMotion {
    public static final int T = 48;
    public static final double TICKS_PER_FRAME = 1.4;
    public static final double SCALE = 0.3;

    /** The clump's layers from the top down: half width, y of the bottom, height (the block model has the same). */
    public static final double[][] LAYERS = {{3, 13, 3}, {5, 9, 4}, {5.5, 5, 4}, {4.5, 2, 3}, {2.5, 0, 2}};
    /** Its profile for the bees to walk on: y, radius. */
    static final double[][] PROFILE = {{16, 3}, {14, 3.4}, {12, 5}, {8, 5.5}, {5, 5.3}, {3.5, 4.5}, {1.5, 2.6}, {0, 2}};

    /** One bee: centre (x, y, z), orientation as a rotation matrix (columns: right, up, back), and its wings. */
    public record Pose(double x, double y, double z, double[] r, Wings wings) {}

    public enum Wings { REST, FLICK, BUZZ }

    // start (angle round, height) and three legs (turn, walk, pause in frames; walk distance round and up), phase
    static final double[][][] CRAWL_LEGS = {
            {{3, 7, 6, 0.35, 0.8}, {3, 6, 9, -0.1, -1.4}, {2, 7, 5, -0.25, 0.6}},
            {{3, 8, 5, -0.4, 0.5}, {2, 6, 10, 0.2, 1.2}, {3, 7, 4, 0.2, -1.7}},
            {{2, 6, 12, 0.3, -1.0}, {3, 8, 3, 0.15, 1.5}, {3, 6, 5, -0.45, -0.5}},
            {{3, 7, 7, 0.4, 0.4}, {3, 7, 5, -0.2, 0.9}, {2, 6, 8, -0.2, -1.3}},
            {{3, 6, 11, -0.3, -0.6}, {2, 7, 4, 0.5, 0.2}, {3, 7, 5, -0.2, 0.4}}};
    static final double[][] CRAWL_START = {{0.3, 11.5}, {2.1, 7.0}, {3.9, 9.5}, {5.0, 4.5}, {1.2, 3.0}};
    static final int[] CRAWL_PHASE = {0, 11, 23, 35, 6};
    static final int[] FLICK = {30, 4, 40, 18, 26};

    public static double ease(double x) {
        x = Math.max(0, Math.min(1, x));
        return x * x * (3 - 2 * x);
    }

    public static double radius(double y) {
        for (int i = 0; i + 1 < PROFILE.length; i++) {
            double y1 = PROFILE[i][0], r1 = PROFILE[i][1], y0 = PROFILE[i + 1][0], r0 = PROFILE[i + 1][1];
            if (y0 <= y && y <= y1) return r0 + (r1 - r0) * (y - y0) / (y1 - y0);
        }
        return PROFILE[PROFILE.length - 1][1];
    }

    static double[] norm(double[] v) {
        double l = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        return l < 1e-9 ? new double[]{0, 0, 1} : new double[]{v[0] / l, v[1] / l, v[2] / l};
    }

    static double[] cross(double[] a, double[] b) {
        return new double[]{a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    static double dot(double[] a, double[] b) { return a[0] * b[0] + a[1] * b[1] + a[2] * b[2]; }

    /** Belly to the surface (up is the outward normal), head toward f. Row-major 3x3, columns right, up, back. */
    static double[] clinging(double[] n, double[] f) {
        n = norm(n);
        double d = dot(f, n);
        f = norm(new double[]{f[0] - n[0] * d, f[1] - n[1] * d, f[2] - n[2] * d});
        double[] ez = {-f[0], -f[1], -f[2]};
        double[] ex = cross(n, ez);
        return new double[]{ex[0], n[0], ez[0], ex[1], n[1], ez[1], ex[2], n[2], ez[2]};
    }

    /** Centre and outward normal for a bee standing on the clump at angle th, height y. */
    static double[][] onClump(double th, double y, double lift) {
        double r = radius(y), slope = radius(y + 0.5) - radius(y - 0.5);
        double[] n = norm(new double[]{Math.cos(th), -slope, Math.sin(th)});
        double[] c = {Math.cos(th) * r + n[0] * (0.9 + lift), y + n[1] * (0.9 + lift), Math.sin(th) * r + n[2] * (0.9 + lift)};
        return new double[][]{c, n};
    }

    static double[] heading(double th, double a) {
        return new double[]{Math.sin(a) * -Math.sin(th), Math.cos(a), Math.sin(a) * Math.cos(th)};
    }

    /** {angle round, height, heading, bob} of crawler i at frame f. */
    static double[] crawler(int i, double f) {
        double[][] legs = CRAWL_LEGS[i];
        f = ((f + CRAWL_PHASE[i]) % T + T) % T;
        double[][] pts = new double[legs.length + 1][];
        pts[0] = CRAWL_START[i];
        for (int k = 0; k < legs.length; k++) pts[k + 1] = new double[]{pts[k][0] + legs[k][3], pts[k][1] + legs[k][4]};
        double[] dirs = new double[legs.length];
        for (int k = 0; k < legs.length; k++) dirs[k] = Math.atan2(legs[k][3] * radius(pts[k][1]), legs[k][4]);
        double t = 0;
        for (int k = 0; k < legs.length; k++) {
            double tn = legs[k][0], wk = legs[k][1], ps = legs[k][2];
            double prev = dirs[(k - 1 + legs.length) % legs.length];
            if (f < t + tn) {
                double e = ease((f - t) / tn);
                double turn = Math.atan2(Math.sin(dirs[k] - prev), Math.cos(dirs[k] - prev));
                return new double[]{pts[k][0], pts[k][1], prev + turn * e, 0};
            }
            t += tn;
            if (f < t + wk) {
                double e = ease((f - t) / wk);
                return new double[]{pts[k][0] + legs[k][3] * e, pts[k][1] + legs[k][4] * e, dirs[k],
                        0.12 * Math.abs(Math.sin((f - t) / wk * Math.PI * 3))};
            }
            t += wk;
            if (f < t + ps) return new double[]{pts[k + 1][0], pts[k + 1][1], dirs[k], 0};
            t += ps;
        }
        return new double[]{pts[legs.length][0], pts[legs.length][1], dirs[legs.length - 1], 0};
    }

    static Pose crawlerPose(int i, double f) {
        double[] c = crawler(i, f);
        double[][] on = onClump(c[0], c[1], c[3]);
        double ff = ((f + CRAWL_PHASE[i]) % T + T) % T;
        Wings w = ff >= FLICK[i] && ff < FLICK[i] + 2 ? Wings.FLICK : Wings.REST;
        return new Pose(on[0][0], on[0][1], on[0][2], clinging(on[1], heading(c[0], c[2])), w);
    }

    static final double HOME_TH = 4.6, HOME_Y = 12.0;

    static Pose flyerPose(double f) {
        f = (f % T + T) % T;
        double[][] home = onClump(HOME_TH, HOME_Y, 0);
        double[] c0 = home[0], n0 = home[1];
        double[] headHome = heading(HOME_TH, 0.3);
        if (f < 8) return new Pose(c0[0], c0[1], c0[2], clinging(n0, headHome), Wings.REST);
        if (f < 10) return new Pose(c0[0] - n0[0] * 0.25, c0[1] - n0[1] * 0.25, c0[2] - n0[2] * 0.25, clinging(n0, headHome), Wings.BUZZ);
        double[][] path = {{c0[0] + n0[0] * 4, c0[1] + n0[1] * 4 + 1.5, c0[2] + n0[2] * 4}, {7.5, 9, -6}, {-2, 4, -9.5}, {-8, 8, 2},
                {c0[0] + n0[0] * 3, c0[1] + n0[1] * 3, c0[2] + n0[2] * 3}};
        if (f < 10 + 6 * path.length) {
            int seg = (int) ((f - 10) / 6);
            double k = (f - 10) - seg * 6;
            double[] a = seg == 0 ? c0 : path[seg - 1], b = path[seg];
            double e = ease(k / 3);
            double bob = 0.25 * Math.sin(f * 1.3);
            double[] v = {b[0] - a[0], 0, b[2] - a[2]};
            double[] fwd = Math.hypot(v[0], v[2]) > 0.1 ? v : new double[]{0, 0, 1};
            return new Pose(a[0] + (b[0] - a[0]) * e, a[1] + (b[1] - a[1]) * e + bob, a[2] + (b[2] - a[2]) * e,
                    clinging(new double[]{0, 1, 0}, fwd), Wings.BUZZ);
        }
        double start = 10 + 6 * path.length;
        double k = ease((f - start) / Math.max(1, T - start - 1));
        double[] p = path[path.length - 1];
        double[] r = k > 0.5 ? clinging(n0, headHome) : clinging(new double[]{0, 1, 0}, new double[]{-n0[0], 0.01, -n0[2]});
        return new Pose(p[0] * (1 - k) + c0[0] * k, p[1] * (1 - k) + c0[1] * k, p[2] * (1 - k) + c0[2] * k, r,
                k < 0.9 ? Wings.BUZZ : Wings.REST);
    }

    /** Every bee's pose at frame f (f may be fractional): five crawlers, then the flyer. */
    public static Pose[] bees(double f) {
        Pose[] out = new Pose[6];
        for (int i = 0; i < 5; i++) out[i] = crawlerPose(i, f);
        out[5] = flyerPose(f);
        return out;
    }

    private SwarmMotion() {}
}
