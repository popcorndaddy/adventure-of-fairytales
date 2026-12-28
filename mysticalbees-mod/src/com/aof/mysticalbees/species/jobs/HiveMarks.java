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
 * The jobs that work from the hive itself rather than from one bee's visit: an Ember Bee hive sets hostile mobs near it
 * alight (ember_guard; owner, 27 Dec: "b"), an Echo Bee hive quiets the sculk near it (quiet_sculk), a Frost Bee hive
 * slows hostile mobs near it (frost_guard, batch 3; owner, 22 Dec: "the option for slowing hostiles is awesome"), and
 * any other job a hive's bees mark it with (the crop bees' jobs, the Glow, Grave and Cinder Bees; {@link #mark}). A bee working near its hive
 * marks it (BeeJobGoal); a mark lasts a while after the bees go inside and is dropped when the hive is gone. Nothing
 * here is saved: marks come back as soon as the bees fly again after a restart.
 */
public final class HiveMarks {
    /** How long a mark lasts after the last bee of that hive worked (5 minutes): bees stay in the hive for minutes. */
    static final long LASTS = 6000;

    private static final Map<ResourceKey<Level>, Map<Long, Long>> EMBER = new HashMap<>();
    /** Every other job's marks, by job name. */
    private static final Map<String, Map<ResourceKey<Level>, Map<Long, Long>>> JOBS = new HashMap<>();
    /** When each spot (job, dimension, a 4 block cell) last saw that job worked, for {@link #claim}. */
    private static final Map<String, Long> WORKED = new HashMap<>();
    private static final Map<ResourceKey<Level>, Map<Long, Long>> QUIET = new HashMap<>();
    private static final Map<ResourceKey<Level>, Map<Long, Long>> FROST = new HashMap<>();
    private static final Map<ResourceKey<Level>, Map<Long, Long>> MOON = new HashMap<>();
    private static final Map<ResourceKey<Level>, Map<Long, Long>> THUNDER = new HashMap<>();

    static void markEmber(ServerLevel level, BlockPos hive) {
        EMBER.computeIfAbsent(level.dimension(), k -> new HashMap<>()).put(hive.asLong(), level.getGameTime() + LASTS);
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

    /** The Grove and Wraith Bees' guards (rework batch 3), kept like the others: hive -> when the mark runs out. */
    static final Map<ResourceKey<Level>, Map<Long, Long>> THORN = new HashMap<>(), SOUL = new HashMap<>();

    static void markGuard(ServerLevel level, BlockPos hive, Map<ResourceKey<Level>, Map<Long, Long>> marks) {
        marks.computeIfAbsent(level.dimension(), k -> new HashMap<>()).put(hive.asLong(), level.getGameTime() + LASTS);
    }

    static void markThunder(ServerLevel level, BlockPos hive) {
        THUNDER.computeIfAbsent(level.dimension(), k -> new HashMap<>()).put(hive.asLong(), level.getGameTime() + LASTS);
    }

    /** Marks a hive as working at {@code job} for a while (its bees are out and content). */
    public static void mark(ServerLevel level, BlockPos hive, String job) {
        mark(level, hive, job, LASTS);
    }

    /**
     * A guard's mark lasts through the night that follows the bees' last work (half a day), so the Glow Bee's spawn guard
     * and the Deepslate Bee's blast guard keep a hive safe while its bees sleep, as long as they worked that day.
     */
    public static final long GUARD_LASTS = 13000;

    public static void mark(ServerLevel level, BlockPos hive, String job, long lasts) {
        JOBS.computeIfAbsent(job, j -> new HashMap<>()).computeIfAbsent(level.dimension(), k -> new HashMap<>())
                .put(hive.asLong(), level.getGameTime() + lasts);
    }

    /** Working hives with {@code job}. */
    public static Set<BlockPos> hives(ServerLevel level, String job) {
        Map<ResourceKey<Level>, Map<Long, Long>> m = JOBS.get(job);
        return m == null ? new HashSet<>() : live(level, m);
    }

    /** Is a hive working at {@code job} within {@code range} blocks of {@code pos}? Two such hives count as one. */
    public static boolean near(ServerLevel level, BlockPos pos, String job, int range) {
        Map<ResourceKey<Level>, Map<Long, Long>> m = JOBS.get(job);
        if (m == null || !m.containsKey(level.dimension())) return false;
        double r2 = (double) range * range;
        for (BlockPos hive : live(level, m)) if (hive.getCenter().distanceToSqr(pos.getCenter()) <= r2) return true;
        return false;
    }

    /** Like {@link #near}, but a hive never counts for itself (a Cinder Bee hive warms its neighbours, not itself). */
    public static boolean nearOther(ServerLevel level, BlockPos pos, String job, int range) {
        Map<ResourceKey<Level>, Map<Long, Long>> m = JOBS.get(job);
        if (m == null || !m.containsKey(level.dimension())) return false;
        double r2 = (double) range * range;
        for (BlockPos hive : live(level, m))
            if (!hive.equals(pos) && hive.getCenter().distanceToSqr(pos.getCenter()) <= r2) return true;
        return false;
    }

    /**
     * One hive's turn at a block job: true when no hive with the same job worked near this hive lately, so two hives with
     * one job in one spot, or many bees of one hive, still do that job only once (owner, 27 Dec: no stacking).
     */
    public static boolean claim(ServerLevel level, BlockPos hive, String job) {
        String key = job + "@" + level.dimension().location() + "@" + BlockPos.asLong(hive.getX() >> 3, hive.getY() >> 3, hive.getZ() >> 3);
        long now = level.getGameTime();
        Long last = WORKED.get(key);
        if (last != null && !JobRules.claimFree(last, now)) return false;
        if (WORKED.size() > 8192) WORKED.clear();
        WORKED.put(key, now);
        return true;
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
        EMBER.clear();
        JOBS.clear();
        WORKED.clear();
        QUIET.clear();
        FROST.clear();
        MOON.clear();
        THUNDER.clear();
        THORN.clear();
        SOUL.clear();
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

    /** thorn_guard: hostile mobs within 6 blocks of a Grove hive are held by roots for a second and take 1 point of
     *  thorn damage, every 3 seconds. */
    @SubscribeEvent
    public static void onThornTick(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.level instanceof ServerLevel level)
                || level.getGameTime() % JobRules.THORN_GUARD_EVERY != 0 || !THORN.containsKey(level.dimension())) return;
        Set<Integer> done = new HashSet<>();
        for (BlockPos hive : live(level, THORN))
            for (var m : guarded(level, hive, JobRules.THORN_GUARD_RANGE)) {
                if (!done.add(m.getId())) continue;
                m.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,
                        JobRules.THORN_HOLD_TICKS, JobRules.THORN_HOLD_AMPLIFIER, false, true));
                m.hurt(level.damageSources().sweetBerryBush(), JobRules.THORN_DAMAGE);
                level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK,
                                net.minecraft.world.level.block.Blocks.ROOTED_DIRT.defaultBlockState()),
                        m.getX(), m.getY() + 0.1, m.getZ(), 10, 0.3, 0.05, 0.3, 0.05);
            }
    }

    /** soul_guard: hostile mobs within 8 blocks of a Wraith hive glow and are weakened for 10 seconds, renewed every 3. */
    @SubscribeEvent
    public static void onSoulTick(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.level instanceof ServerLevel level)
                || level.getGameTime() % JobRules.SOUL_GUARD_EVERY != 0 || !SOUL.containsKey(level.dimension())) return;
        for (BlockPos hive : live(level, SOUL))
            for (var m : guarded(level, hive, JobRules.SOUL_GUARD_RANGE)) {
                boolean fresh = !m.hasEffect(net.minecraft.world.effect.MobEffects.GLOWING);
                m.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.GLOWING, JobRules.SOUL_GUARD_TICKS, 0, false, false));
                m.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WEAKNESS, JobRules.SOUL_GUARD_TICKS, 0, false, true));
                if (fresh) level.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL, m.getX(), m.getY() + m.getBbHeight() * 0.7, m.getZ(),
                        3, 0.25, 0.3, 0.25, 0.02);
            }
    }

    /** The hostile, unprotected mobs in range of a hive, when its area is loaded. */
    private static java.util.List<net.minecraft.world.entity.Mob> guarded(ServerLevel level, BlockPos hive, int r) {
        var box = new net.minecraft.world.phys.AABB(hive).inflate(r);
        if (!level.hasChunksAt(BlockPos.containing(box.minX, box.minY, box.minZ), BlockPos.containing(box.maxX, box.maxY, box.maxZ)))
            return java.util.List.of();
        return level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, box, m -> m.isAlive()
                && JobRules.guards(m instanceof net.minecraft.world.entity.monster.Enemy, BeeJobGoal.protectedMob(m),
                        m.distanceToSqr(hive.getX() + 0.5, hive.getY() + 0.5, hive.getZ() + 0.5), r));
    }

    /** ember_guard: hostile mobs within 6 blocks of an Ember hive catch fire for 4 seconds, every 2 seconds. */
    @SubscribeEvent
    public static void onEmberTick(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.level instanceof ServerLevel level)
                || level.getGameTime() % JobRules.EMBER_GUARD_EVERY != 0 || !EMBER.containsKey(level.dimension())) return;
        int r = JobRules.EMBER_GUARD_RANGE;
        Set<Integer> done = new HashSet<>();   // two Ember hives by one mob still light it once
        for (BlockPos hive : live(level, EMBER)) {
            var box = new net.minecraft.world.phys.AABB(hive).inflate(r);
            if (!level.hasChunksAt(BlockPos.containing(box.minX, box.minY, box.minZ), BlockPos.containing(box.maxX, box.maxY, box.maxZ))) continue;
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, box)) {
                double d = m.distanceToSqr(hive.getX() + 0.5, hive.getY() + 0.5, hive.getZ() + 0.5);
                if (!m.isAlive() || done.contains(m.getId()) || m.isInWaterRainOrBubble()
                        || !JobRules.emberGuardBurns(m instanceof net.minecraft.world.entity.monster.Enemy, BeeJobGoal.protectedMob(m), m.fireImmune(), d)) continue;
                done.add(m.getId());
                m.setSecondsOnFire(JobRules.EMBER_FIRE_SECONDS);
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, m.getX(), m.getY() + m.getBbHeight() * 0.5, m.getZ(),
                        4, 0.25, 0.3, 0.25, 0.01);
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
