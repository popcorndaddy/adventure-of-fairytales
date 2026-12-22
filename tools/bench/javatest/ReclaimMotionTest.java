import com.aof.industry.reclaim.ReclaimMotion;
import com.aof.industry.reclaim.ReclaimMotion.Pose;

/** The Reclaimer's hammer: lies wholly on the anvil top at rest, never sinks into it, lands its face on the item at each blow. */
public class ReclaimMotionTest {
    static int pass, fail;
    static void check(String what, boolean ok) { if (ok) pass++; else { fail++; System.out.println("FAIL " + what); } }
    static double lo(Pose p, int from, int to) { double m = 99; double[][] c = ReclaimMotion.corners(p); for (int i = from; i < to; i++) m = Math.min(m, c[i][1]); return m; }
    public static void main(String[] a) {
        Pose rest = ReclaimMotion.hammer(0); double[][] rc = ReclaimMotion.corners(rest);
        check("at rest it lies on its side", rest.roll() == 90);
        check("lying on the anvil top", Math.abs(lo(rest, 0, 16) - ReclaimMotion.TOP) < 0.05);
        boolean on = true; for (double[] c : rc) on &= c[0] >= ReclaimMotion.X0 && c[0] <= ReclaimMotion.X1 && c[2] >= ReclaimMotion.Z0 && c[2] <= ReclaimMotion.Z1;
        check("wholly on the anvil top", on);
        double deepest = 99, worst = 0; Pose prev = null; boolean oneTurn = true;
        for (double t = 0; t <= ReclaimMotion.END; t += 0.05) {
            Pose p = ReclaimMotion.hammer(t);
            for (double[] c : ReclaimMotion.corners(p)) if (c[0] >= ReclaimMotion.X0 && c[0] <= ReclaimMotion.X1 && c[2] >= ReclaimMotion.Z0 && c[2] <= ReclaimMotion.Z1) deepest = Math.min(deepest, c[1]);
            oneTurn &= Math.abs(p.roll()) < 1e-6 || Math.abs(p.swing()) < 1e-6;
            if (prev != null) worst = Math.max(worst, Math.abs(p.y() - prev.y()) + Math.abs(p.z() - prev.z()) + Math.abs(p.swing() - prev.swing()) / 10 + Math.abs(p.roll() - prev.roll()) / 10);
            prev = p;
        }
        check("one turn at a time", oneTurn);
        check("never into the anvil (" + deepest + ")", deepest >= ReclaimMotion.TOP - 0.06);
        check("no pops (" + worst + ")", worst < 1.2);
        for (double c : new double[]{ReclaimMotion.TAP1, ReclaimMotion.TAP2, ReclaimMotion.BREAK}) {
            Pose p = ReclaimMotion.hammer(c); double[][] k = ReclaimMotion.corners(p);
            double x0 = 99, x1 = -99; for (int i = 0; i < 8; i++) { x0 = Math.min(x0, k[i][0]); x1 = Math.max(x1, k[i][0]); }
            check("blow at " + c + " lands the face on the item", Math.abs(lo(p, 0, 8) - (ReclaimMotion.TOP + ReclaimMotion.PX)) < 0.06);
            check("blow at " + c + " is over the item", x0 < ReclaimMotion.IX && ReclaimMotion.IX < x1);
        }
        check("lying down again at the end", ReclaimMotion.hammer(ReclaimMotion.END).roll() == 90);
        check("wakes with a rock onto its edge", Math.abs(ReclaimMotion.hammer(2).roll() - 90) > 4);
        for (double c : new double[]{ReclaimMotion.TAP1, ReclaimMotion.TAP2})
            check("holds on contact a tick at " + c, Math.abs(ReclaimMotion.hammer(c + 0.9).swing()) < 1e-6);
        check("the last blow holds three ticks (its weight)", Math.abs(ReclaimMotion.hammer(ReclaimMotion.BREAK + 2.9).swing()) < 1e-6);
        check("the big wind-up keeps moving while it gathers itself", ReclaimMotion.hammer(57).swing() != ReclaimMotion.hammer(61).swing());
        check("settles with a small rock", Math.abs(ReclaimMotion.hammer(95).roll() - 90) > 2);
        double zmax = -99; for (double[] c : rc) zmax = Math.max(zmax, c[2]);
        double zmin = 99; for (double[] c : rc) zmin = Math.min(zmin, c[2]);
        check("rests behind the item (" + zmin + ")", zmin > ReclaimMotion.IZ + 2.4);
        System.out.println(pass + " passed, " + fail + " failed");
        if (fail > 0) System.exit(1);
    }
}
