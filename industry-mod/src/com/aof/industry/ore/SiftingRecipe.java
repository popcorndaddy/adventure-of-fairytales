package com.aof.industry.ore;

import com.aof.industry.Registry;
import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

/**
 * One crushed ore sifted, on the table or in a Sifter: the cleaned ore (which can't be sifted again) and some nuggets. How
 * many nuggets is a server setting. {@code nuggets} is an ingredient so it can be a tag: a metal whose nugget comes from
 * another mod uses that mod's, and with none installed there's a chance of a second cleaned ore worth the same.
 * JSON: {"type":"aof_industry:sifting","ingredient":{...},"result":{"item":"..."},"nuggets":{"tag":"forge:nuggets/copper"}}
 */
public final class SiftingRecipe implements Recipe<Container> {
    private final ResourceLocation id;
    private final Ingredient ingredient, nuggets;
    private final ItemStack result;
    public SiftingRecipe(ResourceLocation id, Ingredient ingredient, ItemStack result, Ingredient nuggets) {
        this.id = id; this.ingredient = ingredient; this.result = result; this.nuggets = nuggets;
    }

    public Ingredient ingredient() { return ingredient; }
    public ItemStack result() { return result; }

    private static final List<String> PREFER = List.of("minecraft", "aof_industry", "create");
    /** One nugget of this metal, or empty when no installed mod has one. Vanilla's first, then ours, then Create's. */
    public ItemStack nugget() {
        ItemStack best = ItemStack.EMPTY; int rank = Integer.MAX_VALUE;
        for (ItemStack s : nuggets.getItems()) {
            if (s.isEmpty() || s.is(net.minecraft.world.item.Items.BARRIER)) continue;                   // an empty tag shows a barrier
            int r = PREFER.indexOf(ForgeRegistries.ITEMS.getKey(s.getItem()).getNamespace());
            if (r < 0) r = PREFER.size();
            if (r < rank) { rank = r; best = s; }
        }
        return best.isEmpty() ? best : best.copyWithCount(1);
    }
    /** What {@code ores} crushed ores give: the cleaned ore, then the nuggets (perhaps empty). */
    public ItemStack[] sift(int ores, int nuggetsEach, RandomSource r) {
        ItemStack kept = result.copyWithCount(result.getCount() * ores), n = nugget();
        if (n.isEmpty()) {
            for (int i = 0; i < ores; i++) if (r.nextFloat() < nuggetsEach / 9f) kept.grow(1);
            return new ItemStack[]{kept, ItemStack.EMPTY};
        }
        return new ItemStack[]{kept, nuggetsEach <= 0 ? ItemStack.EMPTY : n.copyWithCount(ores * nuggetsEach)};
    }

    public static SiftingRecipe find(Level l, ItemStack s) {
        if (l == null || s.isEmpty()) return null;
        for (SiftingRecipe r : l.getRecipeManager().getAllRecipesFor(Registry.SIFTING.get())) if (r.ingredient.test(s)) return r;
        return null;
    }

    @Override public boolean matches(Container c, Level l) { return ingredient.test(c.getItem(0)); }
    @Override public ItemStack assemble(Container c, RegistryAccess a) { return result.copy(); }
    @Override public boolean canCraftInDimensions(int w, int h) { return true; }
    @Override public ItemStack getResultItem(RegistryAccess a) { return result; }
    @Override public ResourceLocation getId() { return id; }
    @Override public RecipeSerializer<?> getSerializer() { return Registry.SIFTING_SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return Registry.SIFTING.get(); }
    @Override public boolean isSpecial() { return true; }       // keeps it out of the vanilla recipe book

    public static final class Serializer implements RecipeSerializer<SiftingRecipe> {
        @Override public SiftingRecipe fromJson(ResourceLocation id, JsonObject j) {
            return new SiftingRecipe(id, Ingredient.fromJson(j.get("ingredient")), ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(j, "result")),
                    j.has("nuggets") ? Ingredient.fromJson(j.get("nuggets")) : Ingredient.EMPTY);
        }
        @Override public SiftingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf b) {
            return new SiftingRecipe(id, Ingredient.fromNetwork(b), b.readItem(), Ingredient.fromNetwork(b));
        }
        @Override public void toNetwork(FriendlyByteBuf b, SiftingRecipe r) { r.ingredient.toNetwork(b); b.writeItem(r.result); r.nuggets.toNetwork(b); }
    }
}
