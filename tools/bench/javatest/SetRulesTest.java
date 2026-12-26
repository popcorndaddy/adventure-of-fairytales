import com.aof.mysticalbees.sets.SetRules;

public class SetRulesTest {
    static int failed = 0, passed = 0;
    static void check(boolean ok, String what) { if (ok) passed++; else { failed++; System.out.println("FAIL " + what); } }
    static boolean near(double a, double b) { return Math.abs(a - b) < 1e-9; }
    public static void main(String[] a) {
        int sum = 0; for (int d : SetRules.DEFENCE) sum += d;
        check(sum == 36, "total armour is 36");
        check(SetRules.DEFENCE[0] == 7 && SetRules.DEFENCE[1] == 12 && SetRules.DEFENCE[2] == 10 && SetRules.DEFENCE[3] == 7, "7/12/10/7");
        check(SetRules.TOUGHNESS_PER_PIECE * 4 == 20, "toughness 20 for a set");
        check(near(SetRules.KNOCKBACK_PER_PIECE * 4, 0.40), "knockback 40% for a set");
        check(near(SetRules.HEALTH_PER_PIECE, 2.0), "+1 heart a piece");
        check(near(SetRules.magicResist(0), 0.0), "no pieces, no resist");
        check(near(SetRules.magicResist(2), 0.20), "two pieces 20%");
        check(near(SetRules.magicResist(4), 0.40), "four pieces 40%");
        check(near(SetRules.magicResist(9), 0.40), "never above four pieces' worth");
        check(!SetRules.fullSet(3) && SetRules.fullSet(4), "full set needs four of one set");
        // a mixed 2 + 2 wearer: the per-piece numbers count every piece, the set bonus counts one set
        check(near(SetRules.magicResist(2 + 2), 0.40) && !SetRules.fullSet(2), "mixed sets: resist from all four, no set bonus");
        check(near(SetRules.MANA_PER_PIECE, 125) && near(SetRules.ARS_MANA_PER_PIECE, 50), "mana per piece");
        check(near(SetRules.SCHOOL_POWER_PER_PIECE, 0.05) && near(SetRules.SCHOOL_POWER_FULL_SET, 0.25) && near(SetRules.SCHOOL_RESIST_FULL_SET, 0.15), "school numbers");
        check(SetRules.SetId.STORM.school().equals("lightning") && SetRules.SetId.SOUL.school().equals("blood")
                && SetRules.SetId.EMBER.school().equals("fire") && SetRules.SetId.FROST.school().equals("ice")
                && SetRules.SetId.VERDANT.school().equals("nature"), "schools");
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
