package com.aof.buddies.compat;

import com.aof.buddies.stamp.InkItem;
import com.aof.buddies.stamp.StampItem;
import com.aof.buddies.stamp.Stamps;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.subtypes.IIngredientSubtypeInterpreter;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapelessRecipe;

import java.util.ArrayList;
import java.util.List;

/** JEI (client only, loaded by JEI itself): every ink colour as its own item, the ink and stamp recipes as examples, info pages. */
@mezz.jei.api.JeiPlugin
public final class BuddiesJei implements IModPlugin {
    @Override public ResourceLocation getPluginUid() { return new ResourceLocation("aof_buddies", "jei"); }

    @Override public void registerItemSubtypes(ISubtypeRegistration r) {
        r.registerSubtypeInterpreter(VanillaTypes.ITEM_STACK, Stamps.INK.get(), (IIngredientSubtypeInterpreter<ItemStack>) (s, ctx) -> {
            DyeColor c = InkItem.colour(s);
            return (c == null ? "" : c.getName()) + (InkItem.glow(s) ? "_glow" : "");
        });
    }

    @Override public void registerRecipes(IRecipeRegistration r) {
        List<CraftingRecipe> out = new ArrayList<>();
        ItemStack stamp = new ItemStack(Stamps.STAMP.get());
        for (DyeColor d : DyeColor.values()) {
            ItemStack ink = InkItem.of(d, false), glow = InkItem.of(d, true);
            out.add(shapeless("ink_" + d.getName(), ink, Ingredient.of(Items.INK_SAC), Ingredient.of(DyeItem.byColor(d)), Ingredient.of(Items.GLASS_BOTTLE)));
            out.add(shapeless("glow_ink_" + d.getName(), glow, Ingredient.of(ink), Ingredient.of(Items.GLOW_INK_SAC)));
            ItemStack inked = stamp.copy(); StampItem.setInk(inked, d, false, StampItem.CHARGES);
            out.add(shapeless("stamp_" + d.getName(), inked, Ingredient.of(stamp), Ingredient.of(ink)));
            ItemStack inkedGlow = stamp.copy(); StampItem.setInk(inkedGlow, d, true, StampItem.CHARGES);
            out.add(shapeless("stamp_glow_" + d.getName(), inkedGlow, Ingredient.of(stamp), Ingredient.of(glow)));
        }
        r.addRecipes(RecipeTypes.CRAFTING, out);
        r.addIngredientInfo(Stamps.STAMP.get(), Component.translatable("jei.aof_buddies.info.stamp"));
        r.addIngredientInfo(new net.minecraft.world.item.ItemStack(com.aof.buddies.rift.Rifts.RIFT_BLADE.get()), mezz.jei.api.constants.VanillaTypes.ITEM_STACK, Component.translatable("jei.aof_buddies.info.rift_blade"));
        r.addIngredientInfo(Stamps.INK.get(), Component.translatable("jei.aof_buddies.info.ink"));
    }

    private static CraftingRecipe shapeless(String id, ItemStack result, Ingredient... in) {
        NonNullList<Ingredient> list = NonNullList.create();
        for (Ingredient i : in) list.add(i);
        return new ShapelessRecipe(new ResourceLocation("aof_buddies", "jei/" + id), "", CraftingBookCategory.MISC, result, list);
    }
}
