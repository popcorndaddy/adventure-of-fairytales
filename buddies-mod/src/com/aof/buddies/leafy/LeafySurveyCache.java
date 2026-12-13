package com.aof.buddies.leafy;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.*;

/**
 * The storage index Leafy's chest survey uses (Creature Mind design, 11F: no constant rescans). Two layers:
 * <ul>
 * <li>where storage is: the block entities of an area, rescanned at most once a minute, or at once when a block is
 *     placed or broken in it;</li>
 * <li>what each storage holds: a summary (kinds, items, stacks), kept for up to 5 seconds, and re-read early when a
 *     player closes it, a Leafy moves items in or out, or the block changes.</li>
 * </ul>
 * A summary only guides his choices; every move uses the live inventory, so a stale one (a hopper changed a chest)
 * can at worst make one choice less good for a few seconds. Counters feed /creature perf.
 */
@Mod.EventBusSubscriber(modid = com.aof.buddies.BuddiesMod.MODID)
public final class LeafySurveyCache {
    private LeafySurveyCache() {}

    static final long POSITIONS_FOR = 1200, CONTENTS_FOR = 100;

    /** What a storage held when last read. */
    record Summary(Map<String, Integer> cats, Map<String, Integer> items, int stacks, long readAt) {}

    private static final class Area { final Set<Long> storage = new HashSet<>(); long scannedAt = Long.MIN_VALUE; }
    private static final class LevelCache {
        final Map<Long, Area> areas = new HashMap<>();            // keyed by the survey centre and radius
        final Map<Long, Summary> contents = new HashMap<>();
        final Set<Long> dirty = new HashSet<>();
    }
    private static final Map<ServerLevel, LevelCache> LEVELS = new WeakHashMap<>();
    public static long scans, rescansSkipped, reads, readsSkipped;

    private static LevelCache of(ServerLevel l) { return LEVELS.computeIfAbsent(l, k -> new LevelCache()); }
    private static long areaKey(BlockPos centre, int r) { return centre.asLong() * 31 + r; }

    /** The storage positions of an area; {@code scan} runs only when the cached list is old or invalidated. */
    static Set<Long> positions(ServerLevel l, BlockPos centre, int r, java.util.function.Supplier<Set<Long>> scan) {
        LevelCache c = of(l);
        Area a = c.areas.computeIfAbsent(areaKey(centre, r), k -> new Area());
        long now = l.getGameTime();
        if (a.scannedAt == Long.MIN_VALUE || now - a.scannedAt >= POSITIONS_FOR) {
            a.storage.clear(); a.storage.addAll(scan.get()); a.scannedAt = now; scans++;
        } else rescansSkipped++;
        return a.storage;
    }

    /** A storage's summary: the cached one if it's fresh and nothing has changed it, else {@code read} it now. */
    static Summary contents(ServerLevel l, long pos, java.util.function.Supplier<Summary> read) {
        LevelCache c = of(l);
        Summary s = c.contents.get(pos);
        long now = l.getGameTime();
        if (s != null && !c.dirty.contains(pos) && now - s.readAt() < CONTENTS_FOR) { readsSkipped++; return s; }
        s = read.get(); reads++;
        c.contents.put(pos, s); c.dirty.remove(pos);
        return s;
    }

    /** Something changed what this storage holds (a player closed it, a Leafy moved items). */
    public static void changed(ServerLevel l, long pos) { of(l).dirty.add(pos); }

    /** A block was placed or broken: storage may have appeared or gone here, so areas around it rescan. */
    static void blockChanged(ServerLevel l, BlockPos p) {
        LevelCache c = of(l);
        c.dirty.add(p.asLong()); c.contents.remove(p.asLong());
        c.areas.values().forEach(a -> a.scannedAt = Long.MIN_VALUE);   // cheap: positions rescan on the next survey
    }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent e) { if (e.getLevel() instanceof ServerLevel l) blockChanged(l, e.getPos()); }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent e) { if (e.getLevel() instanceof ServerLevel l) blockChanged(l, e.getPos()); }

    /** Commands and tests: forget everything. */
    public static void clear() { LEVELS.clear(); }
}
