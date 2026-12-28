package com.aof.mysticalbees.shrine;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static com.aof.mysticalbees.shrine.ShrineRules.ease;

/**
 * The rituals as set pieces (the seven Dragon rituals share one, in ShrineDragon) (owner, 27 Dec: "these rituals should feel SO flashy and cool and like a movie scene for a
 * few seconds, not just particles"; the plan he okayed with "go"). Each tick of a ritual is a list of shapes: real block
 * textures on boxes and panels (rising basalt and stone, ice spikes, moss and snow spreading over the floor, vines up the
 * pillars, roots, chains, fire), jagged lightning, rain and snow falling inside the shrine, plus the screen's shake, flash
 * and darkness, and the particles to spawn. Nothing here touches the world: the shapes are drawn and gone afterwards.
 *
 * No Minecraft classes, so the game (client/ShrineRenderers, ShrineFx, ShrineScreen) and the previews
 * (tools/quality/rework_b3/scene_preview.py, through tools/bench/javatest/ShrineScenesDump) draw from this one script.
 * Places are in blocks from the Shrine Core's lower block corner: the core's middle is (0.5, y, 0.5), the floor's top is
 * y 0, and a pillar's middle is (±3.5 or -2.5, y, ...). Everything random is seeded, so every client sees the same scene.
 */
public final class ShrineScenes {
    private ShrineScenes() {}

    // ---------------------------------------------------------------- shapes
    public sealed interface Prim permits Cube, Plane, Bolt, Shape, Quad {}

    /** A box turned any way (the Dragon ritual's dragon, whose neck and tail bend and tilt): its middle {@code c} and its
     *  three half-sides {@code ax} (right), {@code ay} (up) and {@code az} (forward); top and bottom take {@code top}. */
    public record Shape(String side, String top, double[] c, double[] ax, double[] ay, double[] az, double alpha, boolean glow,
                        int tint) implements Prim {}

    /** A flat piece with four corners in order round it (a wing's skin between its bones), seen from both sides; the last
     *  two corners the same make a triangle. */
    public record Quad(String tex, double[] pts, double alpha, boolean glow, int tint) implements Prim {}

    /**
     * A box with block textures (front faces -z, sides, top and bottom), its bottom middle at (x, y, z), size (sx, sy, sz),
     * turned {@code yaw} degrees, see-through by {@code alpha}, lit full bright when {@code glow}, coloured by {@code tint}.
     */
    public record Cube(String front, String side, String top, double x, double y, double z, double sx, double sy, double sz,
                       double yaw, double alpha, boolean glow, int tint) implements Prim {}

    /** A flat upright panel seen from both sides, its bottom middle at (x, y, z); textures starting "env:" are vanilla's rain
     *  and snow. */
    public record Plane(String tex, double x, double y, double z, double w, double h, double yaw, double alpha, boolean glow,
                        int tint) implements Prim {}

    /** A jagged bolt through these points (x, y, z, ...), its core white and its edge {@code colour}. */
    public record Bolt(double[] pts, double width, int colour, double alpha) implements Prim {}

    /** A particle to spawn: its kind (as ShrineFx names them), place and speed in blocks per tick. */
    public record Emit(String kind, double x, double y, double z, double vx, double vy, double vz) {}

    static final int WHITE = 0xFFFFFF;
    static final double[][] PILLARS = {{-2.5, -2.5}, {3.5, -2.5}, {-2.5, 3.5}, {3.5, 3.5}};
    static final double CX = 0.5, CZ = 0.5;

    static Cube cube(String all, double x, double y, double z, double s, double h, double a) {
        return new Cube(all, all, all, x, y, z, s, h, s, 0, a, false, WHITE);
    }

    /** A stable random number from 0 to 1 for (a, b): the same on every client and in the previews. */
    static double hash(int a, int b) {
        long h = a * 0x9E3779B97F4A7C15L + b * 0xC2B2AE3D27D4EB4FL;
        h ^= (h >>> 31); h *= 0xBF58476D1CE4E5B9L; h ^= (h >>> 29);
        return (h >>> 11) * 0x1.0p-53;
    }

    static double[] crystal(int i, double t) {
        return new double[]{PILLARS[i][0], 3.55 + ShrineRules.crystalLift(t), PILLARS[i][1]};
    }

    static final double[] JAR = {CX, 1.35, CZ};

