package com.aof.title;

import com.aof.title.V3.M3;
import java.util.ArrayList;
import java.util.List;

/**
 * The player by the fire: the skin on a body with elbows, knees and a curving back, posed from {@link Beats} and lit one
 * small block at a time so it sits in the painting. World axes: X right, Y up, Z toward the viewer, in skin pixels.
 */
final class Figure {
    static final double F = 1995, D = 95, CX = 960, CY = 740, Z0 = -27;
    static final int SUB = 2;

    /** Skin pixels in linear light, plus the stick's wood in the rows below; [row * 64 + column] {r, g, b, a}. */
    private final float[][] atlas = new float[80 * 64][];
    private final float[][] glow = new float[80 * 64][];
    private final float[] grain = new float[160 * 128];
    private boolean slim;
    private float[][] cape;                                     // 64x32, or null

    private static final class Quad {
        final V3[] c; final double u, v, w, h; final int flags; V3 n; float[][] tex; int texW; float[][] glow;
        Quad(V3 a, V3 b, V3 c, V3 d, double u, double v, double w, double h, int flags) { this.c = new V3[]{a, b, c, d}; this.u = u; this.v = v; this.w = w; this.h = h; this.flags = flags; }
    }
    static final int OUTER = 1, NO_TOP = 2, NO_BOTTOM = 4;
    private List<Quad> quads = new ArrayList<>();
    private float[][] tex; private int texW;

    /** Finished corners for the screen: x, y, depth, r, g, b for each vertex, four per block. */
    float[] out = new float[24 * 6000]; int outN;
    V3 kickedPebble;

    Figure() {
        java.util.Random r = new java.util.Random(4);
        for (int i = 0; i < grain.length; i++) grain[i] = .80f + .40f * r.nextFloat();
        double[][] wood = {{.36, .21, .10}, {.30, .17, .08}, {.43, .27, .13}, {.25, .14, .07}};
        for (int i = 0; i < atlas.length; i++) atlas[i] = new float[4];
        for (int y = 0; y < 16; y++) for (int x = 0; x < 8; x++) {
            double[] c = wood[(x + y / 2 + r.nextInt(2)) % 4];
            atlas[(64 + y) * 64 + x] = new float[]{lin(c[0]) * 1.4f, lin(c[1]) * 1.4f, lin(c[2]) * 1.4f, 1};
        }
        for (int x = 0; x < 8; x++) { glow[79 * 64 + x] = new float[]{3f, .75f, .12f}; glow[78 * 64 + x] = new float[]{1.4f, .28f, .05f}; glow[77 * 64 + x] = new float[]{.35f, .05f, .01f}; }
    }
    static float lin(double c) { return (float) Math.pow(c, 2.2); }

    /** @param argb 64x64 pixels, 0xAARRGGBB */
    void skin(int[] argb, boolean slim) {
        this.slim = slim; java.util.Random r = new java.util.Random(2);
        for (int i = 0; i < 64 * 64; i++) {
            int p = argb[i]; float[] c = {lin((p >> 16 & 255) / 255.0), lin((p >> 8 & 255) / 255.0), lin((p & 255) / 255.0), (p >>> 24) / 255f};
            soften(c, r); atlas[i] = c; glow[i] = null;
            int x = i % 64, y = i / 64;                         // glowing eyes: bright, saturated pixels on the face stay faintly lit
            boolean face = y >= 8 && y < 16 && (x >= 8 && x < 16 || x >= 40 && x < 48);
            int mx = Math.max(p >> 16 & 255, Math.max(p >> 8 & 255, p & 255)), mn = Math.min(p >> 16 & 255, Math.min(p >> 8 & 255, p & 255));
            if (face && y >= 10 && y < 14 && mx > 170 && mn < 60 && c[3] > .5f) glow[i] = new float[]{c[0] * .75f, c[1] * .75f, c[2] * .75f};
        }
    }
    void cape(int[] argb) {
        if (argb == null) { cape = null; return; }
        java.util.Random r = new java.util.Random(3); cape = new float[64 * 32][];
        for (int i = 0; i < cape.length; i++) { int p = argb[i]; cape[i] = new float[]{lin((p >> 16 & 255) / 255.0), lin((p >> 8 & 255) / 255.0), lin((p & 255) / 255.0), (p >>> 24) / 255f}; soften(cape[i], r); }
    }
    /** pure black and pure white don't exist in the painting */
    private static void soften(float[] c, java.util.Random r) {
        float m = Math.max(c[0], Math.max(c[1], c[2])), k = .62f / (m * .45f + .55f), n = (float) (1 + .22 * (r.nextDouble() * 2 - 1));
        c[0] = Math.max(c[0] * k, .034f * n); c[1] = Math.max(c[1] * k, .032f * n); c[2] = Math.max(c[2] * k, .040f * n);
    }

