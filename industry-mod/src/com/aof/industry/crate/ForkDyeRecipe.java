package com.aof.industry.crate;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** Fork + one dye: dyes the next undyed prong (left first). Fork + water bucket: clears both prongs. */
public class ForkDyeRecipe extends CustomRecipe {
    public ForkDyeRecipe(ResourceLocation id, CraftingBookCategory cat) { super(id, cat); }

    private record Parts(ItemStack fork, DyeColor dye, boolean water) {}

    private static Parts parts(CraftingContainer g) {
        ItemStack fork = ItemStack.EMPTY; DyeColor dye = null; boolean water = false; int n = 0;
        for (int i = 0; i < g.getContainerSize(); i++) {
            ItemStack s = g.getItem(i);
            if (s.isEmpty()) continue;
            n++;
            if (s.getItem() instanceof TuningForkItem && fork.isEmpty()) fork = s;
            else if (s.getItem() instanceof DyeItem d && dye == null) dye = d.getDyeColor();
            else if (s.is(Items.WATER_BUCKET)) water = true;
            else return null;
        }
        if (fork.isEmpty() || n != 2 || (dye == null) == !water) return null;
        return new Parts(fork, dye, water);
    }

    @Override public boolean matches(CraftingContainer g, Level l) {
        Parts p = parts(g);
        return p != null && (p.water || TuningForkItem.prong(p.fork, "ProngA") == null || TuningForkItem.prong(p.fork, "ProngB") == null);
    }

    @Override public ItemStack assemble(CraftingContainer g, RegistryAccess r) {
        Parts p = parts(g);
        if (p == null) return ItemStack.EMPTY;
        ItemStack out = p.fork.copyWithCount(1);
        if (p.water) { TuningForkItem.setProng(out, "ProngA", null); TuningForkItem.setProng(out, "ProngB", null); }
        else TuningForkItem.setProng(out, TuningForkItem.prong(out, "ProngA") == null ? "ProngA" : "ProngB", p.dye);
        return out;
    }

    @Override public boolean canCraftInDimensions(int w, int h) { return w * h >= 2; }
    @Override public RecipeSerializer<?> getSerializer() { return com.aof.industry.Registry.FORK_DYE_SERIALIZER.get(); }
}
