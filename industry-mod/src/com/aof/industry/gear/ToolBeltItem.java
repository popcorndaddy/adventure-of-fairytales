package com.aof.industry.gear;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.ItemStackHandler;

import java.util.List;
import java.util.function.Function;

/** The Tool Belt (owner, 29 Dec): worn in a Curios belt slot, it holds 6 items of any kind. A key opens a wheel of them; the one you
 *  pick swaps with what's in your hand. Right-click it to pack it from your inventory. */
public final class ToolBeltItem extends Item {
    public static final int SLOTS = 6;
    public ToolBeltItem(Properties p) { super(p.stacksTo(1)); }
    /** With Curios, the belt worn (set by compat/CuriosCompat). */
    public static Function<Player, ItemStack> worn = p -> ItemStack.EMPTY;
    /** The belt worn, or the first one carried. */
    public static ItemStack of(Player p) {
        ItemStack s = worn.apply(p); if (!s.isEmpty()) return s;
        for (ItemStack i : p.getInventory().items) if (i.getItem() instanceof ToolBeltItem) return i;
        return p.getOffhandItem().getItem() instanceof ToolBeltItem ? p.getOffhandItem() : ItemStack.EMPTY;
    }
    /** Anything but another belt or something with a store of its own. */
    public static boolean allows(ItemStack s) { return !(s.getItem() instanceof ToolBeltItem) && s.getItem().canFitInsideContainerItems() && !s.getCapability(ForgeCapabilities.ITEM_HANDLER).isPresent(); }
    public static ItemStackHandler open(ItemStack belt) {
        ItemStackHandler h = new ItemStackHandler(SLOTS) {
            @Override protected void onContentsChanged(int i) { belt.getOrCreateTag().put("Items", serializeNBT()); }
            @Override public boolean isItemValid(int i, ItemStack s) { return allows(s); }
        };
        if (belt.hasTag() && belt.getTag().contains("Items")) h.deserializeNBT(belt.getTag().getCompound("Items"));
        return h;
    }
    /** The wheel's pick: what's in that place and what's in your hand change places. */
    public static void swap(ServerPlayer p, int i) {
        ItemStack belt = of(p); if (belt.isEmpty() || i < 0 || i >= SLOTS) return;
        ItemStack held = p.getMainHandItem(); if (held == belt || !held.isEmpty() && !allows(held)) return;
        var h = open(belt); ItemStack out = h.getStackInSlot(i); if (out.isEmpty() && held.isEmpty()) return;
        h.setStackInSlot(i, held.copy()); p.getInventory().setItem(p.getInventory().selected, out.copy());
        p.level().playSound(null, p.blockPosition(), SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.PLAYERS, 0.6f, 1.3f);
    }
    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand hand) {
        ItemStack s = p.getItemInHand(hand);
        if (p instanceof ServerPlayer sp) {
            net.minecraftforge.network.NetworkHooks.openScreen(sp, new SimpleMenuProvider((id, inv, pl) -> new ToolBeltMenu(id, inv, hand), s.getHoverName()), b -> b.writeEnum(hand));
            l.playSound(null, p.blockPosition(), SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.PLAYERS, 0.6f, 1.1f);
        }
        return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
    }
    @Override public boolean canFitInsideContainerItems() { return false; }
    @Override public void appendHoverText(ItemStack s, Level l, List<Component> tip, TooltipFlag f) {
        tip.add(Component.translatable("item.aof_industry.tool_belt.tip").withStyle(ChatFormatting.GRAY));
        var h = open(s); for (int i = 0; i < SLOTS; i++) if (!h.getStackInSlot(i).isEmpty()) tip.add(Component.literal(" ").append(h.getStackInSlot(i).getHoverName()).withStyle(ChatFormatting.DARK_GRAY));
    }
}
