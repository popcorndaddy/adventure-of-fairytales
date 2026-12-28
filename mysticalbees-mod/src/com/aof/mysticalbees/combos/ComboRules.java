package com.aof.mysticalbees.combos;

import com.aof.mysticalbees.species.Relations;

import java.util.List;

/**
 * Batch 3's rare combinations (spec "Rare combinations", owner 22 Dec: "YES this is the kind of content im talking
 * about!"). No Minecraft classes, so every rule is tested in plain Java (tools/bench/javatest/run_combos.sh); the
 * produce mixin, the Mister, the storm field and the Ectoplasm and Charged Pollen uses ask these rules.
 *
 * <ul>
 * <li><b>Steam garden:</b> a hot bee (Cinder, Ember) or a cold bee (Rime, Frost) whose hive shares a steaming pot (a
 *     water cauldron on a lit campfire within 5 of both hives) with the other kind's hive brings back Mist Pollen.</li>
 * <li><b>Mister:</b> keeps every crop in a 5 by 5 patch around it (one layer up and down) Thriving while it has Mist
 *     Pollen; one pollen lasts 5 minutes.</li>
 * <li><b>Storm-fed field:</b> in a thunderstorm, each Thriving crop within 8 of a working Thunder hive grows one stage
 *     every minute, hybrid seeds turn up three times as often there, and each minute a harmless bolt has a 1 in 4
 *     chance to strike one of those crops and leave Charged Pollen. Charged Pollen used on a Mystical Agriculture
 *     Growth Accelerator makes it work twice as fast for one in-game day.</li>
 * <li><b>Moonlit graveyard:</b> a Grave or Moon Bee whose hive has the other kind's hive within 8 brings back Ghost
 *     Comb at night, more often on full-moon nights (rework batch 3). Ectoplasm (from Ghost Comb) adds a soul to a Soul Jar that already holds souls.</li>
 * <li><b>Silent grove:</b> an Echo or Moon Bee whose hive has the other kind's hive within 8 and no other hive within 8
 *     brings back Hush Comb. Other hives may sit within 8 if they are muffled with wool or carpet (rework batch 3).</li>
 * </ul>
 */
public final class ComboRules {
    // ---------------------------------------------------------------- steam garden and the Mister
    /** The chance a steam garden trip brings back Mist Pollen. */
    public static final double MIST_CHANCE = 0.2;
    /** The Mister reaches this far each way (a 5 by 5 patch), and one layer up and down. */
    public static final int MISTER_REACH = 2;
    /** How long one Mist Pollen keeps the Mister going (5 minutes). */
    public static final int MISTER_TICKS_PER_POLLEN = 6000;
    /** How much Mist Pollen the Mister holds. */
    public static final int MISTER_CAP = 64;

    static boolean hot(String s) { return s.equals("cinder_bee") || s.equals("ember_bee"); }
    static boolean cold(String s) { return s.equals("rime_bee") || s.equals("frost_bee"); }

    /** Does this bee's hive share a steaming pot with a hive of the other kind? (Neighbour.steamPotBetween) */
    public static boolean steamGarden(String species, List<Relations.Neighbour> hives) {
        if (!hot(species) && !cold(species)) return false;
        for (Relations.Neighbour n : hives) {
            if (!n.steamPotBetween() || n.distance() > Relations.CROWD_RANGE) continue;
            for (String other : n.species()) if (hot(species) ? cold(other) : hot(other)) return true;
        }
        return false;
    }

    /** Is the crop at this offset from the Mister in its patch? */
    public static boolean misterCovers(int dx, int dy, int dz) {
        return Math.abs(dx) <= MISTER_REACH && Math.abs(dz) <= MISTER_REACH && Math.abs(dy) <= 1;
    }

    /** How many Mist Pollen the Mister has used after it has run {@code ticksRun} ticks on one load. */
    public static int pollenUsed(long ticksRun) {
        return ticksRun <= 0 ? 0 : (int) ((ticksRun - 1) / MISTER_TICKS_PER_POLLEN) + 1;
    }

