package com.aof.mysticalbees.soul;

import com.aof.mysticalbees.sets.SetArmor;
import com.aof.mysticalbees.sets.SetRules;
import com.aof.mysticalbees.sets.SetWeapon;
import com.aof.mysticalbees.sets.SetWeapons;
import com.blakebr0.mysticalagriculture.item.tool.EssenceBowItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Map;

/** Wailing Bow: an arrow that hits leaves a soul wisp that hunts the nearest hostile mob. Draws fast and hits hard, like the old Longbow. */
public class WailingBow extends EssenceBowItem implements SetWeapon {
    static final Map<net.minecraft.world.item.enchantment.Enchantment, Integer> ENCHANTS = Map.of(
            net.minecraft.world.item.enchantment.Enchantments.POWER_ARROWS, 5, net.minecraft.world.item.enchantment.Enchantments.PUNCH_ARROWS, 2);

    public WailingBow() { super(SetWeapons.TOOL, SetArmor.TIER, SetArmor.SLOTS, 2.4f, 6.0f); }

    @Override public SetRules.SetId setId() { return SetRules.SetId.SOUL; }
    @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.mysticalbees.wailing_bow").withStyle(ChatFormatting.LIGHT_PURPLE));
        super.appendHoverText(st, l, t, f);
    }
    @Override public Rarity getRarity(ItemStack st) { return Rarity.EPIC; }
    @Override public boolean isDamageable(ItemStack st) { return false; }
    @Override public void inventoryTick(ItemStack st, Level l, net.minecraft.world.entity.Entity e, int slot, boolean sel) { com.aof.mysticalbees.sets.SetEnchants.tick(st, l, e, ENCHANTS); super.inventoryTick(st, l, e, slot, sel); }
    @Override public void onCraftedBy(ItemStack st, Level l, net.minecraft.world.entity.player.Player p) { com.aof.mysticalbees.sets.SetEnchants.apply(st, ENCHANTS); super.onCraftedBy(st, l, p); }
    @Override public ItemStack getDefaultInstance() { return com.aof.mysticalbees.sets.SetEnchants.apply(super.getDefaultInstance(), ENCHANTS); }
}
