package com.aof.mysticalbees.altar;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A Hive Pedestal: right-click to set down a whole stack (or add to it), empty hand to take it back. */
public class HivePedestalBlock extends BaseEntityBlock {
    static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 18, 14);

    /** True while the upgrade plays: the block entity's renderer draws the block (the old one, then this one) as it reshapes. */
    public static final BooleanProperty FORMING = BooleanProperty.create("forming");

    public HivePedestalBlock() {
        super(Properties.of().strength(1.5f, 10f).requiresCorrectToolForDrops().noOcclusion());
        registerDefaultState(stateDefinition.any().setValue(FORMING, false));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FORMING); }

    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new HivePedestalBlockEntity(p, s); }
    @Override public RenderShape getRenderShape(BlockState s) { return s.getValue(FORMING) ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) { return SHAPE; }

    /** Put a held stack down, add to a matching one, or take the stack back with an empty hand. */
    public static InteractionResult swap(Level level, BlockPos pos, Player p, InteractionHand hand, StackHolder be) {
        ItemStack held = p.getItemInHand(hand), on = be.stack();
        if (held.isEmpty() && !on.isEmpty()) {
            if (!p.getInventory().add(on.copy())) p.drop(on.copy(), false);
            be.setStack(ItemStack.EMPTY);
        } else if (!held.isEmpty() && on.isEmpty()) {
            be.setStack(held.copy());
            p.setItemInHand(hand, ItemStack.EMPTY);
        } else if (!held.isEmpty() && ItemStack.isSameItemSameTags(held, on) && on.getCount() < on.getMaxStackSize()) {
            int move = Math.min(held.getCount(), on.getMaxStackSize() - on.getCount());
            be.setStack(on.copyWithCount(on.getCount() + move));
            held.shrink(move);
        } else return InteractionResult.PASS;
        level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6f, 1.2f);
        return InteractionResult.SUCCESS;
    }

    @Override public InteractionResult use(BlockState s, Level level, BlockPos pos, Player p, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (s.getValue(FORMING)) return InteractionResult.CONSUME;   // nothing to take or put while the upgrade plays
        return level.getBlockEntity(pos) instanceof HivePedestalBlockEntity be ? swap(level, pos, p, hand, be) : InteractionResult.PASS;
    }

    /** Breaking it gives back its stack and the Mystical Agriculture pedestal it was made from. */
    @Override public void onRemove(BlockState s, Level level, BlockPos pos, BlockState ns, boolean moving) {
        if (!s.is(ns.getBlock())) {
            if (level.getBlockEntity(pos) instanceof HivePedestalBlockEntity be && !HiveAltarCoreItem.SWAPPING)
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, be.stack());
            if (!HiveAltarCoreItem.SWAPPING && !moving && level.getBlockEntity(pos) instanceof HivePedestalBlockEntity u && u.upgraded) {
                Block ma = HiveAltar.maBlock("infusion_pedestal");
                if (ma != null) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, new ItemStack(ma));
            }
        }
        super.onRemove(s, level, pos, ns, moving);
    }
}