    public static List<Prim> scene(String key, double t) {
        List<Prim> out = new ArrayList<>();
        if (t < 0 || t > ShrineRules.LENGTH) return out;
        switch (key) {
            case "thunder" -> thunder(out, t);
            case "ember" -> ember(out, t);
            case "frost" -> frost(out, t);
            case "grove" -> grove(out, t);
            case "wraith" -> wraith(out, t);
            default -> { if (ShrineDragon.is(key)) ShrineDragon.scene(out, key, t); }
        }
        return out;
    }

    /** How hard the screen shakes for a player standing by the shrine, 0 to 1 (ShrineScreen scales it by distance). */
    public static double shake(String key, double t) {
        return switch (key) {
            case "thunder" -> strikePulse(t, 0.25) + 1.0 * pulse(t, 124, 14);
            case "ember" -> 0.12 * ease(t, 20, 60) * (1 - ease(t, 118, 124)) + 0.4 * risePulses(t) + 1.0 * pulse(t, 124, 18);
            case "frost" -> 0.25 * spikePulses(t) + 0.6 * pulse(t, 124, 12);
            case "grove" -> (0.18 * ease(t, 6, 40) + 0.12 * ease(t, 50, 100)) * (1 - ease(t, 118, 124)) + 0.4 * risePulses(t) + 1.0 * pulse(t, 124, 20);
            case "wraith" -> 0.08 * ease(t, 60, 120) * (1 - ease(t, 120, 124)) + 0.9 * pulse(t, 124, 16);
            default -> ShrineDragon.is(key) ? ShrineDragon.shake(key, t) : 0;
        };
    }

    /** A white flash over the screen, 0 to 1. */
    public static double flash(String key, double t) {
        return switch (key) {
            case "thunder" -> strikePulse(t, 0.45) + 0.95 * pulse(t, 124, 8);
            case "frost" -> 0.35 * pulse(t, 124, 6);
            case "ember" -> 0.3 * pulse(t, 124, 8);
            default -> ShrineDragon.is(key) ? ShrineDragon.flash(key, t) : 0;
        };
    }

    /** How dark the world turns round the shrine, 0 to 1 (the storm's sky, the Wraith's dying light). */
    public static double dark(String key, double t) {
        return switch (key) {
            case "thunder" -> 0.55 * ease(t, 6, 60) * (1 - ease(t, 136, ShrineRules.LENGTH));
            case "ember" -> 0.4 * ease(t, 10, 50) * (1 - ease(t, 136, ShrineRules.LENGTH));
            case "frost" -> 0.25 * ease(t, 6, 40) * (1 - ease(t, 136, ShrineRules.LENGTH));
            case "wraith" -> 0.85 * ease(t, 4, 40) * (1 - ease(t, 130, ShrineRules.LENGTH));
            default -> ShrineDragon.is(key) ? ShrineDragon.dark(key, t) : 0;
        };
    }

    /** 1 at {@code at}, falling away over {@code len} ticks (eased out). */
    static double pulse(double t, double at, double len) {
        if (t < at || t > at + len) return 0;
        double u = (t - at) / len;
        return (1 - u) * (1 - u);
    }

    static final double[] STRIKES = {100, 106, 112, 118};
    static double strikePulse(double t, double size) {
        double s = 0;
        for (double at : STRIKES) s = Math.max(s, size * pulse(t, at, 5));
        return s;
    }

    // ---------------------------------------------------------------- Thunder: a storm over the shrine
    static final double CLOUD_Y = 7.2;

