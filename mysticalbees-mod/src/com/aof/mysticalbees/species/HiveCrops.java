package com.aof.mysticalbees.species;

import com.aof.mysticalbees.Pollination;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Each hive's list of crops in reach, for our own species. A list is built with one scan the first time a bee of that
 * hive looks for work, then kept current by block place and break events; one hive is rescanned every few seconds in
 * turn, to catch crops that appear or vanish without an event (water, trampling, other mods). Lists live in memory
 * only and rebuild after a restart.
 */
public final class HiveCrops {
    /** Ticks between the staggered rescans (one hive per rescan). */
    static final int RESCAN_EVERY = 100;

    private static final Map<ResourceKey<Level>, Map<Long, HiveCropList>> LISTS = new HashMap<>();
    private static int rescanTurn;

    /** The list for this hive, scanning around it the first time. */
    public static HiveCropList forHive(ServerLevel level, BlockPos hive, int radius) {
        Map<Long, HiveCropList> m = LISTS.computeIfAbsent(level.dimension(), k -> new HashMap<>());
        HiveCropList l = m.get(hive.asLong());
        if (l == null) {
            l = new HiveCropList(hive.getX(), hive.getY(), hive.getZ(), radius);
            scan(level, hive, l, radius);
            m.put(hive.asLong(), l);
        }
        return l;
    }

    static void scan(ServerLevel level, BlockPos hive, HiveCropList l, int radius) {
        l.clear();
        for (BlockPos p : BlockPos.betweenClosed(hive.offset(-radius, -HiveCropList.BELOW, -radius),
                hive.offset(radius, HiveCropList.ABOVE, radius))) {
            if (level.isLoaded(p) && Pollination.tendable(level.getBlockState(p))) l.add(p.getX(), p.getY(), p.getZ());
        }
    }

    /** How many hives have a list in this level (for the self-test). */
    public static int tracked(ServerLevel level) {
        Map<Long, HiveCropList> m = LISTS.get(level.dimension());
        return m == null ? 0 : m.size();
    }

    public static void forget(ServerLevel level, BlockPos hive) {
        Map<Long, HiveCropList> m = LISTS.get(level.dimension());
        if (m != null) m.remove(hive.asLong());
    }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent e) {
        if (!(e.getLevel() instanceof ServerLevel level) || !Pollination.tendable(e.getPlacedBlock())) return;
        BlockPos p = e.getPos();
        for (HiveCropList l : lists(level)) l.add(p.getX(), p.getY(), p.getZ());
    }

    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST, receiveCanceled = false)
    public static void onBreak(BlockEvent.BreakEvent e) {
        // last in line, so a land-claim mod that cancels the break leaves the crop on the list
        if (!(e.getLevel() instanceof ServerLevel level)) return;
        BlockPos p = e.getPos();
        for (HiveCropList l : lists(level)) l.remove(p.getX(), p.getY(), p.getZ());
    }

    @SubscribeEvent
    public static void onTick(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.level instanceof ServerLevel level)) return;
        if (level.getGameTime() % RESCAN_EVERY != 0) return;
        Map<Long, HiveCropList> m = LISTS.get(level.dimension());
        if (m == null || m.isEmpty()) return;
        List<Long> hives = new ArrayList<>(m.keySet());
        long h = hives.get(Math.floorMod(rescanTurn++, hives.size()));
        BlockPos hive = BlockPos.of(h);
        if (!level.isLoaded(hive)) { m.remove(h); return; }   // rebuilt with one scan when a bee next asks
        if (!(level.getBlockEntity(hive) instanceof BeehiveBlockEntity)) { m.remove(h); return; }   // hive broken or moved
        HiveCropList l = m.get(h);
        scan(level, hive, l, radiusOf(l, hive));
    }

    @SubscribeEvent
    public static void onUnload(LevelEvent.Unload e) {
        if (e.getLevel() instanceof ServerLevel level) LISTS.remove(level.dimension());
    }

    private static Iterable<HiveCropList> lists(LevelAccessor level) {
        if (!(level instanceof ServerLevel sl)) return List.of();
        Map<Long, HiveCropList> m = LISTS.get(sl.dimension());
        return m == null ? List.of() : List.copyOf(m.values());
    }

    private static int radiusOf(HiveCropList l, BlockPos hive) {
        for (int r = SpeciesData.MAX_TEND_RADIUS; r > 0; r--) if (l.inReach(hive.getX() + r, hive.getY(), hive.getZ())) return r;
        return 0;
    }

    private HiveCrops() {}
}
