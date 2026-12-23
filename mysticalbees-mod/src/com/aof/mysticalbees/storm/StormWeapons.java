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
    // weapons retired in phase 5 (Task 4 removes them); their own built-in enchantments until then
    private static final java.util.Map<net.minecraft.world.item.enchantment.Enchantment, Integer> BOW = java.util.Map.of(
            net.minecraft.world.item.enchantment.Enchantments.POWER_ARROWS, 5, net.minecraft.world.item.enchantment.Enchantments.PUNCH_ARROWS, 2, net.minecraft.world.item.enchantment.Enchantments.FLAMING_ARROWS, 1);
    private static final java.util.Map<net.minecraft.world.item.enchantment.Enchantment, Integer> AXE = java.util.Map.of(
            net.minecraft.world.item.enchantment.Enchantments.SHARPNESS, 5, net.minecraft.world.item.enchantment.Enchantments.BLOCK_EFFICIENCY, 5, net.minecraft.world.item.enchantment.Enchantments.MOB_LOOTING, 3);
    private static final java.util.Map<net.minecraft.world.item.enchantment.Enchantment, Integer> SHOVEL = java.util.Map.of(
            net.minecraft.world.item.enchantment.Enchantments.BLOCK_EFFICIENCY, 5, net.minecraft.world.item.enchantment.Enchantments.BLOCK_FORTUNE, 3);

    public static class Sword extends EssenceSwordItem {
        public Sword() { super(StormMaterials.TOOL, com.aof.mysticalbees.sets.SetArmor.TIER, com.aof.mysticalbees.sets.SetArmor.SLOTS); }
        @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
            t.add(Component.translatable("tooltip.mysticalbees.stormforged_sword").withStyle(ChatFormatting.AQUA));
            super.appendHoverText(st, l, t, f);
        }
        @Override public Rarity getRarity(ItemStack st) { return Rarity.EPIC; }
        @Override public boolean isDamageable(ItemStack st) { return false; }
    }

    /**
     * Draws fast and hits very hard: built-in Power V, Punch II and Flame, +8 base damage on every arrow it fires
     * (see StormAbilities.onArrowSpawn), arrows pierce two mobs, and every hit can chain lightning.
     */
    public static class Bow extends EssenceBowItem {
        public Bow() { super(StormMaterials.TOOL, com.aof.mysticalbees.sets.SetArmor.TIER, com.aof.mysticalbees.sets.SetArmor.SLOTS, 2.4f, 6.0f); }
        @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
            t.add(Component.translatable("tooltip.mysticalbees.stormforged_bow").withStyle(ChatFormatting.AQUA));
            super.appendHoverText(st, l, t, f);
        }
        @Override public Rarity getRarity(ItemStack st) { return Rarity.EPIC; }
        @Override public boolean isDamageable(ItemStack st) { return false; }
        @Override public void inventoryTick(ItemStack st, Level l, net.minecraft.world.entity.Entity e, int slot, boolean sel) { com.aof.mysticalbees.sets.SetEnchants.tick(st, l, e, BOW); super.inventoryTick(st, l, e, slot, sel); }
        @Override public void onCraftedBy(ItemStack st, Level l, net.minecraft.world.entity.player.Player p) { com.aof.mysticalbees.sets.SetEnchants.apply(st, BOW); super.onCraftedBy(st, l, p); }
        @Override public ItemStack getDefaultInstance() { return com.aof.mysticalbees.sets.SetEnchants.apply(super.getDefaultInstance(), BOW); }
    }

    /** Stormforged Battleaxe: chains lightning like the sword; built-in Sharpness V, Efficiency V, Looting III. */
    public static class Axe extends com.blakebr0.mysticalagriculture.item.tool.EssenceAxeItem {
        public Axe() { super(StormMaterials.TOOL, com.aof.mysticalbees.sets.SetArmor.TIER, com.aof.mysticalbees.sets.SetArmor.SLOTS); }
        @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
            t.add(Component.translatable("tooltip.mysticalbees.stormforged_axe").withStyle(ChatFormatting.AQUA));
            super.appendHoverText(st, l, t, f);
        }
        @Override public Rarity getRarity(ItemStack st) { return Rarity.EPIC; }
        @Override public boolean isDamageable(ItemStack st) { return false; }
        @Override public void inventoryTick(ItemStack st, Level l, net.minecraft.world.entity.Entity e, int slot, boolean sel) { com.aof.mysticalbees.sets.SetEnchants.tick(st, l, e, AXE); super.inventoryTick(st, l, e, slot, sel); }
        @Override public void onCraftedBy(ItemStack st, Level l, net.minecraft.world.entity.player.Player p) { com.aof.mysticalbees.sets.SetEnchants.apply(st, AXE); super.onCraftedBy(st, l, p); }
        @Override public ItemStack getDefaultInstance() { return com.aof.mysticalbees.sets.SetEnchants.apply(super.getDefaultInstance(), AXE); }
    }

    /** Stormforged Spade: digs fast; built-in Efficiency V, Fortune III. */
    public static class Shovel extends com.blakebr0.mysticalagriculture.item.tool.EssenceShovelItem {
        public Shovel() { super(StormMaterials.DIGGER, com.aof.mysticalbees.sets.SetArmor.TIER, com.aof.mysticalbees.sets.SetArmor.SLOTS); }
        @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
            t.add(Component.translatable("tooltip.mysticalbees.stormforged_shovel").withStyle(ChatFormatting.AQUA));
            super.appendHoverText(st, l, t, f);
        }
        @Override public Rarity getRarity(ItemStack st) { return Rarity.EPIC; }
        @Override public boolean isDamageable(ItemStack st) { return false; }
        @Override public void inventoryTick(ItemStack st, Level l, net.minecraft.world.entity.Entity e, int slot, boolean sel) { com.aof.mysticalbees.sets.SetEnchants.tick(st, l, e, SHOVEL); super.inventoryTick(st, l, e, slot, sel); }
        @Override public void onCraftedBy(ItemStack st, Level l, net.minecraft.world.entity.player.Player p) { com.aof.mysticalbees.sets.SetEnchants.apply(st, SHOVEL); super.onCraftedBy(st, l, p); }
        @Override public ItemStack getDefaultInstance() { return com.aof.mysticalbees.sets.SetEnchants.apply(super.getDefaultInstance(), SHOVEL); }
    }

    /** Stormforged Bulwark: a shield that never breaks; blocking a hostile's hit lashes it with lightning. Built-in Thorns III. */
    public static class Shield extends net.minecraft.world.item.ShieldItem {
        public Shield() { super(new net.minecraft.world.item.Item.Properties().stacksTo(1).fireResistant()); }
        @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
            t.add(Component.translatable("tooltip.mysticalbees.stormforged_shield").withStyle(ChatFormatting.AQUA));
            super.appendHoverText(st, l, t, f);
        }
        @Override public Rarity getRarity(ItemStack st) { return Rarity.EPIC; }
        @Override public boolean isDamageable(ItemStack st) { return false; }
        @Override public boolean isValidRepairItem(ItemStack a, ItemStack b) { return false; }
        @Override public String getDescriptionId(ItemStack st) { return this.getDescriptionId(); }   // no banner colour prefix
        @Override public void inventoryTick(ItemStack st, Level l, net.minecraft.world.entity.Entity e, int slot, boolean sel) {
            com.aof.mysticalbees.sets.SetEnchants.tick(st, l, e, com.aof.mysticalbees.sets.SetEnchants.SHIELD);
            if (l instanceof net.minecraft.server.level.ServerLevel sl && e instanceof net.minecraft.world.entity.player.Player p
                    && p.isUsingItem() && p.getUseItem() == st) StormEffects.raised(sl, p);
            super.inventoryTick(st, l, e, slot, sel);
        }
        @Override public void onCraftedBy(ItemStack st, Level l, net.minecraft.world.entity.player.Player p) { com.aof.mysticalbees.sets.SetEnchants.apply(st, com.aof.mysticalbees.sets.SetEnchants.SHIELD); super.onCraftedBy(st, l, p); }
        @Override public ItemStack getDefaultInstance() { return com.aof.mysticalbees.sets.SetEnchants.apply(super.getDefaultInstance(), com.aof.mysticalbees.sets.SetEnchants.SHIELD); }
    }

    private StormWeapons() {}
}
