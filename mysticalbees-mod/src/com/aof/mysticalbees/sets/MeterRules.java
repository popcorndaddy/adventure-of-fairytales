package com.aof.mysticalbees.sets;

/** Charge (Stormforged) and Souls (Soulforged): how they fill and spend. Pure, tested on its own. */
public final class MeterRules {
    public static final int CHARGE_MAX = 100, SOULS_MAX = 20;
    /** A thunderstorm or a lightning strike fills Charge at once. */
    public static final int THUNDER = CHARGE_MAX;

    public enum Source { HIT, HAMMER_HIT, BLOCK }
    public enum SoulSource { KILL, SCYTHE_KILL, BLOCK }

    /** Charge for one event; rain doubles it. */
    public static int chargeGain(Source s, boolean raining) {
        int base = switch (s) { case HIT -> 5; case HAMMER_HIT -> 8; case BLOCK -> 5; };
        return raining ? base * 2 : base;
    }

    public static int soulGain(SoulSource s) {
        return switch (s) { case KILL -> 1; case SCYTHE_KILL -> 2; case BLOCK -> 1; };
    }

    public static int add(int now, int gain, int max) { return Math.max(0, Math.min(max, now + gain)); }

    public static boolean canSpend(int now, int cost) { return now >= cost; }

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
