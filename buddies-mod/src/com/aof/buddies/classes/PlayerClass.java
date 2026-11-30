package com.aof.buddies.classes;

import java.util.List;

/**
 * The paths a player can walk. Everything a player sees about a class (text, colors, stat bars, gear for the
 * preview) lives here; what each one actually does is in ClassEffects.
 */
public enum PlayerClass {
    HUMAN("human", "Human", "The road as it is", "No crown, no calling. Just you.",
            "For players who want the world exactly as it was made. You can still learn every weapon, spell and trade the long way.",
            0xC9BFA8, "◆", new int[]{3, 3, 3, 3, 3}, List.of(), List.of(),
            "minecraft:player_head", null, null, null, null, -1, null),
    KNIGHT("knight", "Knight", "Sword and shield", "Hold the line, whatever comes through it.",
            "Trained to the blade since boyhood. Nobody is faster with a sword, and plate sits easy on a knight's shoulders.",
            0xD8B56A, "⚔", new int[]{5, 2, 1, 4, 2},
            List.of("15% more sword damage", "10% faster sword attacks", "+2 armor"),
            List.of("Axes and heavy weapons swing 10% slower", "Bows and crossbows deal 10% less damage"),
            "minecraft:iron_sword", "minecraft:iron_helmet", "minecraft:iron_chestplate", "minecraft:iron_leggings", "minecraft:iron_boots", -1, "minecraft:shield"),
    RANGER("ranger", "Ranger", "Bow and long road", "Never where they're looking.",
            "At home in the wild and deadly at range. Rangers travel light, draw fast and are gone before the arrow lands.",
            0x8FC07A, "➶", new int[]{2, 5, 1, 3, 3},
            List.of("15% more bow and crossbow damage", "Draws a bow 20% faster", "5% faster on foot"),
            List.of("10% less melee damage", "-2 armor"),
            "minecraft:bow", "minecraft:leather_helmet", "minecraft:leather_chestplate", "minecraft:leather_leggings", "minecraft:leather_boots", 0x4F7A3F, null),
    MAGE("mage", "Mage", "Spell and study", "Every book is a door.",
            "Starts with a deeper well of mana and a steadier hand for casting, in both Iron's Spells and Ars Nouveau. Bodies are an afterthought.",
            0xA983E6, "✦", new int[]{1, 2, 5, 2, 2},
            List.of("+50 max mana (Iron's and Ars)", "10% stronger spells", "15% faster mana regeneration"),
            List.of("-2 hearts of max health", "10% less melee damage"),
            "minecraft:enchanted_book", "minecraft:leather_helmet", "minecraft:leather_chestplate", "minecraft:leather_leggings", "minecraft:leather_boots", 0x5B3A92, "minecraft:book"),
    FARMER("farmer", "Farmer", "Soil and season", "The land gives back what you give it.",
            "Everything grows a little better in a farmer's hands, from wheat to Mystical Agriculture's essence crops.",
            0xD7A14A, "✿", new int[]{2, 2, 1, 3, 5},
            List.of("25% more crop harvests, Mystical Agriculture included", "Animals grow up 25% faster", "Food fills you 10% more"),
            List.of("10% less damage dealt"),
            "minecraft:wheat", "minecraft:leather_helmet", "minecraft:leather_chestplate", "minecraft:leather_leggings", null, 0xB99A6A, "minecraft:iron_hoe"),
    MINER("miner", "Miner", "Pick and lantern", "The best things are buried.",
            "Knows stone by its sound. Miners dig faster and find more in every vein, but they're out of practice with a fight.",
            0xD07A4E, "⛏", new int[]{3, 2, 1, 4, 4},
            List.of("15% faster mining", "10% chance of extra ore drops", "Sees in the dark deep underground"),
            List.of("10% slower attacks"),
            "minecraft:iron_pickaxe", "minecraft:golden_helmet", "minecraft:chainmail_chestplate", "minecraft:leather_leggings", "minecraft:leather_boots", 0x4A3F36, "minecraft:lantern"),
    ROGUE("rogue", "Rogue", "Dagger and shadow", "A fair fight is a lost one.",
            "Quick feet and a quicker blade. Rogues strike hardest from behind and land far more critical hits, but can't take a beating.",
            0x6FA3C9, "☽", new int[]{4, 3, 2, 2, 2},
            List.of("25% more critical hit damage", "20% more damage from behind", "10% faster on foot"),
            List.of("-2 hearts of max health"),
            "minecraft:iron_sword", "minecraft:leather_helmet", "minecraft:leather_chestplate", "minecraft:leather_leggings", "minecraft:leather_boots", 0x262C38, null);

    public final String id, title, role, motto, blurb, badge;
    public final int color;
    public final int[] stats;      // melee, ranged, magic, grit, gather: 1-5
    public final List<String> ups, downs;
    public final String icon, head, chest, legs, feet, offhand;
    public final int dye;          // leather colour for the preview gear, -1 for none

    PlayerClass(String id, String title, String role, String motto, String blurb, int color, String badge, int[] stats,
                List<String> ups, List<String> downs, String icon, String head, String chest, String legs, String feet, int dye, String offhand) {
        this.id = id; this.title = title; this.role = role; this.motto = motto; this.blurb = blurb; this.color = color; this.badge = badge;
        this.stats = stats; this.ups = ups; this.downs = downs; this.icon = icon;
        this.head = head; this.chest = chest; this.legs = legs; this.feet = feet; this.dye = dye; this.offhand = offhand;
    }

    public static PlayerClass byId(String id) {
        for (PlayerClass c : values()) if (c.id.equals(id)) return c;
        return null;
    }
}