    static V3 at(double x, double y, double z) { z += Z0; double s = F / (D - z); return new V3((x - CX) / s, (CY - y) / s, z); }
    private static V3 at(double[] p) { return at(p[0], p[1], p[2]); }

    // ---------------------------------------------------------------- building
    private void quad(V3 a, V3 b, V3 c, V3 d, double u, double v, double w, double h, int fl) { Quad q = new Quad(a, b, c, d, u, v, w, h, fl); q.tex = tex; q.texW = texW; q.glow = tex == atlas ? glow : null; quads.add(q); }
    /** a cross-section: right-back, right-front, left-front, left-back */
    private static V3[] ring(M3 m, V3 o, double w, double d, double g, double st) {
        double a = w / 2 + g, b = (d / 2 + g) * st;
        return new V3[]{o.add(m.mul(a, 0, -b)), o.add(m.mul(a, 0, b)), o.add(m.mul(-a, 0, b)), o.add(m.mul(-a, 0, -b))};
    }
    private void sides(V3[] a, V3[] b, int u, int v, int w, int d, int v0, int v1, int fl) {
        int h = v1 - v0, y = v + d + v0;
        quad(a[0], a[1], b[1], b[0], u, y, d, h, fl); quad(a[1], a[2], b[2], b[1], u + d, y, w, h, fl);
        quad(a[2], a[3], b[3], b[2], u + d + w, y, d, h, fl); quad(a[3], a[0], b[0], b[3], u + 2 * d + w, y, w, h, fl);
    }
    private void cap(V3[] r, int u, int v, int w, int d, boolean top, int fl) { quad(r[0], r[3], r[2], r[1], u + d + (top ? 0 : w), v, w, d, fl); }
    private static M3 halfway(M3 a, M3 b) { return M3.bone(a.b().add(b.b()).mul(-1), a.a()); }

    /** a limb bent at {@code split} below its pivot, with the corner cut like a real elbow */
    private void limb(int u, int v, int w, int h, int d, M3 m0, V3 o, double up, double split, M3 m1, M3 mid, int fl, double g) {
        V3 j = o.sub(m0.b().mul(split)); double l = h - up - split; int s = (int) (up + split);
        double c = Time.clamp(m0.b().dot(m1.b()), -1, 1), k = 1 / Math.cos(Math.acos(c) / 4), e = 1 + .5 * Math.max(0, -c);
        V3[] t = ring(m0, o.add(m0.b().mul(up + g)), w, d, g, 1), p = ring(halfway(m0, mid), j.add(m0.b().mul(e)), w, d, g, k),
             q = ring(halfway(mid, m1), j.sub(m1.b().mul(e)), w, d, g, k), b = ring(m1, j.sub(m1.b().mul(l + g)), w, d, g, 1);
        sides(t, p, u, v, w, d, 0, s - 1, fl | NO_BOTTOM); sides(p, q, u, v, w, d, s - 1, s + 1, fl | NO_TOP | NO_BOTTOM); sides(q, b, u, v, w, d, s + 1, h, fl | NO_TOP);
        cap(t, u, v, w, d, true, fl); cap(b, u, v, w, d, false, fl);
    }
    /** two-bone reach from s toward t: where the joint goes and how both bones are turned */
    private record Reach(M3 upper, M3 lower, M3 mid, V3 end) {}
    private static Reach reach(V3 s, V3 t, double l1, double l2, V3 pole, V3 right) {
        V3 d = t.sub(s); double n = Time.clamp(d.len(), Math.abs(l1 - l2) + .05, l1 + l2 - .02); d = d.unit();
        double a = (l1 * l1 - l2 * l2 + n * n) / (2 * n), h = Math.sqrt(Math.max(l1 * l1 - a * a, 0)); V3 p = pole.sub(d.mul(pole.dot(d))).unit();
        V3 e = s.add(d.mul(a)).add(p.mul(h)), w = s.add(d.mul(n)), b0 = e.sub(s).unit(), b1 = w.sub(e).unit(), r = b0.cross(p).unit();
        if (r.dot(right) < 0) r = r.mul(-1);                    // so the skin is never turned inside out
        return new Reach(M3.bone(b0, r), M3.bone(b1, r), M3.bone(b0.add(b1), r), w);
    }

