package com.aof.industry.sorting;

/**
 * How one item travels through the Sorting Station (owner approved the preview, 21 Dec 17:10; beat sheet in
 * tools/industry_art/sorting_station/anim.py). Times are in ticks (20 a second; the preview ran at 15 frames). Positions are
 * model pixels: x along the station (0 at the left end as you face it), y up, z from the front (0) to the back (16).
 * No Minecraft classes: unit-tested by SortMotionTest.
 */
public final class SortMotion {
    private SortMotion() {}
    /** Where an item leaves: the pillar's end, front (its rune strip) or back. */
    public static final int END = 0, FRONT = 1, BACK = 2;
    /** Beat times in ticks. */
    public static final float CHARGE = 9, BLOOM = 15, SUNK = 40, LEAN = 48, GONE = 56, PORT = 55, OUT = 58, LANDED = 69, FADE = 83;
    public static final float LENGTH = FADE;

    public record Pose(boolean shown, double x, double y, double z, double scale, double spin) {}

    static double clamp(double v) { return v < 0 ? 0 : v > 1 ? 1 : v; }
    public static double seg(double t, double a, double b) { return clamp((t - a) / (b - a)); }
    static double ein(double t) { return t * t; }
    static double eout(double t) { return 1 - (1 - t) * (1 - t); }
    static double eio(double t) { return t * t * (3 - 2 * t); }
    /** Ease out past the mark and back. */
    static double back(double t, double k) { t -= 1; return 1 + t * t * ((k + 1) * t + k); }

    /** The port an item comes out of, for side -1 (left pillar) or +1 (right) and a face. */
    public static double[] port(int side, int face) {
        double px = side < 0 ? 5.5 : 26.5;
        return switch (face) {
            case FRONT -> new double[]{px, 9, 1.9};
            case BACK -> new double[]{px, 8, 14.1};
            default -> new double[]{side < 0 ? 0 : 32, 8, 8};
        };
    }
    /** The way out of a port. */
    static double[] away(int side, int face) {
        return switch (face) { case FRONT -> new double[]{0, 0, -1}; case BACK -> new double[]{0, 0, 1}; default -> new double[]{side, 0, 0}; };
    }

    public static Pose item(double t, int side, int face) {
        if (t >= 11.5 && t < GONE) {
            double y = 26.5 - 15.5 * eio(seg(t, BLOOM, SUNK)) + 0.5 * Math.sin(Math.max(0, t - SUNK) / 4.0) * seg(t, SUNK, SUNK + 4);
            double x = 16 + side * 4.2 * ein(seg(t, LEAN, GONE));
            double sc = back(seg(t, 11.5, BLOOM), 1.7) * (1 - ein(seg(t, LEAN + 1, GONE)));
            double spin = 540 * eout(seg(t, 11.5, SUNK)) + 25 * side * eio(seg(t, SUNK + 4, LEAN + 2));
            return new Pose(sc > 0.01, x, y, 8, Math.max(0, sc), spin);
        }
        if (t >= OUT && t < FADE) {
            double[] p = port(side, face), a = away(side, face);
            double k = 6.5 * eout(seg(t, OUT, LANDED)) + 0.5;
            double sc = back(seg(t, OUT, OUT + 5), 2.2) * (1 - eio(seg(t, FADE - 8, FADE)));
            double hop = 0.7 * Math.sin(Math.PI * seg(t, LANDED, LANDED + 6));       // follow-through: one small hop as it lands
            return new Pose(sc > 0.01, p[0] + a[0] * k, p[1] - 3.5 * eio(seg(t, OUT, LANDED)) + hop, p[2] + a[2] * k, Math.max(0, sc), 0);
        }
        return new Pose(false, 0, 0, 0, 0, 0);
    }

    /** How much each part lights up for this item, 0..1+: the top orb, the rings, the side's rune strip, orb and port. */
    public static double orb(double t) { return 1.4 * eout(seg(t, 0, CHARGE)) * (1 - eio(seg(t, BLOOM, 32))); }
    public static double lift(double t) { return 0.9 * eout(seg(t, 0, CHARGE)) * (1 - eio(seg(t, BLOOM, 35))); }
    public static double rings(double t) { return 0.9 * eout(seg(t, SUNK, LEAN)) * (1 - eio(seg(t, 60, 80))); }
    public static double strip(double t) { return 1.8 * eout(seg(t, SUNK, LEAN)) * (1 - eio(seg(t, 61, FADE))); }
    public static double sideOrb(double t) { return 1.2 * eout(seg(t, 43, 51)) * (1 - eio(seg(t, 61, FADE))); }
    public static double portFlash(double t) { return 2.0 * eout(seg(t, PORT, PORT + 4)) * (1 - eio(seg(t, PORT + 4, 77))); }
}
