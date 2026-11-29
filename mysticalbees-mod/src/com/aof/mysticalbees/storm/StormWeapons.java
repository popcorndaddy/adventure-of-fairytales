package com.aof.mysticalbees.storm;

import com.blakebr0.mysticalagriculture.item.tool.EssenceBowItem;
import com.blakebr0.mysticalagriculture.item.tool.EssenceSwordItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public final class StormWeapons {
    public static class Sword extends EssenceSwordItem {
        public Sword() { super(StormMaterials.TOOL, StormArmor.TIER, StormArmor.SLOTS); }
        @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
            t.add(Component.translatable("tooltip.mysticalbees.stormforged_sword").withStyle(ChatFormatting.AQUA));
            super.appendHoverText(st, l, t, f);
        }
        @Override public Rarity getRarity(ItemStack st) { return Rarity.EPIC; }
        @Override public boolean isDamageable(ItemStack st) { return false; }
    }

    /** Draws faster and hits harder than the Awakened Supremium bow (2.1x draw, +4 damage). */
    public static class Bow extends EssenceBowItem {
        public Bow() { super(StormMaterials.TOOL, StormArmor.TIER, StormArmor.SLOTS, 2.4f, 6.0f); }
        @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
            t.add(Component.translatable("tooltip.mysticalbees.stormforged_bow").withStyle(ChatFormatting.AQUA));
            super.appendHoverText(st, l, t, f);
        }
        @Override public Rarity getRarity(ItemStack st) { return Rarity.EPIC; }
        @Override public boolean isDamageable(ItemStack st) { return false; }
    }

    private StormWeapons() {}
}
