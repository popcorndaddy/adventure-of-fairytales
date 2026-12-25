package com.aof.industry.blueprint;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

/**
 * The Builder's Stake (spec, piece 4): an oak post with the Blueprint pinned to it, set by using a Blueprint on the ground. The
 * building's outline stays on every block still missing; right-click it to see what's left. Break it to get the Blueprint back.
 * It has no item of its own and drops nothing but the Blueprint.
 */
public class BuildersStakeBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 15, 11);

    public BuildersStakeBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Override public boolean canSurvive(BlockState s, LevelReader l, BlockPos p) { return Block.canSupportCenter(l, p.below(), Direction.UP) || !l.getBlockState(p.below()).isAir(); }
    @Override public BlockState updateShape(BlockState s, Direction d, BlockState n, net.minecraft.world.level.LevelAccessor l, BlockPos p, BlockPos np) {
        return d == Direction.DOWN && !canSurvive(s, l, p) ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : s;
    }
    @Override public ItemStack getCloneItemStack(BlockGetter l, BlockPos p, BlockState s) {
        return l.getBlockEntity(p) instanceof BuildersStakeBlockEntity e ? e.blueprint().copy() : ItemStack.EMPTY;
    }

    @Nullable @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new BuildersStakeBlockEntity(p, s); }
    @Nullable @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return l.isClientSide ? null : createTickerHelper(t, Registry.BUILDERS_STAKE_BE.get(), BuildersStakeBlockEntity::serverTick);
    }

    @Override public InteractionResult use(BlockState s, Level level, BlockPos p, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(p) instanceof BuildersStakeBlockEntity e)) return InteractionResult.PASS;
        if (!level.isClientSide) e.tell(player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override public void onRemove(BlockState s, Level level, BlockPos p, BlockState now, boolean moved) {
        if (!s.is(now.getBlock()) && level.getBlockEntity(p) instanceof BuildersStakeBlockEntity e && !e.blueprint().isEmpty())
            net.minecraft.world.Containers.dropItemStack(level, p.getX() + .5, p.getY() + .5, p.getZ() + .5, e.blueprint().copy());
        super.onRemove(s, level, p, now, moved);
    }
}
