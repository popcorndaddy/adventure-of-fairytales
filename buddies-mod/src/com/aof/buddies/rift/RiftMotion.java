package com.aof.buddies.rift;

/**
 * How a rift moves, with no Minecraft in it (tested by tools/bench/javatest/run_rift.sh and drawn by
 * tools/rift_art/preview.py from the same numbers). Beat sheet, in ticks (owner's animation directive):
 * <pre>
 *  0-8    anticipation  a hairline of light splits the air, growing slowly then faster up and down from chest height, crackling
 *  8-18   action        it tears open sideways, overshooting a little (ease out back)
 *  18-30  follow-through the torn edges wobble and settle (damped spring)
 *  hold                 it breathes: width and jagged edges drift slowly, edges pulse
 *  close 0-3            anticipation: it bulges slightly, as if resisting
 *  close 3-8            it snaps shut to a line (ease in)
 *  close 8-10           the line pinches to a point and flashes out
 * </pre>
 * Width and height are in blocks; the rift stands with its bottom at y = 0.
 */
public final class RiftMotion {
    public static final int LINE = 8, TEAR = 18, SETTLE = 30, CLOSE = 10;
    public static final float HEIGHT = 2.2f, WIDTH = .95f;
    private RiftMotion() {}

    static float clamp(float v) { return v < 0 ? 0 : v > 1 ? 1 : v; }
    static float easeOutCubic(float t) { t = clamp(t); float u = 1 - t; return 1 - u * u * u; }
    static float easeInCubic(float t) { t = clamp(t); return t * t * t; }
    static float easeOutBack(float t) { t = clamp(t); float c = 1.3f, u = t - 1; return 1 + (c + 1) * u * u * u + c * u * u; }
    static float smooth(float t) { t = clamp(t); return t * t * (3 - 2 * t); }

    /** Height at age t (ticks, may be fractional); {@code c} is ticks since it began closing, or a negative number. */
    public static float height(float t, float c) {
        float h = t < LINE ? HEIGHT * (.05f + .7f * smooth(t / LINE)) : HEIGHT * (.75f + .25f * easeOutCubic((t - LINE) / (TEAR - LINE)));
        if (c >= 8) h *= 1 - easeInCubic((c - 8) / 2f);                       // pinches to a point
        return Math.max(0, h);
    }

    /** Full width at age t. */
    public static float width(float t, float c) {
        float w;
        if (t < LINE) w = .035f + .01f * (float) Math.sin(t * 2.3);           // a crackling hairline
        else if (t < TEAR) w = .035f + (WIDTH - .035f) * easeOutBack((t - LINE) / (TEAR - LINE));
        else if (t < SETTLE) {
            float s = (t - TEAR) / (SETTLE - TEAR);
            w = WIDTH * (1 + .05f * (float) (Math.cos(s * Math.PI * 2.5) * Math.exp(-s * 3.2)) - .05f * (float) Math.exp(-s * 8));
        } else w = WIDTH * (1 + .035f * (float) Math.sin((t - SETTLE) * .15));
        if (c >= 0) {
            float bulge = c < 3 ? .06f * (float) Math.sin(c / 3 * Math.PI / 2) : .06f * (1 - clamp((c - 3) / 2f));
            float shut = c < 3 ? 0 : easeInCubic((c - 3) / 5f);
            w = Math.max(.02f, w * (1 + bulge) * (1 - shut * .97f));
        }
        return w;
    }

    /** How ragged the edges are, 0..1: wild while tearing and closing, calm when held open. */
    public static float jag(float t, float c) {
        float j = t < LINE ? .6f : t < TEAR ? 1 : t < SETTLE ? 1 - .6f * (t - TEAR) / (SETTLE - TEAR) : .4f;
        if (c >= 0) j = Math.max(j, .4f + .6f * clamp(c / 4));
        return j;
    }

    /** Edge glow, 0..1+: a flash as it tears, a slow pulse held open, a last flash as it shuts. */
    public static float glow(float t, float c) {
        float g = t < LINE ? .7f + .3f * (float) Math.sin(t * 3.1) : t < SETTLE ? 1 + .6f * (float) Math.exp(-(t - LINE) / 4) : .85f + .15f * (float) Math.sin((t - SETTLE) * .21);
        if (c >= 8) g = 1.6f * (1 - clamp((c - 8) / 2f)) + .2f;
        return g;
    }

    /** Smooth, never-stepped noise for edge point i at time t, about -1..1. */
    public static float noise(int i, float t) {
        return (float) (Math.sin(i * 2.17 + t * .31) * .5 + Math.sin(i * 5.03 - t * .53) * .3 + Math.sin(i * 11.3 + t * .9) * .2);
    }

    /**
     * The outline as x, y pairs: {@code rows} points up the right edge, then back down the left, a pointed lens with
     * torn edges. Bottom at y = 0.
     */
    public static float[] outline(float t, float c, int rows) {
        float h = height(t, c), w = width(t, c) / 2, j = jag(t, c);
        float bottom = (HEIGHT - h) / 2;                                        // grows from the middle outward
        float[] out = new float[rows * 4];
        for (int side = 0; side < 2; side++)
            for (int r = 0; r < rows; r++) {
                int k = side == 0 ? r : rows - 1 - r;
                float v = (float) k / (rows - 1);
                float lens = (float) Math.pow(Math.sin(Math.PI * v), .8);
                float rag = 1 + j * .28f * noise(k + side * 31, t);
                float x = w * lens * rag * (side == 0 ? 1 : -1);
                int o = (side * rows + r) * 2;
                out[o] = x; out[o + 1] = bottom + h * v;
            }
        return out;
    }
}
