package com.aof.industry.compat;

import com.aof.industry.Registry;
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
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.List;

/**
 * JEI (client only, loaded by JEI itself): the Mechanical Press as a recipe category, the smelters and presses as
 * catalysts, info pages, and the Assembler's hooks.
 */
@mezz.jei.api.JeiPlugin
public final class IndustryJei implements IModPlugin {
    public static final RecipeType<PressingRecipe> PRESSING = RecipeType.create("aof_industry", "pressing", PressingRecipe.class);
    public static final RecipeType<PressingRecipe> ALLOYING = RecipeType.create("aof_industry", "alloying", PressingRecipe.class);
    public static final RecipeType<PressingRecipe> CRUSHING = RecipeType.create("aof_industry", "crushing", PressingRecipe.class);
    public static final RecipeType<com.aof.industry.ore.SiftingRecipe> SIFTING = RecipeType.create("aof_industry", "sifting", com.aof.industry.ore.SiftingRecipe.class);
    public static final RecipeType<ChanceCategory.Roll> LOOSE = RecipeType.create("aof_industry", "sifter_finds", ChanceCategory.Roll.class);
    public static final RecipeType<ChanceCategory.Roll> SAWING = RecipeType.create("aof_industry", "sawing", ChanceCategory.Roll.class);
    public static final RecipeType<ChanceCategory.Roll> BRUSHING = RecipeType.create("aof_industry", "brushing_finds", ChanceCategory.Roll.class);
    public static final RecipeType<com.aof.industry.rune.RuneRitualRecipe> RUNE_RITUAL = RecipeType.create("aof_industry", "rune_ritual", com.aof.industry.rune.RuneRitualRecipe.class);
    public static final RecipeType<com.aof.industry.blueprint.BlueprintRecipe> BLUEPRINTS = RecipeType.create("aof_industry", "blueprint", com.aof.industry.blueprint.BlueprintRecipe.class);
    public static final RecipeType<com.aof.industry.tea.TeaRecipe> TEAS = RecipeType.create("aof_industry", "tea", com.aof.industry.tea.TeaRecipe.class);
    public static final RecipeType<com.aof.industry.decor.MetalCutting> CUTTING = RecipeType.create("aof_industry", "metal_cutting", com.aof.industry.decor.MetalCutting.class);
    public static final RecipeType<com.aof.industry.anvil.GearForgingRecipe> GEAR = RecipeType.create("aof_industry", "gear_forging", com.aof.industry.anvil.GearForgingRecipe.class);
    public static final RecipeType<com.aof.industry.anvil.HammeringRecipe> HAMMERING = RecipeType.create("aof_industry", "hammering", com.aof.industry.anvil.HammeringRecipe.class);

    @Override public ResourceLocation getPluginUid() { return new ResourceLocation("aof_industry", "jei"); }

    @Override public void registerCategories(IRecipeCategoryRegistration r) {
        r.addRecipeCategories(new PressCategory(r.getJeiHelpers().getGuiHelper(), PRESSING, Registry.MECHANICAL_PRESS.get(), "jei.aof_industry.pressing"),
                new PressCategory(r.getJeiHelpers().getGuiHelper(), ALLOYING, Registry.ALLOY_CRUCIBLE.get(), "jei.aof_industry.alloying"),
                new PressCategory(r.getJeiHelpers().getGuiHelper(), CRUSHING, Registry.CRUSHER.get(), "jei.aof_industry.crushing"),
                new GearCategory(r.getJeiHelpers().getGuiHelper()), new SiftCategory(r.getJeiHelpers().getGuiHelper()));
        r.addRecipeCategories(new CuttingCategory(r.getJeiHelpers().getGuiHelper()), new TeaCategory(r.getJeiHelpers().getGuiHelper()));
        r.addRecipeCategories(new HammerCategory(r.getJeiHelpers().getGuiHelper()));
        r.addRecipeCategories(new RitualCategory(r.getJeiHelpers().getGuiHelper()));
        r.addRecipeCategories(new BlueprintCategory(r.getJeiHelpers().getGuiHelper()));
        r.addRecipeCategories(new ChanceCategory(r.getJeiHelpers().getGuiHelper(), LOOSE, new ItemStack(Registry.SIFTER.get()), "jei.aof_industry.sifter_finds"), new ChanceCategory(r.getJeiHelpers().getGuiHelper(), SAWING, new ItemStack(Registry.SAWMILL.get()), "jei.aof_industry.sawing"),
                new ChanceCategory(r.getJeiHelpers().getGuiHelper(), BRUSHING, new ItemStack(Registry.SIFTING_TABLE.get()), "jei.aof_industry.brushing_finds"));
    }

