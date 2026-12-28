package com.aof.mysticalbees.nests;

import com.aof.mysticalbees.MysticalBees;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Places one kind of wild nest with its starting bees. How often it is tried is that kind's config line; the placed
 * feature's biome filter decides where. Placement follows the kind: under a canopy, on the ground or on a cave ceiling.
 */
public class WildNestFeature extends Feature<NoneFeatureConfiguration> {
    /** How far the feature walks through a canopy or up to a ceiling. */
    static final int MAX_WALK = 12;

    private final NestKind kind;

    public WildNestFeature(NestKind kind) {
        super(NoneFeatureConfiguration.CODEC);
        this.kind = kind;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource random = ctx.random();
        if (random.nextInt(Math.max(1, kind.chunks().getAsInt())) != 0) return false;
        BlockPos at = switch (kind.placement()) {
            case DRAGON_HOARD -> null;   // placed beside a sleeping stage 5 dragon instead (dragon/DragonNests)
            case HANG_UNDER -> hangUnder(level, ctx.origin());
            case ON_GROUND -> onGroundTries(level, ctx.origin(), random, Integer.MIN_VALUE);
            case HIGH_GROUND -> onGroundTries(level, ctx.origin(), random, com.aof.mysticalbees.species.jobs.JobRules.MOON_NEST_Y);
            case CAVE_CEILING -> caveCeilingTries(level, ctx.origin(), random);
            case NETHER_FLOOR -> floorTries(level, ctx.origin(), random, 32, 112);
            // the deep dark in the Overworld; in another dimension (Deeper and Darker's Otherside) its own floors
            case DEEP_FLOOR -> level.getLevel().dimension() == net.minecraft.world.level.Level.OVERWORLD
                    ? floorTries(level, ctx.origin(), random, -56, 0)
                    : floorTries(level, ctx.origin(), random, level.getMinBuildHeight() + 8, level.getMinBuildHeight() + 120);
        };
        if (at == null) return false;
        Direction facing = kind.placement() == NestKind.Placement.HANG_UNDER || kind.placement() == NestKind.Placement.CAVE_CEILING
                ? Direction.DOWN : Direction.UP;
        BlockState state = WildNest.ALL.get(kind.path()).block().get().defaultBlockState().setValue(BlockStateProperties.FACING, facing);
        level.setBlock(at, state, 2);
        if (level.getBlockEntity(at) instanceof WildNestBlockEntity nest) {
            int bees = kind.minBees() + random.nextInt(kind.maxBees() - kind.minBees() + 1);
            for (int i = 0; i < bees; i++) {
                CompoundTag tag = new CompoundTag();
                tag.putString("id", MysticalBees.MODID + ":" + kind.beePath());
                nest.addBee(tag, random.nextInt(599), 600, null, kind.beeName());
            }
        }
        return true;
    }

    /** From just above the top block, down through the canopy to the first air with air below it. */
    private BlockPos hangUnder(WorldGenLevel level, BlockPos top) {
        BlockPos.MutableBlockPos p = top.below().mutable();
        if (!kind.host().test(level.getBlockState(p))) return null;
        for (int i = 0; i < MAX_WALK && kind.host().test(level.getBlockState(p)); i++) p.move(Direction.DOWN);
        if (!level.getBlockState(p).isAir() || !kind.host().test(level.getBlockState(p.above()))) return null;
        return level.getBlockState(p.below()).isAir() ? p.immutable() : null;   // room for bees to fly out
    }

    /** Surface spots tried in the chunk; a flower, grass or water on one spot is common, so one is rarely enough. */
    static final int GROUND_TRIES = 8;

