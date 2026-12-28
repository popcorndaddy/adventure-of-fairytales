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

    /** The head's front: where the breath comes from. */
    static double[] mouth(double t) {
        double[] o = pose(t);
        double[] h = head(t);
        return at(o, 0, h[0] + 0.12, h[1] + 1.25);
    }

    /** The head's height and how far forward it is (local), from the neck's curve. */
    static double[] head(double t) {
        double r = rear(t), thrust = ease(t, 117, 121) * (1 - ease(t, 128, 136));
        double ly = 0.35 + 5 * 0.18 + 5 * 5 * 0.04 + r * 1.4 - thrust * 1.5;
        double lz = 1.9 + 4 * 0.55 * (1 - 0.3 * r + 0.2 * thrust) + 0.55;
        return new double[]{ly, lz};
    }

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

    static void dragon(List<Prim> out, String k, double t, double[] o) {
        double a = 0.92 * o[4];
        String sc = scales(k);
        int glowCol = colour(k);
        double ph = phase(t), r = rear(t);
        // torso, chest and haunches
        box(out, sc, sc, sc, o, 0, 0, 0, 1.3, 1.1, 2.6, 0, a, WHITE);
        box(out, sc, sc, sc, o, 0, 0.1, 1.5, 1.15, 1.0, 0.8, 0, a, WHITE);
        box(out, sc, sc, sc, o, 0, 0.05, -1.35, 1.1, 0.95, 0.6, 0, a, WHITE);
        for (int i = 0; i < 6; i++)   // the spines down its back, bone
            box(out, BONE, BONE, BONE_TOP, o, 0, 1.1 - (i > 3 ? 0.08 * (i - 3) : 0), 1.2 - 0.5 * i, 0.12, 0.28 - 0.02 * i, 0.22, 0, a, WHITE);
        // the neck: five segments curving up, drawn back as it rears, thrust down as it breathes
        double thrust = ease(t, 117, 121) * (1 - ease(t, 128, 136));
        for (int i = 0; i < 5; i++) {
            double ly = 0.35 + 0.18 * i + 0.04 * i * i + r * 0.28 * i - thrust * 0.3 * i;
            double lz = 1.9 + 0.55 * i * (1 - 0.3 * r + 0.2 * thrust);
            double w = 0.72 - 0.035 * i, sway = 0.05 * Math.sin(ph * 0.5 - 0.6 * i) * (1 - r);
            box(out, sc, sc, sc, o, sway, ly, lz, w, w, 0.62, 0, a, WHITE);
        }
        double[] hd = head(t);
        double hy = hd[0], hz = hd[1], j = jaw(t);
        box(out, sc, sc, sc, o, 0, hy, hz, 0.8, 0.6, 0.9, 0, a, WHITE);                   // skull
        box(out, sc, sc, sc, o, 0, hy + 0.12 + 0.1 * j, hz + 0.75, 0.55, 0.34, 0.65, 0, a, WHITE);   // snout, lifting as the jaw drops
        box(out, sc, sc, sc, o, 0, hy - 0.02 - 0.28 * j, hz + 0.65, 0.5, 0.14, 0.6, 0, a, WHITE);    // jaw
        for (int side = -1; side <= 1; side += 2) {   // two horns each side, swept back, bone like its bee's
            box(out, BONE, BONE, BONE_TOP, o, side * 0.3, hy + 0.55, hz - 0.4, 0.14, 0.14, 0.5, side * 8, a, WHITE);
            box(out, BONE, BONE, BONE_TOP, o, side * 0.33, hy + 0.7, hz - 0.78, 0.1, 0.1, 0.34, side * 12, a, WHITE);
            box(out, "minecraft:block/white_concrete", "minecraft:block/white_concrete", "minecraft:block/white_concrete", o,
                    side * 0.41, hy + 0.34, hz + 0.28, 0.06, 0.08, 0.12, 0, a, glowCol);           // its eyes, glowing its colour
        }
        double ch = charge(t);   // the breath gathering in its mouth
        if (ch > 0.02) {
            double s = 0.12 + 0.3 * ch + 0.04 * Math.sin(t * 1.7);
            box(out, "minecraft:block/white_concrete", "minecraft:block/white_concrete", "minecraft:block/white_concrete", o,
                    0, hy + 0.1 - s / 2, hz + 1.1, s, s, s, t * 9, a * (0.5 + 0.4 * ch), glowCol);
        }
        // the tail: nine segments tapering back, swinging a beat behind the wings (secondary motion)
        for (int i = 0; i < 9; i++) {
            double w = 0.8 - 0.065 * i;
            double lx = Math.sin(ph * 0.5 - 0.55 * i) * 0.06 * i;
            double ly = 0.32 - 0.05 * i + 0.12 * Math.sin(ph - 0.5 * i) * i / 9.0;
            box(out, sc, sc, sc, o, lx, ly, -1.9 - 0.6 * i, w, w * 0.85, 0.62, 0, a, WHITE);
        }
        double tx = Math.sin(ph * 0.5 - 0.55 * 9) * 0.54, ty = 0.32 - 0.45 + 0.12 * Math.sin(ph - 4.5);
        box(out, wing(k), wing(k), wing(k), o, tx, ty, -7.4, 0.7, 0.06, 0.5, 0, a, WHITE);   // the tail's spade
        // legs: tucked up in flight, hanging forward as it hovers
        double hang = ease(t, 88, 100) * (1 - ease(t, LEAVE, LEAVE + 8));
        for (int fx = -1; fx <= 1; fx += 2) for (int fz = -1; fz <= 1; fz += 2)
            box(out, sc, sc, sc, o, fx * 0.55, -0.45 - 0.2 * hang, fz * 0.85 + 0.25 * hang, 0.3, 0.5 + 0.15 * hang, 0.32, 0, a, WHITE);
        // the wings
        double size = beatSize(t);
        for (int side = -1; side <= 1; side += 2) {
            double wx = 0.65, wy = 0.95;
            double[] chord = {2.1, 2.0, 1.8, 1.5, 1.1, 0.7};
            for (int s = 0; s < 6; s++) {
                double ang = size * Math.sin(ph - 0.32 * s) * (1 + 0.12 * s) + 0.08;
                double len = 0.78, cx = wx + len * Math.cos(ang) / 2, cy = wy + len * Math.sin(ang) / 2;
                double thick = 0.08 + 0.55 * len * Math.abs(Math.sin(ang));
                double lz = 1.15 - chord[s] / 2 - 0.12 * s;   // the leading edge sweeps back towards the tip
                box(out, wing(k), wing(k), wing(k), o, side * cx, cy - thick / 2, lz, len * Math.abs(Math.cos(ang)) + 0.08, thick, chord[s], 0, a * 0.95, WHITE);
                if (s % 2 == 0)   // the wing's bones along its leading edge
                    box(out, BONE, BONE, BONE_TOP, o, side * cx, cy - 0.05, lz + chord[s] / 2 - 0.05, len * Math.abs(Math.cos(ang)) + 0.1, 0.1, 0.12, 0, a, WHITE);
                wx += len * Math.cos(ang); wy += len * Math.sin(ang);
            }
        }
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
