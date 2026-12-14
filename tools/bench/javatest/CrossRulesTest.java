import com.aof.mysticalbees.garden.CrossRules;
import com.aof.mysticalbees.garden.CrossRules.Hybrid;
import java.util.List;
import java.util.Set;

/** Plain-Java tests for crossing and Garden Post rules (mysticalbees-mod/src/com/aof/mysticalbees/garden). Run: run_cross.sh */
public class CrossRulesTest {
    static int fails, passes;
    static void ok(String name, boolean cond, Object detail) {
        if (cond) passes++; else fails++;
        System.out.println((cond ? "PASS " : "FAIL ") + name + (cond ? "" : "  " + detail));
    }

    public static void main(String[] args) {
        List<Hybrid> table = List.of(
            new Hybrid("mysticalbees:honeybloom", "mysticalagriculture:inferium", "#mysticalbees:flower_crops"),
            new Hybrid("mysticalbees:wardlace", "mysticalagriculture:iron", "mysticalagriculture:obsidian"),
            new Hybrid("mysticalbees:stormbloom", "mysticalagriculture:air", "mysticalagriculture:redstone"));
        Set<String> none = Set.of();

        Hybrid h = CrossRules.match(table, "mysticalagriculture:iron", none, "mysticalagriculture:obsidian", none);
        ok("Iron and Obsidian cross into Wardlace", h != null && h.result().equals("mysticalbees:wardlace"), h);
        Hybrid r = CrossRules.match(table, "mysticalagriculture:obsidian", none, "mysticalagriculture:iron", none);
        ok("Order of parents doesn't matter", r != null && r.result().equals("mysticalbees:wardlace"), r);
        ok("Two crops of the same kind don't cross",
            CrossRules.match(table, "mysticalagriculture:iron", none, "mysticalagriculture:iron", none) == null, "");
        Hybrid f = CrossRules.match(table, "minecraft:torchflower", Set.of("mysticalbees:flower_crops"),
            "mysticalagriculture:inferium", none);
        ok("Inferium crosses with any crop in the flower tag", f != null && f.result().equals("mysticalbees:honeybloom"), f);
        ok("A crop outside the flower tag doesn't cross with Inferium",
            CrossRules.match(table, "mysticalagriculture:inferium", none, "mysticalagriculture:dirt", none) == null, "");

        ok("Crops three blocks apart are not side by side", !CrossRules.sideBySide(0, 64, 0, 3, 64, 0, 1), "");
        ok("Crops two blocks apart (one between) are side by side", CrossRules.sideBySide(0, 64, 0, 2, 64, 0, 1), "");
        ok("Crops one block apart diagonally are side by side", CrossRules.sideBySide(0, 64, 0, 1, 64, 1, 1), "");
        ok("Crops two layers apart are not side by side", !CrossRules.sideBySide(0, 64, 0, 1, 66, 0, 1), "");

        ok("A second visit within 60 s is inside the window", CrossRules.inWindow(100, 1300, 1200), "");
        ok("A second visit after 60 s is outside the window", !CrossRules.inWindow(100, 1301, 1200), "");
        ok("A visit earlier than the first is outside the window", !CrossRules.inWindow(500, 400, 1200), "");

        ok("The matching pollen charm multiplies the chance by 5",
            Math.abs(CrossRules.crossChance(0.05, true, 5) - 0.25) < 1e-9, CrossRules.crossChance(0.05, true, 5));
        ok("Without the charm the chance is the base", CrossRules.crossChance(0.05, false, 5) == 0.05, "");
        ok("Chance never exceeds 1", CrossRules.crossChance(0.5, true, 5) == 1.0, CrossRules.crossChance(0.5, true, 5));

        ok("A crop 3 blocks out and 1 up is in reach", CrossRules.reaches(0, 64, 0, 3, 65, -3), "");
        ok("A crop 4 blocks out is out of reach", !CrossRules.reaches(0, 64, 0, 4, 64, 0), "");
        ok("A crop 2 blocks below is out of reach", !CrossRules.reaches(0, 64, 0, 0, 62, 0), "");

        ok("Two Inferium charms count once", CrossRules.essenceBonus(Set.of(1), 0.05) == 0.05, CrossRules.essenceBonus(Set.of(1), 0.05));
        ok("Imperium and Inferium charms give Imperium's bonus",
            Math.abs(CrossRules.essenceBonus(Set.of(1, 4), 0.05) - 0.20) < 1e-9, CrossRules.essenceBonus(Set.of(1, 4), 0.05));
        ok("No essence charm gives no bonus", CrossRules.essenceBonus(Set.of(), 0.05) == 0, "");

        System.out.println(passes + " passed, " + fails + " failed");
        System.exit(fails == 0 ? 0 : 1);
    }
}
