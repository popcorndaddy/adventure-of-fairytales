import com.aof.mysticalbees.species.Relations;
import com.aof.mysticalbees.species.Relations.Neighbour;
import com.aof.mysticalbees.species.Relations.Problem;
import com.aof.mysticalbees.species.jobs.JobRules;
import com.aof.mysticalbees.species.jobs.JobRules.Comfort;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** Batch 3's relationships, feuds and Unhappy (owner, 22 Dec), in plain Java. */
public class RelationsTest {
    static int pass, fail;

    static void check(String name, boolean ok) {
        if (ok) { pass++; System.out.println("PASS " + name); } else { fail++; System.out.println("FAIL " + name); }
    }

    static Neighbour n(String sp, double d) { return new Neighbour(Set.of(sp), d, false); }

    public static void main(String[] a) {
        check("hot and cold hives within 5 blocks feud, both ways",
                Relations.problems("ember_bee", false, List.of(n("rime_bee", 5)), false).contains(Problem.HEAT_FEUD)
                        && Relations.problems("frost_bee", false, List.of(n("cinder_bee", 4)), false).contains(Problem.HEAT_FEUD));
        check("6 blocks apart they don't", Relations.problems("ember_bee", false, List.of(n("rime_bee", 6)), false).isEmpty());
        check("a steaming pot near both ends the hot and cold feud",
                Relations.problems("ember_bee", false, List.of(new Neighbour(Set.of("frost_bee"), 3, true)), false).isEmpty());
        check("a living bee's hive within 5 of a Grave hive is troubled, unless a Moonpetal is within 3",
                Relations.problems("meadow_bee", false, List.of(n("grave_bee", 5)), false).contains(Problem.GRAVE_FEUD)
                        && Relations.problems("meadow_bee", false, List.of(n("grave_bee", 5)), true).isEmpty());
        check("the Grave Bee itself isn't troubled by living neighbours (it's the cause)",
                Relations.problems("grave_bee", false, List.of(n("meadow_bee", 2)), false).isEmpty());
        check("an Echo hive with 3 other hives within 8 is crowded, with 2 it isn't",
                Relations.problems("echo_bee", false, List.of(n("meadow_bee", 8), n("bloom_bee", 7), n("gale_bee", 3)), false).contains(Problem.CROWDED)
                        && !Relations.problems("echo_bee", false, List.of(n("meadow_bee", 8), n("bloom_bee", 7), n("gale_bee", 9)), false).contains(Problem.CROWDED));
        check("other bees don't mind crowds",
                Relations.problems("meadow_bee", false, List.of(n("a", 1), n("b", 1), n("c", 1), n("d", 1)), false).isEmpty());
        Set<Problem> two = EnumSet.of(Problem.CLIMATE, Problem.HEAT_FEUD), one = EnumSet.of(Problem.CLIMATE), none = EnumSet.noneOf(Problem.class);
        check("no problems is content, one uneasy, two Unhappy",
                Relations.comfort(none, false, false, false, false) == Comfort.CONTENT && Relations.comfort(one, false, false, false, false) == Comfort.UNEASY
                        && Relations.comfort(two, false, false, false, false) == Comfort.UNHAPPY);
        check("three problems is still Unhappy, nothing worse",
                Relations.comfort(EnumSet.of(Problem.CLIMATE, Problem.HEAT_FEUD, Problem.CROWDED), false, false, false, false) == Comfort.UNHAPPY);
        check("an eased climate alone is eased, and doesn't count toward Unhappy",
                Relations.comfort(none, true, false, false, false) == Comfort.EASED
                        && Relations.comfort(EnumSet.of(Problem.HEAT_FEUD), true, false, false, false) == Comfort.UNEASY);
        check("a Moon hive at night lifts a hive one step",
                Relations.comfort(two, false, true, false, false) == Comfort.UNEASY && Relations.comfort(one, false, true, false, false) == Comfort.CONTENT);
        check("a Moonpetal within 3 of a hive lifts it one step, day or night (phase 4)",
                Relations.comfort(two, false, false, true, false) == Comfort.UNEASY && Relations.comfort(one, false, false, true, false) == Comfort.CONTENT);
        check("a Moonpetal and a Moon hive together still lift a hive one step, not two",
                Relations.comfort(two, false, true, true, false) == Comfort.UNEASY);
        check("a Calm Hive upgrade means content whatever happens", Relations.comfort(two, false, false, false, true) == Comfort.CONTENT);
        check("Unhappy works at a quarter speed", JobRules.timeInHive(1000, "none", false, Comfort.UNHAPPY) == 4000);
        check("feuds: hot and cold, grave and living; never two of a kind or two living bees",
                Relations.feud("cinder_bee", "frost_bee") && Relations.feud("rime_bee", "ember_bee") && Relations.feud("grave_bee", "meadow_bee")
                        && Relations.feud("meadow_bee", "grave_bee") && !Relations.feud("grave_bee", "grave_bee") && !Relations.feud("meadow_bee", "bloom_bee")
                        && !Relations.feud("ember_bee", "cinder_bee"));
        check("a sting never takes a bee below 2 health",
                Relations.stingDamage(10) == 1 && Relations.stingDamage(2.5F) == 0.5F && Relations.stingDamage(2) == 0 && Relations.stingDamage(1) == 0);
        check("three in-game days Unhappy and a bee leaves as a swarm; not before, and never if not Unhappy",
                Relations.leavesAsSwarm(0, 72000) && !Relations.leavesAsSwarm(0, 71999) && !Relations.leavesAsSwarm(-1, 1_000_000));
        check("a Gale hive near a Thunder hive gets its storm speed in any rain",
                Relations.galeStormSpeed(false, true, true) && !Relations.galeStormSpeed(false, true, false)
                        && Relations.galeStormSpeed(true, true, false) && !Relations.galeStormSpeed(false, false, true));
        check("with Meadow and Bloom hives both near, a visit counts one point more toward Thriving",
                Relations.visitPoints(2, true) == 3 && Relations.visitPoints(1, false) == 1);
        System.out.println(pass + "/" + (pass + fail) + " passed");
        if (fail > 0) System.exit(1);
    }
}
