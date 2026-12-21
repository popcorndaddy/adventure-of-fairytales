import com.aof.industry.assembler.Planner;
import com.aof.industry.assembler.Planner.Recipe;
import java.util.*;

/** The Assembler's planner: counts from the recipe, rounding up, chains, extras back to storage, missing parts. */
public class PlannerTest {
    static int pass, fail;
    static void check(String what, boolean ok) { if (ok) pass++; else { fail++; System.out.println("FAIL " + what); } }
    static final Map<String, List<Recipe<String>>> BOOK = new HashMap<>();
    static void add(String result, int makes, String... cells) {
        List<List<String>> slots = new ArrayList<>();
        for (String c : cells) slots.add(c == null ? null : List.of(c.split("\\|")));
        BOOK.computeIfAbsent(result, k -> new ArrayList<>()).add(new Recipe<>(slots, result, makes, null));
    }
    public static void main(String[] a) {
        add("oak_planks", 4, "oak_log");
        add("birch_planks", 4, "birch_log");
        add("stick", 4, "oak_planks|birch_planks", null, null, "oak_planks|birch_planks");
        String P = "oak_planks|birch_planks";
        add("chest", 1, P, P, P, P, null, P, P, P, P);
        add("torch", 4, "coal|charcoal", null, null, "stick");
        add("ladder", 3, "stick", null, "stick", "stick", "stick", "stick", "stick", null, "stick");
        Planner<String> p = new Planner<>(k -> BOOK.getOrDefault(k, List.of()));

        var r = p.plan(Map.of("oak_log", 1L), "oak_planks", 4);
        check("log makes 4 planks", r.ok() && r.crafts() == 1 && r.uses().get("oak_log") == 1 && r.extra().isEmpty());

        r = p.plan(Map.of("oak_log", 5L), "oak_planks", 6);
        check("6 planks round up to 2 crafts, 2 extra", r.ok() && r.crafts() == 2 && r.uses().get("oak_log") == 2 && r.extra().get("oak_planks") == 2);

        r = p.plan(Map.of("oak_log", 3L), "chest", 1);
        check("chest from logs: planks first, then chest", r.ok() && r.steps().size() == 2 && r.steps().get(0).recipe().result().equals("oak_planks")
                && r.steps().get(0).times() == 2 && r.uses().get("oak_log") == 2 && r.extra().isEmpty());

        r = p.plan(Map.of("oak_planks", 8L), "chest", 1);
        check("chest from planks in storage, no extra crafting", r.ok() && r.steps().size() == 1 && r.uses().get("oak_planks") == 8);

        r = p.plan(Map.of("oak_planks", 2L, "birch_planks", 8L), "chest", 1);
        check("picks the wood there's enough of, one wood per item", r.ok() && r.uses().get("birch_planks") == 8 && !r.uses().containsKey("oak_planks"));

        r = p.plan(Map.of("coal", 1L, "oak_log", 1L), "torch", 4);
        check("torch chain: log -> planks -> sticks -> torches", r.ok() && r.steps().size() == 3 && r.extra().get("stick") == 3 && r.extra().get("oak_planks") == 2 && r.uses().get("coal") == 1);

        r = p.plan(Map.of("oak_log", 1L), "torch", 4);
        check("no coal: missing 1 coal shown, nothing else", !r.ok() && r.missing().equals(Map.of("coal", 1L)));

        r = p.plan(Map.of(), "chest", 2);
        check("nothing at all: the raw logs are what's missing", !r.ok() && r.missing().get("oak_log") == 4);

        r = p.plan(Map.of("oak_log", 2L), "ladder", 3);
        check("ladder: 7 sticks need 2 stick crafts from 4 planks from 1 log", r.ok() && r.uses().get("oak_log") == 1 && r.extra().get("stick") == 1);

        r = p.plan(Map.of("stick", 100L), "stick", 4);
        check("asking for something you have still makes new ones", r.missing().equals(Map.of("oak_log", 1L)));

        Map<String, List<Recipe<String>>> loop = new HashMap<>();
        loop.put("a", List.of(new Recipe<>(List.of(List.of("b")), "a", 1, null)));
        loop.put("b", List.of(new Recipe<>(List.of(List.of("a")), "b", 1, null)));
        r = new Planner<String>(k -> loop.getOrDefault(k, List.of())).plan(Map.of(), "a", 1);
        check("a recipe loop ends with something missing, not forever", !r.ok());

        System.out.println(pass + " passed, " + fail + " failed");
        if (fail > 0) System.exit(1);
    }
}
