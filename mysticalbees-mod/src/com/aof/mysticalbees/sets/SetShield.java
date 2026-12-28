package com.aof.mysticalbees.sets;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** A set shield (Stormforged Bulwark, Soulforged Bone Ward, Emberforged Hearth Shield, Frostforged Glacier Ward, Verdantforged Bramble Ward): never breaks, built-in Thorns III, fills its set's meter when it blocks. */
public class SetShield extends ShieldItem implements SetWeapon {
    private final SetRules.SetId set;
    private final String tooltip;

    public SetShield(SetRules.SetId set, String tooltip) {
        super(new Properties().stacksTo(1).fireResistant());
        this.set = set; this.tooltip = tooltip;
    }

    @Override public SetRules.SetId setId() { return set; }
    @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable(tooltip).withStyle(switch (set) { case STORM -> ChatFormatting.AQUA; case SOUL -> ChatFormatting.LIGHT_PURPLE; case EMBER -> ChatFormatting.GOLD; case FROST -> ChatFormatting.AQUA; case VERDANT -> ChatFormatting.GREEN; }));
        super.appendHoverText(st, l, t, f);
    }
    @Override public Rarity getRarity(ItemStack st) { return Rarity.EPIC; }
    @Override public boolean isDamageable(ItemStack st) { return false; }
    @Override public boolean isValidRepairItem(ItemStack a, ItemStack b) { return false; }
    @Override public String getDescriptionId(ItemStack st) { return this.getDescriptionId(); }   // no banner colour prefix
    @Override public void inventoryTick(ItemStack st, Level l, Entity e, int slot, boolean sel) {
        SetEnchants.tick(st, l, e, SetEnchants.SHIELD);
        if (set == SetRules.SetId.STORM && l instanceof net.minecraft.server.level.ServerLevel sl && e instanceof Player p
                && p.isUsingItem() && p.getUseItem() == st) com.aof.mysticalbees.storm.StormEffects.raised(sl, p);
        super.inventoryTick(st, l, e, slot, sel);
    }
    @Override public void onCraftedBy(ItemStack st, Level l, Player p) { SetEnchants.apply(st, SetEnchants.SHIELD); super.onCraftedBy(st, l, p); }
    @Override public ItemStack getDefaultInstance() { return SetEnchants.apply(super.getDefaultInstance(), SetEnchants.SHIELD); }
}
