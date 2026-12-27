package com.aof.mysticalbees.species;

import com.aof.mysticalbees.species.jobs.HiveMarks;
import com.aof.mysticalbees.species.jobs.JobRules;
import cy.jdkdigital.productivebees.common.block.entity.AdvancedBeehiveBlockEntityAbstract;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * What surrounds a hive, for species/Relations: the other hives near it and who lives in them, a Moonpetal or a
 * steaming pot near it, a working Moon Bee hive, and its Calm Hive upgrade. Only loaded chunks are read, and each
 * hive's answer is kept for two seconds, so many bees of one hive share one look.
 */
public final class HiveSurvey {
    /** One look around a hive. {@code neighbours} are the other hives within 8 blocks. */
    public record Look(List<Relations.Neighbour> neighbours, boolean moonpetalNear, boolean moonHiveNear,
                       boolean thunderHiveNear, boolean calmUpgrade, long at) {}

    static final int KEEP = 40;
    private static final Map<ResourceKey<Level>, Map<Long, Look>> CACHE = new HashMap<>();

    public static Look around(ServerLevel level, BlockPos hive) {
        long now = level.getGameTime();
        Map<Long, Look> m = CACHE.computeIfAbsent(level.dimension(), k -> new HashMap<>());
        Look old = m.get(hive.asLong());
        if (old != null && now - old.at() < KEEP) return old;
        if (m.size() > 4096) m.clear();
        Look look = look(level, hive, now);
        m.put(hive.asLong(), look);
        return look;
    }

    /** A new look, ignoring the kept one (for the self-test, which changes blocks within one tick). */
    public static Look fresh(ServerLevel level, BlockPos hive) {
        return look(level, hive, level.getGameTime());
    }

    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void onServerStopped(net.minecraftforge.event.server.ServerStoppedEvent e) {
        CACHE.clear();
        PAIR_CACHE.clear();
    }

    private static Look look(ServerLevel level, BlockPos hive, long now) {
        int r = Relations.CROWD_RANGE;
        List<BlockPos> pots = steamPots(level, hive, Relations.POT_RANGE);
        List<Relations.Neighbour> near = new ArrayList<>();
        boolean thunder = false;
        for (Map.Entry<BlockPos, Set<String>> e : hivesNear(level, hive, r).entrySet()) {
            BlockPos other = e.getKey();
            if (other.equals(hive)) continue;
            double d = Math.sqrt(other.distSqr(hive));
            boolean potBetween = false;
            for (BlockPos pot : pots)
                if (pot.distSqr(other) <= (double) Relations.POT_RANGE * Relations.POT_RANGE) { potBetween = true; break; }
            near.add(new Relations.Neighbour(e.getValue(), d, potBetween, muffled(level, other)));
            if (d <= Relations.GOOD_RANGE && e.getValue().contains("thunder_bee")) thunder = true;
        }
        return new Look(near, blockNear(level, hive, Relations.MOONPETAL_RANGE, SpeciesItems.MOONPETAL.get()),
                JobRules.night(level.getDayTime()) && HiveMarks.moonHiveWithin(level, hive, JobRules.MOON_CALM_RANGE),
                thunder, calmUpgrade(level, hive) || com.aof.mysticalbees.still.TonicMarks.calm(level, hive), now);
    }

