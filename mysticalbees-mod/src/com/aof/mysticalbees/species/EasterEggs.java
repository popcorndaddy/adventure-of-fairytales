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
 * Frost moving to the made Frost Bee; and from the rework (owner, 27 Dec), the Green Knight (a Grove Bee), the
 * Banshee (a Wraith Bee) and the Elder Wyrm (any Dragon Bee, batch 8). A new bee of that species rolls once when it first gets its genes;
 * it is never passed on to young, so it can't be bred on purpose. The look is drawn by the client (EggLayer).
 */
public final class EasterEggs {
    public static final String THOR = EggRules.THOR, JACK_FROST = EggRules.JACK_FROST, MAY_QUEEN = EggRules.MAY_QUEEN;
    public static final String PROMETHEUS = EggRules.PROMETHEUS, PHOENIX = EggRules.PHOENIX,
            HEADLESS_HORSEMAN = EggRules.HEADLESS_HORSEMAN, LITTLE_WARDEN = EggRules.LITTLE_WARDEN;
    public static final String SLEEPYHEAD = EggRules.SLEEPYHEAD, SNOW_QUEEN = EggRules.SNOW_QUEEN, MUMMY = EggRules.MUMMY;
    public static final String GREEN_KNIGHT = EggRules.GREEN_KNIGHT, BANSHEE = EggRules.BANSHEE, ELDER_WYRM = EggRules.ELDER_WYRM;
    /** Species id path -> (egg, odds). */
    private static final Map<String, Map.Entry<String, IntSupplier>> BY_SPECIES = Map.ofEntries(
            Map.entry("thunder_bee", Map.<String, IntSupplier>entry(THOR, () -> MBConfig.THOR_ODDS.get())),
            Map.entry("frost_bee", Map.<String, IntSupplier>entry(JACK_FROST, () -> MBConfig.JACK_FROST_ODDS.get())),
            Map.entry("rime_bee", Map.<String, IntSupplier>entry(SNOW_QUEEN, () -> MBConfig.SNOW_QUEEN_ODDS.get())),
            Map.entry("moon_bee", Map.<String, IntSupplier>entry(SLEEPYHEAD, () -> MBConfig.SLEEPYHEAD_ODDS.get())),
            Map.entry("bloom_bee", Map.<String, IntSupplier>entry(MAY_QUEEN, () -> MBConfig.MAY_QUEEN_ODDS.get())),
            Map.entry("cinder_bee", Map.<String, IntSupplier>entry(PROMETHEUS, () -> MBConfig.PROMETHEUS_ODDS.get())),
            Map.entry("ember_bee", Map.<String, IntSupplier>entry(PHOENIX, () -> MBConfig.PHOENIX_ODDS.get())),
            Map.entry("grave_bee", Map.<String, IntSupplier>entry(HEADLESS_HORSEMAN, () -> horsemanOdds(java.time.LocalDate.now().getMonth()))),
            Map.entry("echo_bee", Map.<String, IntSupplier>entry(LITTLE_WARDEN, () -> MBConfig.LITTLE_WARDEN_ODDS.get())),
            Map.entry("ancient_bee", Map.<String, IntSupplier>entry(MUMMY, () -> MBConfig.MUMMY_ODDS.get())),
            Map.entry("grove_bee", Map.<String, IntSupplier>entry(GREEN_KNIGHT, () -> MBConfig.GREEN_KNIGHT_ODDS.get())),
            Map.entry("wraith_bee", Map.<String, IntSupplier>entry(BANSHEE, () -> MBConfig.BANSHEE_ODDS.get())),
            wyrm("fire"), wyrm("ice"), wyrm("lightning"), wyrm("dune"), wyrm("astral"), wyrm("thorn"), wyrm("umbral"));

    /** Every Dragon Bee can be the Elder Wyrm, at the same odds. */
    private static Map.Entry<String, Map.Entry<String, IntSupplier>> wyrm(String dragon) {
        return Map.entry(dragon + "_dragon_bee", Map.<String, IntSupplier>entry(ELDER_WYRM, () -> MBConfig.ELDER_WYRM_ODDS.get()));
    }

    /** The Headless Horseman turns up more often in October, the month vanilla's mobs put on pumpkins. */
    public static int horsemanOdds(java.time.Month month) {
        return month == java.time.Month.OCTOBER ? MBConfig.HORSEMAN_OCTOBER_ODDS.get() : MBConfig.HORSEMAN_ODDS.get();
    }

    /** Born in Chaos's pumpkin-headed mobs (batch 8): a Grave Bee made within this many blocks of one rolls for the
     *  Headless Horseman at four times the odds, as a boosted shrine ritual does. */
    public static final double PUMPKIN_REACH = 32;
    static final net.minecraft.tags.TagKey<net.minecraft.world.entity.EntityType<?>> PUMPKIN_MOBS = net.minecraft.tags.TagKey.create(
            net.minecraft.core.registries.Registries.ENTITY_TYPE, new net.minecraft.resources.ResourceLocation("mysticalbees", "pumpkin_mobs"));

    /** True when a new bee of this species, here, rolls at the raised odds: a Grave Bee near a pumpkin-headed mob. */
    public static boolean boostedHere(String speciesPath, net.minecraft.world.entity.Entity bee) {
        if (!"grave_bee".equals(speciesPath) || bee.level().isClientSide) return false;
        return !bee.level().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, bee.getBoundingBox().inflate(PUMPKIN_REACH),
                e -> e.getType().is(PUMPKIN_MOBS)).isEmpty();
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

    /**
     * Like {@link #roll(String, RandomSource)}, four times as likely when {@code boosted} (owner, 27 Dec: each shrine
     * ritual has a way to raise its look-alike's odds; ShrineRules.boosted says which).
     */
    public static String roll(String speciesPath, RandomSource random, boolean boosted) {
        var e = BY_SPECIES.get(speciesPath);
        if (e == null) return "";
        int odds = e.getValue().getAsInt();
        if (odds <= 0) return "";
        return random.nextDouble() < com.aof.mysticalbees.shrine.ShrineRules.lookAlikeChance(1.0 / odds, boosted) ? e.getKey() : "";
    }

    /** The egg a new bee of this species turns out to be, or "" for an ordinary one. */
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
