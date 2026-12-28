import com.aof.mysticalbees.combos.ComboRules;
import com.aof.mysticalbees.species.Relations.Neighbour;

import java.util.List;
import java.util.Set;

/** Batch 3's rare combinations (owner, 22 Dec), in plain Java. */
public class ComboRulesTest {
    static int pass, fail;

    static void check(String name, boolean ok) {
        if (ok) { pass++; System.out.println("PASS " + name); } else { fail++; System.out.println("FAIL " + name); }
    }

    static Neighbour n(String sp, double d) { return new Neighbour(Set.of(sp), d, false); }
    static Neighbour pot(String sp, double d) { return new Neighbour(Set.of(sp), d, true); }

    public static void main(String[] a) {
        check("steam garden needs a steaming pot shared by a cold and a hot hive",
                ComboRules.steamGarden("ember_bee", List.of(pot("frost_bee", 6))) && ComboRules.steamGarden("rime_bee", List.of(pot("cinder_bee", 3)))
                        && !ComboRules.steamGarden("ember_bee", List.of(n("frost_bee", 3)))
                        && !ComboRules.steamGarden("ember_bee", List.of(pot("cinder_bee", 3)))
                        && !ComboRules.steamGarden("meadow_bee", List.of(pot("frost_bee", 3))));
        check("the Mister keeps a 5 by 5 patch, one layer up and down",
                ComboRules.misterCovers(2, 0, -2) && ComboRules.misterCovers(0, -1, 1) && !ComboRules.misterCovers(3, 0, 0)
                        && !ComboRules.misterCovers(0, 2, 0));
        check("the Mister uses one pollen per 5 minutes",
                ComboRules.pollenUsed(0) == 0 && ComboRules.pollenUsed(1) == 1 && ComboRules.pollenUsed(6000) == 1
                        && ComboRules.pollenUsed(6001) == 2 && ComboRules.pollenUsed(60000) == 10);
        check("storm field: one pass a minute, only in a thunderstorm, on crops within 8 of a Thunder hive",
                ComboRules.stormPass(true, 2400) && !ComboRules.stormPass(true, 2401) && !ComboRules.stormPass(false, 2400)
                        && ComboRules.inStormField(8) && !ComboRules.inStormField(8.5));
        check("charged pollen doubles a growth accelerator for one day, and a second one starts the day over",
                ComboRules.charged(ComboRules.chargeUntil(100), 24099) && !ComboRules.charged(ComboRules.chargeUntil(100), 24100)
                        && ComboRules.chargeUntil(5000) == 29000);
        check("growth accelerator reach matches Mystical Agriculture's",
                ComboRules.acceleratorReach("mysticalagriculture:inferium_growth_accelerator") == 12
                        && ComboRules.acceleratorReach("mysticalagriculture:supremium_growth_accelerator") == 60
                        && ComboRules.acceleratorReach("minecraft:stone") == 0);
        check("ghost comb any night with grave and moon hives within 8, more often on a full moon",
                ComboRules.ghostComb("grave_bee", List.of(n("moon_bee", 8)), 0, true) && ComboRules.ghostComb("moon_bee", List.of(n("grave_bee", 2)), 0, true)
                        && ComboRules.ghostComb("grave_bee", List.of(n("moon_bee", 8)), 1, true)
                        && ComboRules.ghostChance(0) > ComboRules.ghostChance(4)
                        && !ComboRules.ghostComb("grave_bee", List.of(n("moon_bee", 8)), 0, false)
                        && !ComboRules.ghostComb("grave_bee", List.of(n("moon_bee", 9)), 0, true)
                        && !ComboRules.ghostComb("meadow_bee", List.of(n("moon_bee", 2)), 0, true));
        check("hush comb only with echo and moon hives and no other hive within 8",
                ComboRules.hushComb("echo_bee", List.of(n("moon_bee", 6))) && ComboRules.hushComb("moon_bee", List.of(n("echo_bee", 6), n("meadow_bee", 9)))
                        && !ComboRules.hushComb("echo_bee", List.of(n("moon_bee", 6), n("meadow_bee", 7)))
                        && !ComboRules.hushComb("echo_bee", List.of(n("meadow_bee", 6))) && !ComboRules.hushComb("echo_bee", List.of())
                        && !ComboRules.hushComb("grave_bee", List.of(n("moon_bee", 6))));
        check("a muffled hive keeps the grove silent",
                ComboRules.hushComb("echo_bee", List.of(n("moon_bee", 6), new Neighbour(Set.of("meadow_bee"), 4, false, true)))
                        && !ComboRules.hushComb("echo_bee", List.of(n("moon_bee", 6), n("meadow_bee", 4))));
        check("ectoplasm adds one soul and never past the jar's cap, and nothing to an empty jar",
                ComboRules.ectoplasmAdds(true, 2, 6) == 1 && ComboRules.ectoplasmAdds(true, 5.5, 6) == 0.5
                        && ComboRules.ectoplasmAdds(true, 6, 6) == 0 && ComboRules.ectoplasmAdds(false, 0, 6) == 0);
        System.out.println(pass + " passed, " + fail + " failed");
        if (fail > 0) System.exit(1);
    }
}
