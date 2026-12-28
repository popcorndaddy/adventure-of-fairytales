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
        check("a brush knocks amber loose, beside its find, about 1 brush in 12", AncientRules.amberRoll(0.05f, 0.08f) && !AncientRules.amberRoll(0.09f, 0.08f));
        check("Field Notes go in chests of the listed structure mods only",
                AncientRules.notesTable("betterdungeons", "skeleton_dungeon/chests/loot_piles")
                        && AncientRules.notesTable("dungeons_arise", "chests/abandoned_temple/abandoned_temple_top")
                        && !AncientRules.notesTable("minecraft", "chests/simple_dungeon")
                        && !AncientRules.notesTable("betterdungeons", "entities/skeleton"));
        check("a beekeeper's leftovers also turn up in vanilla dungeons and mineshafts, not in other vanilla chests",
                AncientRules.beeLootTable("minecraft", "chests/simple_dungeon") && AncientRules.beeLootTable("minecraft", "chests/abandoned_mineshaft")
                        && !AncientRules.beeLootTable("minecraft", "chests/village/village_plains_house"));
        check("each leftover is rare on its own (none in more than one chest in eight)",
                AncientRules.CAGED_BEE <= 0.125f && AncientRules.AMBER <= 0.125f && AncientRules.WAXWORMS <= 0.125f
                        && AncientRules.VEIL < AncientRules.CAGED_BEE && AncientRules.SCROLL <= 0.125f);
        check("mining Alex's Caves' amber block can give Ancient Amber, other amber tables don't",
                AncientRules.primordialAmber("alexscaves", "blocks/amber") && !AncientRules.primordialAmber("alexscaves", "blocks/amber_monolith")
                        && !AncientRules.primordialAmber("minecraft", "blocks/amber") && AncientRules.PRIMORDIAL_AMBER < 0.1f);
        System.out.println(pass + "/" + (pass + fail) + " passed");
        if (fail > 0) System.exit(1);
    }
}
