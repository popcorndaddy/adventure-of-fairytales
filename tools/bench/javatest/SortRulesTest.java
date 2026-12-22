import com.aof.industry.sorting.SortRules;
import com.aof.industry.sorting.SortRules.Spot;
import com.aof.industry.sorting.SortRules.Why;
import com.aof.industry.sorting.SortMotion;
import java.util.*;

/** The Sorting Station's rules (filter, where it is, remembered home, family, overflow, wait) and its item motion. */
public class SortRulesTest {
    static int pass, fail;
    static void check(String what, boolean ok) { if (ok) pass++; else { fail++; System.out.println("FAIL " + what); } }
    static Spot spot(int x, int has, int family, int room) { Spot s = new Spot(x, 0, 0); s.has = has; s.family = family; s.room = room; s.empty = has == 0 && family == 0; return s; }
    public static void main(String[] a) {
        // where it is now: the chest holding most
        List<Spot> l = List.of(spot(0, 5, 5, 10), spot(10, 30, 30, 10), spot(20, 0, 40, 10));
        var c = SortRules.choose(l, null);
        check("goes to the chest holding most of it", c.to() == 1 && c.why() == Why.HERE);
        // a filter wins, even over a chest holding more
        Spot f = spot(30, 0, 0, 64); f.filtered = true; f.takes = true;
        c = SortRules.choose(List.of(spot(0, 50, 50, 10), f), null);
        check("a filter that takes it wins", c.to() == 1 && c.why() == Why.FILTER);
        // a filtered chest for something else is never used
        Spot g = spot(0, 9, 9, 64); g.filtered = true; g.takes = false;
        c = SortRules.choose(List.of(g, spot(10, 0, 1, 64)), null);
        check("a filter for something else keeps it out", c.to() == 1 && c.why() == Why.FAMILY);
        // remembered home, run dry, still wins over the family chest
        c = SortRules.choose(List.of(spot(0, 0, 0, 64), spot(10, 0, 50, 64)), new long[]{0, 0, 0});
        check("an empty remembered home is still its home", c.to() == 0 && c.why() == Why.HOME);
        // moved by hand: where it is now beats the remembered home
        c = SortRules.choose(List.of(spot(0, 0, 0, 64), spot(10, 3, 3, 64)), new long[]{0, 0, 0});
        check("moving it by hand moves its home", c.to() == 1 && c.why() == Why.HERE);
        // a tie goes to the remembered home
        c = SortRules.choose(List.of(spot(0, 4, 4, 64), spot(10, 4, 4, 64)), new long[]{10, 0, 0});
        check("a tie goes to its home", c.to() == 1);
        // had a home that's gone: waits instead of guessing by family
        c = SortRules.choose(List.of(spot(10, 0, 50, 64)), new long[]{0, 0, 0});
        check("a lost home doesn't guess by family", !c.sends() && c.why() == Why.WAIT);
        // nothing known: waits
        c = SortRules.choose(List.of(spot(0, 0, 0, 64)), null);
        check("nothing to go on: it waits", !c.sends() && c.why() == Why.WAIT);
        // full: overflow to the nearest empty or same chest within two blocks
        c = SortRules.choose(List.of(spot(0, 64, 64, 0), spot(1, 0, 0, 64), spot(5, 0, 0, 64)), null);
        check("full: overflow to the touching empty chest", c.to() == 1 && c.why() == Why.OVERFLOW && c.full() == 0);
        c = SortRules.choose(List.of(spot(0, 64, 64, 0), spot(2, 0, 20, 64)), null);
        check("overflow never into a chest of other things", !c.sends() && c.why() == Why.FULL && c.full() == 0);
        c = SortRules.choose(List.of(spot(0, 64, 64, 0), spot(3, 0, 0, 64)), null);
        check("overflow reaches one block away, no further", !c.sends() && c.why() == Why.FULL);
        Spot fo = spot(1, 0, 0, 64); fo.filtered = true; fo.takes = false; fo.empty = true;
        c = SortRules.choose(List.of(spot(0, 64, 64, 0), fo), null);
        check("a filter keeps a chest out of the overflow", !c.sends() && c.why() == Why.FULL);

        // motion: never pops (no jump bigger than a pixel between 1/20 tick samples while shown), ends invisible
        for (int side : new int[]{-1, 1}) for (int face = 0; face < 3; face++) {
            SortMotion.Pose prev = null; double worst = 0;
            for (double t = 0; t < SortMotion.LENGTH + 2; t += 0.05) {
                var p = SortMotion.item(t, side, face);
                if (prev != null && prev.shown() && p.shown()) worst = Math.max(worst, Math.abs(p.x() - prev.x()) + Math.abs(p.y() - prev.y()) + Math.abs(p.z() - prev.z()));
                prev = p;
            }
            check("no pops, side " + side + " face " + face + " (" + worst + ")", worst < 1);
            check("gone at the end", !SortMotion.item(SortMotion.LENGTH + 1, side, face).shown());
            var out = SortMotion.item(SortMotion.LANDED, side, face); double[] port = SortMotion.port(side, face);
            double dx = out.x() - port[0], dz = out.z() - port[2];
            boolean ok = face == 0 ? Math.signum(dx) == side && Math.abs(dz) < 1e-6 : face == 1 ? dz < -6 : dz > 6;
            check("leaves through the right port, side " + side + " face " + face, ok);
        }
        check("sinks down the column", SortMotion.item(SortMotion.BLOOM, -1, 0).y() > SortMotion.item(SortMotion.SUNK, -1, 0).y() + 10);
        check("leans to its own side", SortMotion.item(SortMotion.GONE - 1, -1, 0).x() < 13 && SortMotion.item(SortMotion.GONE - 1, 1, 0).x() > 19);
        check("hops once as it lands", SortMotion.item(SortMotion.LANDED + 3, 1, 0).y() > SortMotion.item(SortMotion.LANDED, 1, 0).y() + 0.5
                && Math.abs(SortMotion.item(SortMotion.LANDED + 7, 1, 0).y() - SortMotion.item(SortMotion.LANDED, 1, 0).y()) < 1e-6);
        check("glow settles", SortMotion.strip(SortMotion.LENGTH) < 1e-6 && SortMotion.orb(SortMotion.LENGTH) < 1e-6 && SortMotion.portFlash(SortMotion.LENGTH) < 1e-6);
        System.out.println(pass + " passed, " + fail + " failed");
        if (fail > 0) System.exit(1);
    }
}
