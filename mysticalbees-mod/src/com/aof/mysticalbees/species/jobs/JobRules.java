package com.aof.mysticalbees.species.jobs;

/**
 * The plain rules behind the batch 1 bees' jobs, climate comfort and Thunder Bees from lightning. No Minecraft classes
 * here, so every rule is tested in plain Java (tools/bench/javatest/run_jobs.sh); the goals and handlers that act in
 * the world only ask these rules what to do.
 */
public final class JobRules {
    private JobRules() {}

    // ---------------------------------------------------------------- spread_bloom (Bloom Bee)
    public enum Bloom { GRASS, FLOWER }

    /** The Bloom Bee only plants on bare dirt or a grass block, and only where the block above is air. */
    public static boolean bloomTarget(boolean dirt, boolean grass, boolean airAbove) {
        return airAbove && (dirt || grass);
    }

    /** Bare dirt turns to grass first; a grass block then grows a small flower. */
    public static Bloom bloomResult(boolean dirt) {
        return dirt ? Bloom.GRASS : Bloom.FLOWER;
    }

    // ---------------------------------------------------------------- powder_snow (Frost Bee)
    public enum Cauldron { EMPTY, POWDER_SNOW, WATER, LAVA, OTHER }

    /** Powder snow levels go 1 to 3 like vanilla's. */
    public static final int CAULDRON_FULL = 3;

    /** The cauldron level the Frost Bee leaves, or -1 to leave it alone (full, water, lava or anything else). */
    public static int powderSnowNext(Cauldron kind, int level) {
        if (kind == Cauldron.EMPTY) return 1;
        if (kind == Cauldron.POWDER_SNOW && level < CAULDRON_FULL) return level + 1;
        return -1;
    }

    // ---------------------------------------------------------------- time in the hive: storm_hive and comfort
    /**
     * How long a bee stays in its hive, from Productive Bees' own time. A Gale Bee's hive works twice as fast in a
     * thunderstorm (half the stay). A bee outside its climate works at half speed (twice the stay), or at three quarters
     * speed (a third longer) when a block of its climate is near its hive (owner, 21 Dec: "Three quarters speed").
     */
    public static int timeInHive(int base, String job, boolean thundering, Comfort comfort) {
        int t = switch (comfort) {
            case CONTENT -> base;
            case EASED -> base * 4 / 3;
            case UNEASY -> base * 2;
        };
        if ("storm_hive".equals(job) && thundering) t /= 2;
        return t;
    }

    // ---------------------------------------------------------------- storm_guard (Thunder Bee)
    /** Ticks between two strikes from the same hive. */
    public static final int GUARD_COOLDOWN = 100;

    /** Only in a thunderstorm, only hostile mobs, never protected ones (players, pets, villagers), once a cooldown. */
    public static boolean mayStrike(boolean thundering, boolean hostile, boolean protectedMob, long ticksSinceLast) {
        return thundering && hostile && !protectedMob && ticksSinceLast >= GUARD_COOLDOWN;
    }

    // ---------------------------------------------------------------- climate comfort
    public enum Band { COLD, MILD, HOT }

    /** Content in its climate; eased by a block of its climate near the hive; uneasy otherwise. */
    public enum Comfort { CONTENT, EASED, UNEASY }

    /** How far from the hive (blocks, in every direction) a block of the bee's climate counts; the config can change it. */
    public static final int CLIMATE_BLOCK_RANGE = 3;

    /** A bee in its liked band (or one whose band isn't known yet) is content; a climate block near the hive eases it. */
    public static Comfort comfort(Band likes, Band here, boolean likedBlockNearHive) {
        if (likes == null || likes == here) return Comfort.CONTENT;
        return likedBlockNearHive ? Comfort.EASED : Comfort.UNEASY;
    }

    /** At and above this height every biome counts as cold (thin mountain air), so peak bees are at home up there. */
    public static final int MOUNTAIN_Y = 128;
    /** Below this biome temperature it is cold (snowy biomes, taiga, windswept hills). */
    public static final float COLD_BELOW = 0.3F;
    /** From this biome temperature on it is hot (deserts, badlands, savannas, the Nether). */
    public static final float HOT_FROM = 1.5F;

    public static Band band(float temperature, int y) {
        if (y >= MOUNTAIN_Y || temperature < COLD_BELOW) return Band.COLD;
        if (temperature >= HOT_FROM) return Band.HOT;
        return Band.MILD;
    }

    // ---------------------------------------------------------------- Thunder Bees from lightning
    /** How far from a strike a Gale Bee hive can be. */
    public static final int LIGHTNING_RANGE = 8;
    public static final double LIGHTNING_CHANCE = 0.25;
    /** Strikes before the next one near the same hive is sure to change a bee. */
    public static final int LIGHTNING_SURE_AFTER = 4;

    /**
     * Whether this strike changes one Gale Bee in a hive into a Thunder Bee. {@code earlierMisses} counts the hive's
     * strikes that changed nothing; {@code roll} is a random number from 0 to 1.
     */
    public static boolean lightningChanges(int earlierMisses, boolean hiveHasGale, double roll) {
        if (!hiveHasGale) return false;
        return earlierMisses >= LIGHTNING_SURE_AFTER || roll < LIGHTNING_CHANCE;
    }
}
