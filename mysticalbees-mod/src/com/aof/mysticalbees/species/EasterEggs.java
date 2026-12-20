package com.aof.mysticalbees.species;

import com.aof.mysticalbees.MBConfig;
import cy.jdkdigital.productivebees.util.BeeAttribute;
import cy.jdkdigital.productivebees.util.BeeAttributes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.Map;
import java.util.function.IntSupplier;

/**
 * The rare look-alike bees (owner, 20 Dec: "i like the little easter eggs like that"): Thor (a Thunder Bee), Jack Frost
 * (a Frost Bee) and the May Queen (a Bloom Bee). A new bee of that species rolls once when it first gets its genes;
 * it is never passed on to young, so it can't be bred on purpose. The look is drawn by the client (EggLayer).
 */
public final class EasterEggs {
    public static final String THOR = "thor", JACK_FROST = "jack_frost", MAY_QUEEN = "may_queen";
    /** Species id path -> (egg, odds). */
    private static final Map<String, Map.Entry<String, IntSupplier>> BY_SPECIES = Map.of(
            "thunder_bee", Map.entry(THOR, () -> MBConfig.THOR_ODDS.get()),
            "frost_bee", Map.entry(JACK_FROST, () -> MBConfig.JACK_FROST_ODDS.get()),
            "bloom_bee", Map.entry(MAY_QUEEN, () -> MBConfig.MAY_QUEEN_ODDS.get()));
    /** Thor's extra health (a Productive Bees bee has 10). */
    static final double THOR_HEALTH = 4.0;

    /** The egg a new bee of this species turns out to be, or "" for an ordinary one. */
    public static String roll(String speciesPath, RandomSource random) {
        var e = BY_SPECIES.get(speciesPath);
        if (e == null) return "";
        int odds = e.getValue().getAsInt();
        return odds > 0 && random.nextInt(odds) == 0 ? e.getKey() : "";
    }

    /** Makes the bee the given egg, with Thor slightly stronger: one more productivity and endurance, more health. */
    public static void apply(MysticalBee bee, String egg) {
        bee.setEgg(egg);
        if (!THOR.equals(egg)) return;
        bump(bee, BeeAttributes.PRODUCTIVITY, "productivity");
        bump(bee, BeeAttributes.ENDURANCE, "endurance");
        var health = bee.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) health.setBaseValue(health.getBaseValue() + THOR_HEALTH);
        bee.setHealth(bee.getMaxHealth());
    }

    private static void bump(MysticalBee bee, BeeAttribute<Integer> a, String gene) {
        bee.setAttributeValue(a, Math.min(SpeciesData.GENE_MAX.get(gene), bee.getAttributeValue(a) + 1));
    }

    private EasterEggs() {}
}
