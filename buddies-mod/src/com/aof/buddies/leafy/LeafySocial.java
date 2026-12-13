package com.aof.buddies.leafy;

import com.aof.buddies.mind.Mind;
import com.aof.buddies.mind.SocialBoard;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * How Leafies coordinate without a hive mind (one {@link SocialBoard} per world).
 * <ul>
 *   <li><b>Claims:</b> a Leafy claims the chest he's heading to; others leave it alone until he's done. This replaces
 *       every Leafy scanning every other Leafy for every chest he considered.</li>
 *   <li><b>Calls:</b> a frightened Leafy calls "danger" where it happened; one that starts a new chest calls
 *       "storage". Leafies within earshot hear it and remember it as second-hand knowledge, weaker than their own.
 *       They never share their owners' sorting rules (those live with each owner, not in the call).</li>
 * </ul>
 */
public final class LeafySocial {
    private LeafySocial() {}

    private static final Map<Level, SocialBoard> BOARDS = new WeakHashMap<>();
    public static final double EARSHOT = 16;
    static final long CLAIM_TICKS = 400;            // a little longer than OrganizeChestsGoal's work timeout

    static SocialBoard board(Level l) { return BOARDS.computeIfAbsent(l, k -> new SocialBoard()); }
    private static String key(BlockPos p) { return "chest:" + p.asLong(); }

    static boolean claim(LeafyTravelerEntity l, BlockPos chest) {
        return board(l.level()).claim(key(chest), l.getUUID(), l.level().getGameTime(), CLAIM_TICKS);
    }
    static void release(LeafyTravelerEntity l, BlockPos chest) { if (chest != null) board(l.level()).release(key(chest), l.getUUID()); }
    static boolean claimedByOther(LeafyTravelerEntity l, BlockPos chest) {
        return board(l.level()).claimedByOther(key(chest), l.getUUID(), l.level().getGameTime());
    }
    static void releaseAll(LeafyTravelerEntity l) { board(l.level()).releaseAll(l.getUUID()); }

    /** Calls out news at a place (only if Leafies share that kind of news: see the species file). */
    static void call(LeafyTravelerEntity l, String kind, String about, BlockPos where) {
        Mind m = LeafyMind.mind(l);
        if (m == null) return;
        board(l.level()).call(m, kind, about, where.asLong(), where.getX() + 0.5, where.getY(), where.getZ() + 0.5, EARSHOT, l.level().getGameTime());
    }

    /** Listens for what nearby kin called since the last time (every 2 s, from LeafyMind.tick). */
    static void listen(LeafyTravelerEntity l, Mind m) {
        long now = l.level().getGameTime();
        var heard = board(l.level()).hear(m, l.getX(), l.getY(), l.getZ(), l.heardUpTo, now);
        l.heardUpTo = now;
        if (!heard.isEmpty()) SocialBoard.learn(m, heard, now);
    }

    /** True if this Leafy remembers (or was told) that this spot is dangerous. */
    static boolean dangerous(Mind m, double x, double y, double z) {
        for (var p : m.memory.places.all()) {
            if (!"danger".equals(p.label) || p.valence > -0.3 || p.confidence < 0.1) continue;
            BlockPos b = BlockPos.of(p.pos);
            double dx = b.getX() + 0.5 - x, dz = b.getZ() + 0.5 - z;
            if (dx * dx + dz * dz < 36 && Math.abs(b.getY() - y) < 6) return true;
        }
        return false;
    }
}
