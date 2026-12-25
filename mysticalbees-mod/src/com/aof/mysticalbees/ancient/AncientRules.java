package com.aof.mysticalbees.ancient;

import java.util.Set;

/** Where Ancient Amber and Field Notes turn up (phase 6). Pure, tested on its own. */
public final class AncientRules {
    /** Brushing tables (suspicious sand and gravel) that can give Ancient Amber: vanilla desert and trail ruins, and
     *  Better Archeology's land digs (ids checked in its source, 23 Dec). */
    static final Set<String> AMBER_TABLES = Set.of(
            "minecraft:archaeology/desert_pyramid", "minecraft:archaeology/desert_well",
            "minecraft:archaeology/trail_ruins_common", "minecraft:archaeology/trail_ruins_rare",
            "betterarcheology:archeology/desert_sand", "betterarcheology:archeology/mesa_red_sand",
            "betterarcheology:archeology/plains_gravel", "betterarcheology:archeology/taiga_dirt");

    public static boolean amberTable(String namespace, String path) {
        return AMBER_TABLES.contains(namespace + ":" + path);
    }

    /** Amber replaces what a brush would have found when the roll is under the config chance. */
    public static boolean amberRoll(float roll, float chance) {
        return roll < chance;
    }

    /** Structure mods whose chests can hold Field Notes: YUNG's, When Dungeons Arise, Dungeons and Taverns. */
    static final Set<String> NOTE_MODS = Set.of("betterdungeons", "betterdeserttemples", "betterjungletemples", "betterstrongholds",
            "bettermineshafts", "betterwitchhuts", "betterfortresses", "betteroceanmonuments", "dungeons_arise", "nova_structures");

    public static boolean notesTable(String namespace, String path) {
        return NOTE_MODS.contains(namespace) && path.contains("chest");
    }

    private AncientRules() {}
}
