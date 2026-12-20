package com.aof.industry.anvil;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Artificer's Anvil: lay an ingot on it, strike it with a hammer, and it flattens into a plate. Minecraft's anvil
 * shape with its own look (brass bands, a maker's plate, hot coals in front). It doesn't rename or repair.
 */
public class ArtificersAnvilBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape BASE = Block.box(2, 0, 2, 14, 4, 14);
    private static final VoxelShape ALONG_Z = Shapes.or(BASE, Block.box(4, 4, 3, 12, 5, 13), Block.box(6, 5, 4, 10, 10, 12), Block.box(3, 10, 0, 13, 16, 16));
    private static final VoxelShape ALONG_X = Shapes.or(BASE, Block.box(3, 4, 4, 13, 5, 12), Block.box(4, 5, 6, 12, 10, 10), Block.box(0, 10, 3, 16, 16, 13));

    public ArtificersAnvilBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)); }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        return s.getValue(FACING).getAxis() == Direction.Axis.Z ? ALONG_Z : ALONG_X;
    }
    @Override public BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACING, r.rotate(s.getValue(FACING))); }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new ArtificersAnvilBlockEntity(pos, state); }

    /** A hammer strikes; an ingot that has a plate is laid down; an empty hand takes the metal back. */
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ArtificersAnvilBlockEntity anvil)) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);
        if (held.getItem() instanceof HammerItem hammer) {
            if (anvil.metal().isEmpty() || player.getCooldowns().isOnCooldown(hammer)) return InteractionResult.PASS;
            if (!level.isClientSide) {
                anvil.strike(hammer.tier());
                player.getCooldowns().addCooldown(hammer, hammer.tier().cooldown);
                held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (anvil.metal().isEmpty() && !held.isEmpty()) {
            if (AnvilResults.resultFor(level, held).isEmpty()) return InteractionResult.PASS;
            if (!level.isClientSide) anvil.lay(player.getAbilities().instabuild ? held.copyWithCount(1) : held.split(1));
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!anvil.metal().isEmpty() && held.isEmpty()) {
            if (!level.isClientSide) player.setItemInHand(hand, anvil.takeBack());
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        if (!state.is(next.getBlock()) && level.getBlockEntity(pos) instanceof ArtificersAnvilBlockEntity anvil && !anvil.metal().isEmpty())
            Block.popResource(level, pos, anvil.metal());
        super.onRemove(state, level, pos, next, moved);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? createTickerHelper(type, Registry.ARTIFICERS_ANVIL_BE.get(), ArtificersAnvilBlockEntity::clientTick) : null;
    }
}
