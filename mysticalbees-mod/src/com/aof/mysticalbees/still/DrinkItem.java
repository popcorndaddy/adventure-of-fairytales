package com.aof.mysticalbees.still;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** A drink in a glass bottle (Moon Pollen Tea, Mead), drunk and not eaten, giving the bottle back, as Farmer's Delight's
 *  drinks do; it can be drunk when not hungry. */
public class DrinkItem extends Item {
    public DrinkItem(Properties p) { super(p.stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)); }

    @Override public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.DRINK; }

    @Override public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity who) {
        ItemStack rest = super.finishUsingItem(stack, level, who);
        if (who instanceof Player p && p.getAbilities().instabuild) return rest;
        if (rest.isEmpty()) return new ItemStack(Items.GLASS_BOTTLE);
        if (who instanceof Player p && !p.getInventory().add(new ItemStack(Items.GLASS_BOTTLE))) p.drop(new ItemStack(Items.GLASS_BOTTLE), false);
        return rest;
    }

    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level level, java.util.List<net.minecraft.network.chat.Component> tip,
                                          net.minecraft.world.item.TooltipFlag flag) { FoodItem.tip(stack, tip); }
}