    /** A hive muffled with wool or carpet against any side but its front (the side bees fly out of). */
    public static boolean muffled(ServerLevel level, BlockPos hive) {
        var state = level.getBlockState(hive);
        net.minecraft.core.Direction front = state.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)
                ? state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING) : null;
        for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
            if (d == front) continue;
            var s = level.getBlockState(hive.relative(d));
            if (s.is(net.minecraft.tags.BlockTags.WOOL) || s.is(net.minecraft.tags.BlockTags.WOOL_CARPETS)) return true;
        }
        return false;
    }

    /**
     * Every hive (vanilla or Productive Bees, and our wild nests) within {@code range} blocks of {@code pos}, with the
     * kinds of our bees that live in it: those inside, read from Productive Bees' hive list, and those out flying that
     * call it home. Only loaded chunks are read.
     */
    public static Map<BlockPos, Set<String>> hivesNear(ServerLevel level, BlockPos pos, int range) {
        Map<BlockPos, Set<String>> out = new HashMap<>();
        double r2 = (double) range * range;
        for (int cx = (pos.getX() - range) >> 4; cx <= (pos.getX() + range) >> 4; cx++)
            for (int cz = (pos.getZ() - range) >> 4; cz <= (pos.getZ() + range) >> 4; cz++) {
                if (!level.hasChunk(cx, cz)) continue;
                for (BlockEntity be : level.getChunk(cx, cz).getBlockEntities().values()) {
                    if (!(be instanceof BeehiveBlockEntity) || be.getBlockPos().distSqr(pos) > r2) continue;
                    Set<String> kinds = new HashSet<>();
                    if (be instanceof AdvancedBeehiveBlockEntityAbstract adv)
                        for (var in : adv.getBeeList()) kinds.add(path(in.nbt.getString("id")));
                    out.put(be.getBlockPos().immutable(), kinds);
                }
            }
        if (out.isEmpty()) return out;
        AABB box = new AABB(pos).inflate(range + 24);
        for (MysticalBee bee : level.getEntitiesOfClass(MysticalBee.class, box)) {
            BlockPos home = bee.getHivePos();
            Set<String> kinds = home == null ? null : out.get(home);
            if (kinds != null) kinds.add(path(bee.speciesId()));
        }
        return out;
    }

    private static final Map<ResourceKey<Level>, Map<Long, long[]>> PAIR_CACHE = new HashMap<>();

    /**
     * Are Meadow and Bloom Bees both at home within 8 blocks of a crop (Relations: "crops near both reach Thriving
     * faster")? Kept five seconds per few blocks, since bees visit the same patch again and again.
     */
    public static boolean meadowAndBloomNear(ServerLevel level, BlockPos crop) {
        long now = level.getGameTime();
        long key = BlockPos.asLong(crop.getX() >> 2, crop.getY() >> 2, crop.getZ() >> 2);
        Map<Long, long[]> m = PAIR_CACHE.computeIfAbsent(level.dimension(), k -> new HashMap<>());
        long[] old = m.get(key);
        if (old != null && now - old[0] < 100) return old[1] == 1;
        boolean meadow = false, bloom = false;
        for (Set<String> kinds : hivesNear(level, crop, Relations.GOOD_RANGE).values()) {
            meadow |= kinds.contains("meadow_bee");
            bloom |= kinds.contains("bloom_bee");
        }
        if (m.size() > 4096) m.clear();
        m.put(key, new long[]{now, meadow && bloom ? 1 : 0});
        return meadow && bloom;
    }

    static String path(String id) {
        return id.substring(id.indexOf(':') + 1);
    }

    /** Water cauldrons over a lit campfire (the steam garden's steaming pot) within {@code range} blocks. */
    static List<BlockPos> steamPots(ServerLevel level, BlockPos hive, int range) {
        List<BlockPos> out = new ArrayList<>();
        BlockPos from = hive.offset(-range, -range, -range), to = hive.offset(range, range, range);
        if (!level.hasChunksAt(from, to)) return out;
        for (BlockPos p : BlockPos.betweenClosed(from, to))
            if (steamPot(level, p)) out.add(p.immutable());
        return out;
    }

    /** A water cauldron right on top of a lit campfire (or soul campfire). */
    public static boolean steamPot(ServerLevel level, BlockPos p) {
        if (!level.getBlockState(p).is(Blocks.WATER_CAULDRON)) return false;
        BlockState below = level.getBlockState(p.below());
        return below.is(net.minecraft.tags.BlockTags.CAMPFIRES) && below.getValue(CampfireBlock.LIT);
    }

    static boolean blockNear(ServerLevel level, BlockPos hive, int range, net.minecraft.world.level.block.Block block) {
        BlockPos from = hive.offset(-range, -range, -range), to = hive.offset(range, range, range);
        if (!level.hasChunksAt(from, to)) return false;
        for (BlockPos p : BlockPos.betweenClosed(from, to)) if (level.getBlockState(p).is(block)) return true;
        return false;
    }

    // ---------------------------------------------------------------- the Calm Hive upgrade
    /** Each hive class's getUpgradeCount(Item), looked up once (empty for hives without upgrade slots). */
    private static final Map<Class<?>, java.util.Optional<java.lang.reflect.Method>> UPGRADE_COUNT = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * Does this hive have a Calm Hive upgrade in its upgrade slots? Productive Bees counts upgrades through its library
     * (ProductiveLib); it is asked by name, so this mod needs no compile-time link to that library.
     */
    public static boolean calmUpgrade(ServerLevel level, BlockPos hive) {
        BlockEntity be = level.getBlockEntity(hive);
        if (be == null) return false;
        var m = UPGRADE_COUNT.computeIfAbsent(be.getClass(), c -> {
            try { return java.util.Optional.of(c.getMethod("getUpgradeCount", net.minecraft.world.item.Item.class)); }
            catch (NoSuchMethodException e) { return java.util.Optional.empty(); }   // a vanilla beehive or a wild nest
        });
        if (m.isEmpty()) return false;
        try {
            return ((Integer) m.get().invoke(be, SpeciesItems.CALM_HIVE_UPGRADE.get())) > 0;
        } catch (ReflectiveOperationException | ClassCastException e) {
            return false;
        }
    }

    private HiveSurvey() {}
}
