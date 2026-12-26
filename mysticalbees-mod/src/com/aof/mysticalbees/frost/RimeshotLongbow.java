package com.aof.mysticalbees.frost;

import com.aof.mysticalbees.sets.SetArmor;
import com.aof.mysticalbees.sets.SetEnchants;
import com.aof.mysticalbees.sets.SetRules;
import com.aof.mysticalbees.sets.SetWeapon;
import com.aof.mysticalbees.sets.SetWeapons;
import com.blakebr0.mysticalagriculture.item.tool.EssenceBowItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Map;

/** Rimeshot Longbow (owner, 26 Dec: "swap the crossbow for a longbow, slow draw but decent damage to balance out the
 *  chakrams"): draws slowly and hits hard, and every arrow it fires adds 2 Chill (FrostAbilities marks them as they fly). */
public class RimeshotLongbow extends EssenceBowItem implements SetWeapon {
    static final Map<Enchantment, Integer> ENCHANTS = Map.of(Enchantments.POWER_ARROWS, 5, Enchantments.PUNCH_ARROWS, 1);

    /** Draw speed 0.75 (vanilla's bow is 1, the Wailing Bow 2.4) and 8 extra damage (the Wailing Bow has 6). */
    public RimeshotLongbow() { super(SetWeapons.TOOL, SetArmor.TIER, SetArmor.SLOTS, FrostRules.LONGBOW_DRAW, FrostRules.LONGBOW_DAMAGE); }

    @Override public SetRules.SetId setId() { return SetRules.SetId.FROST; }
    @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.mysticalbees.rimeshot_longbow").withStyle(ChatFormatting.AQUA));
        super.appendHoverText(st, l, t, f);
    }
    @Override public Rarity getRarity(ItemStack st) { return Rarity.EPIC; }
    @Override public boolean isDamageable(ItemStack st) { return false; }
    @Override public void inventoryTick(ItemStack st, Level l, Entity e, int slot, boolean sel) { SetEnchants.tick(st, l, e, ENCHANTS); super.inventoryTick(st, l, e, slot, sel); }
    @Override public void onCraftedBy(ItemStack st, Level l, Player p) { SetEnchants.apply(st, ENCHANTS); super.onCraftedBy(st, l, p); }
    @Override public ItemStack getDefaultInstance() { return SetEnchants.apply(super.getDefaultInstance(), ENCHANTS); }
}
