package com.aof.industry;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

/** The premium fuel: burns 15 times longer than coal in any furnace or fire-box. */
public final class EmberChargeItem extends Item {
    public static final int BURN_TICKS = 1600 * 15;

    private final int burn;
    public EmberChargeItem(Properties props) { this(props, BURN_TICKS); }
    /** A Blazing Charge is the same canister with Crushed Cinderite in it: twice as long again. */
    public EmberChargeItem(Properties props, int burn) { super(props); this.burn = burn; }

    @Override
    public int getBurnTime(ItemStack stack, RecipeType<?> type) { return burn; }
}
