package com.aof.industry.vat;

/**
 * The Mixing Vat's paddle, planned beat by beat (docs/animation-directive.md). No Minecraft classes, so it is unit-tested.
 *
 * <p>Positions are model pixels about the pot's centre (x and z from -8 to 8), with y measured from the top of the rim. The
 * paddle is a stick from the blade's centre (down in the brew) to the top of the handle.
 * <ol>
 *   <li><b>At rest</b> it leans against the middle of the north or south rim, blade in the brew, handle out over the side.</li>
 *   <li><b>Anticipation</b> (first 8 ticks of a stir): it lifts a little out of the brew as it gathers itself.</li>
 *   <li><b>Pick-up</b> (10 ticks): it swings upright and starts to turn, speeding up smoothly.</li>
 *   <li><b>Stirring</b>: one turn every 2 seconds, eased so it drags through one side and quickens through the other; the
 *       hand leads and the blade trails, so the stick leans into the stir.</li>
 *   <li><b>Slowing</b> (14 ticks): it loses speed smoothly and lays back towards the rim.</li>
 *   <li><b>Settling</b> (12 ticks): it slides round the rim to the nearer of north and south, then knocks once against the iron
 *       and comes to rest (10 ticks).</li>
 * </ol>
 */
public final class VatMotion {
    private VatMotion() {}

    public static final double TURN = 40, LIFT = 8, PICK_UP = 10, SLOW = 14, SLIDE = 12, KNOCK = 10;
    /** The whole stop, from the last stirring tick to stillness. */
    public static final double STOP = SLOW + SLIDE + KNOCK;
    /** Half the inside width of the rim, and the stick's and blade's half sizes. */
    public static final double INSIDE = 4.8, STICK = 0.5, BLADE_W = 1.5, BLADE_T = 0.5, BLADE_H = 1.75;
    static final double REST_BLADE = 2.6, REST_TOP = 8.55, REST_TOP_Y = 6.5, BLADE_Y = -2.6;
    static final double STIR_BLADE = 2.4, STIR_TOP = 3.2, STIR_LEAD = 1.4, STIR_TOP_Y = 8, DRAG = 0.5;
    /** The paddle's rest angle when it has never been used: leaning against the north rim. */
    public static final double FIRST_REST = -Math.PI / 2;

    /** Blade centre and handle top, in pot pixels (y from the rim top). */
    public record Pose(double bx, double by, double bz, double tx, double ty, double tz) {}

    static double smooth(double u) { u = Math.max(0, Math.min(1, u)); return u * u * (3 - 2 * u); }
    private static final double W = 2 * Math.PI / TURN;

    /** How far round it has turned {@code t} ticks into a stir (no stop). */
    static double turned(double t) {
        if (t <= 0) return 0;
        if (t < PICK_UP) { double u = t / PICK_UP; return W * PICK_UP * (u * u * u - u * u * u * u / 2); }
        return W * PICK_UP / 2 + W * (t - PICK_UP);
    }
    static double speed(double t) { return W * smooth(t / PICK_UP); }
    /** How far round it turns while slowing, {@code w} ticks after the stop. */
    static double coasted(double ts, double w) {
        double v = Math.max(0, Math.min(1, w / SLOW));
        return speed(ts) * SLOW * (v - v * v * v + v * v * v * v / 2);
    }
    /** The nearer of north and south to angle a, as an angle within half a turn of a. */
    static double nearestRest(double a) {
        double k = Math.round((a - Math.PI / 2) / Math.PI);
        return Math.PI / 2 + k * Math.PI;
    }
    /** Where the paddle comes to rest after a stir that began at angle a0 and stopped ts ticks in. */
    public static double restAngle(double a0, double ts) { return nearestRest(a0 + turned(ts) + coasted(ts, SLOW)); }

    /**
     * The paddle {@code t} ticks after a stir began at rest angle {@code a0}. {@code ts} is how many ticks the stir lasted
     * before it stopped, or -1 while it is still going.
     */
    public static Pose pose(double a0, double t, double ts) {
        boolean stopped = ts >= 0 && t > ts;
        double a, b, lift = 0, knock = 0;
        if (!stopped) {
            a = a0 + turned(t); b = smooth(t / PICK_UP);
            if (t < LIFT) lift = 0.8 * Math.sin(Math.PI * t / LIFT);
        } else {
            double w = t - ts, bs = smooth(ts / PICK_UP);
            double end = a0 + turned(ts) + coasted(ts, SLOW);
            a = a0 + turned(ts) + coasted(ts, w);
            b = bs * (1 - smooth(w / SLOW));
            if (ts < LIFT) lift = 0.8 * Math.sin(Math.PI * ts / LIFT) * (1 - smooth(w / SLOW));
            if (w > SLOW) a = end + (nearestRest(end) - end) * smooth((w - SLOW) / SLIDE);
            double k = w - SLOW - SLIDE;
            if (k > 0 && k < KNOCK) knock = -0.6 * Math.exp(-k / 2.5) * Math.abs(Math.sin(k * 1.6));   // bounces off the iron, falls back
        }
        double shown = a - DRAG * b * Math.sin(a);                 // the drag: slower through one side, quicker through the other
        double c = Math.cos(shown), s = Math.sin(shown), cl = Math.cos(shown + STIR_LEAD), sl = Math.sin(shown + STIR_LEAD);
        double rt = REST_TOP + knock;
        double bx = lerp(REST_BLADE * c, STIR_BLADE * c, b), bz = lerp(REST_BLADE * s, STIR_BLADE * s, b);
        double tx = lerp(rt * c, STIR_TOP * cl, b), tz = lerp(rt * s, STIR_TOP * sl, b);
        double by = BLADE_Y + lift, ty = lerp(REST_TOP_Y, STIR_TOP_Y, b) + lift;
        return new Pose(bx, by, bz, tx, ty, tz);
    }
    static double lerp(double x, double y, double k) { return x + (y - x) * k; }

    /** Where the stick crosses the rim's top, for clearance checks. */
    public static double[] atRim(Pose p) {
        double f = (0 - p.by()) / (p.ty() - p.by());
        return new double[]{p.bx() + f * (p.tx() - p.bx()), p.bz() + f * (p.tz() - p.bz())};
    }
}
