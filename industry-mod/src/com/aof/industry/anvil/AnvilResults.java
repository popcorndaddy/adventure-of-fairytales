package com.aof.industry.anvil;

import com.aof.industry.Registry;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** What an item becomes on the anvil: a hammering recipe first, then the metal's plate. Empty = it can't go on. */
public final class AnvilResults {
    private AnvilResults() {}

    public static ItemStack resultFor(Level level, ItemStack in) {
        if (in.isEmpty() || level == null) return ItemStack.EMPTY;
        for (HammeringRecipe r : level.getRecipeManager().getAllRecipesFor(Registry.HAMMERING.get()))
            if (r.ingredient().test(in)) return r.result().copy();
        return MetalPlates.plateFor(in);
    }

    /** The gear these parts belong to (the first recipe all of them fit), or null. */
    public static GearForgingRecipe gear(Level level, java.util.List<ItemStack> laid) { var all = gears(level, laid); return all.isEmpty() ? null : all.get(0); }
    public static java.util.List<GearForgingRecipe> gears(Level level, java.util.List<ItemStack> laid) {
        java.util.List<GearForgingRecipe> out = new java.util.ArrayList<>();
        if (level != null && !laid.isEmpty()) for (GearForgingRecipe r : level.getRecipeManager().getAllRecipesFor(Registry.GEAR_FORGING.get())) if (r.fit(laid) != null) out.add(r);
        return out;
    }

    /** True when it isn't a metal ingot (it's crushed rather than flattened, so the renderer draws it as a lump). */
    public static boolean isLump(Level level, ItemStack in) { return MetalPlates.plateFor(in).isEmpty() && !resultFor(level, in).isEmpty(); }
}