    /**
     * A surface spot in the chunk on a host block. The chunk's rarity roll has already passed, so these tries only find
     * a spot; they don't make nests more common (the review found one try missed most of the time in flower forests).
     */
    private BlockPos onGroundTries(WorldGenLevel level, BlockPos origin, RandomSource random, int minY) {
        for (int i = 0; i < GROUND_TRIES; i++) {
            int x = (origin.getX() & ~15) + random.nextInt(16), z = (origin.getZ() & ~15) + random.nextInt(16);
            BlockPos top = new BlockPos(x, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z), z);
            if (top.getY() < minY || !level.getBiome(top).is(biomeTag())) continue;
            BlockPos at = onGround(level, top);
            if (at != null) return at;
        }
        return null;
    }

    /** On a host block at the surface. A small plant or snow layer on the spot is replaced; above it there is room. */
    private BlockPos onGround(WorldGenLevel level, BlockPos top) {
        if (!kind.host().test(level.getBlockState(top.below()))) return null;
        return roomFor(level.getBlockState(top)) && roomFor(level.getBlockState(top.above())) ? top : null;
    }

    /** Air, or a plant or snow layer a nest can take the place of (never water or lava). */
    private static boolean roomFor(BlockState s) {
        return s.isAir() || (s.canBeReplaced() && s.getFluidState().isEmpty());
    }

    private net.minecraft.tags.TagKey<net.minecraft.world.level.biome.Biome> biomeTag() {
        return net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BIOME,
                new net.minecraft.resources.ResourceLocation(MysticalBees.MODID, "has_" + kind.path()));
    }

    /** Tries this many underground points in the chunk; most points are inside rock, so one is rarely enough. */
    static final int CAVE_TRIES = 24;

    /**
     * A ceiling spot somewhere in the chunk between y -40 and 40 (where lush caves are), checked against the nest's
     * biome tag. The chunk's rarity roll has already passed, so these tries only find a spot; they don't make nests
     * more common.
     */
    private BlockPos caveCeilingTries(WorldGenLevel level, BlockPos origin, RandomSource random) {
        for (int i = 0; i < CAVE_TRIES; i++) {
            BlockPos start = new BlockPos((origin.getX() & ~15) + random.nextInt(16), -40 + random.nextInt(81),
                    (origin.getZ() & ~15) + random.nextInt(16));   // stays inside this chunk
            if (!level.getBiome(start).is(biomeTag())) continue;
            BlockPos at = caveCeiling(level, start);
            if (at != null) return at;
        }
        return null;
    }

    /**
     * A floor spot somewhere in the chunk between minY and maxY, checked against the nest's biome tag: the Nether has a
     * roof, and the deep dark is underground, so neither can use the surface height. The chunk's rarity roll has
     * already passed, so these tries only find a spot.
     */
    private BlockPos floorTries(WorldGenLevel level, BlockPos origin, RandomSource random, int minY, int maxY) {
        for (int i = 0; i < CAVE_TRIES; i++) {
            BlockPos start = new BlockPos((origin.getX() & ~15) + random.nextInt(16), minY + random.nextInt(maxY - minY + 1),
                    (origin.getZ() & ~15) + random.nextInt(16));   // stays inside this chunk
            if (!level.getBiome(start).is(biomeTag())) continue;
            BlockPos at = floor(level, start);
            if (at != null) return at;
        }
        return null;
    }

    /** From an open point, down through air (or a small plant) to a host floor, with room above the nest. */
    private BlockPos floor(WorldGenLevel level, BlockPos start) {
        if (!roomFor(level.getBlockState(start))) return null;
        BlockPos.MutableBlockPos p = start.mutable();
        for (int i = 0; i < MAX_WALK && roomFor(level.getBlockState(p.below())); i++) p.move(Direction.DOWN);
        if (!kind.host().test(level.getBlockState(p.below()))) return null;
        return roomFor(level.getBlockState(p.above())) ? p.immutable() : null;
    }

    /** From an underground point, up through air to a host ceiling, with air below the nest. */
    private BlockPos caveCeiling(WorldGenLevel level, BlockPos start) {
        if (!level.getBlockState(start).isAir()) return null;
        BlockPos.MutableBlockPos p = start.mutable();
        for (int i = 0; i < MAX_WALK && level.getBlockState(p.above()).isAir(); i++) p.move(Direction.UP);
        if (!kind.host().test(level.getBlockState(p.above()))) return null;
        return level.getBlockState(p.below()).isAir() ? p.immutable() : null;
    }
}
