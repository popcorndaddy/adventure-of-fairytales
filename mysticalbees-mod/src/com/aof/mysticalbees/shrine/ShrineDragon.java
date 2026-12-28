package com.aof.mysticalbees.shrine;

import com.aof.mysticalbees.shrine.ShrineScenes.Bolt;
import com.aof.mysticalbees.shrine.ShrineScenes.Cube;
import com.aof.mysticalbees.shrine.ShrineScenes.Emit;
import com.aof.mysticalbees.shrine.ShrineScenes.Plane;
import com.aof.mysticalbees.shrine.ShrineScenes.Prim;

import java.util.List;
import java.util.Random;

import static com.aof.mysticalbees.shrine.ShrineRules.ease;
import static com.aof.mysticalbees.shrine.ShrineScenes.CX;
import static com.aof.mysticalbees.shrine.ShrineScenes.CZ;
import static com.aof.mysticalbees.shrine.ShrineScenes.JAR;
import static com.aof.mysticalbees.shrine.ShrineScenes.WHITE;
import static com.aof.mysticalbees.shrine.ShrineScenes.hash;
import static com.aof.mysticalbees.shrine.ShrineScenes.mix;
import static com.aof.mysticalbees.shrine.ShrineScenes.pulse;

/**
 * The Dragon ritual (rework batch 6; owner, 27 Dec: one shared scene, "ok this is good", recoloured per dragon with its
 * own breath). The same eight seconds for all seven Dragon Bees, in each dragon's scales and breath:
 *
 * <pre>
 *   0-30   anticipation  the sky darkens; the caged bee's spirit begins to rise out of the jar
 *  30-64   the pass      a dragon of the bee's kind flies over high up, its shadow sweeping the floor, wings beating slowly
 *  64-100  the return    it banks round behind the shrine and comes back, braking with big wing beats, to hover over it
 *  70-100                meanwhile the spirit grows dragon horns (bone), overshooting a little as each one sets
 * 100-118  the rear      the dragon rears, neck drawn back, its mouth glowing; the spirit turns to face it
 * 118-130  the breath    it lunges and breathes on the shrine (fire, frost, lightning, sand, starfire, thorns or shadow);
 *                        at 124 the breath strikes, the spirit flares and dives into the jar, and the cage changes
 * 130-160  settle        two hard wing beats, it climbs away and dissolves into motes of its colour; the sky clears
 * </pre>
 *
 * Shapes only, like ShrineScenes: boxes and panels with block textures (our dragon scale and wing textures, vanilla's bone,
 * fire, ice, sand, vines), nothing touching the world. The wings are six segments each, every one a little behind the one
 * before (follow-through), with the wing beat's speed and size changing smoothly with what the dragon is doing.
 */
public final class ShrineDragon {
    private ShrineDragon() {}

    public static boolean is(String key) { return key.endsWith("_dragon"); }
    static String kind(String key) { return key.substring(0, key.length() - "_dragon".length()); }

    /** Each dragon's glow, as the crystals, circle and beams show it (from its bee's breath colours). */
    public static int colour(String kind) {
        return switch (kind) {
            case "fire" -> 0xFF6A2A; case "ice" -> 0x9EDCFF; case "lightning" -> 0xB088EE; case "dune" -> 0xE8C070;
            case "astral" -> 0xC8B8FF; case "thorn" -> 0xA9C84C; case "umbral" -> 0x8C7CC8; default -> WHITE;
        };
    }

    // ---------------------------------------------------------------- where the dragon is
    static final double HOVER_X = CX, HOVER_Y = 8.6, HOVER_Z = CZ - 5.5;
    static final double[] PASS_FROM = {-24, 12, -8}, PASS_TO = {26, 12, 8};
    static final double PASS_START = 30, PASS_END = 64, RETURN_END = 100, LEAVE = 132;

