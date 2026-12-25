package com.aof.mysticalbees.compat;

import com.aof.mysticalbees.MysticalBees;
import com.aof.mysticalbees.compat.MBJeiData.CharmPage;
import com.aof.mysticalbees.compat.MBJeiData.CrossPage;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/**
 * JEI (client only, loaded by JEI itself): what each Garden Post charm does, and which crops cross into which hybrid.
 * The pages' contents come from {@link MBJeiData}, which reads the live config.
 */
@mezz.jei.api.JeiPlugin
public final class MBJeiPlugin implements IModPlugin {
    public static final RecipeType<CharmPage> CHARMS = RecipeType.create(MysticalBees.MODID, "charms", CharmPage.class);
    public static final RecipeType<CrossPage> CROSSING = RecipeType.create(MysticalBees.MODID, "crossing", CrossPage.class);

    @Override public ResourceLocation getPluginUid() { return new ResourceLocation(MysticalBees.MODID, "jei"); }

    @Override public void registerCategories(IRecipeCategoryRegistration r) {
        IGuiHelper g = r.getJeiHelpers().getGuiHelper();
        r.addRecipeCategories(new CharmCategory(g), new CrossingCategory(g));
    }

    @Override public void registerRecipes(IRecipeRegistration r) {
        r.addRecipes(CHARMS, MBJeiData.charms());
        r.addRecipes(CROSSING, MBJeiData.crossings());
        r.addIngredientInfo(MysticalBees.GARDEN_POST_ITEM.get(), Component.translatable("tooltip.mysticalbees.garden_post"));
    }

    /** Without Storage and Industry the Moonsilver Bee's egg and comb lead nowhere, so JEI doesn't list them. */
    @Override public void onRuntimeAvailable(mezz.jei.api.runtime.IJeiRuntime rt) {
        java.util.List<ItemStack> hide = new java.util.ArrayList<>();
        for (var o : com.aof.mysticalbees.species.SpeciesItems.INDUSTRY_ONLY)
            if (!com.aof.mysticalbees.species.SpeciesItems.shown(o.get())) hide.add(new ItemStack(o.get()));
        if (!hide.isEmpty()) rt.getIngredientManager().removeIngredientsAtRuntime(mezz.jei.api.constants.VanillaTypes.ITEM_STACK, hide);
    }

    @Override public void registerRecipeCatalysts(IRecipeCatalystRegistration r) {
        r.addRecipeCatalyst(new ItemStack(MysticalBees.GARDEN_POST_ITEM.get()), CHARMS);   // crossing needs no post
    }

    /** Draws wrapped gray text and returns the y below it. */
    static int text(GuiGraphics g, Component c, int x, int y, int width) {
        Font font = Minecraft.getInstance().font;
        for (FormattedCharSequence line : font.split(c, width)) {
            g.drawString(font, line, x, y, 0xFF404040, false);
            y += font.lineHeight + 1;
        }
        return y;
    }

    /** The charm on the left; what it does, and how far it reaches, beside it. */
    static final class CharmCategory implements IRecipeCategory<CharmPage> {
        private final IDrawable icon;
        CharmCategory(IGuiHelper g) { icon = g.createDrawableItemStack(new ItemStack(MysticalBees.GARDEN_POST_ITEM.get())); }
        @Override public RecipeType<CharmPage> getRecipeType() { return CHARMS; }
        @Override public Component getTitle() { return Component.translatable("jei.mysticalbees.charms"); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 160; }
        @Override public int getHeight() { return 52; }

        @Override public void setRecipe(IRecipeLayoutBuilder b, CharmPage p, IFocusGroup f) {
            b.addSlot(RecipeIngredientRole.INPUT, 1, 1).setStandardSlotBackground().addItemStack(p.charm());
        }

        @Override public void draw(CharmPage p, IRecipeSlotsView v, GuiGraphics g, double mx, double my) {
            int y = text(g, p.effect(), 22, 1, 138);
            text(g, Component.translatable("jei.mysticalbees.reach"), 22, y + 2, 138);
        }
    }

    /** Two parent seeds, a plus and an arrow, the hybrid seed; the rules and the chance under them. */
    static final class CrossingCategory implements IRecipeCategory<CrossPage> {
        private final IDrawable icon, arrow, plus;
        CrossingCategory(IGuiHelper g) {
            icon = g.createDrawableItemStack(new ItemStack(MysticalBees.BLOOM_POLLEN.get()));
            arrow = g.getRecipeArrow();
            plus = g.getRecipePlusSign();
        }
        @Override public RecipeType<CrossPage> getRecipeType() { return CROSSING; }
        @Override public Component getTitle() { return Component.translatable("jei.mysticalbees.crossing"); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 160; }
        @Override public int getHeight() { return 68; }

        @Override public void setRecipe(IRecipeLayoutBuilder b, CrossPage p, IFocusGroup f) {
            b.addSlot(RecipeIngredientRole.INPUT, 20, 1).setStandardSlotBackground().addItemStacks(p.parentA());
            b.addSlot(RecipeIngredientRole.INPUT, 56, 1).setStandardSlotBackground().addItemStacks(p.parentB());
            b.addSlot(RecipeIngredientRole.OUTPUT, 122, 1).setOutputSlotBackground().addItemStack(p.result());
        }

        @Override public void draw(CrossPage p, IRecipeSlotsView v, GuiGraphics g, double mx, double my) {
            plus.draw(g, 40, 4);
            arrow.draw(g, 84, 2);
            int y = text(g, Component.translatable("jei.mysticalbees.cross_rule"), 1, 24, 158);
            text(g, MBJeiData.chanceLine(p), 1, y + 1, 158);
        }
    }
}
