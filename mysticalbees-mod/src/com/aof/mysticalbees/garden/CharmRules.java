package com.aof.mysticalbees.garden;

/**
 * The rules for the farming charms that came with rework batch 1 (owner, 27 Dec), kept free of Minecraft classes so
 * they are unit-tested in tools/bench/javatest/CharmRulesTest.java. CharmEvents and CharmLoot do the world work.
 */
public final class CharmRules {
    private CharmRules() {}

    /** How often a post with a growth charm works its 7x7 patch, in ticks. */
    public static final int PASS = 100;
    /** Orchard, Reed and Herbalist's Charms: each matching plant gets one extra growth tick this often per pass. A
     *  vanilla plant gets about 0.07 growth ticks in the same time, so this makes them grow about two thirds faster. */
    public static final double GROWTH_TICK = 0.05;
    /** Rich Soil Charm (Farmer's Delight crops) and Herbalist's Charm (herbs): the chance of one extra harvest. */
    public static final double EXTRA_HARVEST = 0.25;
    /** Rich Soil Charm: the chance per pass that plain farmland beside Rich Soil Farmland becomes Rich Soil Farmland. */
    public static final double SOIL_SPREAD = 0.02;

    /** The kinds of plant the growth charms speed up. */
    public enum Plant { ORCHARD, REED, HERB, NONE }

    /**
     * What a plant counts as. Saplings and the orchard tag are orchard plants; the reed tag is reeds; the herb tag, and
     * any bush or crop from Hexerei or Ars Nouveau, are herbs. Tags come first, so a pack can move a plant by datapack.
     */
    public static Plant plant(boolean sapling, boolean orchardTag, boolean reedTag, boolean herbTag, String namespace, boolean bushOrCrop) {
        if (herbTag) return Plant.HERB;
        if (reedTag) return Plant.REED;
        if (orchardTag || sapling) return Plant.ORCHARD;
        if (bushOrCrop && ("hexerei".equals(namespace) || "ars_nouveau".equals(namespace))) return Plant.HERB;
        return Plant.NONE;
    }

    /** Whether a plant this charm speeds up gets an extra growth tick this pass. */
    public static boolean extraTick(Plant plant, Plant charm, double roll) {
        return plant != Plant.NONE && plant == charm && roll < GROWTH_TICK;
    }

    /** Whether a fully grown crop drops one extra harvest. */
    public static boolean extraHarvest(boolean fullyGrown, boolean charmed, double roll) {
        return fullyGrown && charmed && roll < EXTRA_HARVEST;
    }

    /** Whether plain farmland turns into Rich Soil Farmland this pass. */
    public static boolean soilSpreads(boolean plainFarmland, boolean richBeside, double roll) {
        return plainFarmland && richBeside && roll < SOIL_SPREAD;
    }

    /** Season Charm: a crop that Serene Seasons stopped (out of season) grows as if in season near the charm. */
    public static boolean seasonLifts(boolean stoppedBySeason, boolean charmInRange) {
        return stoppedBySeason && charmInRange;
    }
}
