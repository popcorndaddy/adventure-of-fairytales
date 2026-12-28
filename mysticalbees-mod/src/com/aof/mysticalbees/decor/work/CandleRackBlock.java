package com.aof.mysticalbees.decor.work;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Candle Rack: a wooden dipping rack with four hooks over a drip tray. Hang a string on a hook for a wick, then dip
 * the wicks in wax: each piece of wax dips every wick on the rack once, and after two dips the candles hang to set for
 * 30 seconds. Dip them in honeycomb or beeswax for plain candles (add a dye before they set to colour them), Glow Wax
 * for Glow Wax Candles or Soul Wax for Soul Wax Candles. Take the finished candles off with an empty hand.
 */
public class CandleRackBlock extends HorizontalDirectionalBlock implements EntityBlock {
    static final VoxelShape NS = box(0, 0, 4, 16, 16, 12), EW = box(4, 0, 0, 12, 16, 16);

    public CandleRackBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return s.getValue(FACING).getAxis() == Direction.Axis.Z ? NS : EW; }

    @Override public InteractionResult use(BlockState s, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof CandleRackBlockEntity rack)) return InteractionResult.PASS;
        return rack.use(player, hand) ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.PASS;
    }

    @Override public void onRemove(BlockState s, Level level, BlockPos pos, BlockState n, boolean moved) {
        if (!s.is(n.getBlock()) && level.getBlockEntity(pos) instanceof CandleRackBlockEntity rack) rack.dropAll();
        super.onRemove(s, level, pos, n, moved);
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState s) { return new CandleRackBlockEntity(pos, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState s, BlockEntityType<T> type) {
        return level.isClientSide || type != Work.RACK_BE.get() ? null
                : (l, p, st, be) -> ((CandleRackBlockEntity) be).serverTick((ServerLevel) l);
    }
}
