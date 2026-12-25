package com.aof.industry.resonance;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.fluids.FluidUtil;

/** The Resonance Attuner (one block). No screen: pour Raw Resonance in with a bucket, or right-click with an empty hand to see
 *  what it holds. Its glass tub shows how much Raw Resonance it has ({@link #LEVEL}). */
public class AttunerBlock extends BaseEntityBlock {
    /** How full its glass tub looks, 0 to 8 (owner, 25 Dec: you should see that it takes Raw Resonance, and see it fill). */
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty LEVEL = net.minecraft.world.level.block.state.properties.IntegerProperty.create("level", 0, 8);
    private static final VoxelShape SHAPE = Block.box(0.5, 0, 0.5, 15.5, 16, 15.5);
    public AttunerBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(LEVEL, 0)); }
    @Override protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> b) { b.add(LEVEL); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new AttunerBlockEntity(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return createTickerHelper(t, Registry.RESONANCE_ATTUNER_BE.get(), l.isClientSide ? AttunerBlockEntity::clientTick : AttunerBlockEntity::serverTick);
    }

    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player who, InteractionHand hand, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof AttunerBlockEntity a)) return InteractionResult.PASS;
        var held = who.getItemInHand(hand);
        if (FluidUtil.interactWithFluidHandler(who, hand, l, p, hit.getDirection())) return InteractionResult.sidedSuccess(l.isClientSide);
        if (!held.isEmpty()) return InteractionResult.PASS;
        if (!l.isClientSide) who.displayClientMessage(a.status(), true);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
}