    /** The dragon at tick t: {x, y, z, heading in degrees (0 faces +z), alpha}. */
    static double[] pose(double t) {
        double x, y, z, dx, dz;
        if (t < PASS_END) {   // the pass, a touch faster through the middle
            double v = Math.max(0, (t - PASS_START) / (PASS_END - PASS_START)), u = 0.5 * v + 0.5 * ease(v, 0, 1);
            x = PASS_FROM[0] + (PASS_TO[0] - PASS_FROM[0]) * u; y = PASS_FROM[1]; z = PASS_FROM[2] + (PASS_TO[2] - PASS_FROM[2]) * u;
            dx = PASS_TO[0] - PASS_FROM[0]; dz = PASS_TO[2] - PASS_FROM[2];
        } else if (t < RETURN_END) {   // out, round behind the shrine and back, slowing to a hover (eased out)
            double v = (t - PASS_END) / (RETURN_END - PASS_END), u = 1 - (1 - v) * (1 - v);
            double[] b0 = PASS_TO, b1 = {30.3, 12.3, 9.4}, b2 = {HOVER_X, 10.5, HOVER_Z - 10}, b3 = {HOVER_X, HOVER_Y, HOVER_Z};
            double a = (1 - u) * (1 - u) * (1 - u), b = 3 * (1 - u) * (1 - u) * u, c = 3 * (1 - u) * u * u, d = u * u * u;
            x = a * b0[0] + b * b1[0] + c * b2[0] + d * b3[0];
            y = a * b0[1] + b * b1[1] + c * b2[1] + d * b3[1];
            z = a * b0[2] + b * b1[2] + c * b2[2] + d * b3[2];
            dx = 3 * (1 - u) * (1 - u) * (b1[0] - b0[0]) + 6 * (1 - u) * u * (b2[0] - b1[0]) + 3 * u * u * (b3[0] - b2[0]);
            dz = 3 * (1 - u) * (1 - u) * (b1[2] - b0[2]) + 6 * (1 - u) * u * (b2[2] - b1[2]) + 3 * u * u * (b3[2] - b2[2]);
            if (Math.abs(dx) + Math.abs(dz) < 1e-6) { dx = 0; dz = 1; }
        } else {   // hovering, bobbing with its wing beats; then a dip (anticipation) and up and away, turning round
            double bob = 0.18 * Math.sin(phase(t) - 0.6) * (1 - ease(t, LEAVE, LEAVE + 6));
            double lunge = 0.9 * ease(t, 117, 121) * (1 - ease(t, 126, 134));   // forward into the breath, then back
            double dip = -0.45 * Math.sin(Math.PI * ease(t, LEAVE, LEAVE + 6));
            x = HOVER_X;
            y = HOVER_Y + bob + dip + 12 * ease(t, LEAVE + 3, ShrineRules.LENGTH) - 0.5 * lunge;
            z = HOVER_Z + lunge - 15 * ease(t, LEAVE + 6, ShrineRules.LENGTH);
            double turn = Math.toRadians(180 * ease(t, LEAVE + 2, LEAVE + 18));
            dx = Math.sin(turn) * 0.001; dz = Math.cos(turn);   // turns to face -z as it leaves
        }
        double heading = Math.toDegrees(Math.atan2(-dx, dz));
        double alpha = ease(t, PASS_START, PASS_START + 10) * (1 - ease(t, 140, 156));
        return new double[]{x, y, z, heading, alpha};
    }

    /** How fast the wings beat (radians a tick) and how far (radians): slow over the pass, hard while braking and leaving. */
    static double beatSpeed(double t) {
        double w = 2 * Math.PI / 20;
        w += (2 * Math.PI / 18 - w) * ease(t, 60, 70);
        w += (2 * Math.PI / 10 - w) * ease(t, 86, 92) * (1 - ease(t, 98, 104));
        w += (2 * Math.PI / 14 - 2 * Math.PI / 18) * ease(t, 98, 104);
        w += (2 * Math.PI / 11 - 2 * Math.PI / 14) * ease(t, LEAVE - 2, LEAVE + 4);
        return w;
    }

    static double beatSize(double t) {
        double a = 0.5 + 0.1 * ease(t, 60, 70) + 0.4 * ease(t, 86, 92) * (1 - ease(t, 98, 104)) + 0.2 * ease(t, 98, 104)
                + 0.3 * ease(t, LEAVE - 2, LEAVE + 4);
        return a * (1 - 0.35 * ease(t, 112, 118) * (1 - ease(t, 126, 130)));   // held wide and still while it breathes
    }

    /** The wing beat's phase: the sum of its speed, so a change of speed never makes the wings jump. */
    static double phase(double t) {
        double p = 0;
        int whole = (int) Math.floor(t);
        for (int k = 0; k < whole; k++) p += beatSpeed(k + 0.5);
        return p + beatSpeed(whole + 0.5) * (t - whole);
    }

    /** True on the tick a downstroke begins (for the flap sounds and the gusts on the floor). */
    public static boolean downstroke(int t) {
        if (t < PASS_START || t > 150) return false;
        return Math.sin(phase(t)) > 0.95 && Math.sin(phase(t - 1)) <= 0.95 && Math.cos(phase(t)) < 0;
    }

    /** How far the neck is drawn back (0 to 1) and how wide the jaw is open (0 to 1). */
    static double rear(double t) { return ease(t, 100, 114) * (1 - ease(t, 117, 121)); }
    static double jaw(double t) { return ease(t, 116, 120) * (1 - ease(t, 128, 136)); }
    static double charge(double t) { return ease(t, 100, 117) * (1 - ease(t, 121, 124)); }

    // ---------------------------------------------------------------- local to world
    /** A place on the dragon (lx to its right, ly up, lz forward) in shrine coordinates. */
    static double[] at(double[] o, double lx, double ly, double lz) {
        double h = Math.toRadians(o[3]), c = Math.cos(h), s = Math.sin(h);
        return new double[]{o[0] + lx * c - lz * s, o[1] + ly, o[2] + lx * s + lz * c};
    }

    static void box(List<Prim> out, String front, String side, String top, double[] o, double lx, double ly, double lz,
                    double sx, double sy, double sz, double yawOff, double a, int tint) {
        if (a < 0.01) return;
        double[] p = at(o, lx, ly, lz);
        out.add(new Cube(front, side, top, p[0], p[1], p[2], sx, sy, sz, o[3] + yawOff, a, true, tint));
    }

