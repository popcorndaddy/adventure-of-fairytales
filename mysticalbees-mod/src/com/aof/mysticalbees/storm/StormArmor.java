package com.aof.mysticalbees.storm;

import com.blakebr0.mysticalagriculture.item.armor.EssenceBootsItem;
import com.blakebr0.mysticalagriculture.item.armor.EssenceChestplateItem;
import com.blakebr0.mysticalagriculture.item.armor.EssenceHelmetItem;
import com.blakebr0.mysticalagriculture.item.armor.EssenceLeggingsItem;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.UUID;

/**
 * Stormforged armour: Mystical Agriculture essence armour (keeps augments), 3 augment slots, +4 health and
 * 0.25 knockback resistance per piece (a full set can't be knocked back), 15% magic resistance per piece
 * (see StormAbilities), and built-in Protection V + Blast Protection V.
 */
public final class StormArmor {
    static final int TIER = 5, SLOTS = 3;
    private static final UUID[] HEALTH = {
            UUID.fromString("5b0d6a91-1f3e-4f0a-9d4e-6b1c2a7e0b01"), UUID.fromString("5b0d6a91-1f3e-4f0a-9d4e-6b1c2a7e0b02"),
            UUID.fromString("5b0d6a91-1f3e-4f0a-9d4e-6b1c2a7e0b03"), UUID.fromString("5b0d6a91-1f3e-4f0a-9d4e-6b1c2a7e0b04")};

    private static final UUID[] KNOCKBACK = {
            UUID.fromString("5b0d6a91-1f3e-4f0a-9d4e-6b1c2a7e0c01"), UUID.fromString("5b0d6a91-1f3e-4f0a-9d4e-6b1c2a7e0c02"),
            UUID.fromString("5b0d6a91-1f3e-4f0a-9d4e-6b1c2a7e0c03"), UUID.fromString("5b0d6a91-1f3e-4f0a-9d4e-6b1c2a7e0c04")};
    public static final double KNOCKBACK_RESIST = 0.25, MAGIC_RESIST = 0.15;

