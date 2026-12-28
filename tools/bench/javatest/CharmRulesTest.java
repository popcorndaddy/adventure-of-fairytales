import com.aof.mysticalbees.garden.CharmRules;
import com.aof.mysticalbees.garden.CharmRules.Plant;

/** The farming charms of rework batch 1 (owner, 27 Dec): the pure rules, no Minecraft. */
public class CharmRulesTest {
    static int pass, fail;

    static void check(String name, boolean ok) {
        if (ok) { pass++; System.out.println("PASS " + name); } else { fail++; System.out.println("FAIL " + name); }
    }

    public static void main(String[] a) {
        check("saplings are orchard plants", CharmRules.plant(true, false, false, false, "minecraft", true) == Plant.ORCHARD);
        check("the reed tag makes a reed", CharmRules.plant(false, false, true, false, "minecraft", true) == Plant.REED);
        check("Hexerei and Ars Nouveau bushes and crops are herbs", CharmRules.plant(false, false, false, false, "hexerei", true) == Plant.HERB
                && CharmRules.plant(false, false, false, false, "ars_nouveau", true) == Plant.HERB);
        check("an Ars Nouveau sapling stays an orchard plant", CharmRules.plant(true, false, false, false, "ars_nouveau", true) == Plant.ORCHARD);
        check("a tag moves a plant ahead of the guess", CharmRules.plant(true, false, false, true, "minecraft", true) == Plant.HERB);
        check("wheat is none of them", CharmRules.plant(false, false, false, false, "minecraft", true) == Plant.NONE);
        check("a charm speeds only its own plants, now and then", CharmRules.extraTick(Plant.REED, Plant.REED, 0.01)
                && !CharmRules.extraTick(Plant.REED, Plant.REED, 0.5) && !CharmRules.extraTick(Plant.ORCHARD, Plant.REED, 0.0)
                && !CharmRules.extraTick(Plant.NONE, Plant.NONE, 0.0));
        check("an extra harvest needs a grown crop and the charm", CharmRules.extraHarvest(true, true, 0.1)
                && !CharmRules.extraHarvest(false, true, 0.0) && !CharmRules.extraHarvest(true, false, 0.0) && !CharmRules.extraHarvest(true, true, 0.3));
        check("Rich Soil spreads only to farmland beside it, slowly", CharmRules.soilSpreads(true, true, 0.01)
                && !CharmRules.soilSpreads(true, false, 0.0) && !CharmRules.soilSpreads(false, true, 0.0) && !CharmRules.soilSpreads(true, true, 0.5));
        check("the Season Charm lifts only a season stop in range", CharmRules.seasonLifts(true, true)
                && !CharmRules.seasonLifts(true, false) && !CharmRules.seasonLifts(false, true));
        check("numbers stay modest", CharmRules.GROWTH_TICK <= 0.1 && CharmRules.EXTRA_HARVEST <= 0.25 && CharmRules.SOIL_SPREAD <= 0.05);
        System.out.println(pass + "/" + (pass + fail) + " passed");
        if (fail > 0) System.exit(1);
    }
}
