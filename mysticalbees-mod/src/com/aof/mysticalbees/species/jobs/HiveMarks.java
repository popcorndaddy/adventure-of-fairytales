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
 * The jobs that work from the hive itself rather than from one bee's visit: an Ember Bee hive warms the furnaces near it
 * (hearth), an Echo Bee hive quiets the sculk near it (quiet_sculk), and a Frost Bee hive slows hostile mobs near it
 * (frost_guard, batch 3; owner, 22 Dec: "the option for slowing hostiles is awesome"). A bee working near its hive
 * marks it (BeeJobGoal); a mark lasts a while after the bees go inside and is dropped when the hive is gone. Nothing
 * here is saved: marks come back as soon as the bees fly again after a restart.
 */
public final class HiveMarks {
    /** How long a mark lasts after the last bee of that hive worked (5 minutes): bees stay in the hive for minutes. */
    static final long LASTS = 6000;

    private static final Map<ResourceKey<Level>, Map<Long, Long>> HEARTH = new HashMap<>();
    private static final Map<ResourceKey<Level>, Map<Long, Long>> QUIET = new HashMap<>();
    private static final Map<ResourceKey<Level>, Map<Long, Long>> FROST = new HashMap<>();
    private static final Map<ResourceKey<Level>, Map<Long, Long>> MOON = new HashMap<>();
    private static final Map<ResourceKey<Level>, Map<Long, Long>> THUNDER = new HashMap<>();

    static void markHearth(ServerLevel level, BlockPos hive) {
        HEARTH.computeIfAbsent(level.dimension(), k -> new HashMap<>()).put(hive.asLong(), level.getGameTime() + LASTS);
    }

    static void markQuiet(ServerLevel level, BlockPos hive) {
        QUIET.computeIfAbsent(level.dimension(), k -> new HashMap<>()).put(hive.asLong(), level.getGameTime() + LASTS);
    }

    static void markFrost(ServerLevel level, BlockPos hive) {
        FROST.computeIfAbsent(level.dimension(), k -> new HashMap<>()).put(hive.asLong(), level.getGameTime() + LASTS);
    }

    static void markMoon(ServerLevel level, BlockPos hive) {
        MOON.computeIfAbsent(level.dimension(), k -> new HashMap<>()).put(hive.asLong(), level.getGameTime() + LASTS);
    }

    static void markThunder(ServerLevel level, BlockPos hive) {
        THUNDER.computeIfAbsent(level.dimension(), k -> new HashMap<>()).put(hive.asLong(), level.getGameTime() + LASTS);
    }

    /** Working Thunder Bee hives (the storm-fed field, combos/StormField). */
    public static Set<BlockPos> thunderHives(ServerLevel level) {
        return live(level, THUNDER);
    }

    /** Is a working Moon Bee hive within {@code range} blocks of {@code pos}? (moon_calm; species/Relations reads it.) */
    public static boolean moonHiveWithin(ServerLevel level, BlockPos pos, int range) {
        if (!MOON.containsKey(level.dimension())) return false;
        double r2 = (double) range * range;
        for (BlockPos hive : live(level, MOON)) if (!hive.equals(pos) && hive.getCenter().distanceToSqr(pos.getCenter()) <= r2) return true;
        return false;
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
        FROST.clear();
        MOON.clear();
        THUNDER.clear();
    }

    /** frost_guard: Slowness II for 3 seconds on hostile mobs within 6 blocks of a Frost hive, renewed every 2 seconds. */
    @SubscribeEvent
    public static void onFrostTick(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.level instanceof ServerLevel level)
                || level.getGameTime() % JobRules.FROST_GUARD_EVERY != 0 || !FROST.containsKey(level.dimension())) return;
        int r = JobRules.FROST_GUARD_RANGE;
        for (BlockPos hive : live(level, FROST)) {
            var box = new net.minecraft.world.phys.AABB(hive).inflate(r);
            if (!level.hasChunksAt(BlockPos.containing(box.minX, box.minY, box.minZ), BlockPos.containing(box.maxX, box.maxY, box.maxZ))) continue;
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, box)) {
                double d = m.distanceToSqr(hive.getX() + 0.5, hive.getY() + 0.5, hive.getZ() + 0.5);
                if (!m.isAlive() || !JobRules.frostGuardSlows(m instanceof net.minecraft.world.entity.monster.Enemy, BeeJobGoal.protectedMob(m), d)) continue;
                m.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,
                        JobRules.FROST_GUARD_TICKS, JobRules.FROST_GUARD_AMPLIFIER, false, true));
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.SNOWFLAKE, m.getX(), m.getY() + m.getBbHeight() * 0.6, m.getZ(),
                        3, 0.25, 0.3, 0.25, 0.01);
            }
        }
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
