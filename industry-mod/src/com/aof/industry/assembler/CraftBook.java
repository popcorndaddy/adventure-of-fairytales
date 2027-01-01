package com.aof.industry.assembler;

import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Every crafting-table recipe in the game (any mod's), indexed by what it makes, for the {@link Planner}. Rebuilt when the
 * recipes reload. Recipes the planner can't reason about are left out: special ones (map cloning, dyeing armour, fireworks)
 * and ones that want items with particular data (a certain potion). Those still work in a crafting table as usual.
 */
public final class CraftBook implements Planner.Book<Item> {
    /** A recipe's grid width, so its cells land in the right places on the 3x3 grid. */
    public record Grid(CraftingRecipe recipe, int width) {}

    private static RecipeManager builtFor;
    private static CraftBook book;
    private final Map<Item, List<Planner.Recipe<Item>>> byResult = new HashMap<>();

    public static CraftBook of(Level level) {
        RecipeManager rm = level.getRecipeManager();
        if (book == null || builtFor != rm) { book = new CraftBook(level); builtFor = rm; }
        return book;
    }

    private CraftBook(Level level) {
        for (CraftingRecipe r : level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            if (r.isSpecial() || r.isIncomplete()) continue;
            ItemStack out = r.getResultItem(level.registryAccess());
            if (out.isEmpty() || out.hasTag()) continue;
            int w = r instanceof ShapedRecipe s ? s.getWidth() : 3;
            List<List<Item>> slots = new ArrayList<>();
            boolean fine = true;
            for (Ingredient in : r.getIngredients()) {
                if (in.isEmpty()) { slots.add(null); continue; }
                Set<Item> opts = new LinkedHashSet<>();
                for (ItemStack s : in.getItems()) { if (s.hasTag()) { fine = false; break; } opts.add(s.getItem()); }
                if (!fine || opts.isEmpty()) { fine = false; break; }
                slots.add(List.copyOf(opts));
            }
            if (!fine) continue;
            byResult.computeIfAbsent(out.getItem(), k -> new ArrayList<>()).add(new Planner.Recipe<>(slots, out.getItem(), out.getCount(), new Grid(r, w)));
        }
        // vanilla's own way first, so planks come from logs before any mod's roundabout recipe
        for (var l : byResult.values()) l.sort(java.util.Comparator.comparing(p -> { var id = ((Grid) p.handle()).recipe().getId(); return (id.getNamespace().equals("minecraft") ? "0" : "1") + id; }));
    }

    @Override public List<Planner.Recipe<Item>> making(Item item) { return byResult.getOrDefault(item, List.of()); }
    public boolean canMake(Item item) { return byResult.containsKey(item); }

    /** The grid a craft is checked and made on; nothing watches it. */
    public static CraftingContainer grid() {
        AbstractContainerMenu none = new AbstractContainerMenu(null, -1) {
            @Override public ItemStack quickMoveStack(Player p, int i) { return ItemStack.EMPTY; }
            @Override public boolean stillValid(Player p) { return false; }
        };
        return new TransientCraftingContainer(none, 3, 3);
    }
    /** Puts the step's items in their cells; {@code items.get(i)} goes in recipe cell i. */
    public static void fill(CraftingContainer g, Grid grid, List<ItemStack> items) {
        g.clearContent();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i) == null || items.get(i).isEmpty()) continue;
            g.setItem((i / grid.width()) * 3 + i % grid.width(), items.get(i));
        }
    }
    public static NonNullList<ItemStack> leftovers(Grid grid, CraftingContainer g) { return grid.recipe().getRemainingItems(g); }
}
