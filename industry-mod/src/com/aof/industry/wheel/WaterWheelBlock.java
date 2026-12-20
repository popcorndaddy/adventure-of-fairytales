package com.aof.industry.wheel;

import com.aof.industry.Registry;
import com.aof.industry.machine.MachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Water Wheel (redesign v2 §3, Ch 4): one block on the side of a machine that can be turned. Moving water above,
 * below or beside it turns the wheel, and the wheel turns that one machine for free. FACING = away from the machine.
 */
public class WaterWheelBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape ALONG_Z = Block.box(0, 0, 3, 16, 16, 13), ALONG_X = Block.box(3, 0, 0, 13, 16, 16);

    public WaterWheelBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)); }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) {
        if (c.getClickedFace().getAxis().isVertical()) return null;
        BlockState s = defaultBlockState().setValue(FACING, c.getClickedFace());
        return canSurvive(s, c.getLevel(), c.getClickedPos()) ? s : null;
    }
    @Override public boolean canSurvive(BlockState s, LevelReader l, BlockPos p) {
        Direction out = s.getValue(FACING);
        BlockPos at = p.relative(out.getOpposite());
        return l.getBlockEntity(at) instanceof MachineBlockEntity || l.getBlockState(at).isFaceSturdy(l, at, out);
    }
    @Override public BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor l, BlockPos p, BlockPos np) {
        return d == s.getValue(FACING).getOpposite() && !canSurvive(s, l, p) ? Blocks.AIR.defaultBlockState() : s;
    }
    @Override public BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACING, r.rotate(s.getValue(FACING))); }
    @Override public BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(FACING))); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        return s.getValue(FACING).getAxis() == Direction.Axis.Z ? ALONG_Z : ALONG_X;
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new WaterWheelBlockEntity(pos, state); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return createTickerHelper(t, Registry.WATER_WHEEL_BE.get(), l.isClientSide ? WaterWheelBlockEntity::clientTick : WaterWheelBlockEntity::serverTick);
    }
}