    private static void thunder(List<Prim> out, double t) {
        double form = ease(t, 4, 50), fade = 1 - ease(t, 132, 158);
        double grey = ease(t, 20, 90);
        int tint = mix(0xC9CED8, 0x3B404C, grey);
        // the storm cloud: blocky puffs like vanilla's clouds, gathering wide, churning, breaking apart at the end
        for (int i = 0; i < 30; i++) {
            double a = hash(i, 1) * Math.PI * 2, r = Math.sqrt(hash(i, 2)) * (1.2 + 3.4 * form);
            double drift = 1 + 1.4 * ease(t, 132, 160) * hash(i, 7);
            double churn = Math.sin(t * 0.06 + i) * 0.25;
            double x = CX + Math.cos(a + t * 0.004) * r * drift, z = CZ + Math.sin(a + t * 0.004) * r * drift;
            double y = CLOUD_Y + (hash(i, 3) - 0.5) * 0.7 + churn;
            double w = 1.6 + 1.6 * hash(i, 4), h = 0.45 + 0.35 * hash(i, 5);
            double grow = ease(t, 4 + hash(i, 6) * 30, 24 + hash(i, 6) * 30);
            if (grow <= 0) continue;
            out.add(new Cube("minecraft:block/white_concrete", "minecraft:block/white_concrete", "minecraft:block/white_concrete",
                    x, y - h * grow / 2, z, w * grow, h * grow, w * 0.8 * grow, hash(i, 8) * 90, 0.92 * fade, false, tint));
        }
        // rain falls inside the shrine, from under the cloud to the floor
        double rain = 0.55 * ease(t, 30, 46) * (1 - ease(t, 132, 146));
        if (rain > 0) falling(out, "env:rain", t, 0.55, rain, CLOUD_Y - 0.6);
        // lightning crawls between the crystals, then strikes each pillar in turn, then the jar
        if (t >= 40 && t < 100)
            for (int i = 0; i < 4; i++) {
                int j = new int[]{1, 3, 0, 2}[i];
                if (((int) t + i * 3) % 6 < 2) out.add(bolt(crystal(i, t), crystal(j, t), (int) (t / 2) + i * 97, 0.08, 0x9AD2FF, 0.9, 0.5));
            }
        double[] sky = {CX, CLOUD_Y - 0.4, CZ};
        for (int i = 0; i < 4; i++) {
            double at = STRIKES[i];
            if (t >= at && t < at + 4) {
                out.add(bolt(new double[]{PILLARS[i][0] * 0.5 + CX * 0.5, CLOUD_Y - 0.4, PILLARS[i][1] * 0.5 + CZ * 0.5}, crystal(i, t), i * 31 + 5,
                        0.22, 0x9AD2FF, 1 - (t - at) / 4, 1.1));
            }
        }
        if (t >= 124 && t < 130) {
            double a = 1 - (t - 124) / 6;
            out.add(bolt(sky, JAR, 777, 0.45, 0xBFE4FF, a, 1.3));
            for (int b = 0; b < 3; b++) {   // branches off the main bolt
                double[] from = {CX + (hash(b, 41) - .5) * 1.5, CLOUD_Y * 0.55, CZ + (hash(b, 42) - .5) * 1.5};
                double[] to = {CX + (hash(b, 43) - .5) * 5, 0.05, CZ + (hash(b, 44) - .5) * 5};
                out.add(bolt(from, to, 900 + b, 0.15, 0x9AD2FF, a * 0.8, 0.8));
            }
        }
    }

    /** A jagged bolt from a to b: kinked into short legs, the kinks seeded so it holds still for its tick. */
    static Bolt bolt(double[] a, double[] b, int seed, double width, int colour, double alpha, double jag) {
        int n = 9;
        double[] pts = new double[(n + 1) * 3];
        for (int k = 0; k <= n; k++) {
            double f = k / (double) n, off = (k == 0 || k == n) ? 0 : jag * 0.5;
            pts[k * 3] = a[0] + (b[0] - a[0]) * f + (hash(seed, k * 3) - .5) * off;
            pts[k * 3 + 1] = a[1] + (b[1] - a[1]) * f + (hash(seed, k * 3 + 1) - .5) * off * 0.4;
            pts[k * 3 + 2] = a[2] + (b[2] - a[2]) * f + (hash(seed, k * 3 + 2) - .5) * off;
        }
        return new Bolt(pts, width, colour, alpha);
    }

    /** Rain or snow falling inside the 7 by 7 shrine: panels in a grid, each a loop of falling sheets. */
    static void falling(List<Prim> out, String tex, double t, double speed, double alpha, double top) {
        for (int gx = -3; gx <= 3; gx += 2)
            for (int gz = -3; gz <= 3; gz += 2)
                for (int k = 0; k < 3; k++) {
                    double h = 2.0, span = top;
                    double y = ((hash(gx * 7 + gz, k) * span - t * speed + k * h) % span + span) % span;
                    if (y + h > top) continue;
                    double yaw = (gx + gz) % 4 == 0 ? 0 : 90;
                    out.add(new Plane(tex, CX + gx + (hash(gx, gz) - .5) * 0.8, y, CZ + gz + (hash(gz, gx) - .5) * 0.8, 1.6, h, yaw + 45 * k, alpha, false, WHITE));
                }
    }

    // ---------------------------------------------------------------- Ember: a volcano
    static final double[][] COLUMNS = {{-1.0, -1.0}, {2.0, -1.0}, {-1.0, 2.0}, {2.0, 2.0}};

    static double risePulses(double t) {
        double s = 0;
        for (int i = 0; i < 4; i++) s = Math.max(s, pulse(t, 52 + i * 6, 6));
        return s;
    }

