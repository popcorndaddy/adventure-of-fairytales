package com.aof.mysticalbees.still;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** A plated meal: eating it gives the bowl back, as Farmer's Delight's meals do. */
public class BowlFoodItem extends Item {
    public BowlFoodItem(Properties p) { super(p); }

    @Override public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity who) {
        ItemStack rest = super.finishUsingItem(stack, level, who);
        if (who instanceof Player p && p.getAbilities().instabuild) return rest;
        if (rest.isEmpty()) return new ItemStack(Items.BOWL);
        if (who instanceof Player p && !p.getInventory().add(new ItemStack(Items.BOWL))) p.drop(new ItemStack(Items.BOWL), false);
        return rest;
    }

    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level level, java.util.List<net.minecraft.network.chat.Component> tip,
                                          net.minecraft.world.item.TooltipFlag flag) { FoodItem.tip(stack, tip); }
}
