package com.aof.mysticalbees.verdant;

/** Verdantforged numbers and checks: Bloom, Rooted, Verdant Grace and the weapons. Pure, tested on its own. */
public final class VerdantRules {
    public static final int BLOOM_MAX = 100;

    public enum BloomSource { HIT, KILL, BLOCK }

    /** Bloom from one fight event; a melee hit gives 2 more under open sky or near flowers (the bible: fighting outdoors). */
    public static int bloomGain(BloomSource s, boolean outdoors) {
        return switch (s) { case HIT -> 3 + (outdoors ? 2 : 0); case KILL -> 8; case BLOCK -> 5; };
    }

    public static int add(int now, int gain) { return Math.max(0, Math.min(BLOOM_MAX, now + gain)); }

    public static final int COMBAT_TICKS = 100;
    public static boolean inCombat(long now, long lastFight) { return lastFight >= 0 && now - lastFight < COMBAT_TICKS; }

    /** Bloom after one second: among flowers it grows by 1; otherwise it fades by 1 out of a fight. */
    public static int secondTick(int bloom, boolean inCombat, boolean amongFlowers) {
        if (amongFlowers) return add(bloom, 1);
        return inCombat ? bloom : add(bloom, -1);
    }

    // ---- Rooted (on mobs) ----
    /** Owner, 26 Dec: rooted "should last 2 seconds at least". */
    public static final int ROOT_TICKS = 40;
    /** After roots let go, the same mob can't be rooted again for 3 seconds. */
    public static final int REROOT_GRACE_TICKS = 60;
    public static final int BOSS_SLOW_LEVEL = 1;
    /** {@code rootedUntil}: when the mob's last roots let go (-1 never). */
    public static boolean canRoot(long now, long rootedUntil) { return rootedUntil < 0 || now >= rootedUntil + REROOT_GRACE_TICKS; }

    // ---- Verdant Grace (full set) ----
    public static final int GRACE_EVERY_SECONDS = 4, GRACE_REGEN_TICKS = 100;
    public static final double GRACE_RADIUS = 6, GROW_RADIUS = 4;
    /** Each crop near the wearer has this chance of an extra growth tick per pulse: about four times as fast as normal. */
    public static final double GROW_CHANCE = 0.25;
    public static boolean gracePulse(long secondsWorn) { return secondsWorn % GRACE_EVERY_SECONDS == 0; }

    // ---- Thornfang Daggers ----
    public static final int ROOT_EVERY_HITS = 4;
    /** Counts the daggers' hits; true on every fourth, which roots the target. */
    public static boolean daggerRoots(int hitNumber) { return hitNumber > 0 && hitNumber % ROOT_EVERY_HITS == 0; }
    public static final int LUNGE_COST = 30, LUNGE_TICKS = 6, LUNGE_COOLDOWN_TICKS = 20;
    public static final double LUNGE_SPEED = 1.6, LUNGE_HIT_RADIUS = 1.6;
    public static final float LUNGE_DAMAGE = 6f;
    public static boolean lungeAllowed(int bloom) { return bloom >= LUNGE_COST; }
    /** The daggers reach 1 block less than anything else. */
    public static final double DAGGER_REACH = -1.0;

    // ---- Rootwood Staff ----
    public static final int GROVE_COST = 40, GROVE_TICKS = 160, STAFF_COOLDOWN_TICKS = 40;
    public static final double GROVE_RADIUS = 4, GROVE_REACH = 10;
    public static boolean groveAllowed(int bloom) { return bloom >= GROVE_COST; }

    // ---- Verdant Sickle ----
    public static final double SICKLE_ROOT_CHANCE = 1.0 / 3;
    /** The sickle's patch: the clicked crop and the 8 around it. */
    public static final int SICKLE_RADIUS = 1;

    // ---- Bramble Ward ----
    public static final float WARD_HEAL = 8f;
    public static boolean wardHeals(int bloom) { return bloom >= BLOOM_MAX; }

    /** Tinkers' Entangling: chance a level to root on a melee hit. */
    public static final double ENTANGLE_PER_LEVEL = 0.15;
    public static double entangleChance(int level) { return ENTANGLE_PER_LEVEL * Math.max(0, Math.min(2, level)); }

    private VerdantRules() {}
}
