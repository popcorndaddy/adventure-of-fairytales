package com.aof.industry.rune;

/**
 * Chapter 11's numbers and the ritual's motion, kept apart from Minecraft so the bench can check them.
 *
 * The ritual, beat by beat (owner approved the frames, 22 Dec; planned under docs/animation-directive.md). Ticks from the strike:
 *   0-6    anticipation: the stone ring sinks half a pixel, as if it gathers itself
 *   6-20   lift: it rises 5 pixels, overshooting a little and settling; its eight glyphs light one after another
 *   14-22  the ingredients rise off their pedestals
 *   22-50  they spiral in, faster in the middle of the turn, shrinking, each trailing a ribbon of its colour, and meet above the table
 *   48-60  the sigil's glyph is drawn in light where they met (a soft chime as it starts)
 *   62-68  a flash: a ring of light swells and fades, sparks fall
 *   62-70  the finished piece appears, popping in a touch larger and settling
 *   62-70  the ring falls, faster as it goes (it's heavy), lands with a thud a hair below rest
 *   70-80  and rebounds once, small, then rests; the glyphs dim
 *   80-     the result hovers, turning slowly, until it's taken
 * The ring turns a quarter turn across the whole ritual, easing in and out, so its glyph stones end where they began.
 */
public final class RuneRules {
    private RuneRules() {}
    public static final int PULL = 14, SPIRAL = 22, MEET = 50, DRAW = 48, DRAWN = 60, FLASH = 62, THUD = 70, END = 84;
    /** Heights above the table's block: the table top, where the ingredients meet, and an item floating on a pedestal. */
    public static final double TOP = 13 / 16.0, MEET_Y = TOP + 0.9, PEDESTAL_Y = 1.2;

    /** The item laid on the table rises to the meeting point as the others spiral in: {height above the top, size}. */
    public static double[] centreItem(double t) {
        if (t < SPIRAL) return new double[]{0.03, 1};
        if (t >= MEET) return new double[]{0.9, 0};
        double k = smoother((t - SPIRAL) / (MEET - SPIRAL));
        return new double[]{0.03 + 0.87 * k, 1 - 0.6 * k};
    }

    static double clamp(double v) { return Math.max(0, Math.min(1, v)); }
    static double smoother(double k) { k = clamp(k); return k * k * k * (k * (k * 6 - 15) + 10); }
    static double backOut(double k, double s) { k = clamp(k) - 1; return 1 + k * k * ((s + 1) * k + s); }
    static double easeIn(double k) { k = clamp(k); return k * k; }

    /** How far the stone ring has lifted, in pixels, at tick t (negative: below rest). */
    public static double ringLift(double t) {
        if (t <= 0 || t >= END) return 0;
        if (t < 6) return -0.5 * Math.sin(Math.PI / 2 * t / 6);                       // gathers itself
        if (t < 20) return -0.5 + 5.5 * backOut((t - 6) / 14, 1.4);                 // up, a little past, back
        if (t < FLASH) return 5 + 0.25 * Math.sin((t - 20) * 0.3);                   // hovers, breathing
        if (t < THUD) return 5 - 5.4 * easeIn((t - FLASH) / (THUD - FLASH));          // falls, heavy
        double k = (t - THUD) / (END - THUD);                                       // one small bounce, dying away
        return -0.4 * Math.cos(Math.PI * 1.5 * k) * (1 - k) * (1 - k);
    }

    /** How far the ring has turned, in degrees: a quarter turn across the ritual, easing in and out. */
    public static double ringTurn(double t) { return 90 * smoother((t - 6) / (THUD - 6)); }

    /** How bright glyph i (0-7) of the ring is at tick t: they light in turn while it lifts and dim as it settles. */
    public static double glyph(int i, double t) {
        double on = clamp((t - (7 + i * 1.6)) / 3);
        double off = 1 - clamp((t - 70) / 10);
        return Math.min(on, off);
    }

    /** Where an ingredient is: from the point above its pedestal (dx, dy, dz from the meeting point, in blocks) to the meeting
     *  point. Returns {dx, dy, dz, scale} relative to the meeting point; scale 0 once it has gone in. */
    public static double[] ingredient(double t, double dx, double dy, double dz) {
        if (t < PULL) return new double[]{dx, dy, dz, 1};
        if (t < SPIRAL) return new double[]{dx, dy + 0.5 * backOut((t - PULL) / (SPIRAL - PULL), 1.2), dz, 1};
        if (t >= MEET) return new double[]{0, 0, 0, 0};
        double k = smoother((t - SPIRAL) / (MEET - SPIRAL));
        double r0 = Math.hypot(dx, dz), a0 = Math.atan2(dz, dx), a = a0 + 1.4 * Math.PI * k, r = r0 * (1 - k);
        double y = (dy + 0.5) * (1 - k);
        return new double[]{Math.cos(a) * r, y, Math.sin(a) * r, (1 - 0.6 * k) * (1 - smoother((k - 0.85) / 0.15))};   // shrinks away as it goes in, no pop
    }

    /** How much of the sigil's glyph is drawn (0-1) and how bright it is. */
    public static double glyphDrawn(double t) { return smoother((t - DRAW) / (DRAWN - DRAW)); }
    public static double glyphAlpha(double t) { return t < DRAW ? 0 : t < 64 ? 1 : 1 - clamp((t - 64) / 6); }

    /** The flash: its size (blocks across) and how strong it is. */
    public static double flashSize(double t) { return t < FLASH ? 0 : 0.6 + 1.6 * (1 - Math.pow(1 - clamp((t - FLASH) / 6), 3)); }
    public static double flashAlpha(double t) { return t < FLASH ? 0 : 1 - clamp((t - FLASH) / 6); }

    /** The finished piece: its size (0 before it appears) and its height above the table top, in blocks. */
    public static double resultScale(double t) { return t < FLASH ? 0 : backOut((t - FLASH) / 8, 1.6); }
    public static double resultHeight(double t) {
        if (t < FLASH) return 0.9;
        return 0.9 - 0.35 * smoother((t - FLASH) / (END - FLASH)) + 0.04 * Math.sin(t * 0.08);
    }

    // ---- sigils ----
    /** Sigil slots: tiered machines get one more for each tier (base 1 to Moonsilver 4); the rest get 2. */
    public static int slots(boolean tiered, int tier) { return tiered ? Math.max(1, tier + 1) : 2; }

    /** Experience a Glean sigil banks at most: what it takes to reach level 30 from nothing (vanilla's formula). */
    public static int gleanCap() { return pointsToLevel(30); }
    /** Points it takes to reach a level from 0 (vanilla's experience curve). */
    public static int pointsToLevel(int level) {
        if (level <= 16) return level * level + 6 * level;
        if (level <= 31) return (int) (2.5 * level * level - 40.5 * level + 360);
        return (int) (4.5 * level * level - 162.5 * level + 2220);
    }
    /** Points one Bottle o' Enchanting costs (it gives 3 to 11 back, 7 on average). */
    public static final int BOTTLE_POINTS = 8;

    /** Resonance a kindled machine draws for a stretch of burning: 2 a tick. */
    public static long kindleCost(int ticks, int perTick) { return (long) ticks * perTick; }
}