    private static void ember(List<Prim> out, double t) {
        // magma cracks split the floor from each pillar to the core, then cool and close
        double crack = ease(t, 18, 70), cool = 1 - ease(t, 136, 158);
        for (int i = 0; i < 4; i++) crackLine(out, PILLARS[i], crack, cool, "minecraft:block/magma", i, true);
        // basalt columns burst up from the floor in turn, and sink back at the end
        for (int i = 0; i < 4; i++) {
            double up = ease(t, 52 + i * 6, 58 + i * 6) * (1 - ease(t, 138 + i * 3, 156)), h = 1.4 + 0.5 * hash(i, 61);
            if (up <= 0) continue;
            column(out, COLUMNS[i][0], COLUMNS[i][1], 0.75, h, up, "minecraft:block/basalt_side", "minecraft:block/basalt_top");
        }
        // flames climb each pillar in a wreath
        double climb = ease(t, 34, 96) * (1 - ease(t, 124, 136));
        for (int i = 0; i < 4; i++) for (int k = 0; k < 3; k++) {
            if (climb <= 0) continue;
            double a = t * 6 + k * 120 + i * 30;
            double ox = Math.cos(Math.toRadians(a)) * 0.55, oz = Math.sin(Math.toRadians(a)) * 0.55;
            out.add(new Plane("minecraft:block/fire_0", PILLARS[i][0] + ox, 0, PILLARS[i][1] + oz, 0.8, 2.3 * climb, a + 90, 1, true, WHITE));
        }
        // a fire tornado spins up round the core, tightening and faster
        double tw = ease(t, 62, 82) * (1 - ease(t, 122, 126));
        if (tw > 0) for (int k = 0; k < 10; k++) {
            double r = 2.3 - 1.1 * ease(t, 62, 120), a = k * 36 + t * (3 + 6 * ease(t, 62, 120));
            double y = 0.1 + 0.9 * Math.sin(Math.toRadians(a * 2)) * 0.2 + k % 2 * 0.6;
            out.add(new Plane("minecraft:block/fire_0", CX + Math.cos(Math.toRadians(a)) * r, y, CZ + Math.sin(Math.toRadians(a)) * r,
                    0.9, 1.6 + 0.8 * ease(t, 62, 120), a, tw, true, WHITE));
        }
        // the eruption: a roaring column of fire out of the jar, and a ring of flame rushing across the floor
        if (t >= 124 && t < 140) {
            double rise = ease(t, 124, 127), fall = 1 - ease(t, 132, 140);
            for (int k = 0; k < 4; k++)
                out.add(new Plane("minecraft:block/fire_0", CX, 1.4, CZ, 1.3, 7.5 * rise * fall + 0.01, k * 45 + t * 4, 1, true, WHITE));
            double ring = 0.6 + 4.0 * ease(t, 124, 134), ra = 1 - ease(t, 128, 136);
            for (int k = 0; k < 16; k++) {
                double a = k * 22.5;
                out.add(new Plane("minecraft:block/fire_0", CX + Math.cos(Math.toRadians(a)) * ring, 0, CZ + Math.sin(Math.toRadians(a)) * ring,
                        1.1, 0.8 * ra + 0.01, a + 90, ra, true, WHITE));
            }
        }
    }

    /** A crack from a pillar's foot to the core: short glowing slabs along a zigzag, opening from the pillar inward. */
    static void crackLine(List<Prim> out, double[] from, double open, double alpha, String tex, int seed, boolean glow) {
        if (open <= 0 || alpha <= 0) return;
        double dx = CX - from[0], dz = CZ - from[1], len = Math.hypot(dx, dz);
        int n = 12;
        for (int k = 0; k < n; k++) {
            double f = (k + 0.5) / n;
            if (f > open) break;
            double side = (hash(seed, k) - .5) * 0.5;
            double x = from[0] + dx * f - dz / len * side, z = from[1] + dz * f + dx / len * side;
            double yaw = Math.toDegrees(Math.atan2(dx, dz)) + (hash(seed, k + 50) - .5) * 40;
            out.add(new Cube(tex, tex, tex, x, 0.005, z, 0.34, 0.03, len / n * 1.25, yaw, alpha, glow, WHITE));
        }
    }

    /** A column rising out of the floor: one box per block of height, the part still underground not drawn. */
    static void column(List<Prim> out, double x, double z, double w, double h, double up, String side, String top) {
        double bottom = -h + h * up;
        for (double y = bottom; y < bottom + h - 1e-6; y += 1) {
            double lo = Math.max(y, 0), hi = Math.min(y + 1, bottom + h);
            if (hi <= lo) continue;
            out.add(new Cube(side, side, top, x, lo, z, w, hi - lo, w, 0, 1, false, WHITE));
        }
    }

