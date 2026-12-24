package com.aof.industry.anim;

/**
 * An item the Assembler sends floating through the air: from the storage that holds it to a machine, and the machine's result
 * back to the Assembler (spec: "jobs travel to and from machines as floating items"). Pure Java so it can be tested.
 * Owner, 22 Dec: slower, a faint purple glow round it, turning slowly through the air "like magic would in a movie", and a
 * block shown as a real 3D block. Beat sheet, in ticks, for a trip of {@code d} blocks (travel T = 12 + 6d, 16 to 60):
 *    0-8      lift: it rises out of the block it leaves, growing from half size, overshoots a little; the glow wakes
 *    8-14     hangs a moment, as if taking aim, starting to turn
 *    14-14+T  drifts on a low arc (higher for longer trips), easing out and in, slowly tumbling on all three axes
 *    +0-5     arrives: settles upright over the block it's going into, dipping past and back
 *    +5-13    sinks in, shrinking, the glow fading, and is taken
 * The turn never stops (one turn in two seconds; owner, 24 Dec: they looked stagnant, "twirl" more); the tumble swells in on the
 * way and dies out before it lands.
 * Positions are in blocks; the start and end points are the tops of the two blocks.
 */
public final class TransitMotion {
    private TransitMotion() {}
    public static final double LIFT = 8, AIM = 6, ARRIVE = 5, SINK = 8, RISE = 0.55, TURN = 9, TUMBLE_PITCH = 38, TUMBLE_ROLL = 26, LEAN = 8;

    /** Where it is; its yaw, pitch and roll (degrees); its size; how strong its glow is (0 to 1); and whether it's gone. */
    public record Pose(double x, double y, double z, double yaw, double pitch, double roll, double scale, double glow, boolean gone) {}

    public static double travel(double d) { return Math.max(16, Math.min(60, Math.round(12 + 6 * d))); }
    public static double duration(double d) { return LIFT + AIM + travel(d) + ARRIVE + SINK; }
    static double arc(double d) { return Math.min(2, 0.4 + 0.22 * d); }

    static double clamp(double v) { return Math.max(0, Math.min(1, v)); }
    static double smoother(double k) { return k * k * k * (k * (k * 6 - 15) + 10); }
    static double backOut(double k, double s) { k -= 1; return 1 + k * k * ((s + 1) * k + s); }

    public static Pose at(double t, double[] from, double[] to) {
        double dx = to[0] - from[0], dy = to[1] - from[1], dz = to[2] - from[2], d = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double T = travel(d), t1 = LIFT, t2 = t1 + AIM, t3 = t2 + T, t4 = t3 + ARRIVE, t5 = t4 + SINK;
        double x, y, z, scale = 1, glow = 1, tumble = 0, lean = 0;
        if (t < t1) {                                            // lift
            double k = clamp(t / t1), e = backOut(k, 1.2);
            x = from[0]; z = from[2]; y = from[1] - 0.3 + (RISE + 0.3) * e; scale = 0.5 + 0.5 * Math.min(1, k * 1.4); glow = k;
        } else if (t < t2) {                                     // aim
            double k = clamp((t - t1) / AIM);
            x = from[0]; z = from[2]; y = from[1] + RISE + 0.04 * Math.sin(k * Math.PI);
        } else if (t < t3) {                                     // drift
            double k = clamp((t - t2) / T), e = smoother(k);
            x = from[0] + dx * e; z = from[2] + dz * e; y = from[1] + RISE + dy * e + arc(d) * 4 * e * (1 - e);
            lean = LEAN * (1 - 2 * k) * 30 * k * k * (1 - k) * (1 - k);              // leans in as it speeds up, back as it slows
        } else if (t < t4) {                                     // arrive: settle upright, dip past and back
            double k = clamp((t - t3) / ARRIVE);
            x = to[0]; z = to[2]; y = to[1] + RISE - 0.08 * Math.sin(k * Math.PI);
        } else {                                                 // sink in, shrink, glow fades
            double k = clamp((t - t4) / SINK), e = k * k;
            x = to[0]; z = to[2]; y = to[1] + RISE - (RISE + 0.35) * e; scale = 1 - 0.6 * e; glow = 1 - k;
        }
        if (t >= t1 && t < t3) tumble = Math.pow(Math.sin(Math.PI * (t - t1) / (AIM + T)), 1.5);   // swells in from the aim, dies out as it arrives
        double pitch = tumble * TUMBLE_PITCH * Math.sin(2 * Math.PI * t / 50) + lean;
        double roll = tumble * TUMBLE_ROLL * Math.sin(2 * Math.PI * t / 37 + 1.3);
        return new Pose(x, y, z, TURN * t, pitch, roll, scale, glow, t >= t5);
    }
}
