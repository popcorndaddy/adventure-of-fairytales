import com.aof.mysticalbees.dragon.DragonRules;

public class DragonRulesTest {
    static int failed = 0, passed = 0;
    static void check(boolean ok, String what) { if (ok) passed++; else { failed++; System.out.println("FAIL " + what); } }
    public static void main(String[] a) {
        check("fire".equals(DragonRules.hoardDragon("iceandfire", "chest/fire_dragon_female_cave")), "a fire cave's chest gives a fire template");
        check("ice".equals(DragonRules.hoardDragon("iceandfire", "chest/ice_dragon_male_cave")), "an ice cave's chest gives an ice template");
        check("lightning".equals(DragonRules.hoardDragon("iceandfire", "chest/lightning_dragon_female_cave")), "a lightning cave's chest gives a lightning template");
        check(DragonRules.hoardDragon("iceandfire", "chest/fire_dragon_roost") == null, "roosts are not caves");
        check("umbral".equals(DragonRules.hoardDragon("iceandfire", "chest/umbral_dragon_male_cave")), "the Umbral cave gives an Umbral template");
        for (String k : new String[]{"dune", "astral", "thorn", "umbral"}) check(k.equals(DragonRules.hoardDragon("iceandfire", "chest/" + k + "_dragon_female_cave"))
                && k.equals(DragonRules.hoardDragon("iceandfire", "chest/" + k + "_dragon_male_cave")), "the " + k + " dragon's cave holds its template");
        for (String k : new String[]{"dune", "astral", "thorn"}) check(DragonRules.hoardDragon("iceandfire", "chest/" + k + "_dragon_roost") == null, "the " + k + " roost holds none, now it has a cave");
        check(DragonRules.wild("dune") && DragonRules.wild("astral") && !DragonRules.wild("fire") && !DragonRules.wild("thorn"), "only Dune and Astral fit any set");
        check("dune".equals(DragonRules.breathDragon("iceandfire", "dragon_sand")) && "astral".equals(DragonRules.breathDragon("iceandfire", "dragon_starfire")), "sand and starfire breath");
        check(DragonRules.hoardDragon("minecraft", "chest/fire_dragon_female_cave") == null, "only Ice and Fire's own tables");
        check(DragonRules.hoardDragon("iceandfire", "chest/cyclops_cave") == null, "other caves give nothing");
        check("fire".equals(DragonRules.breathDragon("iceandfire", "dragon_fire")) && "ice".equals(DragonRules.breathDragon("iceandfire", "dragon_ice"))
                && "lightning".equals(DragonRules.breathDragon("iceandfire", "dragon_lightning"))
                && "thorn".equals(DragonRules.breathDragon("iceandfire", "dragon_thorn")) && "umbral".equals(DragonRules.breathDragon("iceandfire", "dragon_shadow")), "each breath's dragon");
        check(DragonRules.breathDragon("minecraft", "in_fire") == null && DragonRules.breathDragon("iceandfire", "gorgon") == null, "other damage is not breath");
        // Dragon Bee Nests (batch 6)
        check("fire".equals(DragonRules.dragonKind("iceandfire", "fire_dragon")) && "umbral".equals(DragonRules.dragonKind("iceandfire", "umbral_dragon")),
                "Ice and Fire's and the pack's dragons by id");
        check(DragonRules.dragonKind("iceandfire", "sea_serpent") == null && DragonRules.dragonKind("minecraft", "fire_dragon") == null
                && DragonRules.dragonKind("iceandfire", "copper_dragon") == null, "anything else is not one of ours");
        check(DragonRules.stageFromAgeTicks(0) == 1 && DragonRules.stageFromAgeTicks(24000 * 25) == 2
                && DragonRules.stageFromAgeTicks(24000 * 99) == 4 && DragonRules.stageFromAgeTicks(24000 * 100) == 5, "stages every 25 days, 5 from day 100");
        check(DragonRules.wakes(6) && !DragonRules.wakes(6.1), "the dragon wakes within 6 blocks of its nest");
        check(DragonRules.NEST_MIN_REACH >= 2 && DragonRules.NEST_MAX_REACH <= 8, "the nest sits close to its dragon");
        check(DragonRules.TEMPLATE_CHANCE > 0 && DragonRules.TEMPLATE_CHANCE <= 1, "a fair chance");
        System.out.println("DragonRules: " + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
