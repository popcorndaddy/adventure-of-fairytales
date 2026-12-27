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
        check("thorn".equals(DragonRules.hoardDragon("iceandfire", "chest/thorn_dragon_roost")), "the Thorn dragon has no cave, so its roost holds the template");
        check("astral".equals(DragonRules.hoardDragon("iceandfire", "chest/astral_dragon_roost")) && "dune".equals(DragonRules.hoardDragon("iceandfire", "chest/dune_dragon_male_cave")),
                "Dune and Astral templates come from their roosts until their caves exist, then their caves");
        check(DragonRules.wild("dune") && DragonRules.wild("astral") && !DragonRules.wild("fire") && !DragonRules.wild("thorn"), "only Dune and Astral fit any set");
        check("dune".equals(DragonRules.breathDragon("iceandfire", "dragon_sand")) && "astral".equals(DragonRules.breathDragon("iceandfire", "dragon_starfire")), "sand and starfire breath");
        check(DragonRules.hoardDragon("minecraft", "chest/fire_dragon_female_cave") == null, "only Ice and Fire's own tables");
        check(DragonRules.hoardDragon("iceandfire", "chest/cyclops_cave") == null, "other caves give nothing");
        check("fire".equals(DragonRules.breathDragon("iceandfire", "dragon_fire")) && "ice".equals(DragonRules.breathDragon("iceandfire", "dragon_ice"))
                && "lightning".equals(DragonRules.breathDragon("iceandfire", "dragon_lightning"))
                && "thorn".equals(DragonRules.breathDragon("iceandfire", "dragon_thorn")) && "umbral".equals(DragonRules.breathDragon("iceandfire", "dragon_shadow")), "each breath's dragon");
        check(DragonRules.breathDragon("minecraft", "in_fire") == null && DragonRules.breathDragon("iceandfire", "gorgon") == null, "other damage is not breath");
        check(DragonRules.TEMPLATE_CHANCE > 0 && DragonRules.TEMPLATE_CHANCE <= 1, "a fair chance");
        System.out.println("DragonRules: " + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