    @Override public void registerRecipes(IRecipeRegistration r) {
        var level = Minecraft.getInstance().level;
        if (level != null) r.addRecipes(PRESSING, level.getRecipeManager().getAllRecipesFor(Registry.PRESSING.get()));
        if (level != null) r.addRecipes(ALLOYING, level.getRecipeManager().getAllRecipesFor(Registry.ALLOYING.get()));
        if (level != null) r.addRecipes(CRUSHING, level.getRecipeManager().getAllRecipesFor(Registry.CRUSHING.get()));
        if (level != null) r.addRecipes(SIFTING, level.getRecipeManager().getAllRecipesFor(Registry.SIFTING.get()));
        if (level != null) r.addRecipes(CUTTING, level.getRecipeManager().getAllRecipesFor(Registry.METAL_CUTTING.get()));
        if (level != null) r.addRecipes(TEAS, level.getRecipeManager().getAllRecipesFor(Registry.TEA.get()));
        r.addRecipes(HAMMERING, hammering(level));
        if (level != null) r.addRecipes(GEAR, level.getRecipeManager().getAllRecipesFor(Registry.GEAR_FORGING.get()));
        if (level != null) r.addRecipes(RUNE_RITUAL, level.getRecipeManager().getAllRecipesFor(Registry.RUNE_RITUAL.get()));
        if (level != null) r.addRecipes(LOOSE, loose(level));
        r.addRecipes(BRUSHING, brushing()); if (level != null) r.addRecipes(SAWING, sawing(level));
        if (level != null) r.addRecipes(BLUEPRINTS, level.getRecipeManager().getAllRecipesFor(Registry.BLUEPRINT_TYPE.get()).stream()
                .sorted(java.util.Comparator.comparing((com.aof.industry.blueprint.BlueprintRecipe b) -> b.found()).thenComparing(b -> com.aof.industry.blueprint.BlueprintItem.buildingName(b.getId()).getString())).toList());
        info(r, Registry.ARTIFICERS_ANVIL.get(), "jei.aof_industry.info.anvil");
        info(r, Registry.ARTIFICERS_WRENCH.get(), "jei.aof_industry.info.wrench");
        info(r, Registry.METAL_CUTTER.get(), "jei.aof_industry.info.metal_cutter"); info(r, Registry.TELESCOPE.get(), "jei.aof_industry.info.telescope"); info(r, Registry.WALL_CLOCK.get(), "jei.aof_industry.info.wall_clock");
        info(r, Registry.TOOL_RACK.get(), "jei.aof_industry.info.tool_rack"); info(r, Registry.RAIN_BARREL.get(), "jei.aof_industry.info.rain_barrel");
        for (String m : List.of("iron", "copper")) info(r, com.aof.industry.decor.Decor.BLOCKS.get(m + "_railing").get(), "jei.aof_industry.info.railing");
        info(r, Registry.KETTLE.get(), "jei.aof_industry.info.kettle"); info(r, Registry.TEACUP.get(), "jei.aof_industry.info.teacup"); info(r, Registry.MUSIC_BOX.get(), "jei.aof_industry.info.music_box");
        Registry.CYLINDERS.forEach((n, c) -> info(r, c.get(), "jei.aof_industry.info." + (n.equals("cinder") ? "old_cylinder" : "music_cylinder")));
        info(r, Registry.LETTER.get(), "jei.aof_industry.info.letter"); info(r, Registry.MAILBOX.get(), "jei.aof_industry.info.mailbox"); info(r, Registry.PIN_BOARD.get(), "jei.aof_industry.info.pin_board"); info(r, Registry.STICKER_BASE.get(), "jei.aof_industry.info.sticker_base"); info(r, Registry.STICKY_NOTE.get(), "jei.aof_industry.info.sticky_note");
        for (var i : List.of(Registry.GEAR_FRAGMENT, Registry.LOST_BLUEPRINT)) info(r, i.get(), "jei.aof_industry.info." + i.getId().getPath());
        for (var l : Registry.SKY_LANTERNS) info(r, l.get(), "jei.aof_industry.info.sky_lantern");
        Registry.GLOBES.values().forEach(g -> info(r, g.get(), "jei.aof_industry.info.snow_globe"));
        for (var i : java.util.List.of(Registry.CLOCKWORK_SHAPE, Registry.CHAIN_SHAPE, Registry.LENS_SHAPE)) info(r, i.get(), "jei.aof_industry.info.rare_shapes");
        info(r, Registry.WORKSHOP_NOTES.get(), "jei.aof_industry.info.workshop_notes");
        info(r, Registry.PARTS_POUCH.get(), "jei.aof_industry.info.pouch"); info(r, Registry.VOID_POUCH.get(), "jei.aof_industry.info.void_pouch"); info(r, Registry.VOID_LINK.get(), "jei.aof_industry.info.void_link");
        info(r, Registry.HAND_CRANK.get(), "jei.aof_industry.info.hand_crank");
        info(r, Registry.WATER_WHEEL.get(), "jei.aof_industry.info.water_wheel");
        info(r, Registry.ALLOY_CRUCIBLE.get(), "jei.aof_industry.info.crucible");
        info(r, Registry.CRUSHER.get(), "jei.aof_industry.info.crusher");
        info(r, Registry.SIFTING_TABLE.get(), "jei.aof_industry.info.sifting_table");
        info(r, Registry.SIFTER.get(), "jei.aof_industry.info.sifter");
        info(r, Registry.DRIVE_BELT.get(), "jei.aof_industry.info.drive_belt");
        info(r, Registry.BELT_POST.get(), "jei.aof_industry.info.belt_post");
        info(r, Registry.CONVEYOR.get(), "jei.aof_industry.info.conveyor");
        info(r, Registry.ITEM_FILTER.get(), "jei.aof_industry.info.item_filter");
        info(r, Registry.ASSEMBLER.get(), "jei.aof_industry.info.assembler");
        info(r, Registry.RECLAIMER.get(), "jei.aof_industry.info.reclaimer");
        info(r, Registry.MIXING_VAT.get(), "jei.aof_industry.info.mixing_vat");
        info(r, Registry.ITEM_PIPE.get(), "jei.aof_industry.info.item_pipe");
        info(r, Registry.EMBER_BOILER.get(), "jei.aof_industry.info.boiler");
        info(r, Registry.HEAT_PIPE.get(), "jei.aof_industry.info.heat_pipe");
        for (var h : new net.minecraft.world.level.ItemLike[]{Registry.ARTIFICERS_HAMMER.get(), Registry.EMBERBRASS_HAMMER.get(), Registry.MOONSILVER_HAMMER.get()})
            info(r, h, "jei.aof_industry.info.hammer");
        info(r, Registry.SPEED_UPGRADE.get(), "jei.aof_industry.info.speed");
        // where things are found and what isn't obvious from a recipe (owner, 13 Dec)
        info(r, Registry.EMBERSTONE_ORE.get(), "jei.aof_industry.info.emberstone_ore");
        info(r, Registry.DEEPSLATE_EMBERSTONE_ORE.get(), "jei.aof_industry.info.emberstone_ore");
        info(r, Registry.MOONSILVER_ORE.get(), "jei.aof_industry.info.moonsilver_ore");
        info(r, Registry.RAW_EMBERSTONE.get(), "jei.aof_industry.info.raw_emberstone");
        info(r, Registry.RAW_MOONSILVER.get(), "jei.aof_industry.info.raw_moonsilver");
        info(r, Registry.EMBER_DUST.get(), "jei.aof_industry.info.ember_dust");
        info(r, Registry.EMBER_CHARGE.get(), "jei.aof_industry.info.ember_charge");
        for (ItemLike s : new ItemLike[]{Registry.GEAR_SHAPE.get(), Registry.WIRE_SHAPE.get()}) info(r, s, "jei.aof_industry.info.shapes");
        info(r, Registry.MOONSILVER_WIRE.get(), "jei.aof_industry.info.wire");
        info(r, Registry.UPGRADE_FRAME.get(), "jei.aof_industry.info.upgrade_frame");
        info(r, Registry.EFFICIENCY_UPGRADE.get(), "jei.aof_industry.info.efficiency");
        // the magic chapters: item id -> page (written with the journal)
        String[][] later = {{"wooden_shaft", "shaft"}, {"iron_shaft", "shaft"}, {"gearbox", "gearbox"}, {"flywheel", "flywheel"}, {"blazing_charge", "blazing_charge"}, {"cinderite_ore", "cinderite"}, {"basalt_cinderite_ore", "cinderite"}, {"raw_cinderite", "cinderite"},
                {"voidstone_ore", "voidstone"}, {"voidstone_shard", "voidstone"}, {"void_upgrade", "void_upgrade"}, {"compactor", "compactor"}, {"bin_controller", "bin_controller"}, {"sawmill", "sawmill"}, {"sawdust", "sawdust"}, {"particle_board", "particle_board"}, {"pump", "pump"},
                {"cinderite_tank", "tank"}, {"void_tank", "tank"}, {"budding_resonance", "budding_resonance"}, {"resonance_compass", "resonance_compass"}, {"resonance_extractor", "resonance_extractor"},
                {"resonance_attuner", "resonance_attuner"}, {"resonance_bucket", "resonance_bucket"}, {"inspectors_spectacles", "inspectors_spectacles"},
                {"rune_table", "rune_table"}, {"rune_pedestal", "rune_pedestal"}, {"kindling_sigil", "sigil"}, {"wisdom_sigil", "sigil"},
                {"gathering_sigil", "sigil"}, {"plenty_sigil", "sigil"}, {"mending_sigil", "sigil"}, {"rune_core", "rune_core"}, {"core_pylon", "core_pylon"},
                {"core_flagstone", "core_flagstone"}, {"rough_gem", "gem"}, {"cut_gem", "gem"}, {"polished_gem", "gem"}, {"radiant_gem", "gem"},
                {"scrying_orb", "scrying_orb"}, {"quarry_controller", "quarry_controller"},
                {"harvester", "harvester"}, {"tree_feller", "tree_feller"}, {"rancher", "rancher"}, {"sprinkler", "sprinkler"}, {"weather_ward", "weather_ward"}, {"builders_wand", "builders_wand"}, {"grapple_gun", "grapple_gun"}, {"void_grapple_gun", "grapple_gun"}, {"grapple_rope", "grapple_rope"}, {"chain_line", "grapple_rope"}, {"tool_belt", "tool_belt"}, {"quarry_pillar", "quarry_pillar"}, {"moonsilver_quarry_pillar", "moonsilver_quarry_pillar"}, {"cinderite_quarry_pillar", "cinderite_quarry_pillar"}, {"voidstone_quarry_pillar", "voidstone_quarry_pillar"}, {"copper_tank", "tank"}, {"emberbrass_tank", "tank"}, {"moonsilver_tank", "tank"},
                {"resonant_heart", "resonant_heart"}};
        for (String[] e : later) {
            var item = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(com.aof.industry.Industry.MODID, e[0]));
            if (item != null && item != net.minecraft.world.item.Items.AIR) info(r, item, "jei.aof_industry.info." + e[1]);
        }
        net.minecraftforge.registries.ForgeRegistries.ITEMS.getEntries().forEach(e -> {             // whole families, by the end of their names
            var id = e.getKey().location(); if (!id.getNamespace().equals(com.aof.industry.Industry.MODID)) return; String n = id.getPath();
            if (n.matches("(oak|spruce|dark_oak)_bin_[124]")) info(r, e.getValue(), "jei.aof_industry.info.bin");
            else if (n.endsWith("_capacity_upgrade")) info(r, e.getValue(), "jei.aof_industry.info.capacity_upgrade");
            else if (n.endsWith("_fluid_pipe")) info(r, e.getValue(), "jei.aof_industry.info.fluid_pipe");
            else if (n.endsWith("_item_pipe")) info(r, e.getValue(), "jei.aof_industry.info.item_pipe");
        });
        for (ItemLike s : smelters()) info(r, s, "jei.aof_industry.info.smelter");
        for (ItemLike p : presses()) info(r, p, "jei.aof_industry.info.press");
        if (Molten.active()) for (Molten.Metal m : Molten.ALL) {
            info(r, m.bucket.get(), "jei.aof_industry.info.molten");
            r.addIngredientInfo(new net.minecraftforge.fluids.FluidStack(m.still.get(), 1000), mezz.jei.api.forge.ForgeTypes.FLUID_STACK, Component.translatable("jei.aof_industry.info.molten"));
        }
    }

    /** The Sifter's loose ground: each find with its real chance in this pack. */
    static List<ChanceCategory.Roll> loose(net.minecraft.world.level.Level level) {
        List<ChanceCategory.Roll> out = new ArrayList<>();
        for (var f : level.getRecipeManager().getAllRecipesFor(Registry.SIFTING_FINDS.get())) {
            List<List<ItemStack>> items = new ArrayList<>(); List<Double> odds = new ArrayList<>();
            for (var x : f.present()) { items.add(List.of(x.stack())); odds.add(f.chance(x)); }
            out.add(new ChanceCategory.Roll(f.ingredient(), items, odds, ""));
        }
        return out;
    }
    /** What sifting crushed ore can turn up besides nuggets, per crushed ore: by hand on the Sifting Table, and in the Sifter. */
    /** Every mod's logs, grouped by the planks they saw into. */
    static List<ChanceCategory.Roll> sawing(net.minecraft.world.level.Level level) {
        var tags = net.minecraftforge.registries.ForgeRegistries.ITEMS.tags(); if (tags == null) return List.of();
        java.util.Map<net.minecraft.world.item.Item, List<ItemStack>> by = new java.util.LinkedHashMap<>();
        tags.getTag(net.minecraft.tags.ItemTags.LOGS).forEach(l -> {
            ItemStack p = com.aof.industry.saw.SawmillBlockEntity.planks(level, new ItemStack(l)); if (!p.isEmpty()) by.computeIfAbsent(p.getItem(), x -> new ArrayList<>()).add(new ItemStack(l));
        });
        List<ChanceCategory.Roll> out = new ArrayList<>();
        by.forEach((planks, logs) -> out.add(new ChanceCategory.Roll(Ingredient.of(logs.stream()), List.of(List.of(com.aof.industry.saw.SawmillBlockEntity.sawn(
                com.aof.industry.saw.SawmillBlockEntity.planks(level, logs.get(0)))), List.of(new ItemStack(Registry.SAWDUST.get(), com.aof.industry.ServerConfig.SAW_DUST.get()))), List.of(1.0, 1.0), "")));
        return out;
    }
    static List<ChanceCategory.Roll> brushing() {
        var tags = net.minecraftforge.registries.ForgeRegistries.ITEMS.tags();
        if (tags == null) return List.of();
        List<ChanceCategory.Roll> out = new ArrayList<>();
        for (boolean hand : new boolean[]{true, false}) {
            List<List<ItemStack>> items = new ArrayList<>(); List<Double> odds = new ArrayList<>();
            for (var t : com.aof.industry.ore.OreFinds.Tier.values()) {
                double share = com.aof.industry.ore.OreFinds.share(t, hand);
                if (share <= 0) continue;
                List<ItemStack> l = new ArrayList<>(); tags.getTag(t.tag).forEach(i -> l.add(new ItemStack(i)));
                items.add(l); odds.add(com.aof.industry.ore.OreFinds.chance(hand) * share);
            }
            if (!items.isEmpty()) out.add(new ChanceCategory.Roll(Ingredient.of(Registry.CRUSHED_IRON.get(), Registry.CRUSHED_GOLD.get(), Registry.CRUSHED_COPPER.get(), Registry.CRUSHED_MOONSILVER.get()),
                    items, odds, hand ? "jei.aof_industry.brushing_note" : "jei.aof_industry.sifter_note"));
        }
        return out;
    }

    private static void info(IRecipeRegistration r, ItemLike it, String key) { r.addIngredientInfo(it, Component.literal(com.aof.industry.client.JournalClient.words(net.minecraft.client.resources.language.I18n.get(key)))); }

    static ItemLike[] smelters() {
        return new ItemLike[]{Registry.HEARTH_SMELTER.get(), Registry.IRON_HEARTH_SMELTER.get(), Registry.EMBERBRASS_HEARTH_SMELTER.get(), Registry.MOONSILVER_HEARTH_SMELTER.get(), Registry.CINDERITE_HEARTH_SMELTER.get(), Registry.VOID_HEARTH_SMELTER.get()};
    }
    static ItemLike[] presses() {
        return new ItemLike[]{Registry.MECHANICAL_PRESS.get(), Registry.IRON_MECHANICAL_PRESS.get(), Registry.EMBERBRASS_MECHANICAL_PRESS.get(), Registry.MOONSILVER_MECHANICAL_PRESS.get(), Registry.CINDERITE_MECHANICAL_PRESS.get(), Registry.VOID_MECHANICAL_PRESS.get()};
    }

    /** The Assembler: JEI's transfer button picks the recipe, items dragged from JEI fill its ghost grid, its arrow opens the
     *  crafting recipes (spec: "Recipes come from JEI"). */
    @Override public void registerRecipeTransferHandlers(mezz.jei.api.registration.IRecipeTransferRegistration r) {
        r.addRecipeTransferHandler(new mezz.jei.api.recipe.transfer.IRecipeTransferHandler<com.aof.industry.assembler.AssemblerMenu, CraftingRecipe>() {
            @Override public Class<? extends com.aof.industry.assembler.AssemblerMenu> getContainerClass() { return com.aof.industry.assembler.AssemblerMenu.class; }
            @Override public java.util.Optional<net.minecraft.world.inventory.MenuType<com.aof.industry.assembler.AssemblerMenu>> getMenuType() { return java.util.Optional.of(Registry.ASSEMBLER_MENU.get()); }
            @Override public RecipeType<CraftingRecipe> getRecipeType() { return RecipeTypes.CRAFTING; }
            @Override public mezz.jei.api.recipe.transfer.IRecipeTransferError transferRecipe(com.aof.industry.assembler.AssemblerMenu m, CraftingRecipe recipe, IRecipeSlotsView slots,
                                                                                         net.minecraft.world.entity.player.Player p, boolean max, boolean doIt) {
                if (recipe.isSpecial()) return r.getTransferHelper().createUserErrorWithTooltip(Component.translatable("jei.aof_industry.assembler.special"));
                if (doIt) com.aof.industry.Net.toServer(new com.aof.industry.Net.AssemblerPick(m.containerId, recipe.getId()));
                return null;
            }
        }, RecipeTypes.CRAFTING);
    }
    /** The + on every recipe the Assembler can make: "Save recipe to Assembler" (owner, 21 Dec). */
    @Override public void registerAdvanced(mezz.jei.api.registration.IAdvancedRegistration r) { r.addRecipeButtonFactory(new AssemblerSaveButton()); }

    @Override public void registerGuiHandlers(mezz.jei.api.registration.IGuiHandlerRegistration r) {
        r.addRecipeClickArea(com.aof.industry.client.AssemblerScreen.class, 88 + 58, 30 + 20, 22, 14, RecipeTypes.CRAFTING);
    }

    @Override public void registerRecipeCatalysts(IRecipeCatalystRegistration r) {
        for (ItemLike p : presses()) r.addRecipeCatalyst(new ItemStack(p), PRESSING);
        r.addRecipeCatalyst(new ItemStack(Registry.METAL_CUTTER.get()), CUTTING); r.addRecipeCatalyst(new ItemStack(Registry.KETTLE.get()), TEAS);
        r.addRecipeCatalyst(new ItemStack(Registry.ALLOY_CRUCIBLE.get()), ALLOYING);
        r.addRecipeCatalyst(new ItemStack(Registry.CRUSHER.get()), CRUSHING);
        r.addRecipeCatalyst(new ItemStack(Registry.SIFTING_TABLE.get()), SIFTING);
        r.addRecipeCatalyst(new ItemStack(Registry.SIFTER.get()), SIFTING);
        r.addRecipeCatalyst(new ItemStack(Registry.ARTIFICERS_ANVIL.get()), HAMMERING, GEAR);
        r.addRecipeCatalyst(new ItemStack(Registry.RUNE_TABLE.get()), RUNE_RITUAL);
        r.addRecipeCatalyst(new ItemStack(Registry.BLUEPRINT_TABLE.get()), BLUEPRINTS);
        r.addRecipeCatalyst(new ItemStack(Registry.RUNE_PEDESTAL.get()), RUNE_RITUAL);
        r.addRecipeCatalyst(new ItemStack(Registry.SIFTER.get()), LOOSE); r.addRecipeCatalyst(new ItemStack(Registry.SAWMILL.get()), SAWING);
        r.addRecipeCatalyst(new ItemStack(Registry.SIFTING_TABLE.get()), BRUSHING);
        r.addRecipeCatalyst(new ItemStack(Registry.ARTIFICERS_HAMMER.get()), HAMMERING);
        for (ItemLike s : smelters()) r.addRecipeCatalyst(new ItemStack(s), RecipeTypes.SMELTING);
        // the Mixing Vat runs these at their own cost: show it beside them (Create's and Farmer's Delight's types only when installed)
        ItemStack vat = new ItemStack(Registry.MIXING_VAT.get());
        r.addRecipeCatalyst(vat, RecipeTypes.BREWING);
        for (String id : new String[]{"create:mixing", "farmersdelight:cooking"})
            r.getJeiHelpers().getRecipeType(new ResourceLocation(id)).ifPresent(t -> r.addRecipeCatalyst(vat, t));
    }

    /** Three inputs on the left, the shape plate (if any) above the arrow, the result on the right, the time under it. */
    static final class PressCategory implements IRecipeCategory<PressingRecipe> {
        private final IDrawable icon;
        private final IDrawableAnimated arrow;
        private final IGuiHelper gui;
        private final RecipeType<PressingRecipe> type; private final String title;
        PressCategory(IGuiHelper g, RecipeType<PressingRecipe> type, net.minecraft.world.level.ItemLike machine, String title) {
            gui = g; this.type = type; this.title = title;
            icon = g.createDrawableItemStack(new ItemStack(machine));
            arrow = g.createAnimatedRecipeArrow(100);
        }
        @Override public RecipeType<PressingRecipe> getRecipeType() { return type; }
        @Override public Component getTitle() { return Component.translatable(title); }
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
            if (r.needsShape()) b.addSlot(RecipeIngredientRole.CATALYST, 66, 1).setStandardSlotBackground().addIngredients(r.shape());
            b.addSlot(RecipeIngredientRole.OUTPUT, 112, 15).setOutputSlotBackground().addItemStack(r.result());
        }

        @Override public void draw(PressingRecipe r, IRecipeSlotsView v, GuiGraphics g, double mx, double my) {
            arrow.draw(g, 60, 19);
            var font = Minecraft.getInstance().font;
            String t = Component.translatable("jei.aof_industry.seconds", String.format("%.1f", r.time() / 20f)).getString();
            g.drawString(font, t, 59, 37, 0xFF808080, false);
        }
    }

    /** Gear made on the anvil: the parts as they lie, and the result. */
    static final class GearCategory implements IRecipeCategory<com.aof.industry.anvil.GearForgingRecipe> {
        private final IDrawable icon, arrow, hammer;
        GearCategory(IGuiHelper g) { icon = g.createDrawableItemStack(new ItemStack(Registry.ARTIFICERS_ANVIL.get())); arrow = g.getRecipeArrow(); hammer = g.createDrawableItemStack(new ItemStack(Registry.ARTIFICERS_HAMMER.get())); }
        @Override public RecipeType<com.aof.industry.anvil.GearForgingRecipe> getRecipeType() { return GEAR; }
        @Override public Component getTitle() { return Component.translatable("jei.aof_industry.gear_forging"); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 120; }
        @Override public int getHeight() { return 56; }
        @Override public void setRecipe(IRecipeLayoutBuilder b, com.aof.industry.anvil.GearForgingRecipe r, IFocusGroup f) {
            for (int i = 0; i < 9; i++) { int x = i % 3, y = i / 3; var s = b.addSlot(RecipeIngredientRole.INPUT, 2 + x * 18, 2 + y * 18).setStandardSlotBackground(); if (x < r.width() && y < r.height()) s.addIngredients(r.cells().get(y * r.width() + x)); }
            b.addSlot(RecipeIngredientRole.OUTPUT, 97, 20).setOutputSlotBackground().addItemStack(r.result());
        }
        @Override public void draw(com.aof.industry.anvil.GearForgingRecipe r, IRecipeSlotsView v, GuiGraphics g, double mx, double my) { arrow.draw(g, 63, 20); hammer.draw(g, 67, 2); }
    }

    /** Crushed ore on the left; the cleaned ore and its nuggets on the right; the chance of a find underneath. */
    static final class SiftCategory implements IRecipeCategory<com.aof.industry.ore.SiftingRecipe> {
        private final IDrawable icon, arrow;
        SiftCategory(IGuiHelper g) { icon = g.createDrawableItemStack(new ItemStack(Registry.SIFTING_TABLE.get())); arrow = g.getRecipeArrow(); }
        @Override public RecipeType<com.aof.industry.ore.SiftingRecipe> getRecipeType() { return SIFTING; }
        @Override public Component getTitle() { return Component.translatable("jei.aof_industry.sifting"); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 130; }
        @Override public int getHeight() { return 44; }
        @Override public void setRecipe(IRecipeLayoutBuilder b, com.aof.industry.ore.SiftingRecipe r, IFocusGroup f) {
            b.addSlot(RecipeIngredientRole.INPUT, 5, 9).setStandardSlotBackground().addIngredients(r.ingredient());
            b.addSlot(RecipeIngredientRole.OUTPUT, 70, 9).setOutputSlotBackground().addItemStack(r.result());
            ItemStack n = r.nugget();
            int each = com.aof.industry.ServerConfig.SPEC.isLoaded() ? com.aof.industry.ServerConfig.SIFT_NUGGETS.get() : 4;
            if (!n.isEmpty() && each > 0) b.addSlot(RecipeIngredientRole.OUTPUT, 102, 9).setOutputSlotBackground().addItemStack(n.copyWithCount(each));
        }
        @Override public void draw(com.aof.industry.ore.SiftingRecipe r, IRecipeSlotsView v, GuiGraphics g, double mx, double my) {
            arrow.draw(g, 34, 10);
            g.drawString(Minecraft.getInstance().font, Component.translatable(r.nugget().isEmpty() ? "jei.aof_industry.sifting.extra" : "jei.aof_industry.sifting.finds"), 2, 34, 0xFF808080, false);
        }
    }

    /** The anvil's recipes for JEI: every metal with an ingot and a plate (from the tags, so other mods' metals show
     *  too), then the hammering recipes (Raw Emberstone into Ember Dust). */
    static List<com.aof.industry.anvil.HammeringRecipe> hammering(net.minecraft.world.level.Level level) {
        List<com.aof.industry.anvil.HammeringRecipe> out = new ArrayList<>();
        var tags = net.minecraftforge.registries.ForgeRegistries.ITEMS.tags();
        if (tags != null) tags.getTagNames().filter(t -> t.location().getNamespace().equals("forge") && t.location().getPath().startsWith("ingots/"))
                .sorted(java.util.Comparator.comparing(t -> t.location().getPath())).forEach(t -> {
                    if (tags.getTag(t).isEmpty()) return;
                    ItemStack plate = com.aof.industry.anvil.MetalPlates.plateFor(new ItemStack(tags.getTag(t).iterator().next()));
                    if (!plate.isEmpty()) out.add(new com.aof.industry.anvil.HammeringRecipe(
                            new ResourceLocation("aof_industry", "jei/plate/" + t.location().getPath().substring(7).replace('/', '_')), Ingredient.of(t), plate));
                });
        if (level != null) out.addAll(level.getRecipeManager().getAllRecipesFor(Registry.HAMMERING.get()));
        return out;
    }

    /** The ingot (or ore) on the left, the anvil between, the result on the right; strikes underneath. */
    static final class HammerCategory implements IRecipeCategory<com.aof.industry.anvil.HammeringRecipe> {
        private final IDrawable icon, arrow;
        HammerCategory(IGuiHelper g) {
            icon = g.createDrawableItemStack(new ItemStack(Registry.ARTIFICERS_ANVIL.get()));
            arrow = g.getRecipeArrow();
        }
        @Override public RecipeType<com.aof.industry.anvil.HammeringRecipe> getRecipeType() { return HAMMERING; }
        @Override public Component getTitle() { return Component.translatable("jei.aof_industry.hammering"); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 120; }
        @Override public int getHeight() { return 40; }
        @Override public void setRecipe(IRecipeLayoutBuilder b, com.aof.industry.anvil.HammeringRecipe r, IFocusGroup f) {
            b.addSlot(RecipeIngredientRole.INPUT, 1, 9).setStandardSlotBackground().addIngredients(r.ingredient());
            b.addSlot(RecipeIngredientRole.CATALYST, 51, 1).addItemStack(new ItemStack(Registry.ARTIFICERS_ANVIL.get()));
            b.addSlot(RecipeIngredientRole.OUTPUT, 98, 9).setOutputSlotBackground().addItemStack(r.result());
        }
        @Override public void draw(com.aof.industry.anvil.HammeringRecipe r, IRecipeSlotsView v, GuiGraphics g, double mx, double my) {
            arrow.draw(g, 46, 19);
            g.drawString(Minecraft.getInstance().font, Component.translatable("jei.aof_industry.strikes"), 30, 31, 0xFF808080, false);
        }
    }

    /** The centre item in the middle, the four pedestals round it at the corners (as they stand round the table), the result to the
     *  right, and the Resonance the ritual draws from tanks written underneath. */
    static final class RitualCategory implements IRecipeCategory<com.aof.industry.rune.RuneRitualRecipe> {
        private final IDrawable icon, arrow;
        RitualCategory(IGuiHelper g) {
            icon = g.createDrawableItemStack(new ItemStack(Registry.RUNE_TABLE.get()));
            arrow = g.getRecipeArrow();
        }
        @Override public RecipeType<com.aof.industry.rune.RuneRitualRecipe> getRecipeType() { return RUNE_RITUAL; }
        @Override public Component getTitle() { return Component.translatable("jei.aof_industry.rune_ritual"); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 130; }
        @Override public int getHeight() { return 66; }
        @Override public void setRecipe(IRecipeLayoutBuilder b, com.aof.industry.rune.RuneRitualRecipe r, IFocusGroup f) {
            int[][] at = {{1, 1}, {41, 1}, {1, 41}, {41, 41}};
            for (int i = 0; i < r.pedestals().size(); i++) b.addSlot(RecipeIngredientRole.INPUT, at[i][0], at[i][1]).setStandardSlotBackground().addIngredients(r.pedestals().get(i));
            b.addSlot(RecipeIngredientRole.INPUT, 21, 21).setStandardSlotBackground().addIngredients(r.centre());
            b.addSlot(RecipeIngredientRole.OUTPUT, 104, 21).setOutputSlotBackground().addItemStack(r.result());
        }
        @Override public void draw(com.aof.industry.rune.RuneRitualRecipe r, IRecipeSlotsView v, GuiGraphics g, double mx, double my) {
            arrow.draw(g, 70, 21);
            if (r.resonance() > 0) g.drawString(Minecraft.getInstance().font, Component.translatable("jei.aof_industry.rune_ritual.resonance", r.resonance()), 62, 46, 0xFF8A5FC8, false);
        }
    }

    /** A ready-made Blueprint: the Blueprint itself, its name and size (or that it's found only in chests), and every material. */
    static final class BlueprintCategory implements IRecipeCategory<com.aof.industry.blueprint.BlueprintRecipe> {
        private final IDrawable icon;
        BlueprintCategory(IGuiHelper g) { icon = g.createDrawableItemStack(new ItemStack(Registry.BLUEPRINT_TABLE.get())); }
        @Override public RecipeType<com.aof.industry.blueprint.BlueprintRecipe> getRecipeType() { return BLUEPRINTS; }
        @Override public Component getTitle() { return Component.translatable("jei.aof_industry.blueprints"); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 162; }
        @Override public int getHeight() { return 96; }
        @Override public void setRecipe(IRecipeLayoutBuilder b, com.aof.industry.blueprint.BlueprintRecipe r, IFocusGroup f) {
            b.addSlot(RecipeIngredientRole.OUTPUT, 1, 1).setOutputSlotBackground().addItemStack(r.getResultItem(null));
            if (!r.found()) b.addSlot(RecipeIngredientRole.CATALYST, 145, 1).addItemStack(new ItemStack(Registry.BLANK_BLUEPRINT.get()));
            int i = 0;
            for (var e : r.plan().materials().entrySet()) {
                if (i == 36) break;
                b.addSlot(RecipeIngredientRole.INPUT, 1 + (i % 9) * 18, 24 + (i / 9) * 18).setStandardSlotBackground().addItemStack(new ItemStack(e.getKey(), e.getValue()));
                i++;
            }
        }
        @Override public void draw(com.aof.industry.blueprint.BlueprintRecipe r, IRecipeSlotsView v, GuiGraphics g, double mx, double my) {
            var font = Minecraft.getInstance().font; var p = r.plan();
            g.drawString(font, com.aof.industry.blueprint.BlueprintItem.buildingName(r.getId()), 22, 2, 0xFF404040, false);
            g.drawString(font, Component.translatable(r.found() ? "jei.aof_industry.blueprints.found" : "jei.aof_industry.blueprints.size", p.sx, p.sy, p.sz, p.blocks()), 22, 12, 0xFF808080, false);
        }
    }
}
