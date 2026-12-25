package com.aof.mysticalbees.species;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.HoneyBottleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Ember Honey from the Ember Bee (owner, 22 Dec): a warming food. Drunk like honey (it cures poison too and gives the
 * bottle back); its food gives a short Fire Resistance, and it thaws a player who is freezing in powder snow.
 */
public class EmberHoneyItem extends HoneyBottleItem {
    public EmberHoneyItem(Properties props) {
        super(props);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity who) {
        if (!level.isClientSide) who.setTicksFrozen(0);
        return super.finishUsingItem(stack, level, who);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, java.util.List<net.minecraft.network.chat.Component> tip,
                                net.minecraft.world.item.TooltipFlag flag) {
        tip.add(net.minecraft.network.chat.Component.translatable("tooltip.mysticalbees.ember_honey")
                .withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
