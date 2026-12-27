/*
 * Parts of this file (the forge page layout) are adapted from Ice and Fire's FireDragonForgeCategory and FireDragonForgeDrawable (https://github.com/AlexModGuy/Ice_and_Fire),
 * licensed under the GNU Lesser General Public License v3.0. This file is therefore also available under the LGPL v3.0.
 * See CREDITS-ART.md.
 */
package com.aof.buddies.compat.iaf.dragon.client;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;

/**
 * JEI pages for our dragon forges, laid out exactly like Ice and Fire's own "Fire Dragon Forge" pages (its texture
 * region, slots and moving flame bar), one per type, plus the same info pages Ice and Fire gives its dragon items.
 * Everything that touches Ice and Fire sits in {@link Pages}, so this class loads even without it.
 */
@mezz.jei.api.JeiPlugin
public final class NewDragonsJei implements IModPlugin {
    @Override public ResourceLocation getPluginUid() { return new ResourceLocation("aof_buddies", "new_dragons"); }
    private static boolean on() { return ModList.get().isLoaded("iceandfire"); }

    @Override public void registerCategories(IRecipeCategoryRegistration r) { if (on()) Pages.categories(r); }
    @Override public void registerRecipes(IRecipeRegistration r) { if (on()) Pages.recipes(r); }
    @Override public void registerRecipeCatalysts(IRecipeCatalystRegistration r) { if (on()) Pages.catalysts(r); }

    static final class Pages {
        static final java.util.Map<com.aof.buddies.compat.iaf.dragon.DragonKind, mezz.jei.api.recipe.RecipeType<com.github.alexthe666.iceandfire.recipe.DragonForgeRecipe>> TYPES = new java.util.HashMap<>();
        static mezz.jei.api.recipe.RecipeType<com.github.alexthe666.iceandfire.recipe.DragonForgeRecipe> type(com.aof.buddies.compat.iaf.dragon.DragonKind k) {
            return TYPES.computeIfAbsent(k, x -> mezz.jei.api.recipe.RecipeType.create("iceandfire", x.id + "dragonforge", com.github.alexthe666.iceandfire.recipe.DragonForgeRecipe.class));
        }
        static void categories(IRecipeCategoryRegistration r) {
            for (var k : com.aof.buddies.compat.iaf.dragon.DragonKind.ALL) r.addRecipeCategories(new Forge(k, r.getJeiHelpers().getGuiHelper()));
        }
        static void recipes(IRecipeRegistration r) {
            var level = net.minecraft.client.Minecraft.getInstance().level;
            if (level == null) return;
            var all = level.getRecipeManager().getAllRecipesFor(com.github.alexthe666.iceandfire.recipe.IafRecipeRegistry.DRAGON_FORGE_TYPE.get());
            for (var k : com.aof.buddies.compat.iaf.dragon.DragonKind.ALL) {
                r.addRecipes(type(k), all.stream().filter(x -> x.getDragonType().equals(k.id)).toList());
                var s = com.aof.buddies.compat.iaf.dragon.DragonItems.of(k);
                // the same help Ice and Fire gives its own blood, skulls, eggs and stews, in its own words
                r.addIngredientInfo(new net.minecraft.world.item.ItemStack(s.blood.get()), mezz.jei.api.constants.VanillaTypes.ITEM_STACK, net.minecraft.network.chat.Component.translatable("item.iceandfire.fire_dragon_blood.jei_desc"));
                r.addIngredientInfo(new net.minecraft.world.item.ItemStack(s.skull.get()), mezz.jei.api.constants.VanillaTypes.ITEM_STACK, net.minecraft.network.chat.Component.translatable("item.iceandfire.dragon_skull_fire.jei_desc"));
                r.addIngredientInfo(new net.minecraft.world.item.ItemStack(s.stew.get()), mezz.jei.api.constants.VanillaTypes.ITEM_STACK, net.minecraft.network.chat.Component.translatable("item.iceandfire.fire_stew.jei_desc"));
                for (var egg : s.eggs) r.addIngredientInfo(new net.minecraft.world.item.ItemStack(egg.get()), mezz.jei.api.constants.VanillaTypes.ITEM_STACK, net.minecraft.network.chat.Component.translatable("item.iceandfire." + k.id + "_dragonegg.jei_desc"));
            }
        }
        static void catalysts(IRecipeCatalystRegistration r) {
            for (var k : com.aof.buddies.compat.iaf.dragon.DragonKind.ALL)
                r.addRecipeCatalyst(new net.minecraft.world.item.ItemStack(com.aof.buddies.compat.iaf.dragon.DragonItems.of(k).coreOff.get()), type(k));
        }
    }

    /** One forge's page: Ice and Fire's background (texture region 3,4 to 173,83), its slots and its looping flame. */
    static final class Forge implements IRecipeCategory<com.github.alexthe666.iceandfire.recipe.DragonForgeRecipe> {
        final com.aof.buddies.compat.iaf.dragon.DragonKind kind;
        final mezz.jei.api.gui.drawable.IDrawable background, icon;
        final mezz.jei.api.gui.drawable.IDrawableAnimated flame;
        Forge(com.aof.buddies.compat.iaf.dragon.DragonKind k, mezz.jei.api.helpers.IGuiHelper g) {
            kind = k;
            ResourceLocation tex = new ResourceLocation("iceandfire", "textures/gui/dragonforge_" + k.id + ".png");
            background = g.createDrawable(tex, 3, 4, 170, 79);
            flame = g.drawableBuilder(tex, 0, 166, 128, 38).buildAnimated(100, mezz.jei.api.gui.drawable.IDrawableAnimated.StartDirection.LEFT, false);
            icon = g.createDrawableItemStack(new net.minecraft.world.item.ItemStack(com.aof.buddies.compat.iaf.dragon.DragonItems.of(k).coreOff.get()));
        }
        @Override public mezz.jei.api.recipe.RecipeType<com.github.alexthe666.iceandfire.recipe.DragonForgeRecipe> getRecipeType() { return Pages.type(kind); }
        @Override public net.minecraft.network.chat.Component getTitle() { return net.minecraft.network.chat.Component.translatable("iceandfire." + kind.id + "_dragon_forge"); }
        @Override public mezz.jei.api.gui.drawable.IDrawable getBackground() { return background; }
        @Override public mezz.jei.api.gui.drawable.IDrawable getIcon() { return icon; }
        @Override public void draw(com.github.alexthe666.iceandfire.recipe.DragonForgeRecipe r, mezz.jei.api.gui.ingredient.IRecipeSlotsView v, net.minecraft.client.gui.GuiGraphics gg, double mx, double my) {
            flame.draw(gg, 9, 19);
        }
        @Override public void setRecipe(mezz.jei.api.gui.builder.IRecipeLayoutBuilder b, com.github.alexthe666.iceandfire.recipe.DragonForgeRecipe r, mezz.jei.api.recipe.IFocusGroup f) {
            b.addSlot(mezz.jei.api.recipe.RecipeIngredientRole.INPUT, 64, 29).addIngredients(r.getInput());
            b.addSlot(mezz.jei.api.recipe.RecipeIngredientRole.INPUT, 82, 29).addIngredients(r.getBlood());
            var level = net.minecraft.client.Minecraft.getInstance().level;
            if (level != null) b.addSlot(mezz.jei.api.recipe.RecipeIngredientRole.OUTPUT, 144, 30).addItemStack(r.getResultItem(level.registryAccess()));
        }
    }
}