    private void build(double t) {
        quads = new ArrayList<>(260); tex = atlas; texW = 64;
        double br = Math.sin(Time.TAU * 6 * t / Time.LOOP - .9), breath = br * .5 + .5, early = Math.min(t + .06, Time.LOOP), late = Math.max(t - .03, 0);
        double lean = Time.value(Beats.LEAN, t) + .010 * br, hunch = Time.value(Beats.HUNCH, t) - .016 * br, twist = Time.value(Beats.TWIST, t), shrug = Time.value(Beats.SHRUG, t) + .10 * br;
        double turn = Math.toRadians(Time.value(Beats.HEAD_TURN, early) + 1.2 * Time.wave(4, t, 0)), pitch = Time.value(Beats.HEAD_PITCH, early) - .014 * Math.sin(Time.TAU * 6 * t / Time.LOOP - 1.5), tilt = Time.value(Beats.HEAD_TILT, t) + .012 * Time.wave(3, t, 0);
        double yaw = Math.toRadians(-16); V3 f = new V3(Math.cos(yaw), 0, -Math.sin(yaw)); M3 root = new M3(f.cross(V3.UP), V3.UP, f);
        V3 hip = at(566, 848, 0);
        M3 low = root.mul(M3.ry(twist * .4)).mul(M3.rx(lean)), mid = root.mul(M3.ry(twist * .7)).mul(M3.rx(lean + hunch / 2)), high = root.mul(M3.ry(twist)).mul(M3.rx(lean + hunch));
        V3 waist = hip.add(low.b().mul(6)), neck = waist.add(high.b().mul(6 + breath * .18));
        for (int o = 0; o < 2; o++) {
            double g = o * .25; int v = 16 + 16 * o;
            V3[] b = ring(low, hip.sub(low.b().mul(g)), 8, 4, g, 1), m = ring(mid, waist, 8, 4, g, 1 / Math.cos(hunch / 2) * (1 + breath * .02)), p = ring(high, neck.add(high.b().mul(g)), 8, 4, g + breath * .06, 1);
            sides(p, m, 16, v, 8, 4, 0, 6, o | NO_BOTTOM); sides(m, b, 16, v, 8, 4, 6, 12, o | NO_TOP); cap(p, 16, v, 8, 4, true, o); cap(b, 16, v, 8, 4, false, o);
        }
        M3 head = root.mul(M3.ry(turn)).mul(M3.tilt(tilt)).mul(M3.rx(pitch));
        for (int o = 0; o < 2; o++) {
            double g = o * .5; V3[] p = ring(head, neck.add(head.b().mul(8 + g)), 8, 8, g, 1), b = ring(head, neck.sub(head.b().mul(g)), 8, 8, g, 1);
            sides(p, b, 32 * o, 0, 8, 8, 0, 8, o); cap(p, 32 * o, 0, 8, 8, true, o); cap(b, 32 * o, 0, 8, 8, false, o);
        }
        // hands: the right one holds the stick, the left one rests, props him up or holds his chin
        V3 hr = at(Beats.HAND_R, late, br * -1.2), hl; double chin = Time.value(Beats.CHIN, t); V3 poleL = new V3(-.5, -1, -.1);
        if (chin > 0) {
            V3 from = t < 17.1 ? at(722, 716, 0) : t > 21.6 ? at(724, 708, 0) : V3.ZERO;
            hl = V3.mix(from, neck.add(head.mul(-1.6, -1.3, 3.4)), chin); poleL = V3.mix(poleL, new V3(-.2, -1, .55), chin);
        } else hl = at(Beats.HAND_L, Math.max(t - .05, 0), -br);
        int aw = slim ? 3 : 4; V3 grip = hr;
        for (int side = 0; side < 2; side++) {
            double sx = side == 0 ? 1 : -1; V3 sh = neck.add(high.mul(sx * (4 + aw / 2.0), -2.2 + shrug, 0));
            Reach r = reach(sh, side == 0 ? hr : hl, 4, 5, root.mul(side == 0 ? new V3(.45, -1, -.35) : poleL), root.a()); if (side == 0) grip = r.end;
            for (int o = 0; o < 2; o++) limb(side == 0 ? 40 : 32 + 16 * o, side == 0 ? 16 + 16 * o : 48, aw, 12, 4, r.upper, sh, 2, 4, r.lower, r.mid, o, o * .25);
        }
        for (int side = 0; side < 2; side++) {
            double sx = side == 0 ? 1 : -1; V3 s = hip.add(root.mul(sx * 2, 1.6, 1.0));
            Reach r = reach(s, at(Time.track(side == 0 ? Beats.FOOT_R : Beats.FOOT_L, t)), 6, 5.9, root.mul(new V3(sx * .12, .55, 1)), root.a());
            for (int o = 0; o < 2; o++) limb(side == 0 ? 0 : 16 - 16 * o, side == 0 ? 16 + 16 * o : 48, 4, 12, 4, r.upper, s, 0, 6, r.lower, r.mid, o, o * .25);
        }
        double[] tp = Time.track(Beats.TIP, t); V3 tip = at(tp[0], tp[1] + 1.5 * Time.wave(5, t, 0), tp[2]), sd = tip.sub(grip).unit(); M3 sm = M3.bone(sd, new V3(0, 0, 1));
        V3[] s0 = ring(sm, grip.sub(sd.mul(2.6)), 1, 1, 0, 1), s1 = ring(sm, tip, 1, 1, 0, 1); sides(s0, s1, 0, 63, 1, 1, 0, 16, 0); cap(s0, 0, 64, 1, 1, true, 0); cap(s1, 0, 78, 1, 1, false, 0);
        if (cape != null) {                                     // hangs from the shoulders and stirs a little in the night air
            tex = cape; double sway = .10 + .035 * Time.wave(5, t, .2) + .02 * Time.wave(11, t, .6); M3 c0 = high.mul(M3.rx(sway * .5)), c1 = low.mul(M3.rx(sway * 1.6 + .06));
            V3 top = neck.add(high.mul(0, 0, -2.7)); V3[] a = ring(c0, top, 10, 1, 0, 1), m = ring(mid.mul(M3.rx(sway)), top.sub(c0.b().mul(7)), 10, 1, 0, 1), b = ring(c1, top.sub(c0.b().mul(7)).sub(c1.b().mul(6)), 10, 1, 0, 1);
            // a cape is worn back to front: its outside is the texture's front
            for (V3[] r : new V3[][]{a, m, b}) { V3 x = r[0]; r[0] = r[2]; r[2] = x; x = r[1]; r[1] = r[3]; r[3] = x; }
            sides(a, m, 0, 0, 10, 1, 0, 8, NO_BOTTOM); sides(m, b, 0, 0, 10, 1, 8, 16, NO_TOP); cap(a, 0, 0, 10, 1, true, 0); tex = atlas;
        }
    }
    private static V3 at(double[][] k, double t, double dy) { double[] p = Time.track(k, t); return at(p[0], p[1] + dy, p[2]); }

