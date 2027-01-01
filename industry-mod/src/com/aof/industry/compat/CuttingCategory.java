package com.aof.industry.compat;

import com.aof.industry.Registry;
import com.aof.industry.decor.MetalCutting;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** The Metal Cutter's page, laid out as the stonecutter's is. */
final class CuttingCategory implements IRecipeCategory<MetalCutting> {
    private final IDrawable back, icon;
    CuttingCategory(IGuiHelper g) { back = g.createDrawable(new ResourceLocation("jei", "textures/jei/gui/gui_vanilla.png"), 0, 220, 82, 34); icon = g.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(Registry.METAL_CUTTER.get())); }
    @Override public RecipeType<MetalCutting> getRecipeType() { return IndustryJei.CUTTING; }
    @Override public Component getTitle() { return Component.translatable("jei.aof_industry.metal_cutting"); }
    @Override public IDrawable getBackground() { return back; }
    @Override public IDrawable getIcon() { return icon; }
    @Override public void setRecipe(IRecipeLayoutBuilder b, MetalCutting r, IFocusGroup f) {
        b.addSlot(RecipeIngredientRole.INPUT, 1, 9).addIngredients(r.input()); b.addSlot(RecipeIngredientRole.OUTPUT, 61, 9).addItemStack(r.output());
    }
}
