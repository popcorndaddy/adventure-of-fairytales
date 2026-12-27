package com.aof.mysticalbees.shrine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** A corner pillar, two blocks tall: a plinth and shaft, then a honey-glass lantern under a carved capital that the set's
 *  own block sits on. The lantern lights the shrine. */
public class ShrinePillarBlock extends TallShrineBlock {
    public ShrinePillarBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.POLISHED_DEEPSLATE).requiresCorrectToolForDrops().noOcclusion()
                        .lightLevel(s -> s.getValue(HALF) == DoubleBlockHalf.UPPER ? 13 : 0),
                Block.box(1, 0, 1, 15, 16, 15), Block.box(2, 0, 2, 14, 16, 14));
    }

    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return null; }
}
