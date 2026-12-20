package com.aof.industry.anvil;

import com.aof.industry.Registry;
import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

/**
 * Something hammered on the Artificer's Anvil that isn't an ingot becoming its plate (plates come from the metal's
 * tags, see {@link MetalPlates}). JSON: {"type":"aof_industry:hammering","ingredient":{...},"result":{"item":"..."}}.
 * Example: Raw Emberstone into Ember Dust (redesign v2, Ch 2).
 */
public final class HammeringRecipe implements Recipe<Container> {
    private final ResourceLocation id;
    private final Ingredient ingredient;
    private final ItemStack result;

    public HammeringRecipe(ResourceLocation id, Ingredient ingredient, ItemStack result) { this.id = id; this.ingredient = ingredient; this.result = result; }

    public Ingredient ingredient() { return ingredient; }
    public ItemStack result() { return result; }

    @Override public boolean matches(Container c, Level level) { return ingredient.test(c.getItem(0)); }
    @Override public ItemStack assemble(Container c, RegistryAccess r) { return result.copy(); }
    @Override public boolean canCraftInDimensions(int w, int h) { return true; }
    @Override public ItemStack getResultItem(RegistryAccess r) { return result; }
    @Override public ResourceLocation getId() { return id; }
    @Override public RecipeSerializer<?> getSerializer() { return Registry.HAMMERING_SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return Registry.HAMMERING.get(); }
    @Override public boolean isSpecial() { return true; }

    public static final class Serializer implements RecipeSerializer<HammeringRecipe> {
        @Override public HammeringRecipe fromJson(ResourceLocation id, JsonObject j) {
            return new HammeringRecipe(id, Ingredient.fromJson(j.get("ingredient")), ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(j, "result")));
        }
        @Override public HammeringRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf b) { return new HammeringRecipe(id, Ingredient.fromNetwork(b), b.readItem()); }
        @Override public void toNetwork(FriendlyByteBuf b, HammeringRecipe r) { r.ingredient.toNetwork(b); b.writeItem(r.result); }
    }
}
