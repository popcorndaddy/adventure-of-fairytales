package com.aof.industry.press;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** A shape plate (owner, 20 Dec): lay it on the press and the metal is stamped into its cut-out. */
public class ShapeItem extends Item {
    public ShapeItem(Properties p) { super(p); }
    @Override public void appendHoverText(ItemStack s, Level l, List<Component> tip, TooltipFlag f) { tip.add(Component.translatable("tooltip.aof_industry.shape").withStyle(ChatFormatting.GRAY)); }
}
