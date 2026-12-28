import com.aof.mysticalbees.sets.SetRules;

public class SetRulesTest {
    static int failed = 0, passed = 0;
    static void check(boolean ok, String what) { if (ok) passed++; else { failed++; System.out.println("FAIL " + what); } }
    static boolean near(double a, double b) { return Math.abs(a - b) < 1e-9; }
    public static void main(String[] a) {
        int sum = 0; for (int d : SetRules.DEFENCE) sum += d;
        check(sum == 40, "total armour is 40 (owner, 27 Dec)");
        check(SetRules.DEFENCE[0] == 8 && SetRules.DEFENCE[1] == 13 && SetRules.DEFENCE[2] == 11 && SetRules.DEFENCE[3] == 8, "8/13/11/8");
        check(SetRules.TOUGHNESS_PER_PIECE * 4 == 28, "toughness 28 for a set");
        check(near(SetRules.KNOCKBACK_PER_PIECE * 4, 0.60), "knockback 60% for a set");
        check(SetRules.ENCHANTABILITY == 20, "enchantability 20");
        // dragon upgrade
        check("lightning".equals(SetRules.dragonOf(SetRules.SetId.STORM)) && "fire".equals(SetRules.dragonOf(SetRules.SetId.EMBER))
                && "ice".equals(SetRules.dragonOf(SetRules.SetId.FROST)) && "thorn".equals(SetRules.dragonOf(SetRules.SetId.VERDANT))
                && "umbral".equals(SetRules.dragonOf(SetRules.SetId.SOUL)), "each set's dragon");
        check(near(SetRules.dragonBreathTaken(20, 1), 15) && near(SetRules.dragonBreathTaken(20, 2), 10), "each upgraded piece takes 25% off its dragon's breath");
        check(near(SetRules.dragonBreathTaken(20, 4), 0) && near(SetRules.dragonBreathTaken(20, 6), 0), "four pieces: no breath damage at all");
        // every set's base beats the pack's best (Ice and Fire dragonsteel 34 and 24; Cataclysm Ignitium 32, 16 and 60%)
        check(sum > 34 && SetRules.TOUGHNESS_PER_PIECE * 4 > 24 && SetRules.KNOCKBACK_PER_PIECE * 4 >= 0.60, "above the pack's best armour");
        check(SetRules.STORM_SPEED > 0 && SetRules.EMBER_ATTACK > 0 && SetRules.FROST_ARMOUR > 0 && SetRules.VERDANT_HEALTH > 0 && SetRules.SOUL_SPELL_POWER > 0,
                "each set's lean is added on top of the base");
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
