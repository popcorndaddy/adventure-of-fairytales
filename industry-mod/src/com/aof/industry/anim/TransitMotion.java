package com.aof.industry.anim;

/**
 * An item the Assembler sends floating through the air: from the storage that holds it to a machine, and the machine's result
 * back to the Assembler (spec: "jobs travel to and from machines as floating items"). Pure Java so it can be tested.
 * Beat sheet, in ticks, for a trip of {@code d} blocks (travel time T = 6 + 4d, kept between 10 and 40):
 *    0-5      lift: it rises out of the block it leaves, growing from half size, and overshoots a little
 *    5-8      hangs a moment, turning, as if taking aim
 *    8-8+T    travels on a low arc (higher for longer trips), easing out and in; it leans into the way it's going
 *    +0-3     arrives: settles over the block it's going into, dipping past and back
 *    +3-8     sinks in, shrinking, and is taken
 * It turns slowly the whole time (one turn in two seconds), and bobs a little while it hangs and settles.
 * Positions are in blocks; the start and end points are the tops of the two blocks.
 */
public final class TransitMotion {
    private TransitMotion() {}
    public static final double LIFT = 5, AIM = 3, ARRIVE = 3, SINK = 5, RISE = 0.5, TURN = 9, LEAN = 14;

    /** Where it is, which way it faces (yaw, degrees), how far it leans forward (degrees), its size, and the way it travels. */
    public record Pose(double x, double y, double z, double yaw, double lean, double scale, double heading, boolean gone) {}

    public static double travel(double d) { return Math.max(10, Math.min(40, Math.round(6 + 4 * d))); }
    public static double duration(double d) { return LIFT + AIM + travel(d) + ARRIVE + SINK; }
    static double arc(double d) { return Math.min(2, 0.35 + 0.2 * d); }

    static double clamp(double v) { return Math.max(0, Math.min(1, v)); }
    static double smoother(double k) { return k * k * k * (k * (k * 6 - 15) + 10); }
    static double backOut(double k, double s) { k -= 1; return 1 + k * k * ((s + 1) * k + s); }

    public static Pose at(double t, double[] from, double[] to) {
        double dx = to[0] - from[0], dy = to[1] - from[1], dz = to[2] - from[2], d = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double T = travel(d), t1 = LIFT, t2 = t1 + AIM, t3 = t2 + T, t4 = t3 + ARRIVE, t5 = t4 + SINK;
        double heading = Math.toDegrees(Math.atan2(dx, dz)), yaw = TURN * t, x, y, z, lean = 0, scale = 1;
        if (t < t1) {                                            // lift
            double k = clamp(t / t1), e = backOut(k, 1.4);
            x = from[0]; z = from[2]; y = from[1] - 0.3 + (RISE + 0.3) * e; scale = 0.5 + 0.5 * Math.min(1, k * 1.5);
        } else if (t < t2) {                                     // aim
            double k = clamp((t - t1) / AIM);
            x = from[0]; z = from[2]; y = from[1] + RISE + 0.03 * Math.sin(k * Math.PI);
        } else if (t < t3) {                                     // travel
            double k = clamp((t - t2) / T), e = smoother(k);
            x = from[0] + dx * e; z = from[2] + dz * e; y = from[1] + RISE + dy * e + arc(d) * 4 * e * (1 - e);
            double speed = 30 * k * k * (1 - k) * (1 - k);          // smootherstep's slope, 1 at the middle
            lean = LEAN * (1 - 2 * k) * speed;                       // leans in as it speeds up, back as it slows
        } else if (t < t4) {                                     // arrive: dip past and come back
            double k = clamp((t - t3) / ARRIVE);
            x = to[0]; z = to[2]; y = to[1] + RISE - 0.08 * Math.sin(k * Math.PI);
        } else {                                                 // sink in and shrink
            double k = clamp((t - t4) / SINK), e = k * k;
            x = to[0]; z = to[2]; y = to[1] + RISE - (RISE + 0.35) * e; scale = 1 - 0.6 * e;
        }
        return new Pose(x, y, z, yaw, lean, scale, heading, t >= t5);
    }
}
