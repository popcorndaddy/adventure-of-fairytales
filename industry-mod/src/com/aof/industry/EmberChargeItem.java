package com.aof.industry;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

/** The premium fuel: burns 15 times longer than coal in any furnace or fire-box. */
public final class EmberChargeItem extends Item {
    public static final int BURN_TICKS = 1600 * 15;

    public EmberChargeItem(Properties props) { super(props); }

    @Override
    public int getBurnTime(ItemStack stack, RecipeType<?> type) { return BURN_TICKS; }
}