    /** The head's front: where the breath comes from (the same skeleton the dragon is drawn from, drawing nothing). */
    static double[] mouth(double t) { return skeleton(null, "", t, pose(t)); }

    // ---------------------------------------------------------------- the scene
    static void scene(List<Prim> out, String key, double t) {
        String k = kind(key);
        spirit(out, k, t);
        double[] o = pose(t);
        if (o[4] > 0.01) {
            dragon(out, k, t, o);
            shadow(out, o, t);
        }
        breath(out, k, t);
    }

    static String scales(String k) { return "mysticalbees:block/" + k + "_dragon_scales"; }
    static String wing(String k) { return "mysticalbees:block/" + k + "_dragon_wing"; }
    static final String BONE = "minecraft:block/bone_block_side", BONE_TOP = "minecraft:block/bone_block_top";

    static void dragon(List<Prim> out, String k, double t, double[] o) { skeleton(out, k, t, o); }

    // ---------------------------------------------------------------- the dragon's skeleton
    // Places are in the dragon's own frame (x to its right, y up, z forward) about the middle of its body; the whole frame
    // turns to its heading and tilts with its climb (pitch). Every part is a box laid along a bone from one joint to the
    // next, so the neck and tail curve smoothly and the jaw hinges, rather than stepping like stairs.

    /** How far its nose is tilted up, in radians, from how fast it is climbing or sinking (a little, never past 25 degrees). */
    static double pitch(double t) {
        double[] a = pose(t - 0.5), b = pose(t + 0.5);
        double run = Math.hypot(b[0] - a[0], b[2] - a[2]), rise = b[1] - a[1];
        return Math.max(-0.44, Math.min(0.44, Math.atan2(rise, Math.max(run, 0.25)) * 0.8));
    }

    /** One frame: the dragon's place, heading and pitch. */
    record Frame(double[] o, double ch, double sh, double cp, double sp) {
        static Frame of(double[] o, double pitch) {
            double h = Math.toRadians(o[3]);
            return new Frame(o, Math.cos(h), Math.sin(h), Math.cos(pitch), Math.sin(pitch));
        }
        /** A direction in the dragon's frame, in the shrine's. */
        double[] dir(double x, double y, double z) {
            double y2 = y * cp + z * sp, z2 = -y * sp + z * cp;   // nose up for a positive pitch
            return new double[]{x * ch - z2 * sh, y2, x * sh + z2 * ch};
        }
        double[] point(double[] l) {
            double[] d = dir(l[0], l[1], l[2]);
            return new double[]{o[0] + d[0], o[1] + d[1], o[2] + d[2]};
        }
    }

