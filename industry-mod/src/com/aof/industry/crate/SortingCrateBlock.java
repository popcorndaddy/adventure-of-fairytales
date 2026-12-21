package com.aof.industry.crate;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Sorting Crate, an import bus (owner, 21 Dec): you empty a backpack into it (right-click with it in hand, or place it on
 * top) or put things in through its screen, and it sends everything out into the item pipes and conveyor belts touching it,
 * which carry it to where it belongs. It never takes anything from your own inventory.
 */
public class SortingCrateBlock extends BaseEntityBlock {
    public SortingCrateBlock(Properties p) { super(p); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new SortingCrateBlockEntity(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return l.isClientSide ? null : createTickerHelper(t, Registry.SORTING_CRATE_BE.get(), SortingCrateBlockEntity::tick);
    }

    @Override public InteractionResult use(BlockState s, Level l, BlockPos pos, Player p, InteractionHand hand, BlockHitResult hit) {
        if (!(l.getBlockEntity(pos) instanceof SortingCrateBlockEntity crate)) return InteractionResult.PASS;
        var held = p.getItemInHand(hand);
        if (SortingCrateBlockEntity.isBackpack(held)) {
            if (!l.isClientSide) {
                int moved = crate.emptyBackpack(held);
                p.displayClientMessage(moved > 0 ? Component.translatable("message.aof_industry.crate.emptied", moved)
                        : Component.translatable(crate.hasRoom() ? "message.aof_industry.crate.backpack_empty" : "message.aof_industry.crate.full"), true);
            }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
        if (!l.isClientSide) p.openMenu(crate);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override public void onRemove(BlockState s, Level l, BlockPos pos, BlockState now, boolean moving) {
        if (!s.is(now.getBlock()) && l.getBlockEntity(pos) instanceof SortingCrateBlockEntity crate) Containers.dropContents(l, pos, crate);
        super.onRemove(s, l, pos, now, moving);
    }
    @Override public boolean hasAnalogOutputSignal(BlockState s) { return true; }
    @Override public int getAnalogOutputSignal(BlockState s, Level l, BlockPos pos) {
        return net.minecraft.world.inventory.AbstractContainerMenu.getRedstoneSignalFromBlockEntity(l.getBlockEntity(pos));
    }
}
