package com.aof.mysticalbees.species.jobs;

import java.util.Map;

/**
 * The crop bees' jobs (owner, 27 Dec: "they most definitely need to work together instead of the bee replacing the farm";
 * the 19 jobs: "the jobs look great"). Each crop bee helps its own part of the farm within {@link #RANGE} blocks of its
 * hive, while its bees are out working, and two hives with the same job in one spot count as one (HiveMarks). No
 * Minecraft classes here, so every rule is tested in plain Java (tools/bench/javatest/run_cropjobs.sh); CropBeeJobGoal
 * and JobEvents ask these rules what to do.
 */
public final class CropJobs {
    private CropJobs() {}

    /** Every crop bee job works within this many blocks of its hive. */
    public static final int RANGE = 6;
    /** How often (ticks) the world-wide pass over working hives runs: animals, items, webs, hooks. */
    public static final int PASS = 100;

    /** Our Productive Bees crop bee (the bee type's path, as in BeeList) to its job. The Twilight bees have none yet. */
    public static final Map<String, String> JOB = Map.ofEntries(
            Map.entry("cow", "cow"), Map.entry("pig", "pig"), Map.entry("chicken", "chicken"), Map.entry("sheep", "sheep"),
            Map.entry("rabbit", "rabbit"), Map.entry("turtle", "turtle"), Map.entry("squid", "squid"), Map.entry("fish", "fish"),
            Map.entry("earth", "earth"), Map.entry("dirt", "dirt"), Map.entry("nature", "nature"),
            Map.entry("mystical_flower", "mystical_flower"), Map.entry("honey", "honey"), Map.entry("air", "air"),
            Map.entry("fire", "fire"), Map.entry("deepslate", "deepslate"), Map.entry("nether", "nether"),
            Map.entry("nether_quartz", "nether_quartz"), Map.entry("spider", "spider"));

    /** The job of a bee type such as "mysticalbees:cow", or null for none. */
    public static String jobOf(String beeType) {
        if (beeType == null || !beeType.startsWith("mysticalbees:")) return null;
        return JOB.get(beeType.substring("mysticalbees:".length()));
    }

    // ---------------------------------------------------------------- the farm animals
    /**
     * Cow, Pig, Chicken, Sheep, Rabbit and Turtle: each pass, a baby near the hive grows up an extra pass's worth and an
     * adult waiting to breed again waits an extra pass less, so both go about twice as fast.
     */
    public static int babyAge(int age) {
        return age < 0 ? Math.min(0, age + PASS) : age;
    }

    public static int breedingWait(int age) {
        return age > 0 ? Math.max(0, age - PASS) : age;
    }

    /** Chicken: an egg comes about twice as often (vanilla counts eggTime down by one a tick). */
    public static int eggTime(int eggTime) {
        return Math.max(1, eggTime - PASS);
    }

    /** Sheep: a sheared sheep near the hive regrows its wool this often a pass (about twice vanilla's speed). */
    public static final double SHEEP_REGROW = 0.1;

    /** Cow, Pig and Rabbit: the chance each kill near the hive drops one more of each of its usual drops. */
    public static final double EXTRA_DROP = 0.5;
    /** Cow: the chance milking a cow near the hive also fills a second empty bucket from the player's inventory. */
    public static final double EXTRA_MILK = 0.25;

    /** Turtle: each turtle egg near the hive gets an extra hatching try this often a pass. */
    public static final double TURTLE_EGG = 0.2;

    // ---------------------------------------------------------------- water
    /** Squid: the chance a catch near the hive brings up one extra treasure item. */
    public static final double SQUID_TREASURE = 0.2;

    /** Fish: a hook waiting near the hive counts down twice as fast (one extra tick every tick). */
    public static int luredTime(int timeUntilLured) {
        return timeUntilLured > 1 ? timeUntilLured - 1 : timeUntilLured;
    }

    // ---------------------------------------------------------------- field and garden
    /** Earth: farmland near the hive stays wet; this is vanilla's wettest level. */
    public static final int WET = 7;
    /** Dirt: a composter near the hive with something in it gains a level this often a pass (never the final, ready level). */
    public static final double COMPOST = 0.1;

    public static int compostNext(int level) {
        return level > 0 && level < 7 ? level + 1 : level;
    }

    /** Nature: a sapling near the hive gets an extra growth try this often a pass; natural leaves drop a sapling or apple. */
    public static final double NATURE_SAPLING = 0.15, NATURE_LEAF_DROP = 0.02;
    /** Mystical Flower: bees in other hives near it spend this many fewer ticks inside each pass (they find flowers sooner). */
    public static final int FLOWER_TICKS = 25;
    /** Honey: a vanilla beehive or nest near it gains a honey level this often a pass. */
    public static final double HONEY = 0.05;

    public static int honeyNext(int level) {
        return Math.min(5, level + 1);
    }

    // ---------------------------------------------------------------- other
    /** Air: dropped items drift toward the hive at this speed (blocks a tick) and drop into the container under it. */
    public static final double AIR_PULL = 0.08;
    /** Nether and Nether Quartz: a fungus, Nether crop or budding amethyst near the hive gets an extra growth try this often. */
    public static final double NETHER_GROW = 0.15, QUARTZ_GROW = 0.15;
    /** Spider: a hostile mob near the hive is webbed this often a pass; the web goes after this long, or when the mob dies. */
    public static final double WEB_CHANCE = 0.15;
    public static final int WEB_TICKS = 100;

    public static boolean webGoes(long placedAt, long now, boolean mobAlive) {
        return !mobAlive || now - placedAt >= WEB_TICKS;
    }
}
