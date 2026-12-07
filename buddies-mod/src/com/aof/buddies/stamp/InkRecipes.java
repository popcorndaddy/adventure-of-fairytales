package com.aof.buddies.stamp;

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

import java.util.ArrayList;
import java.util.List;

/** The three ink recipes, each exactly two items anywhere in the grid. */
public final class InkRecipes {
    private InkRecipes() {}

    static List<ItemStack> two(CraftingContainer g) {
        List<ItemStack> out = new ArrayList<>();
        for (int i = 0; i < g.getContainerSize(); i++) if (!g.getItem(i).isEmpty()) out.add(g.getItem(i));
        return out.size() == 2 ? out : null;
    }
    static ItemStack find(List<ItemStack> l, java.util.function.Predicate<ItemStack> p) {
        if (l == null) return null;
        for (ItemStack s : l) if (p.test(s)) return s;
        return null;
    }

    /** Ink sac + any dye + glass bottle = a jar of ink of that colour (the bottle also keeps it clear of Book of Dragons' paintball recipe). */
    public static final class FromDye extends CustomRecipe {
        public FromDye(ResourceLocation id, CraftingBookCategory c) { super(id, c); }
        private DyeColor dye(CraftingContainer g) {
            List<ItemStack> l = new ArrayList<>();
            for (int i = 0; i < g.getContainerSize(); i++) if (!g.getItem(i).isEmpty()) l.add(g.getItem(i));
            if (l.size() != 3) return null;
            ItemStack sac = find(l, s -> s.is(Items.INK_SAC)), bottle = find(l, s -> s.is(Items.GLASS_BOTTLE)),
                    dye = find(l, s -> s.getItem() instanceof DyeItem && !s.is(Items.INK_SAC));
            return sac != null && bottle != null && dye != null ? ((DyeItem) dye.getItem()).getDyeColor() : null;
        }
        @Override public boolean matches(CraftingContainer g, Level l) { return dye(g) != null; }
        @Override public ItemStack assemble(CraftingContainer g, RegistryAccess r) { DyeColor d = dye(g); return d == null ? ItemStack.EMPTY : InkItem.of(d, false); }
        @Override public boolean canCraftInDimensions(int w, int h) { return w * h >= 3; }
        @Override public RecipeSerializer<?> getSerializer() { return Stamps.INK_FROM_DYE.get(); }
    }

    /** Ink + glow ink sac = glowing ink of the same colour. */
    public static final class Glow extends CustomRecipe {
        public Glow(ResourceLocation id, CraftingBookCategory c) { super(id, c); }
        private ItemStack ink(CraftingContainer g) {
            List<ItemStack> l = two(g);
            ItemStack ink = find(l, s -> s.getItem() instanceof InkItem && InkItem.colour(s) != null && !InkItem.glow(s));
            return ink != null && find(l, s -> s.is(Items.GLOW_INK_SAC)) != null ? ink : null;
        }
        @Override public boolean matches(CraftingContainer g, Level l) { return ink(g) != null; }
        @Override public ItemStack assemble(CraftingContainer g, RegistryAccess r) { ItemStack i = ink(g); return i == null ? ItemStack.EMPTY : InkItem.of(InkItem.colour(i), true); }
        @Override public boolean canCraftInDimensions(int w, int h) { return w * h >= 2; }
        @Override public RecipeSerializer<?> getSerializer() { return Stamps.GLOW_INK.get(); }
    }

    /** Stamp + ink = the stamp inked in that colour with 64 marks (refills or recolours an inked stamp). */
    public static final class InkStamp extends CustomRecipe {
        public InkStamp(ResourceLocation id, CraftingBookCategory c) { super(id, c); }
        @Override public boolean matches(CraftingContainer g, Level l) {
            List<ItemStack> two = two(g);
            return find(two, s -> s.getItem() instanceof StampItem) != null && find(two, s -> s.getItem() instanceof InkItem && InkItem.colour(s) != null) != null;
        }
        @Override public ItemStack assemble(CraftingContainer g, RegistryAccess r) {
            List<ItemStack> two = two(g);
            ItemStack stamp = find(two, s -> s.getItem() instanceof StampItem), ink = find(two, s -> s.getItem() instanceof InkItem);
            if (stamp == null || ink == null || InkItem.colour(ink) == null) return ItemStack.EMPTY;
            ItemStack out = stamp.copyWithCount(1);
            StampItem.setInk(out, InkItem.colour(ink), InkItem.glow(ink), StampItem.CHARGES);
            return out;
        }
        @Override public boolean canCraftInDimensions(int w, int h) { return w * h >= 2; }
        @Override public RecipeSerializer<?> getSerializer() { return Stamps.INK_STAMP.get(); }
    }
}
