package com.aof.mysticalbees.altar;

import java.util.ArrayList;
import java.util.List;

/**
 * The upgrade: Mystical Agriculture's Infusion Altar turning into the Hive Altar, 8 seconds (owner, approved: "pedestal items
 * dissolve into golden pollen streams into the Core; the Core lifts and turns as bees gather; honeycomb hex lines etch out
 * from the centre, reshaping each pedestal in turn; the Core sinks in, one pulse, and the bees settle into circling").
 * Written under docs/animation-directive.md; beat sheet in docs/superpowers/specs/2026-12-27-mystical-bees-hive-altar-upgrade.md.
 *
 * Pure Java: the game (client/HiveAltarFormingRenderer) and the preview (tools/quality/rework_b4/upgrade_preview.py,
 * through tools/bench/javatest/forming_dump.sh) both draw {@link #frame}. Places are in blocks from the altar block's lower
 * corner. Pedestals are numbered round the ring, east first, as {@link #RING} lists them.
 */
public final class HiveAltarForming {
    private HiveAltarForming() {}

    public static final int LENGTH = 160;
    /** anticipation, the items dissolve into pollen, the bees gather and the Core lifts, the hex lines etch out, the
     *  pedestals reshape one by one, the Core sinks in with the pulse, the bees settle and go into the new hive */
    public static final int ANTICIPATION_END = 20, GATHER_END = 70, ETCH_END = 100, RESHAPE_END = 132, PULSE_AT = 132;
    /** The pedestals in order round the ring, east first, then clockwise seen from above (offsets from the altar). */
    public static final int[][] RING = {{3, 0}, {2, 2}, {0, 3}, {-2, 2}, {-3, 0}, {-2, -2}, {0, -3}, {2, -2}};
    public static final int BEES = 8;

    /** The Core: where it floats, how far it has turned, how big it is (it is gone into the altar after the pulse). */
    public record Core(double y, double yaw, double scale, double glow) {}
    /** An item on a pedestal: how high it floats above the dish and how big it still is. */
    public record Item(double lift, double scale) {}
    /** One mote of pollen in a stream. */
    public record Mote(double x, double y, double z, double size) {}
    public record Bee(double x, double y, double z, double yaw, double scale) {}
    /** A glowing hex cell on the ground, where the lines have etched: its middle and its radius (full cells tile). */
    public record Hex(double x, double z, double size, double alpha) {}
    /** A pedestal (or the altar) mid-change: still the old block, or already the new one, and its height (squash or overshoot). */
    public record Shape(boolean hive, double height) {}
    public record Frame(Core core, List<Item> items, List<Mote> motes, List<Bee> bees, List<Hex> hexes, List<Shape> pedestals,
                        Shape altar, double pulseRadius, double pulseAlpha) {}

    public static double ease(double t, double a, double b) {
        if (t <= a) return 0;
        if (t >= b) return 1;
        double u = (t - a) / (b - a);
        return u * u * (3 - 2 * u);
    }

    /** When pedestal i reshapes: one after another round the ring, after the hex lines reach them. */
    public static double reshapeAt(int i) { return ETCH_END + i * 3.5; }
    /** When the altar itself reshapes: as the Core sinks in. */
    public static final double ALTAR_RESHAPE = PULSE_AT - 2;

    /**
     * A block changing shape at {@code at}: it squashes down a little first (anticipation), the new block rises past its
     * height and settles back (follow-through), so the swap reads as one movement rather than a pop.
     */
    public static Shape reshape(double t, double at) {
        if (t < at - 4) return new Shape(false, 1);
        if (t < at) return new Shape(false, 1 - 0.18 * ease(t, at - 4, at));
        double rise = ease(t, at, at + 4), over = Math.sin(Math.PI * ease(t, at + 2, at + 10)) * 0.08 * (1 - ease(t, at + 6, at + 12));
        return new Shape(true, 0.82 + 0.18 * rise + over);
    }

    static final double CORE_REST = 1.15, CORE_HIGH = 2.1, CORE_SUNK = 1.0;

    public static double coreY(double t) {
        double up = ease(t, ANTICIPATION_END - 6, GATHER_END), down = ease(t, ETCH_END + 22, PULSE_AT);
        double bob = 0.06 * Math.sin(t * 0.12) * up * (1 - down);
        double y = CORE_REST + (CORE_HIGH - CORE_REST) * up + bob;
        return y + (CORE_SUNK - y) * down;
    }

    /** The turn speeds up as the bees gather, then the Core slows a touch before it drops (anticipation for the sink). */
    public static double coreYaw(double t) {
        double s = 0;
        for (double u = 0; u < t; u += 1) s += 2 + 14 * ease(u, ANTICIPATION_END, ETCH_END) * (1 - 0.4 * ease(u, ETCH_END + 14, ETCH_END + 22));
        return s;
    }