    // ---------------------------------------------------------------- Frost: a blizzard in the shrine
    static double spikePulses(double t) {
        double s = 0;
        for (int i = 0; i < 8; i++) s = Math.max(s, pulse(t, 50 + i * 3, 4));
        return s;
    }

    private static void frost(List<Prim> out, double t) {
        double melt = 1 - ease(t, 138, 158);
        // snow falls inside the shrine and settles over the floor from the pillars inward
        double snow = 0.85 * ease(t, 6, 26) * (1 - ease(t, 132, 150));
        if (snow > 0) falling(out, "env:snow", t, 0.08, snow, 6.5);
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
            double d = 9;
            for (double[] p : PILLARS) d = Math.min(d, Math.hypot(x + 0.5 - p[0], z + 0.5 - p[1]));
            double cover = ease(t, 14 + d * 9 + hash(x, z) * 8, 34 + d * 9 + hash(x, z) * 8) * melt;
            if (cover <= 0.02) continue;
            double depth = (1 + Math.floor(hash(z, x) * 3)) / 16;   // one to three snow layers, as snow settles in game
            out.add(new Cube("minecraft:block/snow", "minecraft:block/snow", "minecraft:block/snow", x + 0.5, 0, z + 0.5, 1.001, depth * cover, 1.001, 0, 1, false, WHITE));
        }
        // ice spikes erupt in a ring round the core
        for (int i = 0; i < 8; i++) {
            double a = Math.toRadians(22.5 + i * 45), r = 2.1;
            double up = ease(t, 50 + i * 3, 54 + i * 3) * (1 - ease(t, 140 + i, 156)), h = 2.4 + 1.0 * hash(i, 71);
            if (up <= 0) continue;
            double x = CX + Math.cos(a) * r, z = CZ + Math.sin(a) * r, y0 = -h * (1 - up);
            double[][] tiers = {{0.7, 0.34}, {0.54, 0.28}, {0.38, 0.22}, {0.22, 0.16}};
            double y = y0;
            for (double[] tier : tiers) {
                double th = h * tier[1], lo = Math.max(y, 0), hi = y + th;
                if (hi > 0) out.add(new Cube("minecraft:block/packed_ice", "minecraft:block/packed_ice", "minecraft:block/packed_ice",
                        x, lo, z, tier[0], hi - lo, tier[0], i * 17, 1, false, WHITE));
                y = hi;
            }
        }
        // the pillars freeze over
        double ice = 0.6 * ease(t, 64, 96) * melt;
        if (ice > 0) for (double[] p : PILLARS)
            out.add(new Cube("minecraft:block/ice", "minecraft:block/ice", "minecraft:block/ice", p[0], 0, p[1], 1.0, 2.05, 1.0, 0, ice, false, WHITE));
        // a blizzard spins round the core, tighter and faster
        double bz = ease(t, 70, 90) * (1 - ease(t, 120, 124));
        if (bz > 0) for (int k = 0; k < 12; k++) {
            double a = k * 30 + t * (4 + 7 * ease(t, 70, 120)), r = 1.9 - 0.6 * ease(t, 70, 120);
            out.add(new Plane("env:snow", CX + Math.cos(Math.toRadians(a)) * r, (k % 3) * 0.7, CZ + Math.sin(Math.toRadians(a)) * r,
                    1.2, 2.2, a, 0.8 * bz, false, WHITE));
        }
        // an ice shell grows over the jar, then shatters
        double shell = ease(t, 90, 120);
        if (t < 124 && shell > 0)
            out.add(new Cube("minecraft:block/ice", "minecraft:block/ice", "minecraft:block/ice", CX, 1.0, CZ, 0.85 * shell, 1.0 * shell, 0.85 * shell, 0, 0.75, false, WHITE));
        if (t >= 124 && t < 144) {
            double dt = t - 124;
            for (int k = 0; k < 18; k++) {
                double a = hash(k, 81) * Math.PI * 2, sp = 0.12 + 0.12 * hash(k, 82), vy = 0.15 + 0.15 * hash(k, 83);
                double y = 1.4 + vy * dt - 0.012 * dt * dt;
                if (y < 0) continue;
                out.add(new Cube("minecraft:block/ice", "minecraft:block/ice", "minecraft:block/ice", CX + Math.cos(a) * sp * dt, y,
                        CZ + Math.sin(a) * sp * dt, 0.18, 0.18, 0.18, dt * 25 + k * 40, 1 - dt / 20, false, WHITE));
            }
            double ring = 0.5 + 4.0 * ease(t, 124, 134), ra = 1 - ease(t, 128, 138);
            for (int k = 0; k < 20; k++) {
                double a = Math.toRadians(k * 18);
                out.add(new Cube("minecraft:block/packed_ice", "minecraft:block/packed_ice", "minecraft:block/packed_ice", CX + Math.cos(a) * ring, 0.02,
                        CZ + Math.sin(a) * ring, 0.5, 0.25 * ra + 0.01, 0.3, k * 18, ra, false, WHITE));
            }
        }
    }

    // ---------------------------------------------------------------- Grove: an earthquake, roots and moss
    static final int VINE = 0x48B518, MOSS = WHITE;

    private static void grove(List<Prim> out, double t) {
        double wither = 1 - ease(t, 138, 158);
        // moss spreads over the whole floor from the pillars inward, then withers back
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
            double d = 9;
            for (double[] p : PILLARS) d = Math.min(d, Math.hypot(x + 0.5 - p[0], z + 0.5 - p[1]));
            if (hash(x * 3, z * 5) < 0.22 && Math.abs(x) + Math.abs(z) > 0) continue;   // gaps, so the circle glows through
            double grow = ease(t, 16 + d * 10, 30 + d * 10) * wither;
            if (grow <= 0.02) continue;
            out.add(new Cube("minecraft:block/moss_block", "minecraft:block/moss_block", "minecraft:block/moss_block", x + 0.5, 0, z + 0.5,
                    grow, 0.0625, grow, 0, 1, false, MOSS));
        }
        // vines climb each pillar, one face after another
        for (int i = 0; i < 4; i++) for (int f = 0; f < 4; f++) {
            double h = 2.0 * ease(t, 22 + i * 4 + f * 6, 70 + i * 4 + f * 6) * wither;
            if (h <= 0.02) continue;
            double yaw = f * 90, ox = Math.sin(Math.toRadians(yaw)) * 0.46, oz = -Math.cos(Math.toRadians(yaw)) * 0.46;
            out.add(new Plane("minecraft:block/vine", PILLARS[i][0] + ox, 0, PILLARS[i][1] + oz, 0.95, h, yaw, 1, false, VINE));
        }
        // stone pillars bound in roots thrust up round the core, and sink at the end
        for (int i = 0; i < 4; i++) {
            double up = ease(t, 52 + i * 6, 58 + i * 6) * (1 - ease(t, 140 + i * 3, 158)), h = 2.3 + 0.7 * hash(i, 91);
            if (up <= 0) continue;
            double x = COLUMNS[i][0], z = COLUMNS[i][1], bottom = -h * (1 - up);
            String[] layers = {"minecraft:block/cobblestone", "minecraft:block/mossy_cobblestone", "minecraft:block/rooted_dirt"};
            for (int k = 0; k < 3; k++) {
                double lo = bottom + h * k / 3, hi = bottom + h * (k + 1) / 3, a = Math.max(lo, 0);
                if (hi > 0) out.add(new Cube(layers[k], layers[k], k == 2 ? "minecraft:block/moss_block" : layers[k], x, a, z, 0.95 - k * 0.15, hi - a, 0.95 - k * 0.15, i * 23 + k * 12, 1, false, WHITE));
            }
            if (up > 0.5) out.add(new Plane("minecraft:block/hanging_roots", x, Math.max(bottom + h * 0.4, 0), z - 0.41, 0.8, h * 0.6, 0, 1, false, WHITE));
        }
        // great roots arch from each pillar over to the jar, then pull back
        double reach = ease(t, 76, 118) * (1 - ease(t, 134, 152));
        if (reach > 0) for (int i = 0; i < 4; i++) {
            double[] a = {PILLARS[i][0], 1.7, PILLARS[i][1]};
            int n = 24;
            for (int k = 0; k < n; k++) {
                double f = k / (double) (n - 1);
                if (f > reach) break;
                double x = a[0] + (JAR[0] - a[0]) * f, z = a[2] + (JAR[2] - a[2]) * f;
                double y = a[1] + (JAR[1] + 0.2 - a[1]) * f + 1.6 * Math.sin(Math.PI * f);
                double s = 0.42 - 0.18 * f;
                out.add(new Cube("minecraft:block/dark_oak_log", "minecraft:block/dark_oak_log", "minecraft:block/dark_oak_log_top",
                        x, y - s / 2, z, s, s, s, i * 40 + k * 23, 1, false, WHITE));
            }
        }
    }

    // ---------------------------------------------------------------- Wraith: the dying light
    private static void wraith(List<Prim> out, double t) {
        // soul fire flickers up round the circle's edge
        double fire = ease(t, 8, 40) * (1 - ease(t, 132, 154));
        if (fire > 0) for (int k = 0; k < 20; k++) {
            double a = k * 18, r = 3.25, flick = 0.75 + 0.25 * Math.sin(t * 0.7 + k * 1.7);
            out.add(new Plane("minecraft:block/soul_fire_0", CX + Math.cos(Math.toRadians(a)) * r, 0, CZ + Math.sin(Math.toRadians(a)) * r,
                    0.9, (0.5 + 0.4 * hash(k, 101)) * flick * fire, a + 90, fire, true, WHITE));
        }
        // four hooded spirits rise from the floor by the pillars and circle the core, lower and closer and faster,
        // then dive into the cage at the shriek
        for (int i = 0; i < 4; i++) {
            double rise = ease(t, 18 + i * 5, 46 + i * 5);
            if (rise <= 0) continue;
            double spin = Math.toRadians(45 + i * 90 + t * (0.6 + 2.4 * ease(t, 46, 120)));
            double r = 3.6 - 2.0 * ease(t, 50, 120), y = -1.6 + (2.4 - 0.6 * ease(t, 60, 120)) * rise + 0.15 * Math.sin(t * 0.12 + i);
            double x = CX + Math.cos(spin) * r, z = CZ + Math.sin(spin) * r, a = 0.7 * rise, s = 1.45;
            if (t >= 124) {   // the dive
                double d = ease(t, 124, 130);
                x += (JAR[0] - x) * d; y += (JAR[1] - 0.6 - y) * d; z += (JAR[2] - z) * d; s = 1.45 * (1 - d); a *= 1 - d;
            }
            if (s <= 0.02) continue;
            double yaw = Math.toDegrees(spin) - 90;   // each spirit faces the cage
            spirit(out, x, Math.max(y, -2), z, yaw, a, s);
        }
        // soul chains run from each crystal to the jar, sag, then pull tight; they snap at the shriek
        double chain = ease(t, 66, 98);
        if (t < 124 && chain > 0) for (int i = 0; i < 4; i++) {
            double[] a = crystal(i, t);
            double sag = 0.9 * (1 - ease(t, 100, 120));
            int n = 18;
            for (int k = 0; k < n; k++) {
                double f = (k + 0.5) / n;
                if (f > chain) break;
                double x = a[0] + (JAR[0] - a[0]) * f, z = a[2] + (JAR[2] - a[2]) * f;
                double y = a[1] + (JAR[1] + 0.3 - a[1]) * f - sag * Math.sin(Math.PI * f);
                double yaw = Math.toDegrees(Math.atan2(JAR[0] - a[0], JAR[2] - a[2]));
                out.add(new Plane("minecraft:block/chain", x, y - 0.25, z, 0.7, 0.5, yaw + (k % 2) * 90, 1, true, WHITE));
            }
        }
    }

    /** A hooded spirit: a hood with a dark face and two soul-blue eyes over a robe that narrows to a ragged hem (the
     *  textures are tools/quality/rework_b3/spirit_art.py's, recoloured from vanilla's wool). */
    static void spirit(List<Prim> out, double x, double y, double z, double yaw, double a, double s) {
        String robe = "mysticalbees:block/shrine_spirit_robe", hem = "mysticalbees:block/shrine_spirit_hem", face = "mysticalbees:block/shrine_spirit_face",
                hood = "mysticalbees:block/shrine_spirit_hood";
        out.add(new Cube(hem, hem, robe, x, y, z, 0.42 * s, 0.5 * s, 0.42 * s, yaw, a, true, WHITE));
        out.add(new Cube(robe, robe, robe, x, y + 0.5 * s, z, 0.56 * s, 0.55 * s, 0.56 * s, yaw, a, true, WHITE));
        out.add(new Cube(face, hood, hood, x, y + 1.05 * s, z, 0.5 * s, 0.5 * s, 0.5 * s, yaw, a, true, WHITE));
        out.add(new Cube(hood, hood, hood, x, y + 1.55 * s, z, 0.28 * s, 0.14 * s, 0.28 * s, yaw, a, true, WHITE));   // the hood's peak
    }

    static int mix(int a, int b, double f) {
        int r = (int) Math.round((a >> 16 & 255) * (1 - f) + (b >> 16 & 255) * f), g = (int) Math.round((a >> 8 & 255) * (1 - f) + (b >> 8 & 255) * f),
                bl = (int) Math.round((a & 255) * (1 - f) + (b & 255) * f);
        return r << 16 | g << 8 | bl;
    }

    // ---------------------------------------------------------------- particles, beside the shapes
    /** The particles for this tick: fewer than before, now set dressing round the shapes rather than the show itself. */
    public static List<Emit> emits(String key, int t, Random r) {
        List<Emit> out = new ArrayList<>();
        switch (key) {
            case "thunder" -> {
                for (int k = 0; k < (int) (6 * ease(t, 30, 46) * (1 - ease(t, 132, 146))); k++)   // rain splashing on the floor
                    out.add(new Emit("splash", CX + (r.nextDouble() - .5) * 7, 0.05, CZ + (r.nextDouble() - .5) * 7, 0, 0, 0));
                for (int i = 0; i < 4; i++) if (t == (int) STRIKES[i]) burst(out, r, "spark", crystal(i, t), 16, 0.4);
                if (t == 124) { burst(out, r, "spark", JAR, 50, 0.9); out.add(new Emit("flash", JAR[0], JAR[1], JAR[2], 0, 0, 0)); }
            }
            case "ember" -> {
                if (t > 20 && t < 136) for (int i = 0; i < 4; i++) if (r.nextDouble() < 0.5) {   // smoke and pops along the cracks
                    double f = r.nextDouble() * ease(t, 18, 70);
                    double x = PILLARS[i][0] + (CX - PILLARS[i][0]) * f, z = PILLARS[i][1] + (CZ - PILLARS[i][1]) * f;
                    out.add(new Emit(r.nextDouble() < 0.2 ? "lava" : "smoke", x, 0.1, z, 0, 0.03, 0));
                }
                for (int i = 0; i < 4; i++) if (t == 52 + i * 6) burst(out, r, "block:minecraft:basalt", new double[]{COLUMNS[i][0], 0.3, COLUMNS[i][1]}, 20, 0.3);
                if (t >= 124 && t < 130) burst(out, r, "lava", JAR, 6, 0.6);
                if (t == 124) burst(out, r, "explosion", JAR, 2, 0.1);
            }
            case "frost" -> {
                for (int i = 0; i < 8; i++) if (t == 50 + i * 3) {
                    double a = Math.toRadians(22.5 + i * 45);
                    burst(out, r, "block:minecraft:packed_ice", new double[]{CX + Math.cos(a) * 2.1, 0.2, CZ + Math.sin(a) * 2.1}, 12, 0.25);
                }
                if (t == 124) burst(out, r, "snow", JAR, 70, 0.6);
            }
            case "grove" -> {
                if (t < 122) for (int k = 0; k < (int) (3 * ease(t, 6, 40)); k++)   // dust shaken up by the quake
                    out.add(new Emit("block:minecraft:rooted_dirt", CX + (r.nextDouble() - .5) * 7, 0.1, CZ + (r.nextDouble() - .5) * 7, 0, 0.08, 0));
                for (int i = 0; i < 4; i++) if (t == 52 + i * 6) burst(out, r, "block:minecraft:cobblestone", new double[]{COLUMNS[i][0], 0.3, COLUMNS[i][1]}, 24, 0.35);
                if (t == 124) {
                    burst(out, r, "block:minecraft:rooted_dirt", JAR, 50, 0.6);
                    burst(out, r, "block:minecraft:oak_leaves", JAR, 16, 0.5);
                }
            }
            case "wraith" -> {
                if (t < 130) for (int k = 0; k < 2; k++) if (r.nextDouble() < 0.6)
                    out.add(new Emit("soul", CX + (r.nextDouble() - .5) * 6, 0.2, CZ + (r.nextDouble() - .5) * 6, 0, 0.02, 0));
                if (t == 124) { out.add(new Emit("shriek", JAR[0], JAR[1] + 0.3, JAR[2], 0, 0, 0)); burst(out, r, "soul", JAR, 30, 0.4); }
            }
            default -> { if (ShrineDragon.is(key)) ShrineDragon.emits(out, key, t, r); }
        }
        return out;
    }

    static void burst(List<Emit> out, Random r, String kind, double[] at, int n, double speed) {
        for (int k = 0; k < n; k++) {
            double a = r.nextDouble() * Math.PI * 2, s = speed * (0.4 + 0.6 * r.nextDouble());
            out.add(new Emit(kind, at[0], at[1], at[2], Math.cos(a) * s, r.nextDouble() * speed, Math.sin(a) * s));
        }
    }
}
