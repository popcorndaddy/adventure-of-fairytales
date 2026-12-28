package com.aof.mysticalbees.still;

/**
 * The Nectar Still's tonics (phase 7a, approved 23 Dec): one honey bottle and one essence make three tonics in about
 * 20 seconds; gunpowder makes them splash. Pure rules, no Minecraft, so they are tested on their own.
 */
public final class TonicRules {
    public enum Tonic {
        GROWTH("growth", "mysticalagriculture:inferium_essence", 0x7CC243, true, 0),
        HIVE("hive", "mysticalagriculture:honeybloom_essence", 0xF5B02E, true, 0),
        CALM("calm", "mysticalbees:moon_pollen", 0xC9D6FF, true, 0),
        STORM("storm", "mysticalbees:storm_essence", 0x5FCBFF, false, 180),
        EMBER("ember", "mysticalbees:ember_essence", 0xE8642C, false, 180),
        FROST("frost", "mysticalbees:frost_essence", 0x9FE3F5, false, 180),
        VERDANT("verdant", "mysticalagriculture:mossbloom_essence", 0x5DA132, false, 60),
        ECHO("echo", "mysticalbees:echo_pollen", 0x2A6F78, false, 180),
        ANCIENT("ancient", "mysticalbees:ancient_wax", 0xD9A441, false, 300),
        MANA("mana", "irons_spellbooks:arcane_essence", 0x8F6BFF, false, 0),
        // rework batch 7 (owner, 27 Dec: "a potion with extra buffs"): the Grove and Wraith set bees' essences, and one for
        // each dragon from its Dragon Bee's essence, which keeps that dragon's breath off you for a minute
        GROVE("grove", "mysticalbees:verdant_essence", 0x8FCF55, false, 180),
        WRAITH("wraith", "mysticalbees:soul_essence", 0xA77BFF, false, 180),
        FIRE_DRAGON("fire_dragon", "mysticalbees:fire_dragon_essence", 0xFF6A2A, false, 60),
        ICE_DRAGON("ice_dragon", "mysticalbees:ice_dragon_essence", 0x9EDCFF, false, 60),
        LIGHTNING_DRAGON("lightning_dragon", "mysticalbees:lightning_dragon_essence", 0xB088EE, false, 60),
        DUNE_DRAGON("dune_dragon", "mysticalbees:dune_dragon_essence", 0xE8C070, false, 60),
        ASTRAL_DRAGON("astral_dragon", "mysticalbees:astral_dragon_essence", 0xC8B8FF, false, 60),
        THORN_DRAGON("thorn_dragon", "mysticalbees:thorn_dragon_essence", 0xA9C84C, false, 60),
        UMBRAL_DRAGON("umbral_dragon", "mysticalbees:umbral_dragon_essence", 0x8C7CC8, false, 60);

        public final String id, essence;
        public final int colour, seconds;
        /** Works on hives or crops, so it only does anything thrown. */
        public final boolean world;

        Tonic(String id, String essence, int colour, boolean world, int seconds) {
            this.id = id; this.essence = essence; this.colour = colour; this.world = world; this.seconds = seconds;
        }

        /** The dragon whose breath this tonic keeps off (fire, ice, ...), or null. */
        public String dragon() { return id.endsWith("_dragon") ? id.substring(0, id.length() - 7) : null; }

        public static Tonic byId(String id) {
            for (Tonic t : values()) if (t.id.equals(id)) return t;
            return null;
        }
    }

    public static final int HONEY_BOTTLE = 250, HONEY_PER_BREW = 250, HONEY_CAP = 1000;
    public static final int TONICS_PER_BREW = 3, BREW_TICKS = 400, STACK_CAP = 16;
    /** The Hive tonic lasts 6 minutes and doesn't stack (owner, 27 Dec: "lets make it 6 minutes and no stacking"). */
    public static final int HIVE_TICKS = 7200, CALM_TICKS = 12000;
    /** Shared Bloom (Mossbloom): who else it reaches, how often it tops them up, and for how long. */
    public static final int BLOOM_RADIUS = 8, BLOOM_EVERY = 40, BLOOM_TICKS = 60;
    /** Haunting (Wraith): how far hostile mobs glow, and how much longer Iron's summons stay. */
    public static final int HAUNT_RADIUS = 16;
    public static final double SUMMON_LONGER = 1.5;
    /** Kindling (Ember): how long a struck mob burns. Gale (Storm): the share of Paragliders stamina spent that comes back. */
    public static final int KINDLE_SECONDS = 4;
    public static final double GALE_REFUND = 0.5;
    /** Luck II from the Ancient tonic: the chance that a catch, from any rod, brings a second one up with it. */
    public static final double LUCKY_CATCH = 0.25;
    /** Echo Sense: a ping every 10 seconds that outlines caves within 16 blocks for 3 seconds. */
    public static final int ECHO_EVERY = 200, ECHO_RADIUS = 16, ECHO_SHOWN = 60;

    /** How much Paragliders stamina Gale gives back when {@code spent} was used this tick. */
    public static int galeRefund(int spent) { return spent <= 0 ? 0 : (int) Math.floor(spent * GALE_REFUND); }

    /** An Iron's summon timer of {@code ticks}, made longer by Haunting. */
    public static int hauntedSummon(int ticks) { return (int) Math.round(ticks * SUMMON_LONGER); }
    public static final int GROWTH_RADIUS = 2, SPLASH_RADIUS = 4, MANA = 200;

    public static Tonic byEssence(String itemId) {
        for (Tonic t : Tonic.values()) if (t.essence.equals(itemId)) return t;
        return null;
    }

    /** A batch starts once the last one is bottled, with a bottle's worth of honey and an essence in. */
    public static boolean canBrew(int honey, int essence, int waiting) { return honey >= HONEY_PER_BREW && essence > 0 && waiting == 0; }

    /** One more honey bottle fits. */
    public static boolean canTakeHoney(int honey) { return honey + HONEY_BOTTLE <= HONEY_CAP; }

    public static boolean splash(Tonic t, boolean gunpowder) { return t.world || gunpowder; }

    public static boolean usesGunpowder(Tonic t) { return !t.world; }

    public static int seconds(Tonic t) { return t.seconds; }

    /** A Hive tonic doubles how fast its bees finish: each time the hive counts time, its bees get the same again. */
    public static int hiveExtraTicks(int counted) { return counted; }

    /** A thrown player tonic's time on someone {@code distance} blocks away, falling off like a vanilla splash potion. */
    public static int splashTicks(int ticks, double distance) {
        double f = 1.0 - distance / SPLASH_RADIUS;
        return f <= 0 ? 0 : (int) Math.round(ticks * f);
    }

    private TonicRules() {}
}
