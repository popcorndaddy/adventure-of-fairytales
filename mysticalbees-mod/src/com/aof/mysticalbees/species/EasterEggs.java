package com.aof.mysticalbees.species;

import com.aof.mysticalbees.MBConfig;
import cy.jdkdigital.productivebees.util.BeeAttribute;
import cy.jdkdigital.productivebees.util.BeeAttributes;
import net.minecraft.util.RandomSource;

import java.util.Map;
import java.util.function.IntSupplier;

/**
 * The rare look-alike bees (owner, 20 Dec: "i like the little easter eggs like that"): Thor (a Thunder Bee), Jack Frost
 * (a Frost Bee) and the May Queen (a Bloom Bee); and from batch 2 (owner, 22 Dec: "i like them all"), Prometheus (a
 * Cinder Bee), the Phoenix (an Ember Bee), the Headless Horseman (a Grave Bee, more often in October) and Little Warden
 * (an Echo Bee). A new bee of that species rolls once when it first gets its genes;
 * it is never passed on to young, so it can't be bred on purpose. The look is drawn by the client (EggLayer).
 */
public final class EasterEggs {
    public static final String THOR = "thor", JACK_FROST = "jack_frost", MAY_QUEEN = "may_queen";
    public static final String PROMETHEUS = "prometheus", PHOENIX = "phoenix", HEADLESS_HORSEMAN = "headless_horseman",
            LITTLE_WARDEN = "little_warden";
    /** The look-alikes that are a little stronger than their kind: Thor, and the four from batch 2. */
    private static final java.util.Set<String> STRONGER = java.util.Set.of(THOR, PROMETHEUS, PHOENIX, HEADLESS_HORSEMAN, LITTLE_WARDEN);
    /** Species id path -> (egg, odds). */
    private static final Map<String, Map.Entry<String, IntSupplier>> BY_SPECIES = Map.of(
            "thunder_bee", Map.entry(THOR, () -> MBConfig.THOR_ODDS.get()),
            "frost_bee", Map.entry(JACK_FROST, () -> MBConfig.JACK_FROST_ODDS.get()),
            "bloom_bee", Map.entry(MAY_QUEEN, () -> MBConfig.MAY_QUEEN_ODDS.get()),
            "cinder_bee", Map.entry(PROMETHEUS, () -> MBConfig.PROMETHEUS_ODDS.get()),
            "ember_bee", Map.entry(PHOENIX, () -> MBConfig.PHOENIX_ODDS.get()),
            "grave_bee", Map.entry(HEADLESS_HORSEMAN, () -> horsemanOdds(java.time.LocalDate.now().getMonth())),
            "echo_bee", Map.entry(LITTLE_WARDEN, () -> MBConfig.LITTLE_WARDEN_ODDS.get()));

    /** The Headless Horseman turns up more often in October, the month vanilla's mobs put on pumpkins. */
    public static int horsemanOdds(java.time.Month month) {
        return month == java.time.Month.OCTOBER ? MBConfig.HORSEMAN_OCTOBER_ODDS.get() : MBConfig.HORSEMAN_ODDS.get();
    }

    /** The look-alike a Cinder Bee carries over when lava makes it an Ember Bee: Prometheus is reborn as the Phoenix. */
    public static String afterEmber(String egg) {
        return PROMETHEUS.equals(egg) ? PHOENIX : egg;
    }
    /** The egg a new bee of this species turns out to be, or "" for an ordinary one. */
    public static String roll(String speciesPath, RandomSource random) {
        var e = BY_SPECIES.get(speciesPath);
        if (e == null) return "";
        int odds = e.getValue().getAsInt();
        return odds > 0 && random.nextInt(odds) == 0 ? e.getKey() : "";
    }

    /** Makes the bee the given egg, with Thor and the batch 2 look-alikes slightly stronger: one more productivity and
     *  endurance (endurance also gives Productive Bees bees more health). */
    public static void apply(MysticalBee bee, String egg) {
        bee.setEgg(egg);
        if (!STRONGER.contains(egg)) return;
        bump(bee, BeeAttributes.PRODUCTIVITY, "productivity");
        bump(bee, BeeAttributes.ENDURANCE, "endurance");
        bee.setHealth(bee.getMaxHealth());
    }

    private static void bump(MysticalBee bee, BeeAttribute<Integer> a, String gene) {
        bee.setAttributeValue(a, Math.min(SpeciesData.GENE_MAX.get(gene), bee.getAttributeValue(a) + 1));
    }

    private EasterEggs() {}
}
