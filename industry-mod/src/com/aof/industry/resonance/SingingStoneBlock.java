package com.aof.industry.resonance;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BuddingAmethystBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

/**
 * Singing Stone, the heart of a Resonance pocket. Like budding amethyst it grows crystals on its faces, sliver to bloom to
 * cluster, never runs out, and can't be picked up (it drops nothing, even with Silk Touch, and breaks if pushed). It's a point
 * of interest, which is how the Resonance Compass finds it.
 */
public class SingingStoneBlock extends Block {
    public SingingStoneBlock(Properties p) { super(p); }

    @Override public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextDouble() >= ServerConfig.RESONANCE_GROWTH.get()) return;
        Direction d = Direction.values()[random.nextInt(6)];
        BlockPos at = pos.relative(d);
        BlockState there = level.getBlockState(at);
        Block next = null;
        if (BuddingAmethystBlock.canClusterGrowAtState(there)) next = Registry.RESONANCE_SLIVER.get();
        else if (there.is(Registry.RESONANCE_SLIVER.get()) && there.getValue(AmethystClusterBlock.FACING) == d) next = Registry.RESONANCE_BLOOM.get();
        else if (there.is(Registry.RESONANCE_BLOOM.get()) && there.getValue(AmethystClusterBlock.FACING) == d) next = Registry.RESONANCE_CLUSTER.get();
        if (next == null) return;
        level.setBlockAndUpdate(at, next.defaultBlockState().setValue(AmethystClusterBlock.FACING, d)
                .setValue(AmethystClusterBlock.WATERLOGGED, there.getFluidState().getType() == Fluids.WATER));
    }

    /** What grows on each face of the stone at pos, for the Inspector's Spectacles. */
    public static ResonanceRules.Stage[] faces(net.minecraft.world.level.BlockGetter level, BlockPos pos) {
        ResonanceRules.Stage[] out = new ResonanceRules.Stage[6];
        for (Direction d : Direction.values()) {
            BlockState s = level.getBlockState(pos.relative(d));
            boolean mine = s.hasProperty(AmethystClusterBlock.FACING) && s.getValue(AmethystClusterBlock.FACING) == d;
            out[d.ordinal()] = !mine ? ResonanceRules.Stage.NONE
                    : s.is(Registry.RESONANCE_CLUSTER.get()) ? ResonanceRules.Stage.CLUSTER
                    : s.is(Registry.RESONANCE_BLOOM.get()) ? ResonanceRules.Stage.BLOOM
                    : s.is(Registry.RESONANCE_SLIVER.get()) ? ResonanceRules.Stage.SLIVER : ResonanceRules.Stage.NONE;
        }
        return out;
    }
}