    /** How many Stormforged pieces the player wears. */
    public static int pieces(Player p) {
        int n = 0;
        for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            net.minecraft.world.item.Item it = p.getItemBySlot(s).getItem();
            if (it instanceof Helmet || it instanceof Chestplate || it instanceof Leggings || it instanceof Boots) n++;
        }
        return n;
    }

    static Multimap<Attribute, AttributeModifier> withHealth(Multimap<Attribute, AttributeModifier> base, EquipmentSlot slot, EquipmentSlot mine) {
        if (slot != mine) return base;
        ImmutableMultimap.Builder<Attribute, AttributeModifier> b = ImmutableMultimap.builder();
        b.putAll(base);
        b.put(Attributes.MAX_HEALTH, new AttributeModifier(HEALTH[mine.getIndex()], "Stormforged health", 4.0, AttributeModifier.Operation.ADDITION));
        b.put(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(KNOCKBACK[mine.getIndex()], "Stormforged footing", KNOCKBACK_RESIST, AttributeModifier.Operation.ADDITION));
        return b.build();
    }

    static void tips(List<Component> list) {
        list.add(Component.translatable("tooltip.mysticalbees.stormforged_armor").withStyle(ChatFormatting.AQUA));
        list.add(Component.translatable("tooltip.mysticalbees.stormforged_armor_resist").withStyle(ChatFormatting.DARK_AQUA));
    }

    public static boolean fullSet(Player p) {
        return p.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof Helmet
                && p.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof Chestplate
                && p.getItemBySlot(EquipmentSlot.LEGS).getItem() instanceof Leggings
                && p.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof Boots;
    }

    public static class Helmet extends EssenceHelmetItem {
        public Helmet() { super(StormMaterials.ARMOR, TIER, SLOTS); }
        @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot s, ItemStack st) { return withHealth(super.getAttributeModifiers(s, st), s, EquipmentSlot.HEAD); }
        @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) { tips(t); super.appendHoverText(st, l, t, f); }
        @Override public Rarity getRarity(ItemStack st) { return Rarity.EPIC; }
        @Override public void inventoryTick(ItemStack st, Level l, net.minecraft.world.entity.Entity e, int slot, boolean sel) { StormEnchants.tick(st, l, e, StormEnchants.ARMOR); super.inventoryTick(st, l, e, slot, sel); }
        @Override public void onCraftedBy(ItemStack st, Level l, Player p) { StormEnchants.apply(st, StormEnchants.ARMOR); super.onCraftedBy(st, l, p); }
        @Override public ItemStack getDefaultInstance() { return StormEnchants.apply(super.getDefaultInstance(), StormEnchants.ARMOR); }
        @Override public boolean isDamageable(ItemStack st) { return false; }
    }
    public static class Chestplate extends EssenceChestplateItem {
        public Chestplate() { super(StormMaterials.ARMOR, TIER, SLOTS); }
        @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot s, ItemStack st) { return withHealth(super.getAttributeModifiers(s, st), s, EquipmentSlot.CHEST); }
        @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) { tips(t); super.appendHoverText(st, l, t, f); }
        @Override public Rarity getRarity(ItemStack st) { return Rarity.EPIC; }
        @Override public void inventoryTick(ItemStack st, Level l, net.minecraft.world.entity.Entity e, int slot, boolean sel) { StormEnchants.tick(st, l, e, StormEnchants.ARMOR); super.inventoryTick(st, l, e, slot, sel); }
        @Override public void onCraftedBy(ItemStack st, Level l, Player p) { StormEnchants.apply(st, StormEnchants.ARMOR); super.onCraftedBy(st, l, p); }
        @Override public ItemStack getDefaultInstance() { return StormEnchants.apply(super.getDefaultInstance(), StormEnchants.ARMOR); }
        @Override public boolean isDamageable(ItemStack st) { return false; }
    }
    public static class Leggings extends EssenceLeggingsItem {
        public Leggings() { super(StormMaterials.ARMOR, TIER, SLOTS); }
        @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot s, ItemStack st) { return withHealth(super.getAttributeModifiers(s, st), s, EquipmentSlot.LEGS); }
        @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) { tips(t); super.appendHoverText(st, l, t, f); }
        @Override public Rarity getRarity(ItemStack st) { return Rarity.EPIC; }
        @Override public void inventoryTick(ItemStack st, Level l, net.minecraft.world.entity.Entity e, int slot, boolean sel) { StormEnchants.tick(st, l, e, StormEnchants.ARMOR); super.inventoryTick(st, l, e, slot, sel); }
        @Override public void onCraftedBy(ItemStack st, Level l, Player p) { StormEnchants.apply(st, StormEnchants.ARMOR); super.onCraftedBy(st, l, p); }
        @Override public ItemStack getDefaultInstance() { return StormEnchants.apply(super.getDefaultInstance(), StormEnchants.ARMOR); }
        @Override public boolean isDamageable(ItemStack st) { return false; }
    }
    public static class Boots extends EssenceBootsItem {
        public Boots() { super(StormMaterials.ARMOR, TIER, SLOTS); }
        @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot s, ItemStack st) { return withHealth(super.getAttributeModifiers(s, st), s, EquipmentSlot.FEET); }
        @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) { tips(t); super.appendHoverText(st, l, t, f); }
        @Override public Rarity getRarity(ItemStack st) { return Rarity.EPIC; }
        @Override public void inventoryTick(ItemStack st, Level l, net.minecraft.world.entity.Entity e, int slot, boolean sel) { StormEnchants.tick(st, l, e, StormEnchants.ARMOR); super.inventoryTick(st, l, e, slot, sel); }
        @Override public void onCraftedBy(ItemStack st, Level l, Player p) { StormEnchants.apply(st, StormEnchants.ARMOR); super.onCraftedBy(st, l, p); }
        @Override public ItemStack getDefaultInstance() { return StormEnchants.apply(super.getDefaultInstance(), StormEnchants.ARMOR); }
        @Override public boolean isDamageable(ItemStack st) { return false; }
    }

    private StormArmor() {}
}
