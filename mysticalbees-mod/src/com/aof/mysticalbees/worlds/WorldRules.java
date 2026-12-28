package com.aof.mysticalbees.worlds;

import java.util.List;

/**
 * Which wild bees a Bumblezone brood block can hatch, and how often (rework batch 9, owner 27 Dec): about 1 baby in 20 is a
 * common wild bee, 1 in 200 a rare one and 1 in 2,000 a very rare one. Only bees found in the wild: never one that can
 * only be bred, never a Dragon Bee. Pure, tested on its own (tools/bench/javatest/run_worlds.sh).
 */
public final class WorldRules {
    private WorldRules() {}

    public static final double COMMON = 1 / 20.0, RARE = 1 / 200.0, VERY_RARE = 1 / 2000.0;

    /** Productive Bees' solitary bees (the ones its nests give) and our own commonest wild bees. */
    public static final List<String> COMMON_BEES = List.of(
            "productivebees:ashy_mining_bee", "productivebees:blue_banded_bee", "productivebees:chocolate_mining_bee",
            "productivebees:digger_bee", "productivebees:green_carpenter_bee", "productivebees:leafcutter_bee",
            "productivebees:mason_bee", "productivebees:nomad_bee", "productivebees:reed_bee", "productivebees:resin_bee",
            "productivebees:sweat_bee", "productivebees:yellow_black_carpenter_bee",
            "mysticalbees:meadow_bee", "mysticalbees:bloom_bee", "mysticalbees:glow_bee", "mysticalbees:gale_bee");
    /** Our wild bees that live in one kind of place: snow, storms, the Nether, the deep dark, the night. */
    public static final List<String> RARE_BEES = List.of(
            "mysticalbees:rime_bee", "mysticalbees:frost_bee", "mysticalbees:thunder_bee", "mysticalbees:cinder_bee",
            "mysticalbees:ember_bee", "mysticalbees:grave_bee", "mysticalbees:echo_bee", "mysticalbees:moon_bee");
    /** Our rarest wild bees, with their own rare homes. */
    public static final List<String> VERY_RARE_BEES = List.of("mysticalbees:grove_bee", "mysticalbees:wraith_bee");

    /** The bee a hatching brood gives instead of a vanilla bee for this roll (0 to 1) and pick, or null to keep the bee. */
    public static String hatch(double roll, int pick) {
        if (roll < VERY_RARE) return VERY_RARE_BEES.get(Math.floorMod(pick, VERY_RARE_BEES.size()));
        if (roll < VERY_RARE + RARE) return RARE_BEES.get(Math.floorMod(pick, RARE_BEES.size()));
        if (roll < VERY_RARE + RARE + COMMON) return COMMON_BEES.get(Math.floorMod(pick, COMMON_BEES.size()));
        return null;
    }
}
