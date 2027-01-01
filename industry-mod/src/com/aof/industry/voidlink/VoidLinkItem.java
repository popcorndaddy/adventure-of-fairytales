package com.aof.industry.voidlink;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.UUID;

/** A Void Link in the hand. The Rune Table makes two at a time that share one pair, and the ring shows the pair's colour. */
public final class VoidLinkItem extends BlockItem {
    public VoidLinkItem(Block b, Properties p) { super(b, p); }
    public static UUID pair(ItemStack s) { return s.hasTag() && s.getTag().hasUUID("Pair") ? s.getTag().getUUID("Pair") : null; }
    public static DyeColor colour(ItemStack s) { return s.hasTag() && s.getTag().contains("Colour") ? DyeColor.byId(s.getTag().getInt("Colour")) : DyeColor.LIME; }
    public static void mark(ItemStack s, UUID id, DyeColor c) { s.getOrCreateTag().putUUID("Pair", id); s.getOrCreateTag().putInt("Colour", c.getId()); }
    /** A new pair: everything in this stack belongs to it. */
    public static void pairUp(ItemStack s, net.minecraft.util.RandomSource r) { mark(s, UUID.randomUUID(), DyeColor.byId(r.nextInt(16))); }

    @Override public InteractionResult place(BlockPlaceContext c) {
        ItemStack s = c.getItemInHand(); Level l = c.getLevel();
        if (!l.isClientSide) {
            if (pair(s) == null) pairUp(s, l.random);                          // from the creative tab: this stack is a pair
            var p = VoidLinks.of(l.getServer()).get(pair(s));
            if (p != null && p.full()) { if (c.getPlayer() != null) c.getPlayer().displayClientMessage(Component.translatable("message.aof_industry.void_link.both"), true); return InteractionResult.FAIL; }
        }
        return super.place(c);
    }
    @Override public void appendHoverText(ItemStack s, Level l, List<Component> tip, TooltipFlag f) {
        tip.add(Component.translatable("item.aof_industry.void_link.tip").withStyle(ChatFormatting.GRAY));
        if (pair(s) != null) tip.add(Component.translatable("item.aof_industry.void_link.pair", Component.translatable("color.minecraft." + colour(s).getName())).withStyle(ChatFormatting.DARK_GRAY));
    }
}
