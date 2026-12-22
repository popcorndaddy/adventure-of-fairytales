package com.aof.industry.rune;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;

/** A Rune Pedestal: one ingredient floats above it. Right-click with an item to set one down, with an empty hand to take it back.
 *  Hoppers and pipes can fill and empty it. Place up to four on the diagonals two blocks out from a Rune Table. */
public class RunePedestalBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = Shapes.or(Block.box(2, 0, 2, 14, 3, 14), Block.box(4, 3, 4, 12, 13, 12), Block.box(3, 13, 3, 13, 15, 13));
    public RunePedestalBlock(Properties p) { super(p); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new RunePedestalBlockEntity(p, s); }

    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player who, InteractionHand hand, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof RunePedestalBlockEntity e) || hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        var held = who.getItemInHand(hand);
        if (e.item().isEmpty() && !held.isEmpty()) {
            if (!l.isClientSide) { e.set(held.copyWithCount(1)); if (!who.getAbilities().instabuild) held.shrink(1); }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
        if (!e.item().isEmpty() && held.isEmpty()) {
            if (!l.isClientSide) { who.getInventory().placeItemBackInInventory(e.item()); e.set(net.minecraft.world.item.ItemStack.EMPTY); }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override public void onRemove(BlockState s, Level l, BlockPos p, BlockState n, boolean moving) {
        if (!s.is(n.getBlock()) && l.getBlockEntity(p) instanceof RunePedestalBlockEntity e && !e.item().isEmpty())
            Containers.dropItemStack(l, p.getX() + .5, p.getY() + 1, p.getZ() + .5, e.item());
        super.onRemove(s, l, p, n, moving);
    }
}
