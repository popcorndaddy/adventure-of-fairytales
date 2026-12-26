import com.aof.mysticalbees.ember.EmberRules;
import com.aof.mysticalbees.ember.EmberRules.HeatSource;
import com.aof.mysticalbees.ember.EmberRules.Surroundings;

public class EmberRulesTest {
    static int failed = 0, passed = 0;
    static void check(boolean ok, String what) { if (ok) passed++; else { failed++; System.out.println("FAIL " + what); } }
    public static void main(String[] a) {
        check(EmberRules.HEAT_MAX == 100, "Heat runs 0 to 100");
        check(EmberRules.heatGain(HeatSource.HIT_BURNING) == 6 && EmberRules.heatGain(HeatSource.IGNITE) == 4
                && EmberRules.heatGain(HeatSource.BLOCK) == 5, "fight gains");
        check(EmberRules.add(98, 6) == 100 && EmberRules.add(2, -5) == 0, "Heat stays between 0 and 100");
        // cooling and the surroundings, once a second
        check(EmberRules.secondTick(50, false, Surroundings.NONE) == 49, "out of a fight it cools by 1");
        check(EmberRules.secondTick(50, true, Surroundings.NONE) == 50, "in a fight it holds");
        check(EmberRules.secondTick(0, false, Surroundings.NONE) == 0, "never cools below 0");
        check(EmberRules.secondTick(50, false, Surroundings.NEAR_FIRE) == 51, "beside fire it warms instead of cooling");
        check(EmberRules.secondTick(50, true, Surroundings.IN_FIRE) == 53, "standing in fire or lava warms faster");
        check(EmberRules.secondTick(99, false, Surroundings.IN_FIRE) == 100, "surroundings cap at full");
        check(EmberRules.inCombat(150, 60) && !EmberRules.inCombat(160, 60), "a fight lasts 5 seconds after the last hit");
        check(!EmberRules.inCombat(10, -1), "never fought: not in a fight");
        // time from full to empty out of a fight: 100 seconds
        int h = 100, s = 0; while (h > 0) { h = EmberRules.secondTick(h, false, Surroundings.NONE); s++; }
        check(s == 100, "full Heat cools away in 100 seconds");
        // Flashpoint
        check(EmberRules.flashpoint(100, true), "full Heat and a melee hit: Flashpoint");
        check(!EmberRules.flashpoint(99, true), "not quite full: no Flashpoint");
        check(!EmberRules.flashpoint(100, false), "only a melee hit sets it off");
        // how many burning hits to fill from empty: 17 (17 x 6 = 102)
        int heat = 0, hits = 0; while (!EmberRules.flashpoint(heat, true)) { heat = EmberRules.add(heat, EmberRules.heatGain(HeatSource.HIT_BURNING)); hits++; }
        check(hits == 17, "17 hits on burning mobs fill the bar");
        // Ember Axe arc
        check(!EmberRules.arcAllowed(29) && EmberRules.arcAllowed(30), "the arc costs 30 Heat");
        check(EmberRules.inArc(2, 0, 1, 0), "a mob 2 blocks ahead is caught");
        check(EmberRules.inArc(1.5, 1.5, 1, 0), "a mob ahead and to the side is caught");
        check(!EmberRules.inArc(-2, 0, 1, 0), "a mob behind is not");
        check(!EmberRules.inArc(0, 2, 1, 0), "a mob straight to the side is not");
        check(!EmberRules.inArc(3.5, 0, 1, 0), "a mob past 3 blocks is not");
        check(EmberRules.inArc(0, 0, 1, 0), "a mob inside you is caught");
        // Searing
        check(EmberRules.searing(2, true) == 4f && EmberRules.searing(2, false) == 0f, "Searing: +2 a level, only on burning targets");
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
