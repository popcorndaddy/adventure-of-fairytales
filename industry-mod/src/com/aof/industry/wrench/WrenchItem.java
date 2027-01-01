package com.aof.industry.wrench;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

/**
 * The Artificer's Wrench (Chapter 1). Mostly for pipes and belts (owner, 20 Dec): right-click the end of an Item Pipe to
 * change it between Import, Output and off; right-click a belt's pulley, on the wheel or the machine, to take the belt
 * off; sneak-right-click a pipe to pick it up. On machines and crates: right-click a face of one of our blocks to cycle it Both, In, Out, Closed;
 * sneak-right-click to turn the block to face you. It acts before the block's own right-click, so it never opens a
 * screen. While it's held, the client draws each face's frame and each crate's feed lines (client/WrenchOverlay).
 */
public class WrenchItem extends Item {
    public WrenchItem(Properties p) { super(p.stacksTo(1)); }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        BlockState state = level.getBlockState(pos);
        var id = ForgeRegistries.BLOCKS.getKey(state.getBlock());
        if (id == null || !"aof_industry".equals(id.getNamespace())) return InteractionResult.PASS;
        Player p = ctx.getPlayer();
        if (PipesAndBelts.use(ctx, state)) return InteractionResult.sidedSuccess(level.isClientSide);
        if (p != null && p.isShiftKeyDown() && state.getBlock() instanceof com.aof.industry.bin.BinBlock b && level.getBlockEntity(pos) instanceof com.aof.industry.bin.BinBlockEntity bin) {
            int d = b.drawer(state, pos, ctx.getClickLocation(), ctx.getClickedFace());
            if (d >= 0) {
                if (!level.isClientSide) { Boolean on = bin.lock(d); if (on != null) { level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.5f, on ? 1.6f : 1.2f); p.displayClientMessage(Component.translatable(on ? "message.aof_industry.bin.locked" : "message.aof_industry.bin.unlocked", bin.drawers[d].kind.getHoverName()), true); } }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        if (p != null && p.isShiftKeyDown()) {
            if (!state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) return InteractionResult.PASS;
            Direction to = p.getDirection().getOpposite();
            if (!level.isClientSide && state.getValue(BlockStateProperties.HORIZONTAL_FACING) != to) {
                level.setBlock(pos, state.setValue(BlockStateProperties.HORIZONTAL_FACING, to), 3);
                level.playSound(null, pos, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.7f, 1.3f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!(level.getBlockEntity(pos) instanceof Wrenchable w)) return InteractionResult.PASS;
        if (!level.isClientSide) {
            Direction face = ctx.getClickedFace();
            FaceMode m = w.faces().cycle(face.get3DDataValue());
            w.facesChanged();
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.5f, 1.4f + m.ordinal() * 0.12f);
            if (p != null) p.displayClientMessage(FaceLabel.label(face, m), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack s, Level l, List<Component> tip, TooltipFlag f) {
        tip.add(Component.translatable("tooltip.aof_industry.wrench.pipe").withStyle(net.minecraft.ChatFormatting.GRAY));
        tip.add(Component.translatable("tooltip.aof_industry.wrench").withStyle(net.minecraft.ChatFormatting.GRAY));
        tip.add(Component.translatable("tooltip.aof_industry.wrench.turn").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
