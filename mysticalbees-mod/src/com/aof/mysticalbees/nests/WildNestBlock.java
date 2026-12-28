package com.aof.mysticalbees.nests;

import cy.jdkdigital.productivebees.common.block.SolitaryNest;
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

/** A wild nest of one of our species, built on Productive Bees' nest block. */
public class WildNestBlock extends SolitaryNest {
    public final NestKind kind;

    public WildNestBlock(NestKind kind) {
        super(props(kind));
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(BlockStateProperties.FACING,
                (kind.placement() == NestKind.Placement.ON_GROUND || kind.placement() == NestKind.Placement.HIGH_GROUND) ? Direction.UP : Direction.DOWN));
    }

    /** A Dragon Bee Nest shrugs off a dragon's claws and breath (owner, 28 Dec: "needs to be invincible to dragons
     *  breaking them"): Ice and Fire's dragons leave alone blocks as blast-proof as obsidian or better. */
    private static BlockBehaviour.Properties props(NestKind kind) {
        BlockBehaviour.Properties p = BlockBehaviour.Properties.copy(Blocks.BEE_NEST).lightLevel(st -> kind.light());
        return kind.placement() == NestKind.Placement.DRAGON_HOARD ? p.strength(2.0F, 3600000.0F) : p;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WildNestBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, WildNest.BLOCK_ENTITY.get(), WildNestBlockEntity::tick);
    }

    /** Hung from the underside of a block the opening faces down, as the wild ones do; anywhere else it faces the
     *  player as Productive Bees' nests do, so its bees always have air to fly out into. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        if (ctx.getClickedFace() == Direction.DOWN) return defaultBlockState().setValue(BlockStateProperties.FACING, Direction.DOWN);
        return super.getStateForPlacement(ctx);
    }
}
