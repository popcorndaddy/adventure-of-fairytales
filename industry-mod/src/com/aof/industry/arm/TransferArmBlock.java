package com.aof.industry.arm;

import com.aof.industry.Registry;
import com.aof.industry.filter.FilterUse;
import com.aof.industry.filter.ItemFilter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Transfer Arm (owner, 20 Dec: fixed behind to front, like an inserter; runs free; one item a swing; look v4 approved).
 * FACING is its front, the way the player looked when placing it: it takes from the block behind and gives to the block in front.
 * No screen: clip an Item Filter on by right-clicking, then right-click with items to set it. A redstone signal holds it still.
 */
public class TransferArmBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 6, 14);
    public TransferArmBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)); }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection()); }
    @Override public BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACING, r.rotate(s.getValue(FACING))); }
    @Override public BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(FACING))); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new TransferArmBlockEntity(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return createTickerHelper(t, Registry.TRANSFER_ARM_BE.get(), l.isClientSide ? TransferArmBlockEntity::clientTick : TransferArmBlockEntity::serverTick);
    }

    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND || !(l.getBlockEntity(p) instanceof TransferArmBlockEntity be) || held.is(Registry.ARTIFICERS_WRENCH.get())) return InteractionResult.PASS;
        if (be.filter() == null) {
            if (!held.is(Registry.ITEM_FILTER.get())) return InteractionResult.PASS;
            if (!l.isClientSide) { be.setFilter(new ItemFilter()); FilterUse.clipOn(l, p, player, held); }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
        if (held.isEmpty() && !player.isShiftKeyDown()) return InteractionResult.PASS;
        if (!l.isClientSide) {
            var done = FilterUse.click(be.filter(), player, held);
            if (done == FilterUse.Done.TAKEN_OFF) { be.setFilter(null); FilterUse.giveBack(player); } else be.filterChanged();
            FilterUse.sound(l, p, done);
        }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override public void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moving) {
        if (!s.is(now.getBlock()) && l.getBlockEntity(p) instanceof TransferArmBlockEntity be) be.spill();
        super.onRemove(s, l, p, now, moving);
    }
}
