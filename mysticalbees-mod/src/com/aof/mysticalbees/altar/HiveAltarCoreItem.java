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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;

import java.util.ArrayList;
import java.util.List;

/** Right-click a complete Mystical Agriculture Infusion Altar (all 8 pedestals in place, the offering on them) to turn it into a
 *  Hive Altar, or its Awakening Altar (with a Sanctum Essence on it) into the Awakened Hive Altar, played out by
 *  HiveAltarForming (AwakenedUpgrade.begin). The offering is used; anything else on the altar and pedestals is kept. */
public class HiveAltarCoreItem extends Item {
    /** Set while blocks are swapped, so the old and new blocks don't drop their contents. */
    static boolean SWAPPING;

    public HiveAltarCoreItem() { super(new Properties().stacksTo(16).rarity(Rarity.EPIC)); }

    @Override public boolean isFoil(ItemStack s) { return true; }

    @Override public InteractionResult useOn(UseOnContext c) {
        Level level = c.getLevel(); BlockPos pos = c.getClickedPos();
        boolean infusion = AwakenedUpgrade.isMa(level.getBlockState(pos), "infusion_altar"), awakening = AwakenedUpgrade.isMa(level.getBlockState(pos), "awakening_altar");
        if (!infusion && !awakening) return InteractionResult.PASS;
        // the ring: Mystical Agriculture's pedestals for the Hive Altar; its awakening pedestals or essence vessels for route 2
        for (int i = 0; i < 8; i++) {
            BlockState s = level.getBlockState(AwakenedUpgrade.at(pos, i));
            boolean ok = infusion ? AwakenedUpgrade.isMa(s, "infusion_pedestal") : AwakenedUpgrade.isMa(s, "awakening_pedestal") || AwakenedUpgrade.isMa(s, "essence_vessel");
            if (!ok) {
                if (!level.isClientSide) AwakenedUpgrade.say(c.getPlayer(), infusion ? "altar_needs_pedestals" : "awakening_needs_ring");
                return InteractionResult.FAIL;
            }
        }
        // the offering (approved 27 Dec): Imperium Essence on the four sides, Ancient Wax and honeycomb blocks between, alternating
        ItemStack[] ring = new ItemStack[8];
        for (int i = 0; i < 8; i++) ring[i] = peek(level, AwakenedUpgrade.at(pos, i));
        if (!offering(ring)) {
            if (!level.isClientSide) AwakenedUpgrade.say(c.getPlayer(), "altar_needs_offering");
            return InteractionResult.FAIL;
        }
        if (awakening && !peek(level, pos).is(AwakenedUpgrade.SANCTUM_ESSENCE)) {   // route 2 also takes the Sanctum Essence, as route 1 does
            if (!level.isClientSide) AwakenedUpgrade.say(c.getPlayer(), "awakening_needs_essence");
            return InteractionResult.FAIL;
        }
        if (!(level instanceof ServerLevel)) return InteractionResult.SUCCESS;
        ItemStack[] left = new ItemStack[8], offering = new ItemStack[8];
        List<java.util.List<ItemStack>> pedRefund = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            BlockPos at = AwakenedUpgrade.at(pos, i);
            pedRefund.add(List.of(new ItemStack(level.getBlockState(at).getBlock())));
            ItemStack all = take(level, at, 0);
            offering[i] = all.copyWithCount(1); all.shrink(1); left[i] = all;   // one of each is the offering; the rest stays
        }
        ItemStack centre = take(level, pos, 0), done = take(level, pos, 1);
        if (awakening) centre.shrink(1);   // the Sanctum Essence
        List<ItemStack> altarRefund = List.of(new ItemStack(HiveAltar.CORE.get()), new ItemStack(level.getBlockState(pos).getBlock()));
        AwakenedUpgrade.begin(level, pos, awakening ? HiveAltar.AWAKENED_ALTAR.get() : HiveAltar.ALTAR.get(),
                awakening ? HiveAltar.AWAKENED_PEDESTAL.get() : HiveAltar.PEDESTAL.get(), centre, done, left, offering, altarRefund, pedRefund);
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
