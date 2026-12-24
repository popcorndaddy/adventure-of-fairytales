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
 * and a Honey Cake Slice like its pie slices. The items always exist; only their recipes need Farmer's Delight.
 */
public final class Foods {
    public static final RegistryObject<Item> EMBER_GLAZED_HAM = MysticalBees.ITEMS.register("ember_glazed_ham", () -> new BowlFoodItem(
            new Item.Properties().stacksTo(16).craftRemainder(Items.BOWL).food(new FoodProperties.Builder().nutrition(14).saturationMod(0.75f)
                    .effect(() -> new MobEffectInstance(nourishment(), 6000, 0), 1.0f)
                    .effect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 1200, 0), 1.0f).build())));
    public static final RegistryObject<Item> HONEY_CAKE_SLICE = MysticalBees.ITEMS.register("honey_cake_slice", () -> new Item(
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationMod(0.3f).fast()
                    .effect(() -> new MobEffectInstance(MobEffects.DIG_SPEED, 1200, 0), 1.0f).build())));

    /** Farmer's Delight's Nourishment (no hunger loss); Saturation's slower cousin is the stand-in without it. */
    static MobEffect nourishment() {
        MobEffect e = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("farmersdelight", "nourishment"));
        return e != null ? e : MobEffects.SATURATION;
    }

    public static void init() {}

    private Foods() {}
}
