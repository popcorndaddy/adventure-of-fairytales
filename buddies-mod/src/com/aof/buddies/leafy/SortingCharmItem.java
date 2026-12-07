package com.aof.buddies.leafy;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Given to a Leafy Traveler: while organizing, he sorts every chest in his area, not just his backpack. */
public class SortingCharmItem extends Item {
    public SortingCharmItem(Properties p) { super(p.stacksTo(1)); }

    @Override public boolean isFoil(ItemStack s) { return true; }

    @Override
    public void appendHoverText(ItemStack s, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.aof_buddies.sorting_charm").withStyle(ChatFormatting.GRAY));
    }
}
