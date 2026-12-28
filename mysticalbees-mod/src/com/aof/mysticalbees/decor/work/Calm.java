package com.aof.mysticalbees.decor.work;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Keeps smoked bees calm. A calm bee carries the time its calm ends; while it lasts the bee drops any anger it picks up.
 * A smoked hive hands the same calm to every bee that comes out of it, so taking its honey or combs doesn't set the
 * swarm on you. Smoked hives are kept in memory only: smoke that outlives a restart isn't missed.
 */
public final class Calm {
    private Calm() {}
    public static final String TAG = "mysticalbees_calm_until";
    /** How near a smoked hive a newly released bee must be to take its calm. */
    public static final double HIVE_REACH = 3;
    static final Map<ResourceKey<Level>, Map<BlockPos, Long>> SMOKED = new HashMap<>();

    public static void calm(Bee b, long until) {
        b.getPersistentData().putLong(TAG, Math.max(until, b.getPersistentData().getLong(TAG)));
        b.stopBeingAngry();
        b.setTarget(null);
    }

    static void smoke(ServerLevel level, BlockPos pos, long until) {
        SMOKED.computeIfAbsent(level.dimension(), k -> new HashMap<>()).put(pos, until);
    }

    @SubscribeEvent public static void joined(EntityJoinLevelEvent e) {
        if (!(e.getEntity() instanceof Bee b) || e.getLevel().isClientSide) return;
        Map<BlockPos, Long> m = SMOKED.get(e.getLevel().dimension());
        if (m == null) return;
        long now = e.getLevel().getGameTime();
        for (Iterator<Map.Entry<BlockPos, Long>> it = m.entrySet().iterator(); it.hasNext(); ) {
            var en = it.next();
            if (en.getValue() < now) { it.remove(); continue; }
            if (en.getKey().distToCenterSqr(b.position()) < HIVE_REACH * HIVE_REACH) b.getPersistentData().putLong(TAG, en.getValue());
        }
    }

    @SubscribeEvent public static void tick(LivingEvent.LivingTickEvent e) {
        if (!(e.getEntity() instanceof Bee b) || b.level().isClientSide || (b.tickCount & 3) != 0) return;
        long until = b.getPersistentData().getLong(TAG);
        if (until == 0) return;
        if (until < b.level().getGameTime()) { b.getPersistentData().remove(TAG); return; }
        if (b.isAngry() || b.getTarget() != null) { b.stopBeingAngry(); b.setTarget(null); }
    }
}
