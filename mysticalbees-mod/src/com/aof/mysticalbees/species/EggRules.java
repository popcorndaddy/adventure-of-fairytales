package com.aof.mysticalbees.species;

import java.util.Set;

/**
 * The plain rules for the rare look-alikes (EasterEggs): which are a little stronger, and which one a bee carries over
 * when it changes kind. No Minecraft classes, so it is tested in plain Java (tools/bench/javatest/run_eggglow.sh).
 */
public final class EggRules {
    public static final String THOR = "thor", JACK_FROST = "jack_frost", MAY_QUEEN = "may_queen";
    public static final String PROMETHEUS = "prometheus", PHOENIX = "phoenix", HEADLESS_HORSEMAN = "headless_horseman",
            LITTLE_WARDEN = "little_warden";
    /** Batch 3 (owner, 22 Dec): "Sleepyhead" for the Moon Bee, the Snow Queen for the Rime Bee. */
    public static final String SLEEPYHEAD = "sleepyhead", SNOW_QUEEN = "snow_queen";
    /** Phase 6 (owner, 23 Dec): the Mummy, the revived Ancient Bee's secret look. */
    public static final String MUMMY = "mummy";
    /** Rework batch 3 (owner, 27 Dec: "they look good"): the Green Knight (Grove Bee) and the Banshee (Wraith Bee). */
    public static final String GREEN_KNIGHT = "green_knight", BANSHEE = "banshee";
    /** Rework batch 8 (owner, 27 Dec): the Elder Wyrm, a Dragon Bee of any kind with a tiny crown. */
    public static final String ELDER_WYRM = "elder_wyrm";

    /** The look-alikes that are a little stronger than their kind: Thor, batch 2's four, batch 3's two, the Mummy and the rework's two. */
    public static final Set<String> STRONGER = Set.of(THOR, PROMETHEUS, PHOENIX, HEADLESS_HORSEMAN, LITTLE_WARDEN,
            SLEEPYHEAD, SNOW_QUEEN, MUMMY, GREEN_KNIGHT, BANSHEE, ELDER_WYRM);

    /**
     * The look-alike a bee keeps when it turns into {@code newSpecies} (an id path): lava makes Prometheus the Phoenix
     * (owner, 22 Dec), and a Snow Queen made into a Frost Bee becomes Jack Frost (owner, 22 Dec: "Yes, becomes Jack
     * Frost"). Any other look-alike, or none, carries over as it is.
     */
    public static String afterChange(String newSpecies, String egg) {
        if ("ember_bee".equals(newSpecies) && PROMETHEUS.equals(egg)) return PHOENIX;
        if ("frost_bee".equals(newSpecies) && SNOW_QUEEN.equals(egg)) return JACK_FROST;
        return egg;
    }

    /** The look-alike an old wild frost_bee from a 1.4.0 test world keeps when it loads as a Rime Bee: Jack Frost now
     *  belongs to the made Frost Bee, so he becomes the Rime Bee's Snow Queen. */
    public static String oldWildFrost(String egg) {
        return JACK_FROST.equals(egg) ? SNOW_QUEEN : egg;
    }

    private EggRules() {}
}
