package com.aof.industry.blueprint;

import com.aof.industry.Registry;
import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * A ready-made Blueprint (data/aof_industry/recipes/blueprints/*.json, written by tools/industry_art/blueprints/export.py). They
 * are recipes only so they reach every client with the others: the Blueprint Table's Write list and JEI read them. "found": true
 * marks the four found only in chests, which the table won't write (it copies them once you have one).
 */
public final class BlueprintRecipe implements Recipe<Container> {
    private final ResourceLocation id;
    private final boolean found;
    private final Blueprint plan;

    public BlueprintRecipe(ResourceLocation id, boolean found, Blueprint plan) { this.id = id; this.found = found; this.plan = plan; }
    public boolean found() { return found; }
    public Blueprint plan() { return plan; }

    @Override public boolean matches(Container c, Level level) { return false; }
    @Override public ItemStack assemble(Container c, RegistryAccess r) { return BlueprintItem.of(id); }
    @Override public boolean canCraftInDimensions(int w, int h) { return false; }
    @Override public ItemStack getResultItem(RegistryAccess r) { return BlueprintItem.of(id); }
    @Override public ResourceLocation getId() { return id; }
    @Override public RecipeSerializer<?> getSerializer() { return Registry.BLUEPRINT_SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return Registry.BLUEPRINT_TYPE.get(); }
    @Override public boolean isSpecial() { return true; }

    public static final class Serializer implements RecipeSerializer<BlueprintRecipe> {
        @Override public BlueprintRecipe fromJson(ResourceLocation id, JsonObject j) { return new BlueprintRecipe(id, GsonHelper.getAsBoolean(j, "found", false), Blueprint.fromJson(j)); }
        @Override public BlueprintRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf b) { return new BlueprintRecipe(id, b.readBoolean(), Blueprint.read(b)); }
        @Override public void toNetwork(FriendlyByteBuf b, BlueprintRecipe r) { b.writeBoolean(r.found); r.plan.write(b); }
    }
}
