package com.aof.mysticalbees.decor.work;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
 * The Hand Honey Spinner: a wooden tub with a basket inside and a crank on top. Put one comb in, then hold use on it
 * with an empty hand to turn the crank. After a dozen turns the comb is spun out: its wax and treats drop out of the
 * tub, the same as a Productive Bees centrifuge gives, and its honey runs out of the gate at the front into a Honey
 * Pot under it or in front of it, or stays in the tub to fill glass bottles. It is slow, so the centrifuge stays the
 * way to do it in bulk; the spinner is how you start, and a nice thing to have in a beekeeper's shed.
 */
public class HoneySpinnerBlock extends HorizontalDirectionalBlock implements EntityBlock {
    static final VoxelShape SHAPE = box(2, 0, 2, 14, 15, 14);

    public HoneySpinnerBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }

    @Override public InteractionResult use(BlockState s, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return level.getBlockEntity(pos) instanceof HoneySpinnerBlockEntity sp && sp.use(player, hand)
                ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.PASS;
    }

    @Override public void onRemove(BlockState s, Level level, BlockPos pos, BlockState n, boolean moved) {
        if (!s.is(n.getBlock()) && level.getBlockEntity(pos) instanceof HoneySpinnerBlockEntity sp && !sp.comb.isEmpty())
            net.minecraft.world.Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, sp.comb);
        super.onRemove(s, level, pos, n, moved);
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState s) { return new HoneySpinnerBlockEntity(pos, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState s, BlockEntityType<T> type) {
        return level.isClientSide && type == Work.SPINNER_BE.get() ? (l, p, st, be) -> ((HoneySpinnerBlockEntity) be).clientTick(l, p, st) : null;
    }
}