    static double[] v(double x, double y, double z) { return new double[]{x, y, z}; }
    static double[] add(double[] a, double[] b) { return v(a[0] + b[0], a[1] + b[1], a[2] + b[2]); }
    static double[] sub(double[] a, double[] b) { return v(a[0] - b[0], a[1] - b[1], a[2] - b[2]); }
    static double[] mul(double[] a, double k) { return v(a[0] * k, a[1] * k, a[2] * k); }
    static double norm(double[] a) { return Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]); }
    static double[] unit(double[] a) { double n = norm(a); return n < 1e-9 ? v(0, 0, 1) : mul(a, 1 / n); }
    static double[] cross(double[] a, double[] b) { return v(a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]); }
    /** A direction in the dragon's frame from a pitch (up from forward) and a yaw (to its right), in radians. */
    static double[] aim(double up, double right) { return v(Math.sin(right) * Math.cos(up), Math.sin(up), Math.cos(right) * Math.cos(up)); }

    /** A bone from a to b (dragon's frame), w wide and h deep, as a turned box in the shrine's frame. */
    static void bone(List<Prim> out, Frame f, String side, String top, double[] a, double[] b, double w, double h, double alpha, int tint) {
        if (out == null || alpha < 0.01) return;
        double[] d = sub(b, a);
        double[] fw = unit(d);
        double[] right = cross(fw, v(0, 1, 0));
        if (norm(right) < 0.05) right = v(1, 0, 0);
        right = unit(right);
        if (right[0] < 0 && Math.abs(fw[1]) < 0.99) right = mul(right, -1);
        double[] up = unit(cross(right, fw));
        double[] c = f.point(mul(add(a, b), 0.5));
        out.add(new ShrineScenes.Shape(side, top, c, f.dir(right[0] * w / 2, right[1] * w / 2, right[2] * w / 2),
                f.dir(up[0] * h / 2, up[1] * h / 2, up[2] * h / 2), f.dir(d[0] / 2, d[1] / 2, d[2] / 2), alpha, true, tint));
    }

    /** A triangle of wing skin between three joints (dragon's frame). */
    static void skin(List<Prim> out, Frame f, String tex, double[] a, double[] b, double[] c, double alpha) {
        if (out == null || alpha < 0.01) return;
        double[] p = f.point(a), q = f.point(b), r = f.point(c);
        out.add(new ShrineScenes.Quad(tex, new double[]{p[0], p[1], p[2], q[0], q[1], q[2], r[0], r[1], r[2], r[0], r[1], r[2]}, alpha, true, WHITE));
    }

    /**
     * Builds the dragon for tick t into {@code out} (or nothing, when out is null) and gives its mouth, in the shrine's
     * frame. The neck curves up from the chest in four bones; it rears back before the breath, then the head turns to aim
     * at the jar as it lunges. The tail swings a beat behind the wings. Each wing is an arm and three fingers of bone with
     * skin between them and the flank; the outer bones lag the inner ones and swing further (follow-through).
     */
    static double[] skeleton(List<Prim> out, String k, double t, double[] o) {
        Frame f = Frame.of(o, pitch(t));
        double alpha = o[4] > 0.995 ? 1 : o[4];
        String sc = scales(k), wg = wing(k);
        int glowCol = colour(k);
        double ph = phase(t), r = rear(t), lunge = ease(t, 116, 121) * (1 - ease(t, 127, 134)), j = jaw(t);
        double swayT = Math.sin(t * 0.09);
        // the body: haunches, belly and a deep chest
        double[] hip = v(0, 0, -1.15), mid = v(0, 0.05, 0.1), chest = v(0, 0.2, 1.25);
        bone(out, f, sc, sc, hip, mid, 1.4, 1.15, alpha, WHITE);
        bone(out, f, sc, sc, mid, chest, 1.55, 1.35, alpha, WHITE);
        bone(out, f, sc, sc, v(0, -0.05, -1.7), hip, 1.15, 0.95, alpha, WHITE);
        // the neck
        // the neck: it starts inside the chest and each bone runs a little past its joints, so it stays joined to the
        // body and to itself however far it rears or bends
        double[] p = v(0, 0.48, 1.2);
        double up = Math.toRadians(30 + 32 * r - 22 * lunge), right = 0.06 * Math.sin(ph * 0.5) * (1 - r);
        double[] neckEnd = p;
        bone(out, f, sc, sc, v(0, 0.3, 0.75), add(p, mul(aim(up, right), 0.2)), 1.0, 1.0, alpha, WHITE);   // the neck's root in the chest
        for (int i = 0; i < 4; i++) {
            double[] d = aim(up, right), q = add(p, mul(d, i == 0 ? 0.7 : 0.62));
            double w = 0.9 - 0.07 * i;
            bone(out, f, sc, sc, sub(p, mul(d, i == 0 ? 0.3 : 0.16)), add(q, mul(d, 0.12)), w, w * 0.95, alpha, WHITE);
            double[] m = mul(add(p, q), 0.5);   // a small spine on each joint of the neck
            if (i < 3) bone(out, f, BONE, BONE_TOP, add(m, v(0, w * 0.42, 0)), add(m, v(0, w * 0.42 + 0.18, -0.08)), 0.1, 0.1, alpha, WHITE);
            p = q; neckEnd = q;
            up += Math.toRadians(10 + 8 * r - 12 * lunge);
        }
        // the head: level as it flies, tipped back as it rears, then aimed at the jar as it breathes
        double headUp = Math.toRadians(-8 + 20 * r);
        double[] tgtLocal = local(f, TARGET);
        double[] toT = sub(tgtLocal, neckEnd);
        double aimUp = Math.atan2(toT[1], Math.hypot(toT[0], toT[2])), aimRight = Math.atan2(toT[0], toT[2]);
        double hu = headUp + (aimUp - headUp) * lunge, hr = right + (aimRight - right) * lunge;
        double[] hd = aim(hu, hr);
        double[] skull = add(neckEnd, mul(hd, 0.95));
        bone(out, f, sc, sc, sub(neckEnd, mul(hd, 0.15)), skull, 0.9, 0.72, alpha, WHITE);
        double[] hup = unit(cross(cross(hd, v(0, 1, 0)), hd));   // the head's own up
        if (hup[1] < 0) hup = mul(hup, -1);
        double[] snoutA = add(skull, mul(hup, 0.08)), snoutB = add(snoutA, mul(hd, 0.7));
        bone(out, f, sc, sc, snoutA, snoutB, 0.62, 0.42, alpha, WHITE);
        double ja = Math.toRadians(34 * j);   // the jaw swings down from its hinge under the skull
        double[] jd = unit(sub(mul(hd, Math.cos(ja)), mul(hup, Math.sin(ja))));
        double[] hinge = add(sub(skull, mul(hup, 0.26)), mul(hd, -0.1));
        bone(out, f, sc, sc, hinge, add(hinge, mul(jd, 0.78)), 0.56, 0.17, alpha, WHITE);
        double[] hrt = unit(cross(hd, hup));   // the head's own right
        for (int side = -1; side <= 1; side += 2) {
            // two horns, swept back and up from the back of the skull; the tip sits on the root
            double[] root = add(add(sub(skull, mul(hd, 0.7)), mul(hup, 0.32)), mul(hrt, side * 0.27));
            double[] back = unit(add(mul(hd, -1), mul(hup, 0.45)));
            double[] mid2 = add(root, mul(add(back, mul(hrt, side * 0.15)), 0.48));
            double[] tip = add(mid2, mul(unit(add(mul(hd, -1), mul(hup, 0.15))), 0.36));
            bone(out, f, BONE, BONE_TOP, root, mid2, 0.17, 0.17, alpha, WHITE);
            bone(out, f, BONE, BONE_TOP, mid2, tip, 0.11, 0.11, alpha, WHITE);
            double[] eye = add(add(sub(skull, mul(hd, 0.18)), mul(hup, 0.12)), mul(hrt, side * 0.44));
            bone(out, f, "minecraft:block/white_concrete", "minecraft:block/white_concrete", eye, add(eye, mul(hd, 0.14)), 0.05, 0.09, alpha, glowCol);
        }
        double[] mouth = add(snoutB, mul(hup, -0.12));
        double ch = charge(t);   // the breath gathering in its mouth
        if (ch > 0.02) {
            double s = 0.12 + 0.3 * ch + 0.04 * Math.sin(t * 1.7);
            bone(out, f, "minecraft:block/white_concrete", "minecraft:block/white_concrete", sub(mouth, mul(hd, s / 2)), add(mouth, mul(hd, s / 2)), s, s, alpha * (0.5 + 0.4 * ch), glowCol);
        }
        // spines down the back
        for (int i = 0; i < 4; i++) {
            double[] at = v(0, 0.7 - 0.03 * i, 1.0 - 0.7 * i);
            bone(out, f, BONE, BONE_TOP, at, add(at, v(0, 0.24, -0.12)), 0.12, 0.16, alpha, WHITE);
        }
        // the tail: seven bones tapering back, swinging a beat behind the wings
        p = v(0, 0, -1.7);
        double tu = Math.toRadians(-4), tr = 0;
        for (int i = 0; i < 7; i++) {
            tu += Math.toRadians(-3 + 6 * Math.sin(ph - 0.55 * i) * (i + 1) / 7.0);
            tr = Math.toRadians(9 * Math.sin(ph * 0.5 - 0.6 * i) * (i + 1) / 7.0 + 4 * swayT);
            double[] d = aim(tu, tr + Math.PI), q = add(p, mul(d, 0.78));
            double w = 0.95 - 0.1 * i;
            bone(out, f, sc, sc, sub(p, mul(d, 0.12)), add(q, mul(d, 0.1)), w, w * 0.9, alpha, WHITE);   // overlapping its joints
            p = q;
        }
        double[] tback = aim(tu, tr + Math.PI), tside = unit(cross(tback, v(0, 1, 0)));   // the tail's spade, a flat diamond
        if (out != null && alpha > 0.01) {
            double[] a1 = p, b1 = add(add(p, mul(tback, 0.45)), mul(tside, 0.4)), c1 = add(p, mul(tback, 0.95)), d1 = add(add(p, mul(tback, 0.45)), mul(tside, -0.4));
            skin(out, f, wg, a1, b1, c1, alpha); skin(out, f, wg, a1, c1, d1, alpha);
        }
        // legs: tucked back along the belly in flight, hanging forward as it hovers
        double hang = ease(t, 88, 100) * (1 - ease(t, LEAVE, LEAVE + 8));
        for (int side = -1; side <= 1; side += 2) for (int fr = 0; fr < 2; fr++) {
            double[] hipJ = fr == 0 ? v(side * 0.62, -0.2, 0.95) : v(side * 0.64, -0.25, -0.9);
            double upA = Math.toRadians(-150 + 70 * hang), knee = Math.toRadians(fr == 0 ? 60 : -70) * (1 - 0.5 * hang);
            double[] kneeP = add(hipJ, mul(aim(upA, 0), 0.62));
            double[] footP = add(kneeP, mul(aim(upA + knee, 0), 0.55));
            bone(out, f, sc, sc, hipJ, kneeP, 0.36, 0.38, alpha, WHITE);
            bone(out, f, sc, sc, kneeP, footP, 0.26, 0.26, alpha, WHITE);
        }
        // the wings
        double size = beatSize(t);
        for (int side = -1; side <= 1; side += 2) {
            double a1 = size * Math.sin(ph) + 0.1, a2 = 1.2 * size * Math.sin(ph - 0.35) + 0.05, a3 = 1.35 * size * Math.sin(ph - 0.7);
            double[] sh = v(side * 0.7, 0.7, 0.85);
            double[] el = add(sh, v(side * 1.5 * Math.cos(a1), 1.5 * Math.sin(a1), -0.3));
            double[] wr = add(el, v(side * 1.7 * Math.cos(a2), 1.7 * Math.sin(a2), 0.25));
            double[][] tips = new double[3][];
            double[][] fing = {{2.1, -0.9}, {1.7, -2.0}, {1.0, -2.7}};
            for (int i = 0; i < 3; i++) tips[i] = add(wr, v(side * fing[i][0] * Math.cos(a3), fing[i][0] * Math.sin(a3), fing[i][1]));
            double[] flank1 = v(side * 0.62, 0.55, -0.5), flank2 = v(side * 0.55, 0.4, -1.6);
            // the skin first (behind the bones), fanned from the wrist and the elbow
            skin(out, f, wg, wr, tips[0], tips[1], alpha);
            skin(out, f, wg, wr, tips[1], tips[2], alpha);
            skin(out, f, wg, wr, tips[2], flank2, alpha);
            skin(out, f, wg, wr, flank2, el, alpha);
            skin(out, f, wg, el, flank2, flank1, alpha);
            skin(out, f, wg, el, flank1, sh, alpha);
            bone(out, f, sc, sc, sh, el, 0.24, 0.24, alpha, WHITE);
            bone(out, f, sc, sc, el, wr, 0.19, 0.19, alpha, WHITE);
            for (double[] tip : tips) bone(out, f, sc, sc, wr, tip, 0.1, 0.1, alpha, WHITE);
            bone(out, f, BONE, BONE_TOP, wr, add(wr, v(side * 0.12, 0.28, 0.12)), 0.08, 0.08, alpha, WHITE);   // the wrist's claw
        }
        return f.point(mouth);
    }

    /** A point in the shrine's frame, in the dragon's own (the jar, for its aim). */
    static double[] local(Frame f, double[] w) {
        double[] d = sub(w, f.o());
        double x = d[0] * f.ch() + d[2] * f.sh(), z2 = -d[0] * f.sh() + d[2] * f.ch(), y2 = d[1];
        return v(x, y2 * f.cp() - z2 * f.sp(), y2 * f.sp() + z2 * f.cp());
    }

    /** Its shadow on the shrine's floor while it is high over it: its body and wings, in half-block tiles on the floor and
     *  its steps only (the ground round a shrine is rarely flat), dark and soft. */
    static void shadow(List<Prim> out, double[] o, double t) {
        double near = Math.max(0, 1 - Math.hypot(o[0] - CX, o[2] - CZ) / 16);
        double a = 0.4 * o[4] * near * (1 - ease(t, 100, 112) * 0.4);   // softer once it hovers higher over the light
        if (a < 0.01) return;
        String black = "minecraft:block/black_concrete";
        double h = Math.toRadians(o[3]), c = Math.cos(h), sn = Math.sin(h);
        double span = 4.4 + 1.2 * Math.cos(phase(t));
        for (double x = -4.25; x <= 5.26; x += 0.5) for (double z = -4.25; z <= 5.26; z += 0.5) {
            double dx = x - o[0], dz = z - o[2];
            double lx = dx * c + dz * sn, lz = -dx * sn + dz * c;   // into the dragon's own frame
            boolean body = Math.abs(lx) < 0.7 && lz > -6.8 && lz < 3.4;
            boolean wings = Math.abs(lx) < span && lz > -0.9 + 0.12 * Math.abs(lx) && lz < 1.2 - 0.05 * Math.abs(lx);
            if (body || wings) out.add(new Cube(black, black, black, x, 0.02, z, 0.5, 0.01, 0.5, 0, a, false, WHITE));
        }
    }

    // ---------------------------------------------------------------- the spirit that grows horns
    static void spirit(List<Prim> out, String k, double t) {
        double rise = ease(t, 20, 60);
        if (rise <= 0 || t >= 130) return;
        double dive = ease(t, 124, 130), flare = pulse(t, 124, 6);
        double s = (0.6 + 0.4 * rise + 0.35 * flare) * (1 - dive);
        if (s < 0.02) return;
        double x = JAR[0], z = JAR[2], y = JAR[1] + 0.2 + 1.5 * rise + 0.08 * Math.sin(t * 0.21) - 1.6 * dive;
        double turning = 30 + 2.2 * Math.min(t, 80);   // slow turns as it rises, then round to face the dragon (to -z)
        double yaw = turning + (360 - turning) * ease(t, 80, 100);
        double a = 0.65 * rise * (1 - dive) + 0.3 * flare;
        int tint = mix(WHITE, colour(k), ease(t, 100, 122));
        String face = "mysticalbees:block/shrine_bee_spirit_front", bee = "mysticalbees:block/shrine_bee_spirit_side",
                glass = "minecraft:block/white_stained_glass";
        out.add(new Cube(face, bee, bee, x, y, z, 0.55 * s, 0.5 * s, 0.8 * s, yaw, a, true, tint));
        double flap = 0.06 * s * Math.sin(t * 1.9);
        for (int side = -1; side <= 1; side += 2) {
            double h = Math.toRadians(yaw), c = Math.cos(h), sn = Math.sin(h);
            double lx = side * 0.32 * s, lz = 0.08 * s;   // just behind the middle (its front faces -z)
            out.add(new Cube(glass, glass, glass, x + lx * c - lz * sn, y + 0.5 * s + flap, z + lx * sn + lz * c, 0.45 * s, 0.03, 0.32 * s,
                    yaw + side * (18 + 10 * Math.sin(t * 1.9)), a * 0.7, true, tint));
        }
        // the horns, bone: each grows in, overshoots a little and settles (70 to 100)
        for (int h = 0; h < 2; h++) {
            double g = ease(t, 70 + 10 * h, 84 + 10 * h), over = 1 + 0.15 * Math.sin(Math.PI * ease(t, 84 + 10 * h, 96 + 10 * h));
            double size = g * over;
            if (size < 0.02) continue;
            for (int side = -1; side <= 1; side += 2) {
                double hh = Math.toRadians(yaw), c = Math.cos(hh), sn = Math.sin(hh);
                // the root sits on the head's top; the tip stands on the root's back half, so the two read as one horn
                double lx = side * 0.17 * s, lz = -(h == 0 ? 0.26 : 0.17) * s, ly = (h == 0 ? 0.5 : 0.67) * s;
                out.add(new Cube(BONE, BONE, BONE_TOP, x + lx * c - lz * sn, y + ly, z + lx * sn + lz * c,
                        (h == 0 ? 0.15 : 0.11) * s * size, (h == 0 ? 0.18 : 0.2) * s * size, (h == 0 ? 0.24 : 0.13) * s * size, yaw + side * 10, Math.min(1, a + 0.2), true, WHITE));
            }
        }
    }

    // ---------------------------------------------------------------- the breath
    static final double[] TARGET = {JAR[0], JAR[1] + 0.3, JAR[2]};

    static void breath(List<Prim> out, String k, double t) {
        if (t < 117 || t > 132) return;
        double[] m = mouth(t);
        double reach = ease(t, 118, 121), fade = 1 - ease(t, 126, 131);
        if (reach <= 0 || fade <= 0) return;
        int n = 14;
        int c = colour(k);
        if (k.equals("lightning")) {   // breathed lightning: three jagged bolts, a new shape every two ticks
            for (int b = 0; b < 3; b++) {
                double[] end = {TARGET[0] + (b - 1) * 0.6, TARGET[1], TARGET[2] + (b - 1) * 0.3};
                double[] to = {m[0] + (end[0] - m[0]) * reach, m[1] + (end[1] - m[1]) * reach, m[2] + (end[2] - m[2]) * reach};
                out.add(ShrineScenes.bolt(m, to, (int) (t / 2) * 7 + b, 0.07 + 0.05 * (b == 1 ? 1 : 0), c, fade * 0.95, 0.5));
            }
            return;
        }
        for (int i = 0; i < n; i++) {
            double f = (i + 0.5) / n;
            if (f > reach) break;
            double x = m[0] + (TARGET[0] - m[0]) * f, y = m[1] + (TARGET[1] - m[1]) * f, z = m[2] + (TARGET[2] - m[2]) * f;
            double w = 0.3 + 1.1 * f, jit = hash(i, (int) t) - 0.5, spin = t * 23 + i * 41;
            double a = fade * (0.85 - 0.25 * f);
            switch (k) {
                case "fire" -> {
                    out.add(new Plane("minecraft:block/fire_0", x, y - w * 0.6, z, w, w * 1.2, spin, a, true, WHITE));
                    out.add(new Plane("minecraft:block/fire_1", x, y - w * 0.6, z, w, w * 1.2, spin + 90, a, true, WHITE));
                }
                case "ice" -> {
                    out.add(new Plane("minecraft:block/powder_snow", x, y - w * 0.5, z, w, w, spin, a * 0.6, true, WHITE));
                    out.add(new Cube("minecraft:block/packed_ice", "minecraft:block/packed_ice", "minecraft:block/packed_ice",
                            x + jit * w * 0.6, y - 0.1, z - jit * w * 0.4, 0.22 * w, 0.3 * w, 0.22 * w, spin, a, true, WHITE));
                }
                case "dune" -> {   // a blast of sand: grains and a dusty plume
                    out.add(new Plane("minecraft:block/sand", x, y - w * 0.5, z, w, w, spin, a * 0.55, true, WHITE));
                    for (int g = 0; g < 2; g++) out.add(new Cube("minecraft:block/sand", "minecraft:block/sand", "minecraft:block/sand",
                            x + (hash(i, g + (int) t * 3) - 0.5) * w, y - 0.1 + (hash(g, i + (int) t) - 0.5) * w * 0.6, z + (hash(g + 5, i) - 0.5) * w,
                            0.12, 0.12, 0.12, spin * 0.5, a, true, WHITE));
                }
                case "astral" -> {   // starfire: pale flame with sparks of amethyst light
                    out.add(new Plane("mysticalbees:block/starfire_0", x, y - w * 0.6, z, w, w * 1.2, spin, a, true, WHITE));
                    out.add(new Plane("mysticalbees:block/starfire_1", x, y - w * 0.6, z, w, w * 1.2, spin + 90, a, true, WHITE));
                    out.add(new Cube("minecraft:block/amethyst_block", "minecraft:block/amethyst_block", "minecraft:block/amethyst_block",
                            x + jit * w, y, z - jit * w, 0.1, 0.1, 0.1, spin, a, true, WHITE));
                }
                case "thorn" -> {   // a lash of thorned vines
                    out.add(new Plane("minecraft:block/sweet_berry_bush_stage2", x, y - w * 0.5, z, w * 0.9, w, spin, a, true, WHITE));
                    out.add(new Plane("minecraft:block/vine", x, y - w * 0.5, z, w, w, spin + 90, a, true, 0x48B518));
                }
                default -> {   // umbral: shadow flame, dark, with a sculk glow at its heart
                    out.add(new Plane("mysticalbees:block/shadowfire_0", x, y - w * 0.6, z, w, w * 1.2, spin, a, true, WHITE));
                    out.add(new Plane("mysticalbees:block/shadowfire_1", x, y - w * 0.6, z, w, w * 1.2, spin + 90, a * 0.8, true, WHITE));
                }
            }
        }
        double hit = ease(t, 120, 122) * fade;   // the breath pooling round the jar where it strikes
        if (hit > 0.02 && !k.equals("lightning")) {
            String tex = switch (k) { case "fire" -> "minecraft:block/fire_0"; case "astral" -> "mysticalbees:block/starfire_0"; case "ice" -> "minecraft:block/powder_snow";
                case "dune" -> "minecraft:block/sand"; case "thorn" -> "minecraft:block/vine"; default -> "mysticalbees:block/shadowfire_0"; };
            int tint = k.equals("thorn") ? 0x48B518 : WHITE;
            for (int i = 0; i < 10; i++) {
                double ang = i * 36 + t * 6, rr = 0.6 + 1.3 * ease(t, 120, 130);
                out.add(new Plane(tex, JAR[0] + Math.cos(Math.toRadians(ang)) * rr, 0, JAR[2] + Math.sin(Math.toRadians(ang)) * rr,
                        0.8, 0.5 + 0.4 * hash(i, 9), ang + 90, hit * 0.8, true, tint));
            }
        }
    }

    // ---------------------------------------------------------------- the screen
    static double shake(String key, double t) {
        double pass = 0.18 * Math.exp(-Math.pow((t - 47) / 7, 2));
        double gust = 0;
        for (int s = 86; s < 150; s++) if (downstroke(s)) gust = Math.max(gust, 0.14 * pulse(t, s, 6));
        double hit = 1.0 * pulse(t, 124, 18), off = 0.3 * pulse(t, LEAVE + 4, 10);
        return (pass + gust) * (t < ShrineRules.LENGTH - 2 ? 1 : 0) + hit + off;
    }

    static double flash(String key, double t) {
        double size = switch (kind(key)) { case "lightning" -> 0.9; case "fire", "astral" -> 0.45; default -> 0.3; };
        return size * pulse(t, 124, 7);
    }

    static double dark(String key, double t) {
        double deep = kind(key).equals("umbral") ? 0.75 : 0.5;
        return deep * ease(t, 4, 36) * (1 - ease(t, 136, ShrineRules.LENGTH));
    }

    // ---------------------------------------------------------------- particles
    /** Motes of each dragon's breath: what it leaves in the air and on the floor. */
    static String mote(String k) {
        return switch (k) {
            case "fire" -> "flame"; case "ice" -> "snow"; case "lightning" -> "spark"; case "dune" -> "block:minecraft:sand";
            case "astral" -> "end_rod"; case "thorn" -> "block:minecraft:oak_leaves"; default -> "ink";
        };
    }

    static void emits(List<Emit> out, String key, int t, Random r) {
        String k = kind(key), mote = mote(k);
        double[] o = pose(t);
        if (t >= 36 && t < 62) {   // the gust under its pass, raising dust along the floor
            double near = Math.max(0, 1 - Math.hypot(o[0] - CX, o[2] - CZ) / 10);
            for (int i = 0; i < (int) (4 * near); i++)
                out.add(new Emit("block:minecraft:stone", CX + (r.nextDouble() - .5) * 7, 0.1, CZ + (r.nextDouble() - .5) * 7,
                        (PASS_TO[0] - PASS_FROM[0]) / 300, 0.04, (PASS_TO[2] - PASS_FROM[2]) / 300));
        }
        if (downstroke(t) && t > 88 && t < LEAVE + 10) {   // each downstroke over the shrine blows dust out across the floor
            for (int i = 0; i < 16; i++) {
                double a = r.nextDouble() * Math.PI * 2, d = 1 + r.nextDouble() * 2;
                out.add(new Emit("block:minecraft:stone", CX + Math.cos(a) * d, 0.1, CZ + Math.sin(a) * d, Math.cos(a) * 0.25, 0.03, Math.sin(a) * 0.25));
            }
        }
        if (t >= 118 && t < 128) {   // the breath shedding motes on its way down
            double[] m = mouth(t);
            for (int i = 0; i < 3; i++) {
                double f = r.nextDouble();
                out.add(new Emit(mote, m[0] + (TARGET[0] - m[0]) * f, m[1] + (TARGET[1] - m[1]) * f, m[2] + (TARGET[2] - m[2]) * f,
                        (r.nextDouble() - .5) * 0.1, -0.05, (r.nextDouble() - .5) * 0.1));
            }
        }
        if (t == 124) {
            ShrineScenes.burst(out, r, mote, JAR, 45, 0.6);
            out.add(new Emit("flash", JAR[0], JAR[1], JAR[2], 0, 0, 0));
            if (k.equals("fire")) ShrineScenes.burst(out, r, "lava", JAR, 10, 0.5);
            if (k.equals("umbral")) ShrineScenes.burst(out, r, "soul", JAR, 20, 0.3);
        }
        if (t >= 140 && t < 156) {   // it comes apart into motes as it leaves
            for (int i = 0; i < 6; i++) {
                double[] p = at(o, (r.nextDouble() - .5) * 8, r.nextDouble() * 1.2, (r.nextDouble() - .5) * 8);
                out.add(new Emit(mote, p[0], p[1], p[2], 0, -0.02, 0));
            }
        }
    }
}
