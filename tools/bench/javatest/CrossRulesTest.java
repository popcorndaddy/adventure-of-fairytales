import com.aof.mysticalbees.garden.CrossRules;
import java.util.Set;

/** Plain-Java tests for the Garden Post rules (field crossing went in rework batch 2) (mysticalbees-mod/src/com/aof/mysticalbees/garden). Run: run_cross.sh */
public class CrossRulesTest {
    static int fails, passes;
    static void ok(String name, boolean cond, Object detail) {
        if (cond) passes++; else fails++;
        System.out.println((cond ? "PASS " : "FAIL ") + name + (cond ? "" : "  " + detail));
    }

    public static void main(String[] args) {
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
