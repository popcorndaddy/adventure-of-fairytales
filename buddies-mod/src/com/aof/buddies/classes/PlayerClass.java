package com.aof.buddies.classes;

import java.util.List;

/**
 * The paths a player can walk. Everything a player sees about a class (text, colors, stat bars, gear for the
 * preview) lives here; what each one actually does is in ClassEffects.
 */
public enum PlayerClass {
    HUMAN("human", "Human", "The road as it is", "No crown, no calling. Just you.",
            "For players who want the world exactly as it was made. You can still learn every weapon, spell and trade the long way.",
            0xC9BFA8, "◆", "Any style|No trade-offs", List.of(), List.of(),
            "Second Wind", "Catch your breath mid-fight: heal 3 hearts at once, then regenerate for 5 seconds.", 300),
    KNIGHT("knight", "Knight", "Sword and shield", "Hold the line, whatever comes through it.",
            "Trained to the blade since boyhood. Nobody is faster with a sword, and plate sits easy on a knight's shoulders.",
            0xD8B56A, "⚔", "Close combat|Taking hits",
            List.of("15% more sword damage", "10% faster sword attacks", "+2 armor"),
            List.of("Axes and heavy weapons swing 10% slower", "Bows and crossbows deal 10% less damage"),
            "Rally", "You and every ally within 10 blocks gain Resistance and 4 golden absorption hearts for 10 seconds.", 360),
    RANGER("ranger", "Ranger", "Bow and long road", "Never where they're looking.",
            "At home in the wild and deadly at range. Rangers travel light, draw fast and are gone before the arrow lands.",
            0x8FC07A, "➶", "Archery|Exploring",
            List.of("15% more bow and crossbow damage", "Draws a bow 20% faster", "5% faster on foot"),
            List.of("10% less melee damage", "-2 armor"),
            "Hunter's Mark", "Mark the creature you are looking at, up to 48 blocks away. It glows through walls and takes 25% more damage for 15 seconds.", 180),
    MAGE("mage", "Mage", "Spell and study", "Every book is a door.",
            "Starts with a deeper well of mana and a steadier hand for casting, in both Iron's Spells and Ars Nouveau. Bodies are an afterthought.",
            0xA983E6, "✦", "Spellcasting|Magic mods",
            List.of("+50 max mana (Iron's and Ars)", "10% stronger spells", "15% faster mana regeneration"),
            List.of("-2 hearts of max health", "10% less melee damage"),
            "Frost Nova", "A burst of frost: every hostile creature within 5 blocks takes 2 hearts of magic damage and is frozen solid in ice for 2 seconds, then slowed for 2 more.", 240),
    FARMER("farmer", "Farmer", "Soil and season", "The land gives back what you give it.",
            "Everything grows a little better in a farmer's hands, from wheat to Mystical Agriculture's essence crops.",
            0xD7A14A, "✿", "Farming|Animals|Cooking",
            List.of("25% more crop harvests, Mystical Agriculture included", "Animals grow up 25% faster", "Food fills you 10% more"),
            List.of("10% less damage dealt"),
            "Bountiful Growth", "Every crop within 7 blocks grows two stages, and young animals nearby grow up on the spot.", 600),
    MINER("miner", "Miner", "Pick and lantern", "The best things are buried.",
            "Knows stone by its sound. Miners dig faster and find more in every vein, but they're out of practice with a fight.",
            0xD07A4E, "⛏", "Mining|Caving",
            List.of("15% faster mining", "10% chance of extra ore drops", "Sees in the dark deep underground"),
            List.of("10% slower attacks"),
            "Prospector's Sense", "Every ore within 11 blocks glows through the stone for 8 seconds.", 300),
    ROGUE("rogue", "Rogue", "Dagger and shadow", "A fair fight is a lost one.",
            "Quick feet and a quicker blade. Rogues strike hardest from behind and land far more critical hits, but can't take a beating.",
            0x6FA3C9, "☽", "Critical hits|Ambushes",
            List.of("25% more critical hit damage", "20% more damage from behind", "10% faster on foot"),
            List.of("-2 hearts of max health"),
            "Vanish", "Disappear in a puff of smoke for 6 seconds: nothing can target you and you move much faster. Attacking ends it early.", 240);

    public final String id, title, role, motto, blurb, badge;
    public final int color;
    public final List<String> plays;   // what the path suits, shown as tags
    public final List<String> ups, downs;
    public final String ability, abilityText;   // the signature ability, used with the Path Ability key
    public final int cooldown;                   // seconds

    /** "5 min", "90s", "1m 30s" */
    public static String time(long sec) {
        if (sec < 60) return sec + "s";
        return sec % 60 == 0 ? (sec / 60) + " min" : (sec / 60) + "m " + (sec % 60) + "s";
    }
    public final String icon;          // the path's emblem item (aof_buddies:emblem_<id>): the list, the panel and the big one behind the player

    PlayerClass(String id, String title, String role, String motto, String blurb, int color, String badge, String plays,
                List<String> ups, List<String> downs, String ability, String abilityText, int cooldown) {
        this.id = id; this.title = title; this.role = role; this.motto = motto; this.blurb = blurb; this.color = color; this.badge = badge;
        this.plays = List.of(plays.split("\\|")); this.ups = ups; this.downs = downs; this.icon = "aof_buddies:emblem_" + id;
        this.ability = ability; this.abilityText = abilityText; this.cooldown = cooldown;
    }

    public static PlayerClass byId(String id) {
        for (PlayerClass c : values()) if (c.id.equals(id)) return c;
        return null;
    }
}
