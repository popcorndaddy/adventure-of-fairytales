package com.aof.industry.anvil;

import com.aof.industry.Registry;
import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Gear made on the Artificer's Anvil (the full pass): lay its parts on the anvil, in any order, and strike. Written like a shaped
 * crafting recipe ("pattern", "key", "result"); each part lies where the pattern has it. Gear made from
 * other gear of its kind keeps its enchantments and wear.
 */
public final class GearForgingRecipe implements Recipe<Container> {
    private final ShapedRecipe shape;
    public GearForgingRecipe(ShapedRecipe shape) { this.shape = shape; }
    public NonNullList<Ingredient> cells() { return shape.getIngredients(); }
    public int width() { return shape.getWidth(); }
    public int height() { return shape.getHeight(); }
    public ItemStack result() { return shape.getResultItem(RegistryAccess.EMPTY); }
    /** Which cell each laid part goes in, or null when they don't all belong to this. */
    public int[] fit(List<ItemStack> laid) {
        int[] at = new int[laid.size()]; boolean[] used = new boolean[cells().size()];
        for (int k = 0; k < laid.size(); k++) {
            at[k] = -1;
            for (int i = 0; i < used.length; i++) if (!used[i] && !cells().get(i).isEmpty() && cells().get(i).test(laid.get(k))) { used[i] = true; at[k] = i; break; }
            if (at[k] < 0) return null;
        }
        return at;
    }
    public int parts() { int n = 0; for (Ingredient i : cells()) if (!i.isEmpty()) n++; return n; }
    /** The finished piece; made from other gear of its kind (the Voidstone Grapple Gun from the iron one) it keeps what that had. */
    public ItemStack make(List<ItemStack> laid) {
        ItemStack out = result().copy();
        for (ItemStack s : laid) if (s.hasTag() && s.getItem().getClass() == out.getItem().getClass()) out.setTag(s.getTag().copy());
        return out;
    }

    @Override public boolean matches(Container c, Level l) { return false; }
    @Override public ItemStack assemble(Container c, RegistryAccess r) { return result().copy(); }
    @Override public boolean canCraftInDimensions(int w, int h) { return true; }
    @Override public ItemStack getResultItem(RegistryAccess r) { return result(); }
    @Override public NonNullList<Ingredient> getIngredients() { return shape.getIngredients(); }
    @Override public ResourceLocation getId() { return shape.getId(); }
    @Override public RecipeSerializer<?> getSerializer() { return Registry.GEAR_FORGING_SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return Registry.GEAR_FORGING.get(); }
    @Override public boolean isSpecial() { return true; }

    public static final class Serializer implements RecipeSerializer<GearForgingRecipe> {
        @Override public GearForgingRecipe fromJson(ResourceLocation id, JsonObject j) { return new GearForgingRecipe(RecipeSerializer.SHAPED_RECIPE.fromJson(id, j)); }
        @Override public GearForgingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf b) { return new GearForgingRecipe(RecipeSerializer.SHAPED_RECIPE.fromNetwork(id, b)); }
        @Override public void toNetwork(FriendlyByteBuf b, GearForgingRecipe r) { RecipeSerializer.SHAPED_RECIPE.toNetwork(b, r.shape); }
    }
}
