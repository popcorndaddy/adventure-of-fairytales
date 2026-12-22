package com.aof.industry.resonance;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.fluids.FluidUtil;

/**
 * The Resonance Extractor. FACING is its firebox front, toward whoever placed it; its tap goes into the block behind, which
 * has to be a Singing Stone. No screen: right-click with fuel to feed it, with a bucket to take Raw Resonance, with an empty
 * hand to see how it's doing.
 */
public class ExtractorBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 16, 15);

    public ExtractorBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, LIT); }
    /** Placed looking at the stone: the tap goes the way you look, the firebox faces you. */
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new ExtractorBlockEntity(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return createTickerHelper(t, Registry.RESONANCE_EXTRACTOR_BE.get(), l.isClientSide ? ExtractorBlockEntity::clientTick : ExtractorBlockEntity::serverTick);
    }

    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player who, InteractionHand hand, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof ExtractorBlockEntity e)) return InteractionResult.PASS;
        var held = who.getItemInHand(hand);
        if (FluidUtil.interactWithFluidHandler(who, hand, l, p, hit.getDirection())) return InteractionResult.sidedSuccess(l.isClientSide);
        if (!held.isEmpty() && e.fuel.isItemValid(0, held)) {
            if (!l.isClientSide) who.setItemInHand(hand, e.fuel.insertItem(0, held, false));
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
        if (!held.isEmpty()) return InteractionResult.PASS;
        if (!l.isClientSide) who.displayClientMessage(e.status(), true);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }

    /** A point given in model pixels for a north-facing Extractor, turned to face f (the blockstate's y turn). */
    public static double[] turn(double x, double z, Direction f) {
        double dx = x - 8, dz = z - 8;
        int k = switch (f) { case EAST -> 1; case SOUTH -> 2; case WEST -> 3; default -> 0; };
        for (int i = 0; i < k; i++) { double t = dx; dx = -dz; dz = t; }
        return new double[]{dx + 8, dz + 8};
    }
}
