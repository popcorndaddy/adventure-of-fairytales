package com.aof.mysticalbees.frost;

import com.aof.mysticalbees.sets.SetEnchants;
import com.aof.mysticalbees.sets.SetRules;
import com.aof.mysticalbees.sets.SetWeapon;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Map;

/** Rimeshot Crossbow: a crossbow that never breaks, with Piercing and Quick Charge built in. Its bolts pass through one mob
 *  and add 2 Chill to each mob they hit (FrostAbilities marks them as they are shot). */
public class RimeshotCrossbow extends CrossbowItem implements SetWeapon {
    static final Map<Enchantment, Integer> ENCHANTS = Map.of(Enchantments.PIERCING, 1, Enchantments.QUICK_CHARGE, 1);

    public RimeshotCrossbow() { super(new Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)); }

    @Override public SetRules.SetId setId() { return SetRules.SetId.FROST; }
    @Override public boolean isDamageable(ItemStack st) { return false; }
    @Override public boolean isValidRepairItem(ItemStack a, ItemStack b) { return false; }
    @Override public int getEnchantmentValue() { return 30; }

    @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.mysticalbees.rimeshot_crossbow").withStyle(ChatFormatting.AQUA));
        super.appendHoverText(st, l, t, f);
    }
    /** Held loaded, it is aimed with both arms like vanilla's crossbow (vanilla only checks for its own). */
    @Override public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> c) {
        c.accept(new net.minecraftforge.client.extensions.common.IClientItemExtensions() {
            @Override public net.minecraft.client.model.HumanoidModel.ArmPose getArmPose(net.minecraft.world.entity.LivingEntity e, net.minecraft.world.InteractionHand h, ItemStack st) {
                return !e.swinging && isCharged(st) ? net.minecraft.client.model.HumanoidModel.ArmPose.CROSSBOW_HOLD : null;
            }
        });
    }
    @Override public void inventoryTick(ItemStack st, Level l, Entity e, int slot, boolean sel) { SetEnchants.tick(st, l, e, ENCHANTS); super.inventoryTick(st, l, e, slot, sel); }
    @Override public void onCraftedBy(ItemStack st, Level l, Player p) { SetEnchants.apply(st, ENCHANTS); super.onCraftedBy(st, l, p); }
    @Override public ItemStack getDefaultInstance() { return SetEnchants.apply(super.getDefaultInstance(), ENCHANTS); }
}
