package com.aof.mysticalbees;

import java.util.List;

/** Every bee Mystical Bees adds (Productive Bees configurable bees in the mysticalbees namespace). */
public final class BeeList {
    public static final List<String> BEES = List.of(
            "air", "earth", "fire", "dirt", "deepslate", "nature", "nether", "honey", "pig", "chicken", "cow", "sheep",
            "squid", "fish", "turtle", "rabbit", "nether_quartz", "spider", "mystical_flower", "steeleaf", "ironwood",
            "knightmetal", "fiery_ingot", "honeybloom");
    /** The hybrid crops (registered as Mystical Agriculture crops by MBCropPlugin). The "honeybloom" bee is the Nursery Bee. */
    public static final List<String> HYBRIDS = List.of("honeybloom", "stormbloom", "crownflower",
            "cinderbloom", "rimebloom", "mossbloom", "duskshade", "goldengrain", "witchbloom", "skybloom");
    private BeeList() {}
}