    public static Frame frame(double t) {
        double glow = ease(t, 0, ANTICIPATION_END) * 0.4 + 0.6 * ease(t, ANTICIPATION_END, ETCH_END);
        Core core = new Core(coreY(t), coreYaw(t), t >= PULSE_AT ? 0 : 1 - 0.3 * ease(t, PULSE_AT - 6, PULSE_AT), glow * (1 - ease(t, PULSE_AT, PULSE_AT + 6)));
        List<Item> items = new ArrayList<>();
        List<Mote> motes = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            double start = ANTICIPATION_END + i * 3, end = start + 30;
            // the items stir and lift first (anticipation), then shrink away as their pollen streams off
            double lift = 0.12 * ease(t, 2 + i, ANTICIPATION_END) + 0.25 * ease(t, start, end);
            double scale = 1 - ease(t, start + 4, end);
            items.add(new Item(lift, scale));
            double sFrom = start, sTo = end + 18;   // the stream runs on after the item is gone, then thins out
            if (t > sFrom && t < sTo) {
                double strength = ease(t, sFrom, sFrom + 6) * (1 - ease(t, end, sTo));
                double[] a = {RING[i][0] + 0.5, 1.4 + lift, RING[i][1] + 0.5}, b = {0.5, coreY(t), 0.5};
                for (int k = 0; k < 7; k++) {
                    double f = ((t - sFrom) * 0.05 + k / 7.0) % 1.0;   // motes travel along the stream, from pedestal to Core
                    double arc = 1.1 * Math.sin(Math.PI * f), swirl = Math.sin((f * 3 + i) * Math.PI) * 0.25;
                    double x = a[0] + (b[0] - a[0]) * f, z = a[2] + (b[2] - a[2]) * f;
                    double nx = -(b[2] - a[2]), nz = b[0] - a[0], nl = Math.max(1e-6, Math.hypot(nx, nz));
                    motes.add(new Mote(x + nx / nl * swirl, a[1] + (b[1] - a[1]) * f + arc, z + nz / nl * swirl, 0.12 * strength * (1 - 0.5 * f)));
                }
            }
        }
        List<Bee> bees = new ArrayList<>();
        for (int k = 0; k < BEES; k++) {
            double arrive = 30 + k * 5, there = arrive + 26;
            if (t < arrive) continue;
            double inA = ease(t, arrive, there);
            double orbitR = 1.25 + 0.25 * (k % 2), ringY = Math.max(coreY(t), 1.75) + 0.15 * Math.sin(t * 0.15 + k) + (k % 2) * 0.2;
            double speed = 3 + 6 * ease(t, GATHER_END, ETCH_END + 20) - 5 * ease(t, PULSE_AT, PULSE_AT + 14);
            double ang = Math.toRadians(k * 45 + t * speed);
            // flying in: a wide spiral from far off and high, tightening to its orbit
            double r = orbitR + (7 - orbitR) * (1 - inA), y = ringY + 4 * (1 - inA);
            double x = 0.5 + Math.cos(ang) * r, z = 0.5 + Math.sin(ang) * r, scale = 1;
            // after the pulse they settle lower and slower, then one by one go into the new hive through its inlay
            double settle = ease(t, PULSE_AT, PULSE_AT + 10);
            y += (1.9 + 0.1 * (k % 2) - y) * settle;
            double dive = ease(t, 140 + k * 2, 146 + k * 2);
            x += (0.5 - x) * dive; z += (0.5 - z) * dive; y += (1.05 - y) * dive; scale = 1 - dive;
            if (scale <= 0.01) continue;
            bees.add(new Bee(x, y, z, -Math.toDegrees(ang) - 90, scale));
        }
        List<Hex> hexes = new ArrayList<>();
        double reach = 3.9 * ease(t, GATHER_END, ETCH_END), fade = 1 - ease(t, PULSE_AT + 6, LENGTH);
        if (reach > 0 && fade > 0) {
            double s = 0.62;   // a honeycomb grid of cells, each lighting as the front passes it, brightest at the front
            for (int q = -8; q <= 8; q++)
                for (int r = -8; r <= 8; r++) {
                    double x = 0.5 + s * 1.5 * q, z = 0.5 + s * Math.sqrt(3) * (r + q / 2.0), d = Math.hypot(x - 0.5, z - 0.5);
                    if (d > reach || d > 3.9) continue;
                    double age = (reach - d) / 0.8;
                    double a = (0.35 + 0.65 * Math.max(0, 1 - age)) * fade + (t >= PULSE_AT ? 0.5 * (1 - ease(t, PULSE_AT, PULSE_AT + 10)) : 0) * fade;
                    hexes.add(new Hex(x, z, s * (0.55 + 0.45 * Math.min(1, age * 2)), Math.min(1, a)));   // grows to its full cell
                }
        }
        List<Shape> peds = new ArrayList<>();
        for (int i = 0; i < 8; i++) peds.add(reshape(t, reshapeAt(i)));
        double pr = t < PULSE_AT ? 0 : 6 * ease(t, PULSE_AT, PULSE_AT + 14), pa = t < PULSE_AT ? 0 : 1 - ease(t, PULSE_AT + 2, PULSE_AT + 16);
        return new Frame(core, items, motes, bees, hexes, peds, reshape(t, ALTAR_RESHAPE), pr, pa);
    }
}
