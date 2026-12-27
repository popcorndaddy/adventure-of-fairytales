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

/** Right-click a complete Mystical Agriculture Infusion Altar (all 8 pedestals in place, the offering on them) to turn it into a
 *  Hive Altar, played out by HiveAltarForming. The offering is used; anything else on the altar and pedestals is kept. */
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
        // the offering (approved 27 Dec): Imperium Essence on the four sides, Ancient Wax and honeycomb blocks between, alternating
        ItemStack[] ring = new ItemStack[8];
        for (int i = 0; i < 8; i++) ring[i] = peek(level, pos.offset(HiveAltarForming.RING[i][0], 0, HiveAltarForming.RING[i][1]));
        if (!offering(ring)) {
            if (c.getPlayer() != null && !level.isClientSide) c.getPlayer().displayClientMessage(Component.translatable("message.mysticalbees.altar_needs_offering"), true);
            return InteractionResult.FAIL;
        }
        if (!(level instanceof ServerLevel sl)) return InteractionResult.SUCCESS;
        ItemStack[] onRing = new ItemStack[8];
        for (int i = 0; i < 8; i++) onRing[i] = take(level, pos.offset(HiveAltarForming.RING[i][0], 0, HiveAltarForming.RING[i][1]), 0);
        ItemStack centre = take(level, pos, 0), done = take(level, pos, 1);
        long start = level.getGameTime();
        SWAPPING = true;
        try {   // our blocks from now on, drawn by their renderer as the old ones until each reshapes (HiveAltarForming)
            level.setBlock(pos, HiveAltar.ALTAR.get().defaultBlockState().setValue(HiveAltarBlock.FORMING, true), 3);
            for (int[] o : HiveAltarForming.RING) level.setBlock(pos.offset(o[0], 0, o[1]), HiveAltar.PEDESTAL.get().defaultBlockState().setValue(HivePedestalBlock.FORMING, true), 3);
        } finally {
            SWAPPING = false;
        }
        if (level.getBlockEntity(pos) instanceof HiveAltarBlockEntity be) { be.upgraded = true; be.setStack(centre); be.setOutput(done); be.beginForming(start); }
        for (int i = 0; i < 8; i++)
            if (level.getBlockEntity(pos.offset(HiveAltarForming.RING[i][0], 0, HiveAltarForming.RING[i][1])) instanceof HivePedestalBlockEntity pe) {
                pe.upgraded = true;
                ItemStack left = onRing[i].copy(); left.shrink(1);   // one of each is the offering; the rest stays on the pedestal
                pe.setStack(left);
                pe.beginForming(start, i, onRing[i].copyWithCount(1));
            }
        level.playSound(null, pos, SoundEvents.BEEHIVE_ENTER, SoundSource.BLOCKS, 1.0f, 1.2f);
        if (c.getPlayer() == null || !c.getPlayer().getAbilities().instabuild) c.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }

    static boolean is(ItemStack s, String id) {
        var key = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(s.getItem());
        return !s.isEmpty() && key != null && key.toString().equals(id);
    }

    /** Imperium on the sides (ring places 0, 2, 4, 6); between them one pair of opposite places holds Ancient Wax and the
     *  other pair honeycomb blocks. */
    static boolean offering(ItemStack[] r) {
        for (int i = 0; i < 8; i += 2) if (!is(r[i], "mysticalagriculture:imperium_essence")) return false;
        String wax = "mysticalbees:ancient_wax", comb = "minecraft:honeycomb_block";
        return (is(r[1], wax) && is(r[5], wax) && is(r[3], comb) && is(r[7], comb))
                || (is(r[1], comb) && is(r[5], comb) && is(r[3], wax) && is(r[7], wax));
    }

    private static ItemStack peek(Level level, BlockPos pos) {
        var be = level.getBlockEntity(pos);
        if (be == null) return ItemStack.EMPTY;
        IItemHandler h = be.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
        return h == null || h.getSlots() < 1 ? ItemStack.EMPTY : h.getStackInSlot(0);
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
