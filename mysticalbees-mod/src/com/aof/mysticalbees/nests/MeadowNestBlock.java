package com.aof.mysticalbees.nests;

import cy.jdkdigital.productivebees.common.block.SolitaryNest;
import cy.jdkdigital.productivebees.common.block.entity.SolitaryNestBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * A wild Meadow Bee nest, hanging under oak and birch leaves. It is a Productive Bees nest (its bee cages, Honey Treats
 * and JEI nest pages work on it), holding up to three bees; when empty it slowly refills with Meadow Bees on its own.
 */
public class MeadowNestBlock extends SolitaryNest {
    public MeadowNestBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.BEE_NEST));
        registerDefaultState(defaultBlockState().setValue(BlockStateProperties.FACING, Direction.DOWN));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MeadowNestBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, MeadowNest.BLOCK_ENTITY.get(), MeadowNestBlockEntity::tick);
    }

    /** Hung from the underside of a block, the opening faces down like the wild ones; anywhere else it faces the
     *  player as Productive Bees' nests do, so its bees always have air to fly out into. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        if (ctx.getClickedFace() == Direction.DOWN) return defaultBlockState().setValue(BlockStateProperties.FACING, Direction.DOWN);
        return super.getStateForPlacement(ctx);
    }
}
