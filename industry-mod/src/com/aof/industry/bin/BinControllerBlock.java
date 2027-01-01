package com.aof.industry.bin;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The Bin Controller (owner, 29 Dec): a ledger desk that puts things away. Right-click with an item, or hang a backpack on its rack;
 *  an empty hand opens what has nowhere to go yet, and sneaking takes the backpack back. */
public class BinControllerBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape DESK = Shapes.or(Block.box(0, 0, 0, 16, 10, 16), Block.box(1, 10, 1, 15, 14, 15));
    public BinControllerBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
    @Override public BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACING, r.rotate(s.getValue(FACING))); }
    @Override public BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(FACING))); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return DESK; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new BinControllerBlockEntity(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) { return l.isClientSide ? null : createTickerHelper(t, Registry.BIN_CONTROLLER_BE.get(), BinControllerBlockEntity::serverTick); }
    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND || !(l.getBlockEntity(p) instanceof BinControllerBlockEntity be)) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);
        if (held.is(Registry.ARTIFICERS_WRENCH.get())) return InteractionResult.PASS;
        if (l.isClientSide) return InteractionResult.SUCCESS;
        if (held.isEmpty()) { if (player.isShiftKeyDown()) player.getInventory().placeItemBackInInventory(be.takeBag()); else player.openMenu(be); return InteractionResult.CONSUME; }
        if (BinControllerBlockEntity.isBag(held)) { if (be.hang(held.copyWithCount(1))) held.shrink(1); return InteractionResult.CONSUME; }
        ItemStack left = be.accept(held, false);
        if (left.getCount() == held.getCount()) player.displayClientMessage(Component.translatable("message.aof_industry.bin_controller.full"), true);
        player.setItemInHand(hand, left);
        return InteractionResult.CONSUME;
    }
    @Override public void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moving) {
        if (!s.is(now.getBlock()) && l.getBlockEntity(p) instanceof BinControllerBlockEntity be) { net.minecraft.world.Containers.dropContents(l, p, be.waiting()); popResource(l, p, be.takeBag()); }
        super.onRemove(s, l, p, now, moving);
    }
}
