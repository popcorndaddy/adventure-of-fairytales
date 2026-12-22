import com.aof.industry.vat.VatRules;
import com.aof.industry.vat.VatRules.*;
import java.util.*;

/** The Mixing Vat's rules: brewing at a brewing stand's cost, heat names, recipe matching and choosing, what counts as dyeing. */
public class VatRulesTest {
    static int pass, fail;
    static void check(String what, boolean ok) { if (ok) pass++; else { fail++; System.out.println("FAIL " + what); } }
    static Slot<String> s(String k, int n) { return new Slot<>(k::equals, n); }
    static Slot<String> any(int n, String... ks) { Set<String> set = Set.of(ks); return new Slot<>(set::contains, n); }
    static Have<String> h(String k, int n) { return new Have<>(k, n); }
    public static void main(String[] a) {
        check("a bucket is three bottles", VatRules.bottles(1000) == 3 && VatRules.bottles(4000) == 12 && VatRules.bottles(332) == 0);
        check("three bottles' water fills no bucket (no free water)", 3 * VatRules.BOTTLE < VatRules.BUCKET);
        check("8 potions take 3 brews, as a brewing stand", VatRules.brews(8) == 3 && VatRules.brews(3) == 1 && VatRules.brews(1) == 1 && VatRules.brews(12) == 4 && VatRules.brews(0) == 0);
        check("Create heat names", VatRules.createHeat("HEATED") == Heat.NEEDED && VatRules.createHeat("SUPERHEATED") == Heat.TOO_HOT
                && VatRules.createHeat("NONE") == Heat.NONE && VatRules.createHeat(null) == Heat.NONE);

        List<Have<String>> stew = List.of(h("beef", 2), h("carrot", 2), h("potato", 1), h("onion", 3));
        int[] t = VatRules.take(stew, List.of(s("beef", 1), s("carrot", 1), s("potato", 1)));
        check("takes one of each", t != null && Arrays.equals(t, new int[]{1, 1, 1, 0}));
        check("not enough: null", VatRules.take(stew, List.of(s("onion", 4))) == null);
        check("one kind can't fill two slots past what's there", VatRules.take(List.of(h("wheat", 1)), List.of(s("wheat", 1), s("wheat", 1))) == null);
        check("one kind fills two slots when there's enough", Arrays.equals(VatRules.take(List.of(h("wheat", 2)), List.of(s("wheat", 1), s("wheat", 1))), new int[]{2}));
        // a slot that takes either: backtracking finds the way that works
        List<Have<String>> mix = List.of(h("red", 1), h("white", 1));
        check("backtracks to fit both slots", VatRules.take(mix, List.of(any(1, "red", "white"), s("red", 1))) != null);

        var small = new Option<>(List.of(s("beef", 1), s("carrot", 1)), "soup");
        var big = new Option<>(List.of(s("beef", 1), s("carrot", 1), s("potato", 1)), "stew");
        var none = new Option<>(List.of(s("gold", 1)), "gold");
        Pick<String> p = VatRules.choose(stew, List.of(small, big, none));
        check("the recipe using the most ingredients wins", p != null && p.recipe().equals("stew"));
        check("nothing fits: null", VatRules.choose(List.of(h("dirt", 4)), List.of(small, big)) == null);

        java.util.function.Predicate<String> dye = k -> k.endsWith("_dye");
        Set<String> wool = Set.of("white_wool", "red_wool", "blue_wool");
        check("dye + wool -> pink wool is dyeing", VatRules.isDyeing(List.of(Set.of("pink_dye"), wool), dye, "pink_wool", 1));
        List<Set<String>> terracotta = new ArrayList<>(); terracotta.add(Set.of("pink_dye")); for (int i = 0; i < 8; i++) terracotta.add(Set.of("terracotta"));
        check("dye + 8 terracotta -> 8 is dyeing", VatRules.isDyeing(terracotta, dye, "pink_terracotta", 8));
        check("wrong count isn't", !VatRules.isDyeing(terracotta, dye, "pink_terracotta", 1));
        check("mixing two dyes isn't", !VatRules.isDyeing(List.of(Set.of("red_dye"), Set.of("white_dye")), dye, "pink_dye", 2));
        check("concrete powder (sand and gravel) isn't", !VatRules.isDyeing(List.of(Set.of("pink_dye"), Set.of("sand"), Set.of("gravel")), dye, "pink_concrete_powder", 2));
        check("something that makes a dye isn't", !VatRules.isDyeing(List.of(Set.of("pink_dye"), Set.of("gunpowder")), dye, "pink_dye", 1));
        check("dyeing a thing its own colour isn't", !VatRules.isDyeing(List.of(Set.of("pink_dye"), Set.of("pink_wool", "white_wool")), dye, "pink_wool", 1));
        check("two dye slots isn't", !VatRules.isDyeing(List.of(Set.of("pink_dye"), Set.of("pink_dye"), wool), dye, "pink_wool", 1));
        System.out.println("VatRules: " + pass + " passed, " + fail + " failed");
        if (fail > 0) System.exit(1);
    }
}
