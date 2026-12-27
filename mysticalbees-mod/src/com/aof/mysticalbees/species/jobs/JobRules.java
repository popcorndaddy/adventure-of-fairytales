package com.aof.mysticalbees.species.jobs;

/**
 * The plain rules behind our bees' jobs, climate comfort, and bees made from others (Thunder, Ember, Frost). No Minecraft classes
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
     * speed (a third longer) when a block of its climate is near its hive (owner, 21 Dec: "Three quarters speed"). A bee
     * with two problems at once is Unhappy and works at a quarter speed (owner, 22 Dec).
     */
    public static int timeInHive(int base, String job, boolean thundering, Comfort comfort) {
        int t = switch (comfort) {
            case CONTENT -> base;
            case EASED -> base * 4 / 3;
            case UNEASY -> base * 2;
            case UNHAPPY -> base * 4;
        };
        if ("storm_hive".equals(job) && thundering) t /= 2;
        if ("relics".equals(job)) t *= 2;   // the Ancient Bee is slow (phase 6)
        return t;
    }

    /**
     * Phase 6 (owner, 23 Dec): a Moon hive works twice as fast on a full moon night, and an Ancient Bee near a working
     * Moon hive loses its slowness (the Ancient Bee's pair).
     */
    public static int timeInHive(int base, String job, boolean thundering, Comfort comfort, boolean fullMoonNight, boolean moonHiveNear) {
        int t = timeInHive(base, job, thundering, comfort);
        if ("moon_calm".equals(job) && fullMoonNight) t /= 2;
        if ("relics".equals(job) && moonHiveNear) t /= 2;
        return t;
    }

    /** Moon phase 0 is the full moon. */
    public static boolean fullMoonNight(int moonPhase, long dayTime) {
        return moonPhase == 0 && night(dayTime);
    }

    /** The chance a Moon Bee's work spreads one Moonpetal onto grass near a Moonpetal, on full moon nights only. */
    public static final double MOONPETAL_SPREAD_CHANCE = 0.1;

    public static boolean moonpetalSpreads(boolean fullMoonNight, double roll) {
        return fullMoonNight && roll < MOONPETAL_SPREAD_CHANCE;
    }

    // ---------------------------------------------------------------- storm_guard (Thunder Bee)
    /** Ticks between two strikes from the same hive. */
    public static final int GUARD_COOLDOWN = 100;

    /**
     * Only in rain (owner, 27 Dec: "we can make it just rain as well so it isnt so limited"; a thunderstorm counts as
     * rain), only hostile mobs, never protected ones (players, pets, villagers), once a cooldown.
     */
    public static boolean mayStrike(boolean raining, boolean hostile, boolean protectedMob, long ticksSinceLast) {
        return raining && hostile && !protectedMob && ticksSinceLast >= GUARD_COOLDOWN;
    }

    /**
     * The Thor look-alike's chance when a Gale Bee turns into a Thunder Bee (owner, 27 Dec: "a thunderstorm and lightning
     * rod next to it or ontop increases your chances at a thor variant"): four times the usual chance in a thunderstorm
     * with a lightning rod by or on the hive, never more than 1 in 25.
     */
    public static double thorChance(double base, boolean thundering, boolean rodNear) {
        return thundering && rodNear ? Math.min(base * 4, 0.04) : base;
    }

    // ---------------------------------------------------------------- the three limits on every hive job (owner, 27 Dec)
    /**
     * "i like all of these limits": a job runs only while its bees are content (a bee that is uneasy or Unhappy does no
     * job; a bee eased by a climate block counts as content), only while bees are out working (a hive's mark lasts a
     * little after its bees go in: HiveMarks), and two hives with the same job in one spot count as one (HiveMarks.claim).
     */
    public static boolean works(Comfort c) {
        return c == Comfort.CONTENT || c == Comfort.EASED;
    }

    /** A spot's job may run again once this many ticks have passed since any hive with that job last worked near it. */
    public static final int CLAIM_TICKS = 160;

    public static boolean claimFree(long lastWorkNearby, long now) {
        return now - lastWorkNearby >= CLAIM_TICKS;
    }

    // ---------------------------------------------------------------- rime (Rime Bee; owner, 27 Dec)
    public enum Still { WATER_SOURCE, ICE, OTHER }

    /** What the Rime Bee leaves: still water becomes ice, ice becomes packed ice, nothing else changes. */
    public enum Frozen2 { ICE, PACKED_ICE, NONE }

    /**
     * Still water freezes to ice and ice to packed ice, only where the block above is open (so a pond, not a pipe) and
     * never next to farmland, so a farm's water is never frozen away.
     */
    public static Frozen2 freeze(Still s, boolean openAbove, boolean farmlandBeside) {
        if (!openAbove || farmlandBeside) return Frozen2.NONE;
        return switch (s) { case WATER_SOURCE -> Frozen2.ICE; case ICE -> Frozen2.PACKED_ICE; case OTHER -> Frozen2.NONE; };
    }

    // ---------------------------------------------------------------- glow, grave and cinder (owner, 27 Dec)
    /** No hostile mob spawns naturally within this many blocks of a working Glow Bee hive. */
    public static final int GLOW_RANGE = 6;

    public static boolean glowStopsSpawn(boolean hostile, boolean natural, double distSq) {
        return hostile && natural && distSq <= GLOW_RANGE * GLOW_RANGE;
    }

    /** Undead killed within this many blocks of a working Grave Bee hive drop Soul Wax this often. */
    public static final int GRAVE_RANGE = 6;
    public static final double SOUL_WAX_CHANCE = 0.25;

    public static boolean graveDropsWax(boolean undead, double distSq, double roll) {
        return undead && distSq <= GRAVE_RANGE * GRAVE_RANGE && roll < SOUL_WAX_CHANCE;
    }

    /** A working Cinder Bee hive warms hives within this many blocks: their hot bees count as being in their climate. */
    public static final int CINDER_WARM_RANGE = 5;
    /** Raw food on the ground within this many blocks cooks after lying there this long (10 seconds). */
    public static final int CINDER_COOK_RANGE = 4, CINDER_COOK_TICKS = 200;

    public static boolean cinderWarms(Band beeBand, double distSq) {
        return beeBand == Band.HOT && distSq <= CINDER_WARM_RANGE * CINDER_WARM_RANGE;
    }

    public static boolean cooked(long lyingTicks) {
        return lyingTicks >= CINDER_COOK_TICKS;
    }

    // ---------------------------------------------------------------- ember_guard (Ember Bee; owner, 27 Dec: "b")
    /** Hostile mobs within this many blocks of a working Ember Bee hive catch fire for 4 seconds, every 2 seconds. */
    public static final int EMBER_GUARD_RANGE = 6, EMBER_FIRE_SECONDS = 4, EMBER_GUARD_EVERY = 40;

    /** Only hostile mobs that can burn, never protected ones (players, pets, villagers), and only within range. */
    public static boolean emberGuardBurns(boolean hostile, boolean protectedMob, boolean fireImmune, double distSq) {
        return hostile && !protectedMob && !fireImmune && distSq <= EMBER_GUARD_RANGE * EMBER_GUARD_RANGE;
    }

    // ---------------------------------------------------------------- climate comfort
    public enum Band { COLD, MILD, HOT }

    /** Content in its climate; eased by a block of its climate near the hive; uneasy otherwise; Unhappy with two problems
     *  at once (batch 3, species/Relations). */
    public enum Comfort { CONTENT, EASED, UNEASY, UNHAPPY }

    /** How far from the hive (blocks, in every direction) a block of the bee's climate counts; the config can change it. */
    public static final int CLIMATE_BLOCK_RANGE = 3;


    /** At and above this height every biome counts as cold (thin mountain air), so peak bees are at home up there. */
    public static final int MOUNTAIN_Y = 128;
    /** Below this biome temperature it is cold (snowy biomes, taiga, windswept hills). */
    public static final float COLD_BELOW = 0.3F;
    /** From this biome temperature on it is hot (deserts, badlands, savannas, the Nether). */
    public static final float HOT_FROM = 1.5F;

    /** Serene Seasons (phase 7a): winter ({@code shift} -1) makes a place a step colder, summer (+1) a step warmer. */
    public static Band seasonal(Band b, int shift) {
        return Band.values()[Math.max(0, Math.min(Band.values().length - 1, b.ordinal() + shift))];
    }

    public static Band band(float temperature, int y) {
        if (y >= MOUNTAIN_Y || temperature < COLD_BELOW) return Band.COLD;
        if (temperature >= HOT_FROM) return Band.HOT;
        return Band.MILD;
    }

    // ---------------------------------------------------------------- batch 2 jobs (owner, 22 Dec: "Looks right")
    /** ripen_wart (Grave Bee): nether wart's next stage, or -1 when it is already ripe (stage 3). */
    public static int wartNext(int age) {
        return age < 3 ? age + 1 : -1;
    }

    /** What melt_snow (Cinder Bee) finds at a spot. */
    public enum Frozen { SNOW_LAYER, ICE, OTHER }

    /** What it leaves there. */
    public enum Melt { CLEAR, WATER, NONE }

    /** Snow layers go, plain ice melts; packed ice, blue ice and snow blocks stay (players build with them). */
    public static Melt melt(Frozen f) {
        return switch (f) {
            case SNOW_LAYER -> Melt.CLEAR;
            case ICE -> Melt.WATER;
            case OTHER -> Melt.NONE;
        };
    }

    /** Ice melting where water can't stay (the Nether) leaves nothing, as vanilla's ice does. */
    public static Melt meltedIce(boolean ultraWarm) {
        return ultraWarm ? Melt.CLEAR : Melt.WATER;
    }

    /** quiet_sculk (Echo Bee): sculk near the hive hears nothing within this many blocks. */
    public static final int QUIET_RANGE = 8;

    // ---------------------------------------------------------------- Ember Bees from lava (owner, 22 Dec: "Lava only")
    /** How far from a Cinder Bee's hive lava counts. */
    public static final int LAVA_RANGE = 4;
    public static final double LAVA_CHANCE = 1.0 / 20;
    /** On this trip home near lava (counting from 1), a Cinder Bee always turns. */
    public static final int LAVA_SURE_AT = 10;

    /** Whether this trip home turns the Cinder Bee into an Ember Bee; trip counts from 1, roll is 0 to 1. */
    public static boolean lavaChanges(int trip, double roll) {
        return trip >= LAVA_SURE_AT || roll < LAVA_CHANCE;
    }

    // ---------------------------------------------------------------- Frost Bees from Rime Bees (owner, 22 Dec)
    public static final double FROST_CHANCE = 1.0 / 20;
    /** On this trip home in a cold enough place (counting from 1), a Rime Bee always turns. */
    public static final int FROST_SURE_AT = 10;

    /**
     * Whether this trip home turns a Rime Bee into a Frost Bee: only from a hive the player keeps (not a wild nest), only
     * in the Twilight Forest's snowy forest or glacier or Aquamirae's Ice Maze ({@code coldEnough}); about 1 trip in 20,
     * and the tenth always.
     */
    public static boolean frostChanges(int trip, boolean coldEnough, boolean wildNest, double roll) {
        if (!coldEnough || wildNest) return false;
        return trip >= FROST_SURE_AT || roll < FROST_CHANCE;
    }

    // ---------------------------------------------------------------- frost_guard (Frost Bee; owner, 22 Dec)
    /** How far from a Frost Bee's hive hostile mobs are slowed. */
    public static final int FROST_GUARD_RANGE = 6;
    /** Slowness II for 3 seconds, renewed every 2 seconds while the mob stays near. */
    public static final int FROST_GUARD_AMPLIFIER = 1, FROST_GUARD_TICKS = 60, FROST_GUARD_EVERY = 40;

    /** Only hostile mobs, never protected ones (players, pets, villagers), and only within range (squared blocks). */
    public static boolean frostGuardSlows(boolean hostile, boolean protectedMob, double distSq) {
        return hostile && !protectedMob && distSq <= FROST_GUARD_RANGE * FROST_GUARD_RANGE;
    }

    // ---------------------------------------------------------------- the Moon Bee and the Moonpetal (owner, 22 Dec)
    /** The Moonpetal's three looks: shut by day, half open at dusk and dawn, open and faintly glowing at night. */
    public enum Bloom3 { CLOSED, HALF, OPEN }

    /** Vanilla's day cycle: the sun sets from 12000, night is 13000 to 22999, the sun rises from 23000. */
    public static final int DUSK = 12000, NIGHT = 13000, DAWN = 23000, DAY = 24000;

    public static Bloom3 moonpetalStage(long dayTime) {
        long t = Math.floorMod(dayTime, DAY);
        if (t >= NIGHT && t < DAWN) return Bloom3.OPEN;
        if (t >= DUSK) return Bloom3.HALF;   // dusk, or dawn (23000 on)
        return Bloom3.CLOSED;
    }

    public static boolean night(long dayTime) {
        long t = Math.floorMod(dayTime, DAY);
        return t >= NIGHT && t < DAWN;
    }

    /** Light the Moonpetal gives: faint when open, fainter half open, none shut. */
    public static int moonpetalLight(Bloom3 stage) {
        return switch (stage) { case OPEN -> 5; case HALF -> 2; case CLOSED -> 0; };
    }

    /** How far from a Moon Bee's hive budding amethyst grows faster, and calming reaches (Relations). */
    public static final int MOON_AMETHYST_RANGE = 4, MOON_CALM_RANGE = 6;

    /** moon_calm: at night a Moon hive gives each budding amethyst within 4 blocks an extra growth try now and then. */
    public static boolean moonAmethyst(boolean night, double distSq) {
        return night && distSq <= MOON_AMETHYST_RANGE * MOON_AMETHYST_RANGE;
    }

    /** Moon Bee nests sit only this high up (owner: "high on mountains"). */
    public static final int MOON_NEST_Y = 120;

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
