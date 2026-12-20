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
            case HANG_UNDER -> hangUnder(level, ctx.origin());
            case ON_GROUND -> onGround(level, ctx.origin());
            case CAVE_CEILING -> caveCeiling(level, ctx.origin());
        };
        if (at == null) return false;
        Direction facing = kind.placement() == NestKind.Placement.ON_GROUND ? Direction.UP : Direction.DOWN;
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

    /** On the surface block, with two blocks of air above it. */
    private BlockPos onGround(WorldGenLevel level, BlockPos top) {
        if (!kind.host().test(level.getBlockState(top.below()))) return null;
        return level.getBlockState(top).isAir() && level.getBlockState(top.above()).isAir() ? top : null;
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
