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

    /** Alex's Caves' amber block (Primordial Caves): mining one gives Ancient Amber this often, besides the block (batch 9). */
    public static final float PRIMORDIAL_AMBER = 0.06F;
    public static boolean primordialAmber(String namespace, String path) {
        return "alexscaves".equals(namespace) && "blocks/amber".equals(path);
    }

    /** A brush knocks Ancient Amber loose, beside its find, when the roll is under the config chance. */
    public static boolean amberRoll(float roll, float chance) {
        return roll < chance;
    }

    /** Structure mods whose chests can hold Field Notes: YUNG's, When Dungeons Arise, Dungeons and Taverns. */
    static final Set<String> NOTE_MODS = Set.of("betterdungeons", "betterdeserttemples", "betterjungletemples", "betterstrongholds",
            "bettermineshafts", "betterwitchhuts", "betterfortresses", "betteroceanmonuments", "dungeons_arise", "nova_structures");

    public static boolean notesTable(String namespace, String path) {
        return NOTE_MODS.contains(namespace) && path.contains("chest");
    }

    /** Batch 8: vanilla chests where a beekeeper's leftovers can turn up, besides the structure mods' chests above. */
    static final Set<String> BEE_LOOT_TABLES = Set.of("minecraft:chests/simple_dungeon", "minecraft:chests/abandoned_mineshaft");
    public static boolean beeLootTable(String namespace, String path) {
        return BEE_LOOT_TABLES.contains(namespace + ":" + path);
    }
    /** How often each leftover is in such a chest, each rolled on its own. */
    public static final float CAGED_BEE = 0.05F, AMBER = 0.08F, WAXWORMS = 0.12F, VEIL = 0.03F, SCROLL = 0.05F;

    private AncientRules() {}
}
