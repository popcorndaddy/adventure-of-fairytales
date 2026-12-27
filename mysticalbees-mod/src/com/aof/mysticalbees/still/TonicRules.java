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
        ANCIENT("ancient", "mysticalbees:ancient_nectar", 0xD9A441, false, 300),
        MANA("mana", "irons_spellbooks:arcane_essence", 0x8F6BFF, false, 0);

        public final String id, essence;
        public final int colour, seconds;
        /** Works on hives or crops, so it only does anything thrown. */
        public final boolean world;

        Tonic(String id, String essence, int colour, boolean world, int seconds) {
            this.id = id; this.essence = essence; this.colour = colour; this.world = world; this.seconds = seconds;
        }

        public static Tonic byId(String id) {
            for (Tonic t : values()) if (t.id.equals(id)) return t;
            return null;
        }
    }

    public static final int HONEY_BOTTLE = 250, HONEY_PER_BREW = 250, HONEY_CAP = 1000;
    public static final int TONICS_PER_BREW = 3, BREW_TICKS = 400, STACK_CAP = 16;
    public static final int HIVE_TICKS = 12000, CALM_TICKS = 12000;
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
