package com.aof.industry.resonance;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BuddingAmethystBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

/**
 * Budding Resonance, the heart of a Resonance geode (it replaced the Singing Stone, owner 22 Dec). Like budding amethyst it grows
 * crystals on its faces, sliver to bloom to cluster, and can't be picked up (it drops nothing, even with Silk Touch, and breaks if
 * pushed). Walkthrough, 23 Dec: a pocket has only 1 to 4 of them and they never die; when a crystal it grew is drained dark, it
 * crumbles away and the Budding Resonance slowly grows a new one. Crystals on plain Resonance Blocks go dark for good. It's a point
 * of interest, which is how the Resonance Compass finds a live geode.
 */
public class BuddingResonanceBlock extends Block {
    public BuddingResonanceBlock(Properties p) { super(p); }

    @Override public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextDouble() >= ServerConfig.RESONANCE_GROWTH.get()) return;
        Direction d = Direction.values()[random.nextInt(6)];
        BlockPos at = pos.relative(d);
        BlockState there = level.getBlockState(at);
        Block next = null;
        boolean mine = there.hasProperty(AmethystClusterBlock.FACING) && there.getValue(AmethystClusterBlock.FACING) == d
                && there.hasProperty(ResonanceCrystalBlock.Drainable.DRAIN) && there.getValue(ResonanceCrystalBlock.Drainable.DRAIN) == 0;
        if (BuddingAmethystBlock.canClusterGrowAtState(there)) next = Registry.RESONANCE_SLIVER.get();
        else if (mine && there.is(Registry.RESONANCE_SLIVER.get())) next = Registry.RESONANCE_BLOOM.get();
        else if (mine && there.is(Registry.RESONANCE_BLOOM.get())) next = Registry.RESONANCE_CLUSTER.get();
        if (next == null) return;
        level.setBlockAndUpdate(at, next.defaultBlockState().setValue(AmethystClusterBlock.FACING, d)
                .setValue(AmethystClusterBlock.WATERLOGGED, there.getFluidState().getType() == Fluids.WATER));
    }

    /** A crystal at pos has just gone dark: on a Budding Resonance it crumbles away so a new one can grow there; on a plain block it
     *  stays dark for good. */
    public static void exhaust(Level level, BlockPos pos, BlockState crystal) {
        if (!crystal.hasProperty(AmethystClusterBlock.FACING)) return;
        BlockPos root = pos.relative(crystal.getValue(AmethystClusterBlock.FACING).getOpposite());
        if (level.getBlockState(root).is(Registry.BUDDING_RESONANCE.get())) level.destroyBlock(pos, false);
    }
}
