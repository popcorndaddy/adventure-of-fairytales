package com.aof.mysticalbees.swarm;

import java.util.List;

/**
 * Wild swarms (bible section 15; owner, 22 Dec: "Keep, deeper form"). No Minecraft classes, so every rule is tested in
 * plain Java (tools/bench/javatest/run_swarm.sh); SwarmSpawner and SwarmBlockEntity ask these rules.
 *
 * <ul>
 * <li>A swarm hangs under a tree's natural leaves with open sky above, near a player, in a biome where its species'
 *     nests grow, at a time its bees would be out. Never within 64 blocks of another swarm, and each 64 by 64 block
 *     area gets one at most every 1 to 2 in-game days.</li>
 * <li>Your garden decides who comes: each species' flowers or tended crops near the spot (up to 8) make its swarm more
 *     likely there.</li>
 * <li>A swarm holds three bees. An empty Productive Bees bee cage takes one; an empty hive within 4 blocks takes in all
 *     that are left. It flies off after about ten minutes.</li>
 * <li>Swarm bees have one gene a step higher than nest bees; one swarm in 20 carries a look-alike; a Moon Bee swarm
 *     leaves Moonpetals behind.</li>
 * </ul>
 */
public final class SwarmRules {
    /** No swarm within this many blocks of another; areas are this many blocks across. */
    public static final int AREA = 64;
    /** Each area gets one swarm at most every 1 to 2 in-game days. */
    public static final int AREA_WAIT_MIN = 24000, AREA_WAIT_MAX = 48000;
    /** How long a swarm hangs before flying off (10 minutes). */
    public static final int LIFETIME = 12000;
    /** Bees in a swarm. */
    public static final int SIZE = 3;
    /** Flowers or crops counted toward a species' pull at most, and how far from the spot they count. */
    public static final int FLOWER_CAP = 8, FLOWER_REACH = 8;
    /** An empty hive this close takes the whole swarm in. */
    public static final int HIVE_REACH = 4;
    /** One swarm in this many carries a look-alike. */
    public static final int LOOKALIKE_ONE_IN = 20;
    /** How often each player's surroundings get a try (one minute), and how far from them a swarm may hang. */
    public static final int TRY_EVERY = 1200, MIN_FROM_PLAYER = 16, MAX_FROM_PLAYER = 48;

    /** The area a block is in. */
    public static long area(int x, int z) {
        return ((long) (x >> 6) << 32) | ((z >> 6) & 0xffffffffL);
    }

    /** Is there no other swarm within 64 blocks (flat distance) of this spot? Pairs are {x, z}. */
    public static boolean roomFor(int x, int z, List<int[]> swarms) {
        for (int[] s : swarms) {
            long dx = s[0] - x, dz = s[1] - z;
            if (dx * dx + dz * dz < (long) AREA * AREA) return false;
        }
        return true;
    }

    /** Has the area waited long enough since its last swarm? {@code wait} is that area's rolled wait (1 to 2 days). */
    public static boolean areaReady(long lastSwarm, long wait, long now) {
        return lastSwarm < 0 || now - lastSwarm >= wait;
    }

    /** An area's wait after a swarm, from a roll in [0, 1). */
    public static long areaWait(double roll) {
        return AREA_WAIT_MIN + (long) (roll * (AREA_WAIT_MAX - AREA_WAIT_MIN));
    }

    /** A species' pull at a spot: 1, plus one for each of its flowers or tended crops near it, up to 8 more. */
    public static int pull(int flowersNear) {
        return 1 + Math.min(FLOWER_CAP, Math.max(0, flowersNear));
    }

    /** Picks an index by weight from a roll in [0, 1); -1 when nothing has weight. */
    public static int pick(int[] weights, double roll) {
        int total = 0;
        for (int w : weights) total += Math.max(0, w);
        if (total == 0) return -1;
        double at = roll * total;
        for (int i = 0; i < weights.length; i++) {
            at -= Math.max(0, weights[i]);
            if (at < 0) return i;
        }
        return weights.length - 1;
    }

    /** Natural (not player-placed) leaves, air under them for the swarm, and open sky above the leaves. */
    public static boolean goodSpot(boolean naturalLeaves, boolean airBelow, boolean skyAbove) {
        return naturalLeaves && airBelow && skyAbove;
    }

    /** Would bees of this kind be out now? Night bees only at night, day bees only by day, and none in rain unless they
     *  stand weather (Productive Bees' weather tolerance gene above 0). */
    public static boolean out(boolean nocturnal, boolean day, boolean raining, int weatherTolerance) {
        return (nocturnal != day) && (!raining || weatherTolerance > 0);
    }

    /** How many bees an empty bee cage takes from a swarm with {@code left} bees. */
    public static int cageTakes(int left) {
        return left > 0 ? 1 : 0;
    }

    /** How many bees a hive takes in: all that are left when it is empty and within 4 blocks, otherwise none. */
    public static int hiveTakes(int left, boolean hiveEmpty, double distance) {
        return hiveEmpty && distance <= HIVE_REACH ? Math.max(0, left) : 0;
    }

    /** A swarm bee's gene one step higher than a nest bee's, never past the gene's top. */
    public static int geneStep(int value, int max) {
        return Math.min(max, value + 1);
    }

    /** Is the swarm still hanging? */
    public static boolean stays(long born, long now) {
        return now - born < LIFETIME;
    }

    /** A Moon Bee swarm leaves this many Moonpetals when it is caught or flies off. */
    public static int moonpetals(String species, double roll) {
        return species.equals("moon_bee") ? 1 + (int) (roll * 2) : 0;
    }

    private SwarmRules() {}
}
