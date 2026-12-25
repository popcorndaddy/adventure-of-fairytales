import com.aof.mysticalbees.ancient.AncientRules;

public class AncientRulesTest {
    static int pass = 0, fail = 0;
    static void check(String what, boolean ok) { if (ok) pass++; else fail++; System.out.println((ok ? "PASS " : "FAIL ") + what); }

    public static void main(String[] a) {
        check("vanilla desert and trail ruin brushing tables give amber",
                AncientRules.amberTable("minecraft", "archaeology/desert_pyramid") && AncientRules.amberTable("minecraft", "archaeology/desert_well")
                        && AncientRules.amberTable("minecraft", "archaeology/trail_ruins_common") && AncientRules.amberTable("minecraft", "archaeology/trail_ruins_rare"));
        check("ocean ruins and chests don't", !AncientRules.amberTable("minecraft", "archaeology/ocean_ruin_warm")
                && !AncientRules.amberTable("minecraft", "chests/desert_pyramid"));
        check("Better Archeology's land digs give amber, its chests don't",
                AncientRules.amberTable("betterarcheology", "archeology/desert_sand") && AncientRules.amberTable("betterarcheology", "archeology/plains_gravel")
                        && !AncientRules.amberTable("betterarcheology", "archeology/chest_tumulus"));
        check("amber replaces the find about 1 brush in 12", AncientRules.amberRoll(0.05f, 0.08f) && !AncientRules.amberRoll(0.09f, 0.08f));
        check("Field Notes go in chests of the listed structure mods only",
                AncientRules.notesTable("betterdungeons", "skeleton_dungeon/chests/loot_piles")
                        && AncientRules.notesTable("dungeons_arise", "chests/abandoned_temple/abandoned_temple_top")
                        && !AncientRules.notesTable("minecraft", "chests/simple_dungeon")
                        && !AncientRules.notesTable("betterdungeons", "entities/skeleton"));
        System.out.println(pass + "/" + (pass + fail) + " passed");
        if (fail > 0) System.exit(1);
    }
}
