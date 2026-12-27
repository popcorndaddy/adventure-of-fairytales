package com.aof.mysticalbees.garden;

/**
 * The rules for Thriving crops, kept free of Minecraft classes so they are unit-tested in
 * tools/bench/javatest/GardenRulesTest.java. A crop is Healthy (Mystical Agriculture's normal behaviour)
 * until bee visits give it enough points; then it is Thriving for a while. Bees only ever help.
 */
public final class GardenRules {
    private GardenRules() {}

    /** One crop's record: points gathered, the tick Thriving ends, and the tick of the last visit. */
    public record Plot(int points, long until, long lastVisit) {
        public boolean thriving(long now) { return until > now; }
    }

    /** Points one visit gives: a bee matching the crop gives 2, any other bee 1. */
    public static int points(boolean matchingBee) { return matchingBee ? 2 : 1; }

    /**
     * Applies one visit. Points from a visit older than {@code duration} are forgotten first, points never
     * go above {@code needed}, and reaching {@code needed} makes the crop Thriving until {@code now + duration}
     * (a visit to a crop that is already Thriving extends it).
     */
    public static Plot visit(Plot old, int add, long now, long duration, int needed) {
        int pts = (old == null || now - old.lastVisit() > duration) ? 0 : old.points();
        long until = old == null ? 0 : old.until();
        pts = Math.min(needed, pts + Math.max(0, add));
        if (pts >= needed) until = Math.max(until, now + duration);
        return new Plot(pts, until, now);
    }

    /** How long Thriving lasts: {@code base * multiplier} when enough different crop kinds grow nearby. */
    public static long duration(long base, int distinctKinds, int kindsNeeded, double multiplier) {
        return distinctKinds >= kindsNeeded ? Math.round(base * multiplier) : base;
    }

    /** Heirloom Seeds (phase 6, owner 23 Dec): an Heirloom crop's Thriving lasts this many times as long. */
    public static final int HEIRLOOM_MULTIPLIER = 2;

    public static long heirloomDuration(long duration, boolean heirloom) {
        return heirloom ? duration * HEIRLOOM_MULTIPLIER : duration;
    }

    /** A crop planted from an Heirloom Seed starts Thriving for twice the base time; after that it needs bees like any crop. */
    public static Plot plantedHeirloom(long now, long base, int points) {
        return new Plot(points, now + heirloomDuration(base, true), now);
    }

    /** The Mister (owner, 27 Dec): Thriving lasts this many times as long in its patch... */
    public static final int MISTER_MULTIPLIER = 2;
    /** ...and a Thriving crop there gets this extra chance of one more stage each time it grows. */
    public static final double MISTER_GROWTH_CHANCE = 0.15;

    public static long mistedDuration(long duration, boolean misted) {
        return misted ? duration * MISTER_MULTIPLIER : duration;
    }

    /** Rework batch 2 (owner, 27 Dec): Bloom Bees working within this range of Crownflower raise its extra-essence chance... */
    public static final int BLOOM_CROWN_RANGE = 6;
    /** ...by this much, at a Thriving harvest. */
    public static final double BLOOM_CROWN_BONUS = 0.10;

    public static double crownEssenceChance(double base, boolean crownflower, boolean bloomNear) {
        return crownflower && bloomNear ? Math.min(1.0, base + BLOOM_CROWN_BONUS) : base;
    }

    /** Whether a bee should bother visiting: no record, not Thriving, or under half its time left. */
    public static boolean wantsVisit(Plot p, long now, long duration) {
        return p == null || !p.thriving(now) || p.until() - now < duration / 2;
    }
}
