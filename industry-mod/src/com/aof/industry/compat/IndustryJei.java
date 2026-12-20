package com.aof.industry.compat;

import com.aof.industry.Registry;
import com.aof.industry.crate.TuningForkItem;
import com.aof.industry.press.PressingRecipe;
import mezz.jei.api.IModPlugin;

import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.List;

/**
 * JEI (client only, loaded by JEI itself): the Mechanical Press as a recipe category, the smelters and presses as
 * catalysts, example recipes for dyeing the Tuning Fork, and info pages for the tiers, the fork and the Reach upgrade.
 */
@mezz.jei.api.JeiPlugin
public final class IndustryJei implements IModPlugin {
    public static final RecipeType<PressingRecipe> PRESSING = RecipeType.create("aof_industry", "pressing", PressingRecipe.class);

    @Override public ResourceLocation getPluginUid() { return new ResourceLocation("aof_industry", "jei"); }

    @Override public void registerItemSubtypes(ISubtypeRegistration r) {
        r.registerSubtypeInterpreter(mezz.jei.api.constants.VanillaTypes.ITEM_STACK, Registry.TUNING_FORK.get(), (mezz.jei.api.ingredients.subtypes.IIngredientSubtypeInterpreter<ItemStack>) (s, ctx) -> {
            DyeColor a = TuningForkItem.prong(s, "ProngA"), b = TuningForkItem.prong(s, "ProngB");
            return (a == null ? "-" : a.getName()) + "/" + (b == null ? "-" : b.getName());
        });
    }

    @Override public void registerCategories(IRecipeCategoryRegistration r) {
        r.addRecipeCategories(new PressCategory(r.getJeiHelpers().getGuiHelper()));
    }

    @Override public void registerRecipes(IRecipeRegistration r) {
        var level = Minecraft.getInstance().level;
        if (level != null) r.addRecipes(PRESSING, level.getRecipeManager().getAllRecipesFor(Registry.PRESSING.get()));
        r.addRecipes(RecipeTypes.CRAFTING, forkExamples());
        info(r, Registry.ARTIFICERS_ANVIL.get(), "jei.aof_industry.info.anvil");
        info(r, Registry.ARTIFICERS_WRENCH.get(), "jei.aof_industry.info.wrench");
        info(r, Registry.PARTS_POUCH.get(), "jei.aof_industry.info.pouch");
        for (var h : new net.minecraft.world.level.ItemLike[]{Registry.ARTIFICERS_HAMMER.get(), Registry.EMBERBRASS_HAMMER.get(), Registry.MOONSILVER_HAMMER.get()})
            info(r, h, "jei.aof_industry.info.hammer");
        info(r, Registry.SORTING_CRATE.get(), "jei.aof_industry.info.crate");
        info(r, Registry.IRON_SORTING_CRATE.get(), "jei.aof_industry.info.iron_crate");
        info(r, Registry.EMBERBRASS_SORTING_CRATE.get(), "jei.aof_industry.info.emberbrass_crate");
        info(r, Registry.MOONSILVER_SORTING_CRATE.get(), "jei.aof_industry.info.moonsilver_crate");
        info(r, Registry.TUNING_FORK.get(), "jei.aof_industry.info.fork");
        info(r, Registry.REACH_UPGRADE.get(), "jei.aof_industry.info.reach");
        info(r, Registry.SPEED_UPGRADE.get(), "jei.aof_industry.info.speed");
        // where things are found and what isn't obvious from a recipe (owner, 13 Dec)
        info(r, Registry.EMBERSTONE_ORE.get(), "jei.aof_industry.info.emberstone_ore");
        info(r, Registry.DEEPSLATE_EMBERSTONE_ORE.get(), "jei.aof_industry.info.emberstone_ore");
        info(r, Registry.MOONSILVER_ORE.get(), "jei.aof_industry.info.moonsilver_ore");
        info(r, Registry.RAW_EMBERSTONE.get(), "jei.aof_industry.info.raw_emberstone");
        info(r, Registry.RAW_MOONSILVER.get(), "jei.aof_industry.info.raw_moonsilver");
        info(r, Registry.EMBER_DUST.get(), "jei.aof_industry.info.ember_dust");
        info(r, Registry.EMBER_CHARGE.get(), "jei.aof_industry.info.ember_charge");
        for (ItemLike die : new ItemLike[] {Registry.PLATE_DIE.get(), Registry.GEAR_DIE.get(), Registry.WIRE_DIE.get(), Registry.CRUSHING_DIE.get()})
            info(r, die, "jei.aof_industry.info.dies");
        info(r, Registry.UPGRADE_FRAME.get(), "jei.aof_industry.info.upgrade_frame");
        info(r, Registry.EFFICIENCY_UPGRADE.get(), "jei.aof_industry.info.efficiency");
        info(r, Registry.OUTPUT_UPGRADE.get(), "jei.aof_industry.info.output");
        for (ItemLike s : smelters()) info(r, s, "jei.aof_industry.info.smelter");
        for (ItemLike p : presses()) info(r, p, "jei.aof_industry.info.press");
    }

