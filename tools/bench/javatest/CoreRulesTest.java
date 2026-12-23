import com.aof.industry.runecore.CoreRules;
import com.aof.industry.runecore.CoreRules.Ledger;

import java.util.ArrayList;
import java.util.List;

/** Chapter 12: pylon gems (capacity, 63 kinds, filling and emptying across gems), Wisp Lantern chains, and an awakening and a
 *  turn toward you that move without pops. */
public class CoreRulesTest {
    static int pass, fail;
    static void check(String what, boolean ok) { if (ok) pass++; else { fail++; System.out.println("FAIL " + what); } }
    static Ledger<String> gem(long cap) { return new Ledger<>(cap, CoreRules.KINDS, String::equals); }
    public static void main(String[] a) {
        // one gem: capacity and kinds
        Ledger<String> g = gem(100);
        check("puts all that fits", g.insert("iron", 60, false) == 60 && g.insert("gold", 60, false) == 40 && g.total() == 100);
        check("full takes nothing", g.insert("iron", 1, false) == 0);
        check("takes out", g.extract("gold", 10, false) == 10 && g.count("gold") == 30);
        check("taking the last frees the kind", g.extract("gold", 99, false) == 30 && g.kinds() == 1);
        check("simulate changes nothing", g.insert("tin", 5, true) == 5 && g.count("tin") == 0);
        Ledger<String> k = gem(1_000_000);
        for (int i = 0; i < CoreRules.KINDS; i++) k.insert("k" + i, 1, false);
        check("63 kinds, then no new kind", k.kinds() == 63 && k.insert("new", 1, false) == 0 && k.insert("k5", 9, false) == 9);
        // several gems
        Ledger<String> a1 = gem(50), a2 = gem(50), a3 = gem(50); a2.insert("iron", 10, false);
        List<Ledger<String>> gems = List.of(a1, a2, a3);
        check("joins the gem that has the kind first", CoreRules.insertAll(gems, "iron", 30, false) == 30 && a2.count("iron") == 40 && a1.count("iron") == 0);
        check("then spills to the others", CoreRules.insertAll(gems, "iron", 30, false) == 30 && a2.count("iron") == 50 && a1.count("iron") == 20);
        check("over capacity is refused", CoreRules.insertAll(gems, "iron", 200, false) == 80);
        check("extract takes the smallest first", CoreRules.extractAll(gems, "iron", 50, false) == 50 && a1.count("iron") == 0 && a2.count("iron") == 50 && a3.count("iron") == 50);
        // grades grow by four
        check("grades x4", CoreRules.Grade.CUT.defaultCapacity == 4 * CoreRules.Grade.ROUGH.defaultCapacity
                && CoreRules.Grade.RADIANT.defaultCapacity == 512_000 && CoreRules.Grade.POLISHED.id().equals("polished_gem"));
        // range and lantern chains
        int[] c = {0, 64, 0}; List<int[]> ls = new ArrayList<>();
        ls.add(new int[]{20, 64, 0}); ls.add(new int[]{30, 64, 0}); ls.add(new int[]{60, 64, 0});
        check("inside the Core's reach", CoreRules.inRange(new int[]{10, 64, 10}, c, 24, ls, 12));
        check("a chain of lanterns carries it", CoreRules.inRange(new int[]{40, 64, 0}, c, 24, ls, 12));
        check("a lantern out of the chain does nothing", !CoreRules.inRange(new int[]{60, 64, 5}, c, 24, ls, 12) && CoreRules.reachingLanterns(c, 24, ls, 12).size() == 2);
        // motion: no pops through the awakening, the idle turn joins on, attention rises and falls smoothly
        double worst = 0; double[] prev = null;
        for (double t = 0; t <= CoreRules.AWAKEN + 40; t += 0.05) {
            double[] v = {CoreRules.floorReach(t) / 58, CoreRules.crystalLift(t), CoreRules.ringLift(2, t), CoreRules.ringTilt(1, t),
                    CoreRules.beamReach(3, t), CoreRules.pylonLift(0, t), CoreRules.settle(t), CoreRules.ringTurn(1, t, -1.4, 30) / 100};
            if (prev != null) for (int i = 0; i < v.length; i++) worst = Math.max(worst, Math.abs(v[i] - prev[i]));
            prev = v;
        }
        check("awakening has no pops (" + worst + ")", worst < 0.06);
        check("everything is up when awake", CoreRules.crystalLift(CoreRules.AWAKEN) == 1 && CoreRules.ringLift(2, CoreRules.AWAKEN) == 1 && CoreRules.settle(CoreRules.AWAKEN) == 1);
        double ja = 0, pa = 0;
        for (double s = 0; s < 40; s += 0.05) { double at = CoreRules.attention(s, -1, 0); if (s > 0) ja = Math.max(ja, Math.abs(at - pa)); pa = at; }
        double held = CoreRules.attention(40, -1, 0);
        for (double s = 0; s < 40; s += 0.05) { double at = CoreRules.attention(-1, s, held); ja = Math.max(ja, Math.abs(at - pa)); pa = at; }
        check("turning toward you and back is smooth (" + ja + ")", ja < 0.02 && pa == 0);
        check("it turns a little past you, then settles", CoreRules.attention(16, -1, 0) > 1 && Math.abs(CoreRules.attention(30, -1, 0) - 1) < 1e-9);
        System.out.println("CoreRules: " + pass + " passed, " + fail + " failed");
        if (fail > 0) System.exit(1);
    }
}
