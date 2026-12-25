package com.aof.mysticalbees.altar;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;

import java.util.ArrayList;
import java.util.List;

/** Right-click a complete Mystical Agriculture Infusion Altar (all 8 pedestals in place) to turn it into a Hive Altar. Items on it are kept. */
public class HiveAltarCoreItem extends Item {
    /** Set while blocks are swapped, so the old and new blocks don't drop their contents. */
    static boolean SWAPPING;

    public HiveAltarCoreItem() { super(new Properties().stacksTo(16).rarity(Rarity.EPIC)); }

    @Override public boolean isFoil(ItemStack s) { return true; }

    @Override public InteractionResult useOn(UseOnContext c) {
        Level level = c.getLevel(); BlockPos pos = c.getClickedPos();
        Block altar = HiveAltar.maBlock("infusion_altar"), pedestal = HiveAltar.maBlock("infusion_pedestal");
        if (altar == null || pedestal == null || !level.getBlockState(pos).is(altar)) return InteractionResult.PASS;
        List<BlockPos> peds = new ArrayList<>();
        for (int[] o : HiveAltarBlockEntity.PEDESTALS) peds.add(pos.offset(o[0], 0, o[1]));
        for (BlockPos p : peds) if (!level.getBlockState(p).is(pedestal)) {
            if (c.getPlayer() != null && !level.isClientSide) c.getPlayer().displayClientMessage(Component.translatable("message.mysticalbees.altar_needs_pedestals"), true);
            return InteractionResult.FAIL;
        }
        if (!(level instanceof ServerLevel sl)) return InteractionResult.SUCCESS;
        ItemStack[] onPeds = new ItemStack[8];
        for (int i = 0; i < 8; i++) onPeds[i] = take(level, peds.get(i), 0);
        ItemStack centre = take(level, pos, 0), done = take(level, pos, 1);
        SWAPPING = true;
        try {
            level.setBlock(pos, HiveAltar.ALTAR.get().defaultBlockState(), 3);
            for (BlockPos p : peds) level.setBlock(p, HiveAltar.PEDESTAL.get().defaultBlockState(), 3);
        } finally {
            SWAPPING = false;
        }
        if (level.getBlockEntity(pos) instanceof HiveAltarBlockEntity be) { be.upgraded = true; be.setStack(centre); be.setOutput(done); }
        for (int i = 0; i < 8; i++) if (level.getBlockEntity(peds.get(i)) instanceof HivePedestalBlockEntity pe) { pe.upgraded = true; pe.setStack(onPeds[i]); }
        sl.sendParticles(net.minecraft.core.particles.ParticleTypes.WAX_ON, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 30, 1.5, 0.4, 1.5, 0.1);
        level.playSound(null, pos, SoundEvents.BEEHIVE_ENTER, SoundSource.BLOCKS, 1.2f, 0.8f);
        if (c.getPlayer() == null || !c.getPlayer().getAbilities().instabuild) c.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }

    /** Lifts whatever sits in a Mystical Agriculture altar or pedestal slot out through its item handler. */
    private static ItemStack take(Level level, BlockPos pos, int slot) {
        var be = level.getBlockEntity(pos);
        if (be == null) return ItemStack.EMPTY;
        IItemHandler h = be.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
        if (h == null || slot >= h.getSlots()) return ItemStack.EMPTY;
        ItemStack s = h.getStackInSlot(slot).copy();
        if (s.isEmpty()) return s;
        if (h instanceof net.minecraftforge.items.IItemHandlerModifiable m) m.setStackInSlot(slot, ItemStack.EMPTY);
        else h.extractItem(slot, s.getCount(), false);
        return s;
    }

    @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.mysticalbees.hive_altar_core").withStyle(ChatFormatting.GOLD));
    }
}
