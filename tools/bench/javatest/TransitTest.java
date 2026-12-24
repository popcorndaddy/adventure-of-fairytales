import com.aof.industry.anim.TransitMotion;

/** Checks the floating item's trip: it starts and ends inside its blocks, never jumps, arcs above both ends, and leans gently. */
public class TransitTest {
    static int passes, fails;
    static void ok(String name, boolean cond, Object detail) { if (cond) passes++; else fails++; System.out.println((cond ? "PASS " : "FAIL ") + name + (cond ? "" : "  " + detail)); }
    public static void main(String[] a) {
        for (double[][] trip : new double[][][]{{{0, 1, 0}, {1, 1, 0}}, {{0, 1, 0}, {3, 2, 1}}, {{0, 1, 0}, {12, 1, 9}}}) {
            double[] f = trip[0], to = trip[1]; double d = Math.hypot(Math.hypot(to[0] - f[0], to[1] - f[1]), to[2] - f[2]), D = TransitMotion.duration(d);
            String n = "trip of " + Math.round(d * 10) / 10.0 + ": ";
            var p0 = TransitMotion.at(0, f, to); var pE = TransitMotion.at(D - 1e-6, f, to);
            ok(n + "starts inside the block it leaves, small", p0.y() < f[1] && p0.scale() <= 0.5 + 1e-9, p0);
            ok(n + "ends inside the block it goes into, small", pE.y() < to[1] && pE.scale() < 0.5 && Math.abs(pE.x() - to[0]) < 1e-9, pE);
            ok(n + "is gone once it has sunk in", TransitMotion.at(D, f, to).gone() && !TransitMotion.at(D - 1, f, to).gone(), "");
            double worst = 0, top = -9, maxLean = 0, worstTurn = 0;
            for (double t = 0.25; t <= D; t += 0.25) { var p = TransitMotion.at(t, f, to); var q = TransitMotion.at(t - 0.25, f, to);
                worst = Math.max(worst, Math.hypot(Math.hypot(p.x() - q.x(), p.y() - q.y()), p.z() - q.z())); top = Math.max(top, p.y());
                maxLean = Math.max(maxLean, Math.max(Math.abs(p.pitch()), Math.abs(p.roll())));
                worstTurn = Math.max(worstTurn, Math.max(Math.abs(p.pitch() - q.pitch()), Math.max(Math.abs(p.roll() - q.roll()), Math.abs(p.yaw() - q.yaw())))); }
            ok(n + "never jumps (under 0.12 blocks a quarter tick)", worst < 0.12, worst);
            ok(n + "turns slowly (under 3 degrees a quarter tick on any axis)", worstTurn < 3, worstTurn);
            var a0 = TransitMotion.at(1, f, to); var aE = TransitMotion.at(D - 2, f, to);
            ok(n + "lifts off and lands upright", Math.abs(a0.pitch()) < 1 && Math.abs(a0.roll()) < 1 && Math.abs(aE.pitch()) < 1 && Math.abs(aE.roll()) < 1, a0 + " / " + aE);
            ok(n + "glows on the way, the glow fading as it sinks in", TransitMotion.at(D / 2, f, to).glow() > 0.99 && aE.glow() < 0.5 && a0.glow() < 0.3, aE.glow());
            ok(n + "arcs above both ends", top > Math.max(f[1], to[1]) + 0.5, top);
            ok(n + "tumbles, but not wildly (under 45 degrees)", maxLean <= 45, maxLean);
            ok(n + "takes its time (2 to 5 seconds)", D >= 40 && D <= 100, D);
        }
        System.out.println(passes + " passed, " + fails + " failed");
        if (fails > 0) System.exit(1);
    }
}
