package com.aof.industry.belt;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The Belt Post (owner, 20 Dec): holds a Drive Belt up on a run longer than one belt can stretch. Posts stack to make a
 *  taller one; only the top one has the fork for the pulleys. */
public class BeltPostBlock extends BaseEntityBlock {
    public static final BooleanProperty HEAD = BooleanProperty.create("head");
    private static final VoxelShape POLE = Block.box(6, 0, 6, 10, 16, 10), TOP = Shapes.or(Block.box(6, 0, 6, 10, 6, 10), Block.box(4, 6, 4, 12, 16, 12));

    public BeltPostBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(HEAD, true)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(HEAD); }
    private boolean top(BlockGetter l, BlockPos p) { return !l.getBlockState(p.above()).is(this); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(HEAD, top(c.getLevel(), c.getClickedPos())); }
    @Override public BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor l, BlockPos p, BlockPos np) {
        if (d != Direction.UP) return s;
        boolean head = !n.is(this);
        if (!head && l.getBlockEntity(p) instanceof BeltNode b) b.untieAll();       // the fork moved up: its belts come off
        return s.setValue(HEAD, head);
    }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return s.getValue(HEAD) ? TOP : POLE; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new BeltPostBlockEntity(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return l.isClientSide ? null : createTickerHelper(t, Registry.BELT_POST_BE.get(), BeltPostBlockEntity::serverTick);
    }
    @Override public void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moving) {
        if (!s.is(now.getBlock()) && l.getBlockEntity(p) instanceof BeltNode b) b.untieAll();
        super.onRemove(s, l, p, now, moving);
    }
}
