package com.aof.mysticalbees.species;

import com.aof.mysticalbees.MBConfig;
import cy.jdkdigital.productivebees.util.BeeAttribute;
import cy.jdkdigital.productivebees.util.BeeAttributes;
import net.minecraft.util.RandomSource;

import java.util.Map;
import java.util.function.IntSupplier;

/**
 * The rare look-alike bees (owner, 20 Dec: "i like the little easter eggs like that"): Thor (a Thunder Bee), Jack Frost
 * (a Frost Bee, batch 1's wild snowy bee then) and the May Queen (a Bloom Bee); and from batch 2 (owner, 22 Dec: "i like them all"), Prometheus (a
 * Cinder Bee), the Phoenix (an Ember Bee), the Headless Horseman (a Grave Bee, more often in October) and Little Warden
 * (an Echo Bee); and from batch 3 (owner, 22 Dec), Sleepyhead (a Moon Bee) and the Snow Queen (a Rime Bee), Jack
 * Frost moving to the made Frost Bee. A new bee of that species rolls once when it first gets its genes;
 * it is never passed on to young, so it can't be bred on purpose. The look is drawn by the client (EggLayer).
 */
public final class EasterEggs {
    public static final String THOR = EggRules.THOR, JACK_FROST = EggRules.JACK_FROST, MAY_QUEEN = EggRules.MAY_QUEEN;
    public static final String PROMETHEUS = EggRules.PROMETHEUS, PHOENIX = EggRules.PHOENIX,
            HEADLESS_HORSEMAN = EggRules.HEADLESS_HORSEMAN, LITTLE_WARDEN = EggRules.LITTLE_WARDEN;
    public static final String SLEEPYHEAD = EggRules.SLEEPYHEAD, SNOW_QUEEN = EggRules.SNOW_QUEEN, MUMMY = EggRules.MUMMY;
    /** Species id path -> (egg, odds). */
    private static final Map<String, Map.Entry<String, IntSupplier>> BY_SPECIES = Map.of(
            "thunder_bee", Map.entry(THOR, () -> MBConfig.THOR_ODDS.get()),
            "frost_bee", Map.entry(JACK_FROST, () -> MBConfig.JACK_FROST_ODDS.get()),
            "rime_bee", Map.entry(SNOW_QUEEN, () -> MBConfig.SNOW_QUEEN_ODDS.get()),
            "moon_bee", Map.entry(SLEEPYHEAD, () -> MBConfig.SLEEPYHEAD_ODDS.get()),
            "bloom_bee", Map.entry(MAY_QUEEN, () -> MBConfig.MAY_QUEEN_ODDS.get()),
            "cinder_bee", Map.entry(PROMETHEUS, () -> MBConfig.PROMETHEUS_ODDS.get()),
            "ember_bee", Map.entry(PHOENIX, () -> MBConfig.PHOENIX_ODDS.get()),
            "grave_bee", Map.entry(HEADLESS_HORSEMAN, () -> horsemanOdds(java.time.LocalDate.now().getMonth())),
            "echo_bee", Map.entry(LITTLE_WARDEN, () -> MBConfig.LITTLE_WARDEN_ODDS.get()),
            "ancient_bee", Map.entry(MUMMY, () -> MBConfig.MUMMY_ODDS.get()));

    /** The Headless Horseman turns up more often in October, the month vanilla's mobs put on pumpkins. */
    public static int horsemanOdds(java.time.Month month) {
        return month == java.time.Month.OCTOBER ? MBConfig.HORSEMAN_OCTOBER_ODDS.get() : MBConfig.HORSEMAN_ODDS.get();
    }

    /** The look-alike a bee carries over when it turns into another kind (EggRules.afterChange). */
    public static String afterChange(String newSpeciesPath, String egg) {
        return EggRules.afterChange(newSpeciesPath, egg);
    }
    /** The look-alike this species can have, or "" (a swarm now and then carries one; swarm/SwarmSpawner). */
    public static String eggFor(String speciesPath) {
        var e = BY_SPECIES.get(speciesPath);
        return e == null ? "" : e.getKey();
    }

    /** The egg a new bee of this species turns out to be, or "" for an ordinary one. */
    /**
     * Like {@link #roll(String, RandomSource)}, with the odds raised for the Thor look-alike when a Gale Bee turns in a
     * thunderstorm with a lightning rod by or on its hive (owner, 27 Dec; JobRules.thorChance).
     */
    public static String roll(String speciesPath, RandomSource random, boolean thundering, boolean rodNear) {
        var e = BY_SPECIES.get(speciesPath);
        if (e == null || !THOR.equals(e.getKey())) return roll(speciesPath, random);
        int odds = e.getValue().getAsInt();
        if (odds <= 0) return "";
        double chance = com.aof.mysticalbees.species.jobs.JobRules.thorChance(1.0 / odds, thundering, rodNear);
        return random.nextDouble() < chance ? THOR : "";
    }

    public static String roll(String speciesPath, RandomSource random) {
        var e = BY_SPECIES.get(speciesPath);
        if (e == null) return "";
        int odds = e.getValue().getAsInt();
        return odds > 0 && random.nextInt(odds) == 0 ? e.getKey() : "";
    }

    /** Makes the bee the given egg, with Thor and the batch 2 and 3 look-alikes slightly stronger: one more productivity and
     *  endurance (endurance also gives Productive Bees bees more health). */
    public static void apply(MysticalBee bee, String egg) {
        bee.setEgg(egg);
        if (!EggRules.STRONGER.contains(egg)) return;
        bump(bee, BeeAttributes.PRODUCTIVITY, "productivity");
        bump(bee, BeeAttributes.ENDURANCE, "endurance");
        bee.setHealth(bee.getMaxHealth());
    }

    private static void bump(MysticalBee bee, BeeAttribute<Integer> a, String gene) {
        bee.setAttributeValue(a, Math.min(SpeciesData.GENE_MAX.get(gene), bee.getAttributeValue(a) + 1));
    }

    private EasterEggs() {}
}
