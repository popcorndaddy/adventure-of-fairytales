import com.aof.mysticalbees.worlds.WorldRules;
import java.util.*;

public class WorldRulesTest {
    static int pass, fail;
    static void check(String what, boolean ok) { if (ok) pass++; else fail++; System.out.println((ok ? "PASS " : "FAIL ") + what); }
    public static void main(String[] a) {
        Random r = new Random(7);
        int n = 2_000_000, common = 0, rare = 0, veryRare = 0;
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < n; i++) {
            String b = WorldRules.hatch(r.nextDouble(), r.nextInt(1 << 16));
            if (b == null) continue;
            seen.add(b);
            if (WorldRules.VERY_RARE_BEES.contains(b)) veryRare++;
            else if (WorldRules.RARE_BEES.contains(b)) rare++;
            else common++;
        }
        check("about 1 hatch in 20 is a common wild bee (" + common + ")", Math.abs(common / (double) n - 0.05) < 0.002);
        check("about 1 in 200 is a rare one (" + rare + ")", Math.abs(rare / (double) n - 0.005) < 0.0005);
        check("about 1 in 2,000 is a very rare one (" + veryRare + ")", Math.abs(veryRare / (double) n - 0.0005) < 0.0001);
        check("every listed bee can hatch", seen.size() == WorldRules.COMMON_BEES.size() + WorldRules.RARE_BEES.size() + WorldRules.VERY_RARE_BEES.size());
        List<String> all = new ArrayList<>(WorldRules.COMMON_BEES); all.addAll(WorldRules.RARE_BEES); all.addAll(WorldRules.VERY_RARE_BEES);
        check("no Dragon Bee, no bred-only bee, nothing listed twice",
                all.stream().noneMatch(s -> s.contains("dragon") || s.contains("moonsilver") || s.contains("ancient")) && new HashSet<>(all).size() == all.size());
        check("most babies stay vanilla bees", WorldRules.hatch(0.9, 3) == null);
        System.out.println(pass + "/" + (pass + fail) + " passed");
        if (fail > 0) System.exit(1);
    }
}
