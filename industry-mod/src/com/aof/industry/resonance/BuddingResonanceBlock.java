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
 * pushed). Unlike amethyst it doesn't last for ever: once a crystal it grew is drained dark, it turns to a plain Resonance Block
 * and grows no more (unless the server config lets drained geodes regrow). It's a point of interest, which is how the Resonance
 * Compass finds a live geode.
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

    /** A crystal at pos has just gone dark: the Budding Resonance it grew from stops growing (turns to a Resonance Block). */
    public static void exhaust(Level level, BlockPos pos, BlockState crystal) {
        if (ServerConfig.GEODES_REGROW.get() || !crystal.hasProperty(AmethystClusterBlock.FACING)) return;
        BlockPos root = pos.relative(crystal.getValue(AmethystClusterBlock.FACING).getOpposite());
        if (level.getBlockState(root).is(Registry.BUDDING_RESONANCE.get())) level.setBlockAndUpdate(root, Registry.RESONANCE_BLOCK.get().defaultBlockState());
    }

    /** What grows on each face of the block at pos, for the Inspector's Spectacles. */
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
