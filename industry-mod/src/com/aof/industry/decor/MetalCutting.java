package com.aof.industry.decor;

import com.aof.industry.Registry;
import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.level.Level;

/** One thing the Metal Cutter makes; written like a stonecutting recipe ("ingredient", "result", "count"). */
public class MetalCutting extends SingleItemRecipe {
    public MetalCutting(ResourceLocation id, String group, Ingredient in, ItemStack out) { super(Registry.METAL_CUTTING.get(), Registry.METAL_CUTTING_SERIALIZER.get(), id, group, in, out); }
    @Override public boolean matches(Container c, Level l) { return ingredient.test(c.getItem(0)); }
    @Override public ItemStack getToastSymbol() { return new ItemStack(Registry.METAL_CUTTER.get()); }
    public Ingredient input() { return ingredient; }
    public ItemStack output() { return result; }
    public static class Serializer implements RecipeSerializer<MetalCutting> {
        @Override public MetalCutting fromJson(ResourceLocation id, JsonObject j) {
            var item = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new ResourceLocation(GsonHelper.getAsString(j, "result")));
            if (item == null || item == net.minecraft.world.item.Items.AIR) throw new com.google.gson.JsonSyntaxException("Unknown item " + j.get("result"));
            return new MetalCutting(id, GsonHelper.getAsString(j, "group", ""), Ingredient.fromJson(j.get("ingredient"), false), new ItemStack(item, GsonHelper.getAsInt(j, "count", 1)));
        }
        @Override public MetalCutting fromNetwork(ResourceLocation id, FriendlyByteBuf b) { return new MetalCutting(id, b.readUtf(), Ingredient.fromNetwork(b), b.readItem()); }
        @Override public void toNetwork(FriendlyByteBuf b, MetalCutting r) { b.writeUtf(r.group); r.ingredient.toNetwork(b); b.writeItem(r.result); }
    }
}
