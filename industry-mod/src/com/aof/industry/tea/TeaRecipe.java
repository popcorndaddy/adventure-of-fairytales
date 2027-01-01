package com.aof.industry.tea;

import com.aof.industry.Registry;
import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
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
import net.minecraft.world.level.Level;

import java.util.List;

/** What the Kettle makes: one or two ingredients (data: "ingredients") into a tea. When several fit, the one with more ingredients wins, then the higher "order". */
public record TeaRecipe(ResourceLocation id, NonNullList<Ingredient> in, ItemStack out, int order) implements Recipe<Container> {
    /** Whether everything in the kettle has its own place in this tea. */
    public boolean fits(List<ItemStack> has) {
        boolean[] used = new boolean[in.size()];
        next: for (ItemStack s : has) { for (int i = 0; i < used.length; i++) if (!used[i] && in.get(i).test(s)) { used[i] = true; continue next; } return false; }
        return true;
    }
    /** The tea these make, or null: every ingredient is there. */
    public static TeaRecipe find(Level l, List<ItemStack> has) {
        return has.isEmpty() ? null : l.getRecipeManager().getAllRecipesFor(Registry.TEA.get()).stream().filter(r -> r.in.size() == has.size() && r.fits(has)).max(java.util.Comparator.comparingInt(TeaRecipe::order).thenComparing(r -> r.id.toString())).orElse(null);
    }
    /** Whether these could be part of a tea. */
    public static boolean leads(Level l, List<ItemStack> has) { return l.getRecipeManager().getAllRecipesFor(Registry.TEA.get()).stream().anyMatch(r -> r.in.size() >= has.size() && r.fits(has)); }
    @Override public boolean matches(Container c, Level l) { return false; }
    @Override public ItemStack assemble(Container c, RegistryAccess r) { return out.copy(); }
    @Override public boolean canCraftInDimensions(int w, int h) { return true; }
    @Override public ItemStack getResultItem(RegistryAccess r) { return out; }
    @Override public NonNullList<Ingredient> getIngredients() { return in; }
    @Override public boolean isSpecial() { return true; }
    @Override public ResourceLocation getId() { return id; }
    @Override public RecipeSerializer<?> getSerializer() { return Registry.TEA_SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return Registry.TEA.get(); }

    public static class Serializer implements RecipeSerializer<TeaRecipe> {
        @Override public TeaRecipe fromJson(ResourceLocation id, JsonObject j) {
            NonNullList<Ingredient> in = NonNullList.create(); for (var e : GsonHelper.getAsJsonArray(j, "ingredients")) in.add(Ingredient.fromJson(e));
            return new TeaRecipe(id, in, net.minecraft.world.item.crafting.ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(j, "result")), GsonHelper.getAsInt(j, "order", 0));
        }
        @Override public TeaRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf b) { int n = b.readVarInt(); NonNullList<Ingredient> in = NonNullList.create(); for (int i = 0; i < n; i++) in.add(Ingredient.fromNetwork(b)); return new TeaRecipe(id, in, b.readItem(), b.readVarInt()); }
        @Override public void toNetwork(FriendlyByteBuf b, TeaRecipe r) { b.writeVarInt(r.in.size()); r.in.forEach(i -> i.toNetwork(b)); b.writeItem(r.out); b.writeVarInt(r.order); }
    }
}
