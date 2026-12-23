import com.aof.mysticalbees.soul.SoulRules;

public class SoulRulesTest {
    static int failed = 0, passed = 0;
    static void check(boolean ok, String what) { if (ok) passed++; else { failed++; System.out.println("FAIL " + what); } }
    public static void main(String[] a) {
        check(SoulRules.SCYTHE_HEAL_PER_HIT == 1.0f && SoulRules.SCYTHE_MAX_HEAL_PER_SWING == 3.0f, "scythe heal values");
        check(SoulRules.swingHeal(1) == 1.0f && SoulRules.swingHeal(3) == 3.0f && SoulRules.swingHeal(7) == 3.0f && SoulRules.swingHeal(0) == 0f, "heal capped at 3 a swing");
        check(SoulRules.STAFF_COST_PER_BEE == 5 && SoulRules.STAFF_MAX_BEES == 3, "staff values");
        check(SoulRules.beesFor(4) == 0 && SoulRules.beesFor(5) == 1 && SoulRules.beesFor(14) == 2, "bees for souls");
        check(SoulRules.beesFor(15) == 3 && SoulRules.beesFor(20) == 3, "at most 3 bees");
        check(SoulRules.FULL_BURST_BEES == 3 && SoulRules.BURST_TICKS == 300, "burst values");
        check(SoulRules.WISP_RANGE == 12 && SoulRules.WISP_DAMAGE == 4f, "wisp values");
        check(SoulRules.LAST_BREATH_COOLDOWN == 6000 && SoulRules.LAST_BREATH_HEALTH == 8f, "last breath values");
        check(SoulRules.lastBreath(true, 10000, 0, false), "last breath for a full set off cooldown");
        check(!SoulRules.lastBreath(false, 10000, 0, false), "not without the full set");
        check(!SoulRules.lastBreath(true, 10000, 0, true), "not when a totem already saved you");
        check(!SoulRules.lastBreath(true, 6000, 1, false) && SoulRules.lastBreath(true, 6001, 1, false), "5-minute cooldown");
        check(SoulRules.lastBreath(true, 100, -1, false), "never used before");
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
