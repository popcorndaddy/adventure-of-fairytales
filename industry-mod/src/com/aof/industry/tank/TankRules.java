package com.aof.industry.tank;

/**
 * The tanks' numbers, pure Java so they can be tested (Ch 14, owner approved 23 Dec). Experience is 20 mB a point. Taking it out by
 * hand gives you what you need for your next level each time (hold right-click to keep going); a glass bottle takes 8 points for a
 * Bottle o' Enchanting, and a Bottle o' Enchanting puts 8 back.
 */
public final class TankRules {
    private TankRules() {}
    public static final int MB_PER_POINT = 20, BOTTLE_POINTS = 8;
    /** Vanilla's points to go from the start of {@code level} to the next. */
    public static int pointsForLevel(int level) { return level >= 30 ? 112 + (level - 30) * 9 : level >= 15 ? 37 + (level - 15) * 5 : 7 + level * 2; }
    /** Points to take for a player at {@code level} with {@code progress} (0 to 1) of the way to the next: what finishes the level. */
    public static int toNextLevel(int level, float progress) { return Math.max(1, Math.round(pointsForLevel(level) * (1 - progress))); }
    /** Whole levels a store of points would give someone starting at level 0. */
    public static int levelsIn(long points) {
        int lv = 0; long left = points;
        while (left >= pointsForLevel(lv) && lv < 10000) { left -= pointsForLevel(lv); lv++; }
        return lv;
    }
    /** Capacity in mB for a tier (0 copper, 1 emberbrass, 2 moonsilver) from the buckets the config sets. */
    public static int capacity(int buckets) { return buckets * 1000; }
}
