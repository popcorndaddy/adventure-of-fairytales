package com.aof.mysticalbees.species.jobs;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.VanillaGameEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * The two batch 2 jobs that work from the hive itself rather than from one bee's visit: an Ember Bee hive warms the
 * furnaces near it (hearth) and an Echo Bee hive quiets the sculk near it (quiet_sculk). A bee working near its hive
 * marks it (BeeJobGoal); a mark lasts a while after the bees go inside and is dropped when the hive is gone. Nothing
 * here is saved: marks come back as soon as the bees fly again after a restart.
 */
public final class HiveMarks {
    /** How long a mark lasts after the last bee of that hive worked (5 minutes): bees stay in the hive for minutes. */
    static final long LASTS = 6000;

    private static final Map<ResourceKey<Level>, Map<Long, Long>> HEARTH = new HashMap<>();
    private static final Map<ResourceKey<Level>, Map<Long, Long>> QUIET = new HashMap<>();

    static void markHearth(ServerLevel level, BlockPos hive) {
        HEARTH.computeIfAbsent(level.dimension(), k -> new HashMap<>()).put(hive.asLong(), level.getGameTime() + LASTS);
    }

    static void markQuiet(ServerLevel level, BlockPos hive) {
        QUIET.computeIfAbsent(level.dimension(), k -> new HashMap<>()).put(hive.asLong(), level.getGameTime() + LASTS);
    }

    /** Drops marks that ran out or whose hive is gone, and checks the rest is loaded and ticking. */
    private static Set<BlockPos> live(ServerLevel level, Map<ResourceKey<Level>, Map<Long, Long>> marks) {
        Map<Long, Long> m = marks.get(level.dimension());
        Set<BlockPos> out = new HashSet<>();
        if (m == null) return out;
        long now = level.getGameTime();
        for (Iterator<Map.Entry<Long, Long>> it = m.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Long, Long> e = it.next();
            BlockPos p = BlockPos.of(e.getKey());
            if (e.getValue() < now) { it.remove(); continue; }
            if (!BeeJobGoal.active(level, p)) continue;
            if (!(level.getBlockEntity(p) instanceof BeehiveBlockEntity)) { it.remove(); continue; }
            out.add(p);
        }
        return out;
    }

    /** Marks belong to one world; a new world in the same game starts with none. */
    @SubscribeEvent
    public static void onServerStopped(net.minecraftforge.event.server.ServerStoppedEvent e) {
        HEARTH.clear();
        QUIET.clear();
    }

    /** hearth: each lit furnace, smoker or blast furnace near an Ember hive gets an extra tick now and then. */
    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.level instanceof ServerLevel level) || !JobRules.hearthTick(level.getGameTime())) return;
        if (!HEARTH.containsKey(level.dimension())) return;
        Set<BlockPos> done = new HashSet<>();   // two hives near one furnace still give it one extra tick
        int r = JobRules.HEARTH_RANGE;
        for (BlockPos hive : live(level, HEARTH)) {
            for (BlockPos p : BlockPos.betweenClosed(hive.offset(-r, -r, -r), hive.offset(r, r, r))) {
                if (done.contains(p) || !BeeJobGoal.active(level, p)) continue;
                var state = level.getBlockState(p);
                if (!state.hasProperty(net.minecraft.world.level.block.AbstractFurnaceBlock.LIT) || !state.getValue(net.minecraft.world.level.block.AbstractFurnaceBlock.LIT)) continue;
                if (level.getBlockEntity(p) instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity furnace) {
                    BlockPos at = p.immutable();
                    done.add(at);
                    net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity.serverTick(level, at, state, furnace);
                }
            }
        }
    }

    /** quiet_sculk: a vibration near an Echo hive is never heard (sculk sensors, shriekers and wardens included). */
    @SubscribeEvent
    public static void onGameEvent(VanillaGameEvent e) {
        if (!(e.getLevel() instanceof ServerLevel level) || !QUIET.containsKey(level.dimension())) return;
        if (!e.getVanillaEvent().is(net.minecraft.tags.GameEventTags.VIBRATIONS)) return;
        double r2 = (double) JobRules.QUIET_RANGE * JobRules.QUIET_RANGE;
        for (BlockPos hive : live(level, QUIET)) {
            if (hive.getCenter().distanceToSqr(e.getEventPosition()) <= r2) { e.setCanceled(true); return; }
        }
    }

    private HiveMarks() {}
}
