package com.aof.mysticalbees.frost;

import com.aof.mysticalbees.sets.SetArmor;
import com.aof.mysticalbees.sets.SetMaterial;
import com.aof.mysticalbees.sets.SetRules;
import com.blakebr0.mysticalagriculture.item.armor.EssenceBootsItem;
import com.blakebr0.mysticalagriculture.item.armor.EssenceChestplateItem;
import com.blakebr0.mysticalagriculture.item.armor.EssenceHelmetItem;
import com.blakebr0.mysticalagriculture.item.armor.EssenceLeggingsItem;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import java.util.List;

/** Frostforged armour on the shared set baseline (see SetRules); Chill, Frost and Frost Shell live in FrostAbilities. */
public final class FrostArmor {
    static final SetRules.SetId SET = SetRules.SetId.FROST;

    public static int pieces(Player p) { return SetArmor.pieces(p, SET); }
    public static boolean fullSet(Player p) { return SetArmor.fullSet(p, SET); }

    static void tips(List<Component> list) {
        list.add(Component.translatable("tooltip.mysticalbees.frostforged_armor").withStyle(ChatFormatting.AQUA));
        list.add(Component.translatable("tooltip.mysticalbees.frost_info").withStyle(ChatFormatting.GRAY));
        list.add(Component.translatable("tooltip.mysticalbees.set_armor_resist").withStyle(ChatFormatting.RED));
    }

    public static class Helmet extends EssenceHelmetItem implements SetArmor.Piece {
        public Helmet() { super(SetMaterial.FROST, SetArmor.TIER, SetArmor.SLOTS); }
        @Override public SetRules.SetId setId() { return SET; }
        @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot s, ItemStack st) { return SetArmor.modifiers(super.getAttributeModifiers(s, st), s, EquipmentSlot.HEAD, SET); }
        @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) { tips(t); super.appendHoverText(st, l, t, f); }
        @Override public Rarity getRarity(ItemStack st) { return Rarity.EPIC; }
        @Override public void inventoryTick(ItemStack st, Level l, Entity e, int slot, boolean sel) { SetArmor.tick(st, l, EquipmentSlot.HEAD); super.inventoryTick(st, l, e, slot, sel); }
        @Override public void onCraftedBy(ItemStack st, Level l, Player p) { SetArmor.enchant(st, EquipmentSlot.HEAD); super.onCraftedBy(st, l, p); }
        @Override public ItemStack getDefaultInstance() { return SetArmor.enchant(super.getDefaultInstance(), EquipmentSlot.HEAD); }
        @Override public boolean isDamageable(ItemStack st) { return false; }
    }
    public static class Chestplate extends EssenceChestplateItem implements SetArmor.Piece {
        public Chestplate() { super(SetMaterial.FROST, SetArmor.TIER, SetArmor.SLOTS); }
        @Override public SetRules.SetId setId() { return SET; }
        @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot s, ItemStack st) { return SetArmor.modifiers(super.getAttributeModifiers(s, st), s, EquipmentSlot.CHEST, SET); }
        @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) { tips(t); super.appendHoverText(st, l, t, f); }
        @Override public Rarity getRarity(ItemStack st) { return Rarity.EPIC; }
        @Override public void inventoryTick(ItemStack st, Level l, Entity e, int slot, boolean sel) { SetArmor.tick(st, l, EquipmentSlot.CHEST); super.inventoryTick(st, l, e, slot, sel); }
        @Override public void onCraftedBy(ItemStack st, Level l, Player p) { SetArmor.enchant(st, EquipmentSlot.CHEST); super.onCraftedBy(st, l, p); }
        @Override public ItemStack getDefaultInstance() { return SetArmor.enchant(super.getDefaultInstance(), EquipmentSlot.CHEST); }
        @Override public boolean isDamageable(ItemStack st) { return false; }
    }
    public static class Leggings extends EssenceLeggingsItem implements SetArmor.Piece {
        public Leggings() { super(SetMaterial.FROST, SetArmor.TIER, SetArmor.SLOTS); }
        @Override public SetRules.SetId setId() { return SET; }
        @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot s, ItemStack st) { return SetArmor.modifiers(super.getAttributeModifiers(s, st), s, EquipmentSlot.LEGS, SET); }
        @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) { tips(t); super.appendHoverText(st, l, t, f); }
        @Override public Rarity getRarity(ItemStack st) { return Rarity.EPIC; }
        @Override public void inventoryTick(ItemStack st, Level l, Entity e, int slot, boolean sel) { SetArmor.tick(st, l, EquipmentSlot.LEGS); super.inventoryTick(st, l, e, slot, sel); }
        @Override public void onCraftedBy(ItemStack st, Level l, Player p) { SetArmor.enchant(st, EquipmentSlot.LEGS); super.onCraftedBy(st, l, p); }
        @Override public ItemStack getDefaultInstance() { return SetArmor.enchant(super.getDefaultInstance(), EquipmentSlot.LEGS); }
        @Override public boolean isDamageable(ItemStack st) { return false; }
    }
    public static class Boots extends EssenceBootsItem implements SetArmor.Piece {
        public Boots() { super(SetMaterial.FROST, SetArmor.TIER, SetArmor.SLOTS); }
        @Override public SetRules.SetId setId() { return SET; }
        @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot s, ItemStack st) { return SetArmor.modifiers(super.getAttributeModifiers(s, st), s, EquipmentSlot.FEET, SET); }
        @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) { tips(t); super.appendHoverText(st, l, t, f); }
        @Override public Rarity getRarity(ItemStack st) { return Rarity.EPIC; }
        @Override public void inventoryTick(ItemStack st, Level l, Entity e, int slot, boolean sel) { SetArmor.tick(st, l, EquipmentSlot.FEET); super.inventoryTick(st, l, e, slot, sel); }
        @Override public void onCraftedBy(ItemStack st, Level l, Player p) { SetArmor.enchant(st, EquipmentSlot.FEET); super.onCraftedBy(st, l, p); }
        @Override public ItemStack getDefaultInstance() { return SetArmor.enchant(super.getDefaultInstance(), EquipmentSlot.FEET); }
        @Override public boolean isDamageable(ItemStack st) { return false; }
        /** The full set walks on powder snow, like leather boots. */
        @Override public boolean canWalkOnPowderedSnow(ItemStack st, net.minecraft.world.entity.LivingEntity wearer) { return wearer instanceof Player p && fullSet(p); }
    }

    private FrostArmor() {}
}
