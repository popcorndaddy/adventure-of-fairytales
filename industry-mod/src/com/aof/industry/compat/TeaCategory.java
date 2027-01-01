package com.aof.industry.compat;

import com.aof.industry.Registry;
import com.aof.industry.tea.TeaRecipe;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** A tea: what goes in the Kettle, and the cup it's poured into. */
final class TeaCategory implements IRecipeCategory<TeaRecipe> {
    private final IDrawable back, icon, slot, arrow;
    TeaCategory(IGuiHelper g) { back = g.createBlankDrawable(118, 36); slot = g.getSlotDrawable(); icon = g.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(Registry.KETTLE.get())); arrow = g.createDrawable(new net.minecraft.resources.ResourceLocation("jei", "textures/jei/gui/gui_vanilla.png"), 24, 133, 24, 17); }
    @Override public RecipeType<TeaRecipe> getRecipeType() { return IndustryJei.TEAS; }
    @Override public Component getTitle() { return Component.translatable("jei.aof_industry.tea"); }
    @Override public IDrawable getBackground() { return back; }
    @Override public IDrawable getIcon() { return icon; }
    @Override public void setRecipe(IRecipeLayoutBuilder b, TeaRecipe r, IFocusGroup f) {
        for (int i = 0; i < r.in().size(); i++) b.addSlot(RecipeIngredientRole.INPUT, 1 + i * 18, 1).addIngredients(r.in().get(i)).setBackground(slot, -1, -1);
        b.addSlot(RecipeIngredientRole.INPUT, 47, 1).addItemStack(new ItemStack(Registry.TEACUP.get())).setBackground(slot, -1, -1); b.addSlot(RecipeIngredientRole.OUTPUT, 101, 1).addItemStack(r.out()).setBackground(slot, -1, -1);
    }
    @Override public void draw(TeaRecipe r, IRecipeSlotsView v, GuiGraphics g, double mx, double my) {
        arrow.draw(g, 70, 1); g.drawString(Minecraft.getInstance().font, Component.translatable("jei.aof_industry.tea.seconds", com.aof.industry.ServerConfig.KETTLE_SECONDS.get()), 1, 24, 0xFF808080, false);
    }
}
