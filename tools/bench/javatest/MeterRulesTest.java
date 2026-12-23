import com.aof.mysticalbees.sets.MeterRules;
import com.aof.mysticalbees.sets.MeterRules.Source;
import com.aof.mysticalbees.sets.MeterRules.SoulSource;

public class MeterRulesTest {
    static int failed = 0, passed = 0;
    static void check(boolean ok, String what) { if (ok) passed++; else { failed++; System.out.println("FAIL " + what); } }
    public static void main(String[] a) {
        check(MeterRules.CHARGE_MAX == 100 && MeterRules.SOULS_MAX == 20, "maxima");
        check(MeterRules.chargeGain(Source.HIT, false) == 5 && MeterRules.chargeGain(Source.HAMMER_HIT, false) == 8
                && MeterRules.chargeGain(Source.BLOCK, false) == 5, "charge gains");
        check(MeterRules.chargeGain(Source.HIT, true) == 10 && MeterRules.chargeGain(Source.HAMMER_HIT, true) == 16, "rain doubles");
        check(MeterRules.add(98, 5, MeterRules.CHARGE_MAX) == 100, "add caps at the maximum");
        check(MeterRules.add(0, -5, MeterRules.CHARGE_MAX) == 0, "never below zero");
        check(MeterRules.add(MeterRules.CHARGE_MAX - 1, MeterRules.THUNDER, MeterRules.CHARGE_MAX) == 100, "thunder fills");
        check(!MeterRules.canSpend(29, 30) && MeterRules.canSpend(30, 30), "spend needs the full cost");
        check(MeterRules.soulGain(SoulSource.KILL) == 1 && MeterRules.soulGain(SoulSource.SCYTHE_KILL) == 2 && MeterRules.soulGain(SoulSource.BLOCK) == 1, "soul gains");
        check(MeterRules.add(19, 2, MeterRules.SOULS_MAX) == 20, "souls cap at 20");
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