    // ---------------------------------------------------------------- light
    private static final V3 FIRE = at(945, 812, 11), LANTERN = at(275, 770, 5), MOON = new V3(.62, .72, -.45).unit();
    private static boolean hit(V3 o, V3 d, double mx, V3 a, V3 b, V3 c) {
        double e1x = b.x() - a.x(), e1y = b.y() - a.y(), e1z = b.z() - a.z(), e2x = c.x() - a.x(), e2y = c.y() - a.y(), e2z = c.z() - a.z();
        double px = d.y() * e2z - d.z() * e2y, py = d.z() * e2x - d.x() * e2z, pz = d.x() * e2y - d.y() * e2x, det = e1x * px + e1y * py + e1z * pz;
        if (Math.abs(det) < 1e-7) return false; double iv = 1 / det, tx = o.x() - a.x(), ty = o.y() - a.y(), tz = o.z() - a.z(), u = (tx * px + ty * py + tz * pz) * iv; if (u < 0 || u > 1) return false;
        double qx = ty * e1z - tz * e1y, qy = tz * e1x - tx * e1z, qz = tx * e1y - ty * e1x, v = (d.x() * qx + d.y() * qy + d.z() * qz) * iv; if (v < 0 || u + v > 1) return false;
        double k = (e2x * qx + e2y * qy + e2z * qz) * iv; return k > .05 && k < mx;
    }
    private boolean shaded(V3 p, V3 n, V3 d, double mx, Quad self) {
        V3 o = p.add(n.mul(.08));
        for (Quad q : quads) if (q != self && (q.flags & OUTER) == 0 && (hit(o, d, mx, q.c[0], q.c[1], q.c[2]) || hit(o, d, mx, q.c[0], q.c[2], q.c[3]))) return true;
        return false;
    }
    private static V3 on(V3[] c, double s, double t) { return c[0].mul((1 - s) * (1 - t)).add(c[1].mul(s * (1 - t))).add(c[2].mul(s * t)).add(c[3].mul((1 - s) * t)); }
    static float tone(double c) { c = Math.max(c, 0); return (float) Math.pow(Math.min(c / (1 + c * .35), 1), 1 / 2.2); }

