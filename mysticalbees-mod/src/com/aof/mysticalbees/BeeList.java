package com.aof.mysticalbees;

import java.util.List;

/** Every bee Mystical Bees adds (Productive Bees configurable bees in the mysticalbees namespace). */
public final class BeeList {
    public static final List<String> BEES = List.of(
            "air", "earth", "fire", "dirt", "deepslate", "nature", "nether", "honey", "pig", "chicken", "cow", "sheep",
            "squid", "fish", "turtle", "rabbit", "nether_quartz", "spider", "mystical_flower", "steeleaf", "ironwood",
            "knightmetal", "fiery_ingot", "honeybloom", "stormbloom", "wardlace", "crownflower");
    public static final List<String> CULTIVARS = List.of("honeybloom", "stormbloom", "wardlace", "crownflower",
            "cinderbloom", "rimebloom", "mossbloom", "duskshade");
    private BeeList() {}
}