    private static void info(IRecipeRegistration r, ItemLike it, String key) { r.addIngredientInfo(it, Component.translatable(key)); }

    static ItemLike[] smelters() {
        return new ItemLike[]{Registry.HEARTH_SMELTER.get(), Registry.IRON_HEARTH_SMELTER.get(), Registry.EMBERBRASS_HEARTH_SMELTER.get(), Registry.MOONSILVER_HEARTH_SMELTER.get()};
    }
    static ItemLike[] presses() {
        return new ItemLike[]{Registry.MECHANICAL_PRESS.get(), Registry.IRON_MECHANICAL_PRESS.get(), Registry.EMBERBRASS_MECHANICAL_PRESS.get(), Registry.MOONSILVER_MECHANICAL_PRESS.get()};
    }

    /** What the fork's special dye recipe does, shown as ordinary shapeless examples: each colour on the first prong,
     *  each colour on the second (over a red first prong), and water washing both off. */
    private static List<CraftingRecipe> forkExamples() {
        List<CraftingRecipe> out = new ArrayList<>();
        ItemStack bare = new ItemStack(Registry.TUNING_FORK.get());
        ItemStack red = bare.copy(); TuningForkItem.setProng(red, "ProngA", DyeColor.RED);
        for (DyeColor d : DyeColor.values()) {
            ItemStack a = bare.copy(); TuningForkItem.setProng(a, "ProngA", d);
            out.add(shapeless("fork_a_" + d.getName(), a, Ingredient.of(bare), Ingredient.of(dye(d))));
            ItemStack b = red.copy(); TuningForkItem.setProng(b, "ProngB", d);
            out.add(shapeless("fork_b_" + d.getName(), b, Ingredient.of(red), Ingredient.of(dye(d))));
        }
        ItemStack both = red.copy(); TuningForkItem.setProng(both, "ProngB", DyeColor.BLUE);
        out.add(shapeless("fork_wash", bare, Ingredient.of(both), Ingredient.of(Items.WATER_BUCKET)));
        return out;
    }
    static ItemLike dye(DyeColor d) { return net.minecraft.world.item.DyeItem.byColor(d); }
    static CraftingRecipe shapeless(String id, ItemStack result, Ingredient... in) {
        NonNullList<Ingredient> list = NonNullList.create();
        for (Ingredient i : in) list.add(i);
        return new ShapelessRecipe(new ResourceLocation("aof_industry", "jei/" + id), "", CraftingBookCategory.MISC, result, list);
    }

    @Override public void registerRecipeCatalysts(IRecipeCatalystRegistration r) {
        for (ItemLike p : presses()) r.addRecipeCatalyst(new ItemStack(p), PRESSING);
        for (ItemLike s : smelters()) r.addRecipeCatalyst(new ItemStack(s), RecipeTypes.SMELTING);
    }

    /** Three inputs on the left, the die above the arrow, the result on the right; the time and "no die" under it. */
    static final class PressCategory implements IRecipeCategory<PressingRecipe> {
        private final IDrawable icon;
        private final IDrawableAnimated arrow;
        private final IGuiHelper gui;
        PressCategory(IGuiHelper g) {
            gui = g;
            icon = g.createDrawableItemStack(new ItemStack(Registry.MECHANICAL_PRESS.get()));
            arrow = g.createAnimatedRecipeArrow(100);
        }
        @Override public RecipeType<PressingRecipe> getRecipeType() { return PRESSING; }
        @Override public Component getTitle() { return Component.translatable("jei.aof_industry.pressing"); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 140; }
        @Override public int getHeight() { return 46; }

        @Override public void setRecipe(IRecipeLayoutBuilder b, PressingRecipe r, IFocusGroup f) {
            for (int i = 0; i < r.inputs().size() && i < 3; i++) {
                PressingRecipe.Counted c = r.inputs().get(i);
                List<ItemStack> stacks = new ArrayList<>();
                for (ItemStack s : c.ingredient().getItems()) stacks.add(s.copyWithCount(c.count()));
                b.addSlot(RecipeIngredientRole.INPUT, 1 + i * 18, 15).setStandardSlotBackground().addItemStacks(stacks);
            }
            if (r.needsDie()) b.addSlot(RecipeIngredientRole.CATALYST, 66, 1).setStandardSlotBackground().addIngredients(r.die());
            b.addSlot(RecipeIngredientRole.OUTPUT, 112, 15).setOutputSlotBackground().addItemStack(r.result());
        }

        @Override public void draw(PressingRecipe r, IRecipeSlotsView v, GuiGraphics g, double mx, double my) {
            arrow.draw(g, 60, 19);
            var font = Minecraft.getInstance().font;
            String t = Component.translatable("jei.aof_industry.seconds", String.format("%.1f", r.time() / 20f)).getString();
            g.drawString(font, t, 59, 37, 0xFF808080, false);
            if (!r.needsDie()) g.drawString(font, Component.translatable("jei.aof_industry.no_die"), 58, 4, 0xFF808080, false);
        }
    }
}
