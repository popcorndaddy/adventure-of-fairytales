import com.aof.mysticalbees.storm.StormRules;

public class StormRulesTest {
    static int failed = 0, passed = 0;
    static void check(boolean ok, String what) { if (ok) passed++; else { failed++; System.out.println("FAIL " + what); } }
    public static void main(String[] a) {
        check(StormRules.HAMMER_CHAIN == 3 && StormRules.SLAM_RADIUS == 5 && StormRules.SLAM_COST == 100, "hammer values");
        check(StormRules.STAFF_COST == 50 && StormRules.STAFF_RANGE == 12, "staff values");
        check(StormRules.DASH_COST == 30 && StormRules.DASH_COOLDOWN_TICKS == 60, "dash values");
        check(StormRules.slamReady(100, true, true), "slam at full charge, crouching, on the ground");
        check(!StormRules.slamReady(99, true, true), "no slam at 99");
        check(!StormRules.slamReady(100, false, true), "no slam standing");
        check(!StormRules.slamReady(100, true, false), "no slam in the air");
        check(StormRules.spearCallsLightning(100) && !StormRules.spearCallsLightning(99), "spear lightning only at 100");
        check(StormRules.spearSpeed(false) == 2.5f && StormRules.spearSpeed(true) == 3.0f, "spear speed");
        check(StormRules.bulwarkClap(100) && !StormRules.bulwarkClap(99), "thunderclap only at 100");
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
