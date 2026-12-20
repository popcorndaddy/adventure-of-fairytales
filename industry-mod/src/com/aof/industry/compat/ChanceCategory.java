package com.aof.industry.compat;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

/** A JEI page for random finds: what goes in, and each thing that can come out with its chance on hover. Used for the
 *  Sifter's loose ground and the Sifting Table's brushing finds. */
final class ChanceCategory implements IRecipeCategory<ChanceCategory.Roll> {
    /** One input and its possible finds; each find may cycle through several items (a tag) sharing one chance. */
    record Roll(Ingredient input, List<List<ItemStack>> finds, List<Double> chances, String note) {}

    static final int PER_ROW = 6;
    private final RecipeType<Roll> type;
    private final IDrawable icon, arrow;
    private final String title;
    ChanceCategory(IGuiHelper g, RecipeType<Roll> type, ItemStack icon, String title) {
        this.type = type; this.icon = g.createDrawableItemStack(icon); this.arrow = g.getRecipeArrow(); this.title = title;
    }
    @Override public RecipeType<Roll> getRecipeType() { return type; }
    @Override public Component getTitle() { return Component.translatable(title); }
    @Override public IDrawable getIcon() { return icon; }
    @Override public int getWidth() { return 56 + PER_ROW * 18; }
    @Override public int getHeight() { return 50; }
    @Override public void setRecipe(IRecipeLayoutBuilder b, Roll r, IFocusGroup f) {
        b.addSlot(RecipeIngredientRole.INPUT, 1, 10).setStandardSlotBackground().addIngredients(r.input());
        for (int i = 0; i < r.finds().size() && i < PER_ROW * 2; i++) {
            double c = r.chances().get(i); int many = r.finds().get(i).size();
            b.addSlot(RecipeIngredientRole.OUTPUT, 52 + (i % PER_ROW) * 18, 1 + (i / PER_ROW) * 18).setOutputSlotBackground()
                    .addItemStacks(r.finds().get(i))
                    .addTooltipCallback((v, tip) -> tip.add(Component.translatable(many > 1 ? "jei.aof_industry.chance_any" : "jei.aof_industry.chance",
                            percent(c)).withStyle(ChatFormatting.GOLD)));
        }
    }
    static String percent(double c) { double p = c * 100; return p >= 10 ? String.valueOf(Math.round(p)) : String.format(java.util.Locale.ROOT, "%.1f", p); }
    @Override public void draw(Roll r, IRecipeSlotsView v, GuiGraphics g, double mx, double my) {
        arrow.draw(g, 23, 10);
        if (!r.note().isEmpty()) g.drawString(Minecraft.getInstance().font, Component.translatable(r.note()), 1, 40, 0xFF808080, false);
    }
}