    /** @param fire how brightly the fire burns, around 1 */
    void update(double t, double fire) {
        build(t); outN = 0; V3 eye = new V3(0, 0, D); double[] L = new double[3];
        for (Quad q : quads) {
            V3[] c = q.c; V3 n = c[1].sub(c[0]).cross(c[3].sub(c[0])).unit().add(c[2].sub(c[1]).cross(c[3].sub(c[2])).unit()).unit(), mid = on(c, .5, .5);
            int nu = (int) q.w, nv = (int) q.h; V3 el = c[0].add(c[3]).mul(.5).sub(mid).unit(), er = el.mul(-1), et = c[0].add(c[1]).mul(.5).sub(mid).unit(), eb = et.mul(-1);
            for (int j = 0; j < nv; j++) for (int i = 0; i < nu; i++) {
                int tu = (int) q.u + i, tv = (int) q.v + j; float[] a = q.tex[tv * q.texW + tu]; if (a == null || a[3] < .1f) continue; float[] gl = q.glow == null ? null : q.glow[tv * 64 + tu];
                V3 pc = on(c, (i + .5) / nu, (j + .5) / nv), N = n.dot(eye.sub(pc)) < 0 ? n.mul(-1) : n;
                boolean sf = shaded(pc, N, FIRE.sub(pc).unit(), 1e9, q), sm = shaded(pc, N, MOON, 1e9, q);
                for (int sj = 0; sj < SUB; sj++) for (int si = 0; si < SUB; si++) {
                    int bi = i * SUB + si, bj = j * SUB + sj, BU = nu * SUB, BV = nv * SUB; V3 p = on(c, (bi + .5) / BU, (bj + .5) / BV), ed = V3.ZERO;
                    if (nu > 1) { if (bi == 0) ed = ed.add(el); if (bi == BU - 1) ed = ed.add(er); }
                    if (nv > 1) { if (bj == 0 && (q.flags & NO_TOP) == 0) ed = ed.add(et); if (bj == BV - 1 && (q.flags & NO_BOTTOM) == 0) ed = ed.add(eb); }
                    boolean edge = ed != V3.ZERO; if (edge) ed = ed.unit();
                    double k = .5 + .5 * N.y(); L[0] = .075 * k + .080 * (1 - k); L[1] = .055 * k + .034 * (1 - k); L[2] = .18 * k + .052 * (1 - k);
                    light(L, p, N, ed, edge, FIRE, 15, 12 * fire, 3.5 * fire, .60 * fire, sf ? .2 : 1);
                    light(L, p, N, ed, edge, LANTERN, 9, 2.4, .95, .22, 1);
                    light(L, p, N, ed, edge, MOON, 0, .42, .38, 1.05, sm ? .4 : 1);
                    double fr = 1 - Math.abs(N.dot(eye.sub(p).unit())); fr = fr * fr * fr; float gr = grain[((tv * SUB + sj) % 160) * 128 + (tu * SUB + si) % 128];
                    float r = tone(a[0] * L[0] * gr + .012 * fr + (gl == null ? 0 : gl[0])), g = tone(a[1] * L[1] * gr + .010 * fr + (gl == null ? 0 : gl[1])), b = tone(a[2] * L[2] * gr + .035 * fr + (gl == null ? 0 : gl[2]));
                    put(c, (double) bi / BU, (double) bj / BV, r, g, b); put(c, (double) bi / BU, (bj + 1.0) / BV, r, g, b); put(c, (bi + 1.0) / BU, (bj + 1.0) / BV, r, g, b); put(c, (bi + 1.0) / BU, (double) bj / BV, r, g, b);
                }
            }
        }
    }
    private static void light(double[] L, V3 p, V3 n, V3 edge, boolean isEdge, V3 at, double fall, double r, double g, double b, double shade) {
        V3 d = at; double k = 1; if (fall > 0) { d = at.sub(p); double m = d.len(); d = d.mul(1 / m); k = 1 / (1 + m * m / (fall * fall)); }
        double w = 0;
        if (isEdge) { double q = edge.dot(d); if (q > .25) w += (q - .25) * (fall == 0 ? .30 : .42) * k; }
        double l = (n.dot(d) + .25) / 1.25; if (l > 0) w += l * l * shade * k;
        L[0] += r * w; L[1] += g * w; L[2] += b * w;
    }
    private void put(V3[] c, double s, double t, float r, float g, float b) {
        if (outN + 6 > out.length) out = java.util.Arrays.copyOf(out, out.length * 2);
        V3 p = on(c, s, t); double k = F / (D - p.z());
        out[outN++] = (float) (CX + p.x() * k); out[outN++] = (float) (CY - p.y() * k); out[outN++] = (float) p.z(); out[outN++] = r; out[outN++] = g; out[outN++] = b;
    }
}
