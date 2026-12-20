package com.aof.industry.press;

import com.aof.industry.Registry;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * One Mechanical Press recipe: metal, and the shape plate on the bed (or none, for plates).
 * The Alloy Crucible's and the Crusher's recipes are the same thing without a shape, under their own types ({@link #kind()}).
 * Container layout used by the press and by tests: slot 0 is the metal, slot 1 the shape plate.
 */
public final class PressingRecipe implements Recipe<Container> {
    public static final int SHAPE_SLOT = 1;

    /** An ingredient that needs at least {@code count} items in one slot. */
    public record Counted(Ingredient ingredient, int count) {}

    private final ResourceLocation id;
    private final Ingredient shape;               // Ingredient.EMPTY = nothing may lie on the bed
    private final List<Counted> inputs;
    private final ItemStack result;
    private final int time;
    private final Kind kind;

    /** Which machine a recipe belongs to. */
    public enum Kind { PRESSING, ALLOYING, CRUSHING }

    public PressingRecipe(ResourceLocation id, Ingredient shape, List<Counted> inputs, ItemStack result, int time) { this(id, shape, inputs, result, time, Kind.PRESSING); }
    public PressingRecipe(ResourceLocation id, Ingredient shape, List<Counted> inputs, ItemStack result, int time, Kind kind) {
        this.kind = kind; this.id = id; this.shape = shape; this.inputs = List.copyOf(inputs); this.result = result; this.time = time;
    }

    public Ingredient shape() { return shape; }
    public List<Counted> inputs() { return inputs; }
    public ItemStack result() { return result; }
    public int time() { return time; }
    public Kind kind() { return kind; }
    public boolean needsShape() { return !shape.isEmpty(); }

    /**
     * True when the shape fits and the non-empty input stacks can be paired one-to-one with this recipe's ingredients,
     * each stack holding at least the needed count. A stack left over (an item the recipe doesn't use) is no match,
     * so nothing is ever silently eaten.
     */
    public boolean matches(List<ItemStack> stacks, ItemStack shapeStack) { return assignment(stacks, shapeStack) != null; }

    /**
     * For a match: which index of {@code stacks} feeds each ingredient (same order as {@link #inputs()}); else null.
     */
    public int[] assignment(List<ItemStack> stacks, ItemStack shapeStack) {
        if (needsShape() ? !shape.test(shapeStack) : !shapeStack.isEmpty()) return null;
        int filled = 0;
        for (ItemStack s : stacks) if (!s.isEmpty()) filled++;
        if (filled != inputs.size()) return null;
        int[] pick = new int[inputs.size()];
        return assign(stacks, new boolean[stacks.size()], 0, pick) ? pick : null;
    }

    private boolean assign(List<ItemStack> stacks, boolean[] used, int k, int[] pick) {
        if (k == inputs.size()) return true;
        Counted c = inputs.get(k);
        for (int i = 0; i < stacks.size(); i++) {
            ItemStack s = stacks.get(i);
            if (used[i] || s.isEmpty()) continue;
            if (c.ingredient().test(s) && s.getCount() >= c.count()) {
                used[i] = true; pick[k] = i;
                if (assign(stacks, used, k + 1, pick)) return true;
                used[i] = false;
            }
        }
        return false;
    }

    @Override public boolean matches(Container c, Level level) {
        List<ItemStack> in = new ArrayList<>();
        for (int i = 0; i < SHAPE_SLOT && i < c.getContainerSize(); i++) in.add(c.getItem(i));
        return matches(in, c.getContainerSize() > SHAPE_SLOT ? c.getItem(SHAPE_SLOT) : ItemStack.EMPTY);
    }
    @Override public ItemStack assemble(Container c, RegistryAccess access) { return result.copy(); }
    @Override public boolean canCraftInDimensions(int w, int h) { return true; }
    @Override public ItemStack getResultItem(RegistryAccess access) { return result; }
    @Override public ResourceLocation getId() { return id; }
    @Override public RecipeSerializer<?> getSerializer() { return (switch (kind) { case ALLOYING -> Registry.ALLOYING_SERIALIZER; case CRUSHING -> Registry.CRUSHING_SERIALIZER; default -> Registry.PRESSING_SERIALIZER; }).get(); }
    @Override public RecipeType<?> getType() { return (switch (kind) { case ALLOYING -> Registry.ALLOYING; case CRUSHING -> Registry.CRUSHING; default -> Registry.PRESSING; }).get(); }
    @Override public boolean isSpecial() { return true; }       // keeps it out of the vanilla recipe book
    @Override public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> l = NonNullList.create();
        for (Counted c : inputs) l.add(c.ingredient());
        return l;
    }
}
