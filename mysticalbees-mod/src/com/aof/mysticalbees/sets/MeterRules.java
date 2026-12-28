package com.aof.mysticalbees.sets;

/** Charge (Stormforged) and Souls (Soulforged): how they fill from kills and spend. Pure, tested on its own. */
public final class MeterRules {
    public static final int CHARGE_MAX = 100, SOULS_MAX = 20;
    public static int add(int now, int gain, int max) { return Math.max(0, Math.min(max, now + gain)); }

    public static boolean canSpend(int now, int cost) { return now >= cost; }

    /** Owner, 27 Dec: every gauge fills from kills alone, 10 kills from empty to full; it never drains and is kept on death. */
    public static final int KILLS_TO_FILL = 10;
    /** A kill in the set's own place (rain, the Nether, snow, daylight outdoors, night) gives half as much again. */
    public static final double PLACE_BONUS = 1.5;
    /** Each armour piece with a dragon upgrade of the set's own dragon adds 15% to every kill (owner, 27 Dec: "make it 15%"). */
    public static final double DRAGON_BONUS_PER_PIECE = 0.15;

    /** How much one kill adds to a gauge that holds max. */
    public static int killGain(int max, boolean inPlace, int dragonPieces) {
        double g = (double) max / KILLS_TO_FILL * (inPlace ? PLACE_BONUS : 1) * (1 + DRAGON_BONUS_PER_PIECE * Math.max(0, Math.min(4, dragonPieces)));
        return (int) Math.ceil(g - 1e-9);
    }

    private MeterRules() {}

    /** Meter places: a hotbar slot 0-8, the offhand slot, or none. */
    public static final int OFFHAND = 9, NO_SLOT = -1;

    /** The meter runs up the side of the set weapon's slot (owner, 24 Dec): the held one, else the first on the hotbar, else the offhand. */
    public static int meterSlot(int selected, boolean[] hotbarWeapon, boolean offhandWeapon) {
        if (selected >= 0 && selected < hotbarWeapon.length && hotbarWeapon[selected]) return selected;
        for (int i = 0; i < hotbarWeapon.length; i++) if (hotbarWeapon[i]) return i;
        return offhandWeapon ? OFFHAND : NO_SLOT;
    }
}
