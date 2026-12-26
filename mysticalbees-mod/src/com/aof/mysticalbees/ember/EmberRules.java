package com.aof.mysticalbees.ember;

/** Emberforged numbers and checks: how Heat fills and cools, Flashpoint, and the weapons' costs. Pure, tested on its own. */
public final class EmberRules {
    public static final int HEAT_MAX = 100;

    /** Heat from one fight event. */
    public enum HeatSource { HIT_BURNING, IGNITE, BLOCK }

    public static int heatGain(HeatSource s) {
        return switch (s) { case HIT_BURNING -> 6; case IGNITE -> 4; case BLOCK -> 5; };
    }

    /** Where the player stands, checked once a second. */
    public enum Surroundings { NONE, NEAR_FIRE, IN_FIRE }

    /** Heat a second from the surroundings: standing in fire or lava, or within 2 blocks of a lit campfire, fire, lava or magma. */
    public static int surroundingsHeat(Surroundings s) {
        return switch (s) { case NONE -> 0; case NEAR_FIRE -> 1; case IN_FIRE -> 3; };
    }

    /** Ticks after the last hit given or taken before Heat starts to cool. */
    public static final int COMBAT_TICKS = 100;       // 5 seconds
    public static final int COOL_PER_SECOND = 1;

    public static boolean inCombat(long now, long lastFight) { return lastFight >= 0 && now - lastFight < COMBAT_TICKS; }

    /** Heat after one second: the surroundings add to it, and out of a fight it cools by 1 (warm surroundings stop the cooling). */
    public static int secondTick(int heat, boolean inCombat, Surroundings s) {
        int warm = surroundingsHeat(s);
        if (warm > 0) return add(heat, warm);
        return inCombat ? heat : add(heat, -COOL_PER_SECOND);
    }

    public static int add(int now, int gain) { return Math.max(0, Math.min(HEAT_MAX, now + gain)); }

    /** Flashpoint: a full bar makes the next melee hit erupt in a ring of fire, then empties the bar. */
    public static final float FLASH_DAMAGE = 6f;
    public static final double FLASH_RADIUS = 3;
    public static final int FLASH_FIRE_SECONDS = 5;
    public static boolean flashpoint(int heat, boolean melee) { return melee && heat >= HEAT_MAX; }

    /** Seconds a weapon hit or the Smoulder set sets a mob alight for. */
    public static final int AXE_FIRE_SECONDS = 4, SMOULDER_FIRE_SECONDS = 4, SHIELD_FIRE_SECONDS = 4;

    /** Ember Greataxe: hold right-click to wind up, let go to spin all the way round (owner, 26 Dec). */
    public static final int SPIN_COST = 30, SPIN_COOLDOWN_TICKS = 30, SPIN_FIRE_SECONDS = 5;
    public static final double SPIN_REACH = 3.5;
    public static final float SPIN_DAMAGE = 10f;
    public static boolean spinAllowed(int heat) { return heat >= SPIN_COST; }
    /** A mob at this flat offset (dx, dz) from the player is caught by the spin: anywhere around, within reach. */
    public static boolean inSpin(double dx, double dz) { return dx * dx + dz * dz <= SPIN_REACH * SPIN_REACH; }

    /** Brazier Staff: a slow ember that bursts into a patch of fire where it lands. */
    public static final int STAFF_COOLDOWN_TICKS = 30, PATCH_TICKS = 60, PATCH_FIRE_SECONDS = 4;
    public static final double PATCH_RADIUS = 2;
    public static final float EMBER_SPEED = 0.6f, EMBER_DAMAGE = 5f, PATCH_DAMAGE = 2f;

    /** Firebombs: burning honey that sets mobs alight and slows them. */
    public static final double BOMB_RADIUS = 2.5;
    public static final float BOMB_DAMAGE = 4f;
    public static final int BOMB_FIRE_SECONDS = 5, BOMB_SLOW_TICKS = 80, BOMB_SLOW_LEVEL = 1;   // Slowness II for 4 seconds

    /** Tinkers' Searing: extra damage a level against a burning target. */
    public static final float SEARING_PER_LEVEL = 2f;
    public static float searing(int level, boolean burning) { return burning ? SEARING_PER_LEVEL * Math.max(0, level) : 0; }

    private EmberRules() {}
}
