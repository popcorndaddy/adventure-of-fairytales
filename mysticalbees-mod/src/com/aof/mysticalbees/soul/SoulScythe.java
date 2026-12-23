package com.aof.mysticalbees.soul;

import com.aof.mysticalbees.sets.SetArmor;
import com.aof.mysticalbees.sets.SetEnchants;
import com.aof.mysticalbees.sets.SetRules;
import com.aof.mysticalbees.sets.SetWeapon;
import com.aof.mysticalbees.sets.SetWeapons;
import com.blakebr0.mysticalagriculture.item.tool.EssenceSwordItem;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;

import java.util.List;
import java.util.Map;

/** Soul Scythe: a wide sweep that heals you for each mob it hits; its kills give 2 Souls. Its own sweep replaces a sword's. */
public class SoulScythe extends EssenceSwordItem implements SetWeapon {
    static final Map<net.minecraft.world.item.enchantment.Enchantment, Integer> ENCHANTS = Map.of(
            net.minecraft.world.item.enchantment.Enchantments.SHARPNESS, 5, net.minecraft.world.item.enchantment.Enchantments.MOB_LOOTING, 3);

    public SoulScythe() { super(SetWeapons.TOOL, SetArmor.TIER, SetArmor.SLOTS); }

    @Override public SetRules.SetId setId() { return SetRules.SetId.SOUL; }
    @Override public boolean canPerformAction(ItemStack st, ToolAction a) { return a != ToolActions.SWORD_SWEEP && super.canPerformAction(st, a); }
    @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        Multimap<Attribute, AttributeModifier> m = super.getAttributeModifiers(slot, stack);
        return slot == EquipmentSlot.MAINHAND ? SetWeapons.rebase(m, BASE_ATTACK_DAMAGE_UUID, BASE_ATTACK_SPEED_UUID, SetWeapons.SCYTHE_DAMAGE, SetWeapons.SCYTHE_SPEED) : m;
    }
    @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.mysticalbees.soul_scythe").withStyle(ChatFormatting.LIGHT_PURPLE));
        super.appendHoverText(st, l, t, f);
    }
    @Override public Rarity getRarity(ItemStack st) { return Rarity.EPIC; }
    @Override public boolean isDamageable(ItemStack st) { return false; }
    @Override public void inventoryTick(ItemStack st, Level l, net.minecraft.world.entity.Entity e, int slot, boolean sel) { SetEnchants.tick(st, l, e, ENCHANTS); super.inventoryTick(st, l, e, slot, sel); }
    @Override public void onCraftedBy(ItemStack st, Level l, net.minecraft.world.entity.player.Player p) { SetEnchants.apply(st, ENCHANTS); super.onCraftedBy(st, l, p); }
    @Override public ItemStack getDefaultInstance() { return SetEnchants.apply(super.getDefaultInstance(), ENCHANTS); }
}
