import com.aof.mysticalbees.dragon.DragonRules;

public class DragonRulesTest {
    static int failed = 0, passed = 0;
    static void check(boolean ok, String what) { if (ok) passed++; else { failed++; System.out.println("FAIL " + what); } }
    public static void main(String[] a) {
        check("fire".equals(DragonRules.caveDragon("iceandfire", "chest/fire_dragon_female_cave")), "a fire cave's chest gives a fire template");
        check("ice".equals(DragonRules.caveDragon("iceandfire", "chest/ice_dragon_male_cave")), "an ice cave's chest gives an ice template");
        check("lightning".equals(DragonRules.caveDragon("iceandfire", "chest/lightning_dragon_female_cave")), "a lightning cave's chest gives a lightning template");
        check(DragonRules.caveDragon("iceandfire", "chest/fire_dragon_roost") == null, "roosts are not caves");
        check(DragonRules.caveDragon("minecraft", "chest/fire_dragon_female_cave") == null, "only Ice and Fire's own tables");
        check(DragonRules.caveDragon("iceandfire", "chest/cyclops_cave") == null, "other caves give nothing");
        check("fire".equals(DragonRules.breathDragon("iceandfire", "dragon_fire")) && "ice".equals(DragonRules.breathDragon("iceandfire", "dragon_ice"))
                && "lightning".equals(DragonRules.breathDragon("iceandfire", "dragon_lightning")), "each breath's dragon");
        check(DragonRules.breathDragon("minecraft", "in_fire") == null && DragonRules.breathDragon("iceandfire", "gorgon") == null, "other damage is not breath");
        check(DragonRules.TEMPLATE_CHANCE > 0 && DragonRules.TEMPLATE_CHANCE <= 1, "a fair chance");
        System.out.println("DragonRules: " + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
