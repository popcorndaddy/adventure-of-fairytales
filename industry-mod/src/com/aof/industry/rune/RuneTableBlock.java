package com.aof.industry.rune;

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
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Rune Table (Ch 11). No screen: right-click with an item to lay it on the table, with an empty hand to take it (or the finished
 * piece) back; strike it with one of our hammers, or give it a redstone pulse, to begin the ritual.
 */
public class RuneTableBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = Shapes.or(Block.box(0, 0, 0, 16, 3, 16), Block.box(3, 3, 3, 13, 10, 13), Block.box(0, 10, 0, 16, 13, 16));
    public RuneTableBlock(Properties p) { super(p); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new RuneTableBlockEntity(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return createTickerHelper(t, Registry.RUNE_TABLE_BE.get(), l.isClientSide ? RuneTableBlockEntity::clientTick : RuneTableBlockEntity::serverTick);
    }

    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player who, InteractionHand hand, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof RuneTableBlockEntity t) || hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (l.isClientSide) return InteractionResult.SUCCESS;
        t.use(who);
        return InteractionResult.CONSUME;
    }

    @Override public void neighborChanged(BlockState s, Level l, BlockPos p, Block from, BlockPos fromPos, boolean moving) {
        if (!l.isClientSide && l.getBlockEntity(p) instanceof RuneTableBlockEntity t) t.redstone(l.hasNeighborSignal(p));
    }

    @Override public void onRemove(BlockState s, Level l, BlockPos p, BlockState n, boolean moving) {
        if (!s.is(n.getBlock()) && l.getBlockEntity(p) instanceof RuneTableBlockEntity t) t.dropAll();
        super.onRemove(s, l, p, n, moving);
    }
}
