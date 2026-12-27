package com.aof.mysticalbees.shrine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Shrine Core, two blocks tall: a hive of glowing honey glass in brass bands on a stepped stone base, and above it
 * a brass-framed bell jar where the caged bee sits. Right-click it with a Bee Cage holding a base bee, and with Nursery
 * Wax; right-click with an empty hand to start the ritual; sneak with an empty hand to take the cage and wax back.
 */
public class ShrineCoreBlock extends TallShrineBlock {
    public ShrineCoreBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.POLISHED_DEEPSLATE).requiresCorrectToolForDrops().noOcclusion()
                        .lightLevel(s -> s.getValue(HALF) == DoubleBlockHalf.LOWER ? 10 : 6),
                Block.box(0, 0, 0, 16, 16, 16), Block.box(4, 0, 4, 12, 13, 12));
    }

    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) {
        return s.getValue(HALF) == DoubleBlockHalf.LOWER ? new ShrineCoreBlockEntity(p, s) : null;
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState s, BlockEntityType<T> t) {
        return s.getValue(HALF) == DoubleBlockHalf.LOWER ? createTickerHelper(t, Shrine.CORE_BE.get(), ShrineCoreBlockEntity::tick) : null;
    }

    @Override public InteractionResult use(BlockState s, Level level, BlockPos pos, Player p, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        return level.getBlockEntity(lowerOf(s, pos)) instanceof ShrineCoreBlockEntity be ? be.use(p) : InteractionResult.PASS;
    }

    /** Breaking it gives back the cage and wax inside. */
    @Override public void onRemove(BlockState s, Level level, BlockPos pos, BlockState ns, boolean moving) {
        if (!s.is(ns.getBlock()) && level.getBlockEntity(pos) instanceof ShrineCoreBlockEntity be) be.dropContents();
        super.onRemove(s, level, pos, ns, moving);
    }
}
