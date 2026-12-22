import com.aof.industry.vat.VatMotion;
import com.aof.industry.vat.VatMotion.Pose;

/** The Mixing Vat's paddle: never through the rim or out of the pot, no pops between beats, rests against the north or south rim. */
public class VatMotionTest {
    static int pass, fail;
    static void check(String what, boolean ok) { if (ok) pass++; else { fail++; System.out.println("FAIL " + what); } }
    static double jump(Pose a, Pose b) {
        return Math.abs(a.bx() - b.bx()) + Math.abs(a.by() - b.by()) + Math.abs(a.bz() - b.bz()) + Math.abs(a.tx() - b.tx()) + Math.abs(a.ty() - b.ty()) + Math.abs(a.tz() - b.tz());
    }
    static boolean clear(Pose p) {
        double[] r = VatMotion.atRim(p); double in = VatMotion.INSIDE - VatMotion.STICK;
        double br = Math.hypot(p.bx(), p.bz()) + Math.hypot(VatMotion.BLADE_W, VatMotion.BLADE_T);
        return Math.abs(r[0]) <= in + 1e-6 && Math.abs(r[1]) <= in + 1e-6 && br <= VatMotion.INSIDE && p.by() + VatMotion.BLADE_H < 0 && p.ty() > 4;
    }
    public static void main(String[] a) {
        double[] starts = {VatMotion.FIRST_REST, Math.PI / 2, 1.0};
        double[] stops = {-1, 3, 9, 25, 61.5, 200};
        double worst = 0; boolean allClear = true, restsNS = true, restsOnRim = true, stillAfter = true;
        for (double a0 : starts) for (double ts : stops) {
            Pose prev = null;
            double end = ts < 0 ? 400 : ts + VatMotion.STOP + 20;
            for (double t = 0; t <= end; t += 0.05) {
                Pose p = VatMotion.pose(a0, t, ts);
                allClear &= clear(p);
                if (prev != null) worst = Math.max(worst, jump(prev, p));
                prev = p;
            }
            if (ts >= 0) {
                Pose last = VatMotion.pose(a0, ts + VatMotion.STOP + 1, ts), later = VatMotion.pose(a0, ts + VatMotion.STOP + 50, ts);
                restsNS &= Math.abs(last.bx()) < 1e-6 && Math.abs(Math.abs(last.bz()) - 2.6) < 1e-6;
                double[] r = VatMotion.atRim(last); restsOnRim &= Math.abs(Math.abs(r[1]) - (VatMotion.INSIDE - VatMotion.STICK)) < 1e-6;
                stillAfter &= jump(last, later) < 1e-9;
                double ra = VatMotion.restAngle(a0, ts);
                check("restAngle matches the pose (" + a0 + ", " + ts + ")", Math.abs(Math.sin(ra) * 2.6 - last.bz()) < 1e-6 && Math.abs(Math.cos(ra) * 2.6 - last.bx()) < 1e-6);
            }
        }
        check("stick within the rim and blade inside the pot, below the rim, all the time", allClear);
        check("no pops (" + worst + " px per 0.05 tick)", worst < 0.25);
        check("comes to rest at north or south", restsNS);
        check("rests against the rim", restsOnRim);
        check("still once settled", stillAfter);
        Pose r0 = VatMotion.pose(VatMotion.FIRST_REST, 0, -1);
        check("a stir starts from the rest pose", jump(r0, VatMotion.pose(VatMotion.FIRST_REST, 0, 0)) < 1e-9 && Math.abs(r0.bz() + 2.6) < 1e-9);
        check("lifts before it turns (anticipation)", VatMotion.pose(1, 4, -1).by() > VatMotion.pose(1, 0, -1).by() + 0.5);
        // one full turn in 2 seconds once up to speed, and it leans into the stir (handle ahead of the blade)
        Pose p1 = VatMotion.pose(0, 100, -1), p2 = VatMotion.pose(0, 140, -1);
        check("a turn takes 40 ticks", jump(p1, p2) < 1e-6);
        double lean = Math.toDegrees(Math.atan2(Math.hypot(p1.tx() - p1.bx(), p1.tz() - p1.bz()), p1.ty() - p1.by()));
        check("leans into the stir (" + lean + " deg)", lean > 12 && lean < 30);
        double fast = 0, slow = 99;                                           // the drag eases speed round the turn
        for (double t = 100; t < 140; t += 1) { Pose x = VatMotion.pose(0, t, -1), y = VatMotion.pose(0, t + 1, -1); double d = Math.hypot(x.bx() - y.bx(), x.bz() - y.bz()); fast = Math.max(fast, d); slow = Math.min(slow, d); }
        check("drags through one side and quickens through the other (" + slow + " to " + fast + ")", fast > slow * 1.8);
        System.out.println("VatMotion: " + pass + " passed, " + fail + " failed");
        if (fail > 0) System.exit(1);
    }
}
