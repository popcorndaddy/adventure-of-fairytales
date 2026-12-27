import com.aof.mysticalbees.garden.GardenRules;
import com.aof.mysticalbees.garden.GardenRules.Plot;

/** Plain-Java tests for the Thriving crop rules (mysticalbees-mod/src/com/aof/mysticalbees/garden). Run: run_garden.sh */
public class GardenRulesTest {
    static int fails, passes;
    static void ok(String name, boolean cond, Object detail) {
        if (cond) passes++; else fails++;
        System.out.println((cond ? "PASS " : "FAIL ") + name + (cond ? "" : "  " + detail));
    }

    public static void main(String[] args) {
        Plot one = GardenRules.visit(null, 1, 0, 12000, 2);
        ok("one plain-bee visit gives 1 point and no Thriving yet", one.points() == 1 && !one.thriving(0), one);
        Plot two = GardenRules.visit(one, 1, 100, 12000, 2);
        ok("a second plain-bee visit makes the crop Thriving until now + duration", two.thriving(100) && two.until() == 12100, two);
        ok("Thriving ends when the time runs out", !two.thriving(12100), two);

        Plot match = GardenRules.visit(null, GardenRules.points(true), 0, 12000, 2);
        ok("a matching bee makes a crop Thriving in one visit", match.thriving(0), match);
        ok("a matching bee gives 2 points and any other bee 1", GardenRules.points(true) == 2 && GardenRules.points(false) == 1, "");

        Plot stale = GardenRules.visit(GardenRules.visit(null, 1, 0, 12000, 2), 1, 13000, 12000, 2);
        ok("points older than the duration reset, so a late second visit starts over", stale.points() == 1 && !stale.thriving(13000), stale);

        Plot capped = GardenRules.visit(match, 2, 50, 12000, 2);
        ok("points never go above the number needed", capped.points() == 2, capped);
        Plot extended = GardenRules.visit(two, 2, 6200, 12000, 2);
        ok("a visit to a Thriving crop that reaches the points again extends it", extended.until() == 18200, extended);

        ok("3 crop kinds nearby double the duration", GardenRules.duration(12000, 3, 3, 2.0) == 24000, GardenRules.duration(12000, 3, 3, 2.0));
        ok("2 crop kinds nearby keep the base duration", GardenRules.duration(12000, 2, 3, 2.0) == 12000, GardenRules.duration(12000, 2, 3, 2.0));

        ok("a crop with no record wants a visit", GardenRules.wantsVisit(null, 0, 12000), "");
        ok("a freshly Thriving crop does not want a visit", !GardenRules.wantsVisit(two, 100, 12000), two);
        ok("a Thriving crop with under half its time left wants a visit", GardenRules.wantsVisit(two, 6200, 12000), two);
        ok("a crop that stopped Thriving wants a visit", GardenRules.wantsVisit(two, 12100, 12000), two);

        // Heirloom Seeds (phase 6, owner 23 Dec): planted Thriving, Thriving lasts twice as long, still needs bees
        ok("an Heirloom crop's Thriving lasts twice as long", GardenRules.heirloomDuration(12000, true) == 24000
                && GardenRules.heirloomDuration(12000, false) == 12000, GardenRules.heirloomDuration(12000, true));
        GardenRules.Plot planted = GardenRules.plantedHeirloom(1000, 12000, 2);
        ok("an Heirloom crop is planted Thriving, for twice the base time", planted.thriving(1000) && planted.until() == 25000, planted);
        ok("and stops Thriving after it with no bee visits", !planted.thriving(25001), planted);
        // the Mister (owner, 27 Dec): a fertiliser that still needs bees
        ok("a working Mister doubles Thriving time", GardenRules.mistedDuration(12000, true) == 24000 && GardenRules.mistedDuration(12000, false) == 12000, null);
        ok("and adds a modest growth chance", GardenRules.MISTER_GROWTH_CHANCE > 0 && GardenRules.MISTER_GROWTH_CHANCE <= 0.25, null);
        // Bloom Bees near Crownflower (rework batch 2)
        ok("Bloom Bees near Crownflower add 10% to its extra essence", Math.abs(GardenRules.crownEssenceChance(0.1, true, true) - 0.2) < 1e-9
                && GardenRules.crownEssenceChance(0.1, true, false) == 0.1 && GardenRules.crownEssenceChance(0.1, false, true) == 0.1
                && GardenRules.crownEssenceChance(0.95, true, true) == 1.0, null);
        System.out.println(passes + " passed, " + fails + " failed");
        System.exit(fails == 0 ? 0 : 1);
    }
}
