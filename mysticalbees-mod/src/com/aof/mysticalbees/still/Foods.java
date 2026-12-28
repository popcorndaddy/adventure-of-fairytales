package com.aof.mysticalbees.still;

import com.aof.mysticalbees.MysticalBees;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Farmer's Delight foods (phase 7a), cooked in its Cooking Pot: Ember-Glazed Ham, a plated meal like its Honey Glazed Ham,
 * and a Honey Cake Slice like its pie slices; rework batch 7 adds ten dishes, mead and the Glow Honey Cake. The items always
 * exist; only the recipes that use Farmer's Delight's pot and cutting board need it.
 */
public final class Foods {
    public static final RegistryObject<Item> EMBER_GLAZED_HAM = MysticalBees.ITEMS.register("ember_glazed_ham", () -> new BowlFoodItem(
            new Item.Properties().stacksTo(16).craftRemainder(Items.BOWL).food(new FoodProperties.Builder().nutrition(14).saturationMod(0.75f)
                    .effect(() -> new MobEffectInstance(nourishment(), 6000, 0), 1.0f)
                    .effect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 1200, 0), 1.0f).build())));
    public static final RegistryObject<Item> HONEY_CAKE_SLICE = MysticalBees.ITEMS.register("honey_cake_slice", () -> new FoodItem(
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationMod(0.3f).fast()
                    .effect(() -> new MobEffectInstance(MobEffects.DIG_SPEED, 1200, 0), 1.0f).build())));

    // ---------------------------------------------------------------- rework batch 7: ten dishes and mead (owner, 27 Dec)
    static Item.Properties dish(int n, float sat) { return new Item.Properties().stacksTo(16).craftRemainder(Items.BOWL).food(food(n, sat).build()); }
    static FoodProperties.Builder food(int n, float sat) { return new FoodProperties.Builder().nutrition(n).saturationMod(sat); }
    static java.util.function.Supplier<MobEffectInstance> fx(java.util.function.Supplier<MobEffect> e, int ticks) { return () -> new MobEffectInstance(e.get(), ticks, 0); }

    /** Cut from Ancient Honey Bread on Farmer's Delight's cutting board: four slices. */
    public static final RegistryObject<Item> HONEYCOMB_TOAST = MysticalBees.ITEMS.register("honeycomb_toast", () -> new FoodItem(
            new Item.Properties().food(food(4, 0.6f).fast().effect(fx(() -> MobEffects.DIG_SPEED, 1200), 1.0f).build())));
    public static final RegistryObject<Item> ANCIENT_HONEY_BREAD = MysticalBees.ITEMS.register("ancient_honey_bread", () -> new FoodItem(
            new Item.Properties().food(food(8, 0.7f).effect(fx(Foods::nourishment, 3600), 1.0f).build())));
    public static final RegistryObject<Item> BLOOM_POLLEN_SALAD = MysticalBees.ITEMS.register("bloom_pollen_salad", () -> new BowlFoodItem(
            new Item.Properties().stacksTo(16).craftRemainder(Items.BOWL).food(food(6, 0.6f).effect(fx(() -> MobEffects.REGENERATION, 200), 1.0f).build())));
    public static final RegistryObject<Item> RIME_POLLEN_PUDDING = MysticalBees.ITEMS.register("rime_pollen_pudding", () -> new DrinkItem(
            new Item.Properties().food(food(7, 0.6f).alwaysEat().effect(fx(() -> Still.FROST_WARD.get(), 3600), 1.0f).build())) {
        @Override public net.minecraft.world.item.UseAnim getUseAnimation(net.minecraft.world.item.ItemStack s) { return net.minecraft.world.item.UseAnim.EAT; }
    });
    public static final RegistryObject<Item> EMBER_HONEY_CHILI = MysticalBees.ITEMS.register("ember_honey_chili", () -> new BowlFoodItem(
            new Item.Properties().stacksTo(16).craftRemainder(Items.BOWL).food(food(12, 0.8f).effect(fx(Foods::comfort, 3600), 1.0f)
                    .effect(fx(() -> MobEffects.FIRE_RESISTANCE, 1800), 1.0f).build())));
    public static final RegistryObject<Item> STORM_GLAZED_WINGS = MysticalBees.ITEMS.register("storm_glazed_wings", () -> new BowlFoodItem(
            new Item.Properties().stacksTo(16).craftRemainder(Items.BOWL).food(food(12, 0.8f).effect(fx(Foods::nourishment, 6000), 1.0f)
                    .effect(fx(() -> MobEffects.MOVEMENT_SPEED, 2400), 1.0f).build())));
    public static final RegistryObject<Item> MOON_POLLEN_TEA = MysticalBees.ITEMS.register("moon_pollen_tea", () -> new DrinkItem(
            new Item.Properties().food(food(2, 0.3f).alwaysEat().effect(fx(() -> MobEffects.SLOW_FALLING, 1800), 1.0f).build())));
    public static final RegistryObject<Item> ECHO_POLLEN_PORRIDGE = MysticalBees.ITEMS.register("echo_pollen_porridge", () -> new BowlFoodItem(
            new Item.Properties().stacksTo(16).craftRemainder(Items.BOWL).food(food(8, 0.6f).effect(fx(() -> Still.LUCID.get(), 6000), 1.0f).build())));
    public static final RegistryObject<Item> DRAGON_HONEY_GLAZED_ROAST = MysticalBees.ITEMS.register("dragon_honey_glazed_roast", () -> new BowlFoodItem(
            new Item.Properties().stacksTo(16).craftRemainder(Items.BOWL).food(food(16, 0.9f).effect(fx(Foods::nourishment, 12000), 1.0f)
                    .effect(fx(() -> MobEffects.DAMAGE_BOOST, 3600), 1.0f).build())));
    public static final RegistryObject<Item> MEAD = MysticalBees.ITEMS.register("mead", () -> new DrinkItem(
            new Item.Properties().food(food(3, 0.4f).alwaysEat().effect(fx(Foods::comfort, 4800), 1.0f)
                    .effect(fx(() -> MobEffects.REGENERATION, 200), 1.0f).build())));   // warmth and a little healing (walkthrough stop 7)
    public static final RegistryObject<net.minecraft.world.level.block.Block> GLOW_HONEY_CAKE = MysticalBees.BLOCKS.register("glow_honey_cake", GlowHoneyCakeBlock::new);
    public static final RegistryObject<Item> GLOW_HONEY_CAKE_ITEM = MysticalBees.ITEMS.register("glow_honey_cake",
            () -> new net.minecraft.world.item.BlockItem(GLOW_HONEY_CAKE.get(), new Item.Properties().stacksTo(1)));

    /** Waxworms (rework batch 7): bait for Aquaculture's rods (its own bait, made by name when it is loaded) and Tide's (its
     *  bait data, data/tide/bait/waxworm.json). A centrifuge sometimes finds one in Meadow and Bloom Combs. */
    public static final RegistryObject<Item> WAXWORM = MysticalBees.ITEMS.register("waxworm", Foods::waxworm);
    static final int WAXWORM_USES = 12, WAXWORM_LURE = 2;

    static Item waxworm() {
        if (net.minecraftforge.fml.ModList.get().isLoaded("aquaculture")) {
            try {
                Class<?> c = Class.forName("com.teammetallurgy.aquaculture.item.BaitItem");
                for (var k : c.getConstructors()) {
                    var t = k.getParameterTypes();
                    if (t.length == 3 && t[0] == int.class && t[1] == int.class && t[2] == Item.Properties.class)
                        return (Item) k.newInstance(WAXWORM_USES, WAXWORM_LURE, new Item.Properties());       // (uses, lure, properties)
                    if (t.length == 2 && t[0] == int.class && t[1] == int.class)
                        return (Item) k.newInstance(WAXWORM_LURE, WAXWORM_USES);                              // (lure, uses)
                }
            } catch (ReflectiveOperationException | ClassCastException e) {
                MysticalBees.LOG.warn("Aquaculture's bait couldn't be made; the Waxworm is a plain item: {}", e.toString());
            }
        }
        return new MysticalBees.TipItem(new Item.Properties(), "tooltip.mysticalbees.waxworm");
    }

    /** Farmer's Delight's Comfort (no slowness or weakness in the cold; heals when full); Regeneration stands in without it. */
    static MobEffect comfort() {
        MobEffect e = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("farmersdelight", "comfort"));
        return e != null ? e : MobEffects.REGENERATION;
    }

    /** Farmer's Delight's Nourishment (no hunger loss); Saturation's slower cousin is the stand-in without it. */
    static MobEffect nourishment() {
        MobEffect e = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("farmersdelight", "nourishment"));
        return e != null ? e : MobEffects.SATURATION;
    }

    public static void init() {}

    private Foods() {}
}
