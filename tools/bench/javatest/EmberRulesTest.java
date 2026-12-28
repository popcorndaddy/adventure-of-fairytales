import com.aof.mysticalbees.ember.EmberRules;

public class EmberRulesTest {
    static int failed = 0, passed = 0;
    static void check(boolean ok, String what) { if (ok) passed++; else { failed++; System.out.println("FAIL " + what); } }
    public static void main(String[] a) {
        check(EmberRules.HEAT_MAX == 100, "Heat runs 0 to 100");
        check(EmberRules.add(98, 6) == 100 && EmberRules.add(2, -5) == 0, "Heat stays between 0 and 100");
        // Flashpoint
        check(EmberRules.flashpoint(100, true), "full Heat and a melee hit: Flashpoint");
        check(!EmberRules.flashpoint(99, true), "not quite full: no Flashpoint");
        check(!EmberRules.flashpoint(100, false), "only a melee hit sets it off");
        // Ember Greataxe spin
        check(!EmberRules.spinAllowed(29) && EmberRules.spinAllowed(30), "the spin costs 30 Heat");
        check(EmberRules.inSpin(2, 0) && EmberRules.inSpin(-2, 0) && EmberRules.inSpin(0, -3.4), "the spin catches mobs on every side");
        check(EmberRules.inSpin(2.4, 2.4) && !EmberRules.inSpin(2.5, 2.5), "within 3.5 blocks, not past it");
        check(!EmberRules.inSpin(3.6, 0), "a mob past 3.5 blocks is not caught");
        // Searing
        check(EmberRules.searing(2, true) == 4f && EmberRules.searing(2, false) == 0f, "Searing: +2 a level, only on burning targets");
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
