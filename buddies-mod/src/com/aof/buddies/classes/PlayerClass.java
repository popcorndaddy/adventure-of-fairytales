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
            "Second Wind", "Heal 6 hearts at once, regenerate for 6 seconds, and shake off poison and wither.", 90,
            "Wayfarer's Stride", "Speed II and Jump Boost II for 10 seconds.", 60,
            "Seasoned", "Both cooldowns are 15% shorter, and you gain 15% more experience.",
            "Second Wind heals 8 hearts.", "Second Wind also gives Resistance for 6 seconds; Wayfarer's Stride lasts 15 seconds and you take no fall damage during it.",
            "Earns rank from everything: kills, ores and harvests, a little at a time."),
    KNIGHT("knight", "Knight", "Sword and shield", "Hold the line, whatever comes through it.",
            "Trained to the blade since boyhood. Nobody is faster with a sword, and plate sits easy on a knight's shoulders.",
            0xD8B56A, "⚔", "Close combat|Taking hits",
            List.of("15% more sword damage", "10% faster sword attacks", "+2 armor"),
            List.of("Axes and heavy weapons swing 10% slower", "Bows and crossbows deal 10% less damage"),
            "Rally", "You and every ally within 12 blocks gain Resistance II and 6 golden hearts for 10 seconds, and you gain Strength.", 90,
            "Shield Charge", "Dash 6 blocks forward. Everything you hit is knocked back, staggered for 1.5 seconds and takes damage based on your weapon.", 20,
            "Bulwark", "Blocking a hit with your shield throws 25% of its damage back at the attacker.",
            "Rally lasts 14 seconds.", "Rally gives your allies Strength too; Shield Charge goes 8 blocks and recovers in 12 seconds.",
            "Earns rank from melee kills."),
    RANGER("ranger", "Ranger", "Bow and long road", "Never where they're looking.",
            "At home in the wild and deadly at range. Rangers travel light, draw fast and are gone before the arrow lands.",
            0x8FC07A, "➶", "Archery|Exploring",
            List.of("15% more bow and crossbow damage", "Draws a bow 20% faster", "5% faster on foot"),
            List.of("10% less melee damage", "-2 armor"),
            "Hunter's Mark", "Mark up to 10 enemies in front of you, up to 48 blocks away. They glow through walls and take 35% more damage from everyone for 30 seconds.", 45,
            "Volley", "Your next shot fires a fan of 5 arrows.", 30,
            "Eagle Eye", "Shots from 30 or more blocks away deal 30% more damage.",
            "Marked enemies take 50% more damage.", "Volley fires 7 arrows, and every enemy it hits is marked.",
            "Earns rank from kills with a bow or crossbow."),
    MAGE("mage", "Mage", "Spell and study", "Every book is a door.",
            "Starts with a deeper well of mana and a steadier hand for casting, in both Iron's Spells and Ars Nouveau. Bodies are an afterthought.",
            0xA983E6, "✦", "Spellcasting|Magic mods",
            List.of("+50 max mana (Iron's and Ars)", "10% stronger spells", "15% faster mana regeneration"),
            List.of("-2 hearts of max health", "10% less melee damage"),
            "Frost Nova", "Every hostile creature within 5 blocks takes 4 hearts of magic damage (more with spell power) and is frozen in ice for 2 seconds, then slowed.", 45,
            "Mana Surge", "Restore half your Iron's Spells mana, and your spells are 25% stronger for 8 seconds.", 90,
            "Spellthrift", "Iron's Spells cost 10% less mana.",
            "Frost Nova reaches 7 blocks and freezes for 3 seconds.", "Frost Nova and Mana Surge recover 30% faster.",
            "Earns rank from casting Iron's spells and from kills with spells."),
    FARMER("farmer", "Farmer", "Soil and season", "The land gives back what you give it.",
            "Everything grows a little better in a farmer's hands, from wheat to Mystical Agriculture's essence crops.",
            0xD7A14A, "✿", "Farming|Animals|Cooking",
            List.of("25% more crop harvests, Mystical Agriculture included", "Animals grow up 25% faster", "Food fills you 10% more"),
            List.of("10% less damage dealt"),
            "Bountiful Growth", "Every crop within 9 blocks grows three stages, and young animals nearby grow up on the spot.", 300,
            "Herder's Call", "Every grown animal within 8 blocks is ready to breed.", 300,
            "Green Thumb", "Extra harvests go from 25% to 50% of the time.",
            "Bountiful Growth reaches 12 blocks.", "Herder's Call reaches 16 blocks, and both abilities recover twice as fast.",
            "Earns rank from harvesting grown crops and breeding animals."),
    MINER("miner", "Miner", "Pick and lantern", "The best things are buried.",
            "Knows stone by its sound. Miners dig faster and find more in every vein, but they're out of practice with a fight.",
            0xD07A4E, "⛏", "Mining|Caving",
            List.of("15% faster mining", "10% chance of extra ore drops", "Sees in the dark deep underground"),
            List.of("10% slower attacks"),
            "Prospector's Sense", "Every ore within 16 blocks glows through the stone for 10 seconds.", 180,
            "Earthbreaker", "For 10 seconds you mine 3x3 at a time, with Haste II.", 120,
            "Deep Vein", "Extra ore drops go from 10% to 25% of the time.",
            "Prospector's Sense reaches 24 blocks.", "Earthbreaker lasts 15 seconds with Haste III.",
            "Earns rank from mining ore."),
    ROGUE("rogue", "Rogue", "Dagger and shadow", "A fair fight is a lost one.",
            "Quick feet and a quicker blade. Rogues strike hardest from behind and land far more critical hits, but can't take a beating.",
            0x6FA3C9, "☽", "Critical hits|Ambushes",
            List.of("25% more critical hit damage", "20% more damage from behind", "10% faster on foot"),
            List.of("-2 hearts of max health"),
            "Vanish", "Disappear for 8 seconds: nothing can target you and you move much faster. Your first hit out of it deals double damage.", 60,
            "Shadowstep", "Blink behind the creature you're looking at, up to 12 blocks away.", 15,
            "Backstabber", "Hits from behind go from 20% to 35% more damage.",
            "Vanish lasts 10 seconds.", "Shadowstep recovers in 8 seconds and hides you for 2 seconds.",
            "Earns rank from hits from behind and melee kills.");

    public final String id, title, role, motto, blurb, badge;
    public final int color;
    public final List<String> plays;   // what the path suits, shown as tags
    public final List<String> ups, downs;
    public final String ability, abilityText;   // the signature ability, used with the Path Ability key (rank I)
    public final int cooldown;                   // seconds
    public final String ability2, ability2Text;  // the second ability, sneak + the Path Ability key (rank II)
    public final int cooldown2;
    public final String mastery, masteryText;    // rank IV
    public final String rank3, rank5;            // what ranks III and V add
    public final String deeds;                   // how this path earns rank

    /** "5 min", "90s", "1m 30s" */
    public static String time(long sec) {
        if (sec < 60) return sec + "s";
        return sec % 60 == 0 ? (sec / 60) + " min" : (sec / 60) + "m " + (sec % 60) + "s";
    }
    public final String icon;          // the path's emblem item (aof_buddies:emblem_<id>): the list, the panel and the big one behind the player

    PlayerClass(String id, String title, String role, String motto, String blurb, int color, String badge, String plays,
                List<String> ups, List<String> downs, String ability, String abilityText, int cooldown,
                String ability2, String ability2Text, int cooldown2, String mastery, String masteryText, String rank3, String rank5, String deeds) {
        this.id = id; this.title = title; this.role = role; this.motto = motto; this.blurb = blurb; this.color = color; this.badge = badge;
        this.plays = List.of(plays.split("\\|")); this.ups = ups; this.downs = downs; this.icon = "aof_buddies:emblem_" + id;
        this.ability = ability; this.abilityText = abilityText; this.cooldown = cooldown;
        this.ability2 = ability2; this.ability2Text = ability2Text; this.cooldown2 = cooldown2;
        this.mastery = mastery; this.masteryText = masteryText; this.rank3 = rank3; this.rank5 = rank5; this.deeds = deeds;
    }

    public static PlayerClass byId(String id) {
        for (PlayerClass c : values()) if (c.id.equals(id)) return c;
        return null;
    }
}
