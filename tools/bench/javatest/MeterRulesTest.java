import com.aof.mysticalbees.sets.MeterRules;

public class MeterRulesTest {
    static int failed = 0, passed = 0;
    static void check(boolean ok, String what) { if (ok) passed++; else { failed++; System.out.println("FAIL " + what); } }
    public static void main(String[] a) {
        check(MeterRules.CHARGE_MAX == 100 && MeterRules.SOULS_MAX == 20, "maxima");
        check(MeterRules.add(98, 5, MeterRules.CHARGE_MAX) == 100, "add caps at the maximum");
        check(MeterRules.add(0, -5, MeterRules.CHARGE_MAX) == 0, "never below zero");
        check(!MeterRules.canSpend(29, 30) && MeterRules.canSpend(30, 30), "spend needs the full cost");
        // gauges fill from kills: 10 from empty, more in the set's own place and with dragon-upgraded pieces (owner, 27 Dec)
        check(MeterRules.killGain(100, false, 0) == 10 && MeterRules.killGain(20, false, 0) == 2, "10 kills fill a 100 gauge or 20 Souls");
        int g = 0, k = 0; while (g < 100) { g = MeterRules.add(g, MeterRules.killGain(100, false, 0), 100); k++; }
        check(k == MeterRules.KILLS_TO_FILL && k == 10, "exactly 10 kills from empty to full");
        check(MeterRules.killGain(100, true, 0) == 15 && MeterRules.killGain(20, true, 0) == 3, "a kill in the set's own place gives half as much again");
        check(MeterRules.killGain(100, false, 1) == 12 && MeterRules.killGain(100, false, 4) == 16 && MeterRules.killGain(100, true, 4) == 24, "each dragon piece adds 15% (owner)");
        check(MeterRules.killGain(100, false, 9) == 16, "no more than four pieces count");
        g = 0; k = 0; while (g < 100) { g = MeterRules.add(g, MeterRules.killGain(100, true, 4), 100); k++; }
        check(k == 5, "with every bonus, 5 kills fill it");
        check(MeterRules.add(19, 2, MeterRules.SOULS_MAX) == 20, "souls cap at 20");
        // where the meter sits: the held weapon's slot, else the first hotbar weapon, else the offhand, else nowhere
        boolean[] none = new boolean[9], at3 = new boolean[9], at3and6 = new boolean[9];
        at3[3] = true; at3and6[3] = true; at3and6[6] = true;
        check(MeterRules.meterSlot(3, at3, false) == 3, "held weapon's slot");
        check(MeterRules.meterSlot(6, at3and6, false) == 6, "selected weapon wins over another hotbar weapon");
        check(MeterRules.meterSlot(0, at3and6, false) == 3, "not holding it: first hotbar weapon");
        check(MeterRules.meterSlot(0, at3, true) == 3, "a hotbar weapon wins over the offhand");
        check(MeterRules.meterSlot(0, none, true) == MeterRules.OFFHAND, "offhand weapon");
        check(MeterRules.meterSlot(0, none, false) == MeterRules.NO_SLOT, "no weapon to hand: no meter");
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
