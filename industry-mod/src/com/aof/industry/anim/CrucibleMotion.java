package com.aof.industry.anim;

/**
 * The Alloy Crucible's pour (look approved by Colten, 20 Dec), in ticks from pulling the lever. Beat sheet:
 * 0-6 the pot leans back as its weight shifts; 6-24 it tips over; 18 metal runs out along the spout; 21 it falls off the
 * front edge; 24-48 the mould fills while the pot sways; 43-48 the stream thins and lets go; 48-62 the pot swings home,
 * past level, and settles by about 80; 52-90 the metal in the mould cools from orange to its own colour; 90 it's done.
 * No Minecraft classes: unit-tested by CrucibleTest. tools/industry_art/crucible/preview.py draws the same numbers.
 */
public final class CrucibleMotion {
    private CrucibleMotion() {}
    public static final double FULL = 42;
    public static final int FLOW = 18, FALL = 21, THIN = 43, STOP = 48, HOME = 62, DONE = 90;

    private static double ease(double t) { return t * t * (3 - 2 * t); }
    private static double clamp(double t) { return Math.max(0, Math.min(1, t)); }

    /** How far the pot is tipped, in degrees (forward is positive). */
    public static double angle(double t) {
        if (t < 0) return 0;
        if (t < 6) return -4 * Math.sin(Math.PI / 2 * t / 6);
        if (t < 24) return -4 + (FULL + 4) * ease((t - 6) / 18);
        if (t < 48) return FULL + 1.2 * Math.sin((t - 24) * 0.45);
        double end = FULL + 1.2 * Math.sin(24 * 0.45);
        if (t < HOME) return end - (end + 4) * ease((t - 48) / 14);
        return -4 * Math.exp(-(t - HOME) / 5) * Math.cos((t - HOME) * 0.55);
    }
    /** How much metal is still in the pot (1 to 0). */
    public static double left(double t) { return 1 - clamp((t - 19) / 27); }
    /** How far along the spout the metal has run (0 to 1). */
    public static double run(double t) { return t < FLOW || t >= STOP ? 0 : clamp((t - FLOW) / 3); }
    /** The stream's width (1 = full). */
    public static double width(double t) { return t < THIN ? 1 : Math.max(0.35, 1 - (t - THIN) / 7); }
    /** How far the front of the stream has fallen, in pixels; it speeds up as it goes. */
    public static double fallen(double t) { return t < FALL ? 0 : 0.45 * (t - 20) * (t - 20); }
    /** How far the stream's tail has dropped away from the spout, in pixels. */
    public static double tail(double t) { return t < 46 ? 0 : (t - 45) * 1.3; }
    /** How full the mould is (0 to 1). */
    public static double mould(double t) { return clamp((t - 24) / 24); }
    /** How far the metal in the mould has cooled (0 glowing, 1 cold). */
    public static double cooled(double t) { return clamp((t - 52) / (DONE - 54)); }
}