    // ---------------------------------------------------------------- storm-fed field
    /** Crops within this many blocks of a working Thunder hive are in the storm field. */
    public static final int STORM_RANGE = 8;
    /** A storm pass comes once a minute while it thunders. */
    public static final int STORM_PASS_EVERY = 1200;
    /** Each pass, one in this many strikes a crop with a harmless bolt that leaves Charged Pollen. */
    public static final int BOLT_ONE_IN = 4;
    /** Charged Pollen makes a Growth Accelerator work twice as fast for this long (one in-game day). */
    public static final int CHARGED_TICKS = 24000;

    /** A storm pass comes once a minute, only while it thunders. */
    public static boolean stormPass(boolean thundering, long gameTime) {
        return thundering && gameTime % STORM_PASS_EVERY == 0;
    }

    /** A crop this far from a working Thunder hive is in its storm field (only Thriving crops grow in it). */
    public static boolean inStormField(double distanceToThunderHive) {
        return distanceToThunderHive <= STORM_RANGE;
    }

    /** Is a charged Growth Accelerator still charged? */
    public static boolean charged(long chargedUntil, long now) {
        return now < chargedUntil;
    }

    /** Charged Pollen on an already charged accelerator starts the day over; it doesn't stack past one day. */
    public static long chargeUntil(long now) {
        return now + CHARGED_TICKS;
    }

    /** Growth Accelerators in Mystical Agriculture 1.20.1 and how far up each reaches (checked in its source). */
    public static int acceleratorReach(String id) {
        return switch (id) {
            case "mysticalagriculture:inferium_growth_accelerator" -> 12;
            case "mysticalagriculture:prudentium_growth_accelerator" -> 24;
            case "mysticalagriculture:tertium_growth_accelerator" -> 36;
            case "mysticalagriculture:imperium_growth_accelerator" -> 48;
            case "mysticalagriculture:supremium_growth_accelerator" -> 60;
            default -> 0;
        };
    }

    // ---------------------------------------------------------------- moonlit graveyard and Ectoplasm
    /** The chance a moonlit graveyard trip brings back Ghost Comb: on a full moon, and on any other night. */
    public static final double GHOST_CHANCE = 0.25, GHOST_CHANCE_DARK = 0.08;

    public static double ghostChance(int moonPhase) { return moonPhase == 0 ? GHOST_CHANCE : GHOST_CHANCE_DARK; }
    /** Souls one Ectoplasm adds to a Soul Jar. */
    public static final double ECTOPLASM_SOULS = 1;

    /** Any night (the moon phase only changes the chance, ghostChance). */
    public static boolean ghostComb(String species, List<Relations.Neighbour> hives, int moonPhase, boolean night) {
        if (!night) return false;
        String partner = species.equals("grave_bee") ? "moon_bee" : species.equals("moon_bee") ? "grave_bee" : null;
        if (partner == null) return false;
        for (Relations.Neighbour n : hives) if (n.distance() <= Relations.CROWD_RANGE && n.species().contains(partner)) return true;
        return false;
    }

    /**
     * Souls one Ectoplasm adds to a jar holding {@code souls} of a type that needs {@code requirement}: one, never past
     * the cap, and none to an empty jar (the jar's type comes from the mob, not the Ectoplasm).
     */
    public static double ectoplasmAdds(boolean jarHasType, double souls, double requirement) {
        if (!jarHasType) return 0;
        return Math.max(0, Math.min(ECTOPLASM_SOULS, requirement - souls));
    }

    // ---------------------------------------------------------------- silent grove
    /** The chance a silent grove trip brings back Hush Comb. */
    public static final double HUSH_CHANCE = 0.2;

    /** Exactly one other unmuffled hive within 8, and it is the partner's (Echo with Moon). */
    public static boolean hushComb(String species, List<Relations.Neighbour> hives) {
        String partner = species.equals("echo_bee") ? "moon_bee" : species.equals("moon_bee") ? "echo_bee" : null;
        if (partner == null) return false;
        Relations.Neighbour only = null;
        for (Relations.Neighbour n : hives) {
            if (n.distance() > Relations.CROWD_RANGE) continue;
            if (n.muffled() && !n.species().contains(partner)) continue;   // a muffled hive keeps the grove silent
            if (only != null) return false;
            only = n;
        }
        return only != null && only.species().contains(partner);
    }

    private ComboRules() {}
}
