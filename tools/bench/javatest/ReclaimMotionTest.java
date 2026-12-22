import com.aof.industry.reclaim.ReclaimMotion;

/** The Reclaimer's hammer: lies on the anvil at rest, never sinks into it, lands its face on the item at each blow, no pops. */
public class ReclaimMotionTest {
    static int pass, fail;
    static void check(String what, boolean ok) { if (ok) pass++; else { fail++; System.out.println("FAIL " + what); } }
    public static void main(String[] a) {
        var rest = ReclaimMotion.hammer(0);
        check("at rest it lies on its side", rest.roll() == 90);
        check("lying on the anvil, not above it", Math.abs(ReclaimMotion.head(rest)[0] - ReclaimMotion.TOP) < 0.05);
        double worst = 0, deepest = 99; ReclaimMotion.Pose prev = null;
        for (double t = 0; t <= ReclaimMotion.END; t += 0.05) {
            var p = ReclaimMotion.hammer(t); double[] h = ReclaimMotion.head(p);
            if (h[2] > 2 && h[1] < 14) deepest = Math.min(deepest, h[0]);
            if (prev != null) worst = Math.max(worst, Math.abs(p.y() - prev.y()) + Math.abs(p.z() - prev.z()) + Math.abs(p.swing() - prev.swing()) / 10 + Math.abs(p.roll() - prev.roll()) / 10);
            check("only one turn at a time at " + t, Math.abs(p.roll()) < 1e-6 || Math.abs(p.swing()) < 1e-6);
            prev = p;
        }
        check("never into the anvil (lowest " + deepest + ")", deepest >= ReclaimMotion.TOP - 0.06);
        check("no pops (" + worst + ")", worst < 1.2);
        for (double c : new double[]{ReclaimMotion.TAP1, ReclaimMotion.TAP2, ReclaimMotion.BREAK}) {
            double[] h = ReclaimMotion.head(ReclaimMotion.hammer(c));
            check("blow at " + c + " lands its face on the item (" + h[0] + ")", Math.abs(h[0] - (ReclaimMotion.TOP + ReclaimMotion.PX)) < 0.06);
            check("blow at " + c + " is over the item", h[1] < ReclaimMotion.ITEM_Z && ReclaimMotion.ITEM_Z < h[2]);
        }
        check("winds up high before the last blow", ReclaimMotion.hammer(55).swing() < -110);
        check("lying down again at the end", ReclaimMotion.hammer(ReclaimMotion.END).roll() == 90);
        System.out.println(pass + " passed, " + fail + " failed");
        if (fail > 0) System.exit(1);
    }
}
