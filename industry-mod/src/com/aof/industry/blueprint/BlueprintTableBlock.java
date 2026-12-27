package com.aof.industry.blueprint;

import com.aof.industry.Registry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.network.NetworkHooks;

import javax.annotation.Nullable;

/**
 * The Blueprint Table (spec, piece 3): a drafting easel that holds one Blueprint. It shows the building floating over it, and
 * its screen lists the materials against what your storage holds, with Write, Copy and Name. Right-click it holding a Quill with
 * a box marked and a Blank Blueprint in the table to draw what's inside the box.
 */
public class BlueprintTableBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape SHAPE = Shapes.or(Block.box(2, 0, 3, 14, 2, 13), Block.box(1, 2, 2, 15, 16, 14));

    public BlueprintTableBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.SOUTH)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
    @Override public BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACING, r.rotate(s.getValue(FACING))); }
    @Override public BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(FACING))); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Nullable @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new BlueprintTableBlockEntity(p, s); }

    @Override public InteractionResult use(BlockState s, Level level, BlockPos p, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(p) instanceof BlueprintTableBlockEntity e)) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand), in = e.held();
        if (held.is(Registry.BLUEPRINT_QUILL.get()) && BlueprintQuillItem.corner(held, "A") != null) {
            if (level.isClientSide) return InteractionResult.SUCCESS;
            int[] box = BlueprintQuillItem.box(held);
            if (box == null) player.displayClientMessage(Component.translatable("item.aof_industry.blueprint_quill.one"), true);
            else if (!in.is(Registry.BLANK_BLUEPRINT.get())) player.displayClientMessage(Component.translatable("block.aof_industry.blueprint_table.needs_blank").withStyle(ChatFormatting.RED), true);
            else {
                Blueprint b = Blueprint.capture(level, new BlockPos(box[0], box[1], box[2]), box[3], box[4], box[5]);
                if (b.blocks() == 0) { player.displayClientMessage(Component.translatable("block.aof_industry.blueprint_table.empty_box").withStyle(ChatFormatting.RED), true); return InteractionResult.CONSUME; }
                if (b.savedBytes() > 1_500_000) { player.displayClientMessage(Component.translatable("block.aof_industry.blueprint_table.too_detailed").withStyle(ChatFormatting.RED), true); return InteractionResult.CONSUME; }
                in.shrink(1); e.put(BlueprintItem.of(b));
                BlueprintQuillItem.clear(held);
                level.playSound(null, p, net.minecraft.sounds.SoundEvents.BOOK_PAGE_TURN, net.minecraft.sounds.SoundSource.BLOCKS, 1f, 1f);
                player.displayClientMessage(Component.translatable("block.aof_industry.blueprint_table.drawn", b.blocks()), true);
            }
            return InteractionResult.CONSUME;
        }
        if (in.isEmpty() && (held.is(Registry.BLANK_BLUEPRINT.get()) || held.is(Registry.BLUEPRINT.get()))) {
            if (!level.isClientSide) { e.put(held.split(1)); level.playSound(null, p, net.minecraft.sounds.SoundEvents.BOOK_PUT, net.minecraft.sounds.SoundSource.BLOCKS, 1f, 1f); }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (player.isSecondaryUseActive() && held.isEmpty() && !in.isEmpty()) {
            if (!level.isClientSide) { player.setItemInHand(hand, e.take()); }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide && player instanceof ServerPlayer sp) NetworkHooks.openScreen(sp, e, b -> b.writeBlockPos(p));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override public void onRemove(BlockState s, Level level, BlockPos p, BlockState now, boolean moved) {
        if (!s.is(now.getBlock()) && level.getBlockEntity(p) instanceof BlueprintTableBlockEntity e && !e.held().isEmpty())
            net.minecraft.world.Containers.dropItemStack(level, p.getX() + .5, p.getY() + 1, p.getZ() + .5, e.held().copy());
        super.onRemove(s, level, p, now, moved);
    }
}
