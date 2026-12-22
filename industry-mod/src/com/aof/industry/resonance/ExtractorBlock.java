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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.fluids.FluidUtil;

/**
 * The Resonance Extractor (owner, 22 Dec: no fuel and no tap). Set it in a geode and it draws Raw Resonance out of every crystal
 * within reach, nearest first. FACING turns its bucket spout toward whoever placed it; DRAWING lights the crystal on its fork;
 * LEVEL (0 to 8) is how full its glass belly looks. No screen: right-click with a bucket to take Raw Resonance, with an empty hand
 * to see how it's doing. Broken, it keeps what it holds.
 */
public class ExtractorBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty DRAWING = BooleanProperty.create("drawing");
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 8);
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 16, 15);

    public ExtractorBlock(Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(DRAWING, false).setValue(LEVEL, 0));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, DRAWING, LEVEL); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new ExtractorBlockEntity(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return createTickerHelper(t, Registry.RESONANCE_EXTRACTOR_BE.get(), l.isClientSide ? ExtractorBlockEntity::clientTick : ExtractorBlockEntity::serverTick);
    }

    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player who, InteractionHand hand, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof ExtractorBlockEntity e)) return InteractionResult.PASS;
        if (FluidUtil.interactWithFluidHandler(who, hand, l, p, hit.getDirection())) return InteractionResult.sidedSuccess(l.isClientSide);
        if (!who.getItemInHand(hand).isEmpty()) return InteractionResult.PASS;
        if (!l.isClientSide) who.displayClientMessage(e.status(), true);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
}
