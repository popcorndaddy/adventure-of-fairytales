package com.aof.mysticalbees.decor.work;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Observation Hive: a narrow glass-sided frame of comb where you can watch little bees crawl, busier by day and
 * clustered and slow at night. Set it against a hive or nest and it shows that hive's own bees: as many crawl on the
 * comb as are home inside (up to 6), and a comparator reads the count, so you can tell at a glance whether a hive is
 * full. On its own it keeps a small colony of three.
 */
public class ObservationHiveBlock extends HorizontalDirectionalBlock implements EntityBlock {
    static final VoxelShape NS = box(0, 0, 5, 16, 16, 11), EW = box(5, 0, 0, 11, 16, 16);

    public ObservationHiveBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return s.getValue(FACING).getAxis() == Direction.Axis.Z ? NS : EW; }

    @Override public boolean hasAnalogOutputSignal(BlockState s) { return true; }
    @Override public int getAnalogOutputSignal(BlockState s, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ObservationHiveBlockEntity o && o.linked ? o.bees : 0;
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState s) { return new ObservationHiveBlockEntity(pos, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState s, BlockEntityType<T> type) {
        return level.isClientSide || type != Work.OBSERVATION_BE.get() ? null
                : (l, p, st, be) -> ((ObservationHiveBlockEntity) be).serverTick((ServerLevel) l, p);
    }
}
