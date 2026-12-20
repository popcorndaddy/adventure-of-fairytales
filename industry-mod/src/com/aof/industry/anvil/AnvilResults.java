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

    /** True when it isn't a metal ingot (it's crushed rather than flattened, so the renderer draws it as a lump). */
    public static boolean isLump(Level level, ItemStack in) { return MetalPlates.plateFor(in).isEmpty() && !resultFor(level, in).isEmpty(); }
}
