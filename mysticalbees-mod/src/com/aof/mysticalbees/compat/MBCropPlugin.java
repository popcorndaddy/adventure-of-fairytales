package com.aof.mysticalbees.compat;

import com.blakebr0.mysticalagriculture.api.IMysticalAgriculturePlugin;
import com.blakebr0.mysticalagriculture.api.MysticalAgriculturePlugin;
import com.blakebr0.mysticalagriculture.api.crop.Crop;
import com.blakebr0.mysticalagriculture.api.crop.CropTextures;
import com.blakebr0.mysticalagriculture.api.crop.CropTier;
import com.blakebr0.mysticalagriculture.api.crop.CropType;
import com.blakebr0.mysticalagriculture.api.lib.LazyIngredient;
import com.blakebr0.mysticalagriculture.api.lib.PluginConfig;
import com.blakebr0.mysticalagriculture.api.registry.ICropRegistry;
import net.minecraft.resources.ResourceLocation;

/** Registers the ten Mystical Bees hybrids as real Mystical Agriculture crops. */
@MysticalAgriculturePlugin
public class MBCropPlugin implements IMysticalAgriculturePlugin {
    @Override
    public void configure(PluginConfig config) {
        config.setModId("mysticalbees");
        // Seeds come from our own Infusion Altar recipes, not MA's generated ones.
        config.disableDynamicSeedCraftingRecipes();
        config.disableDynamicSeedInfusionRecipes();
    }

    @Override
    public void onRegisterCrops(ICropRegistry registry) {
        registry.register(crop("honeybloom", CropTier.TWO, CropTextures.FLOWER_DUST_BLANK, CropTextures.ESSENCE_DUST_BLANK, 0xF5B02E));
        registry.register(crop("stormbloom", CropTier.FOUR, CropTextures.FLOWER_ROCK_BLANK, CropTextures.ESSENCE_GEM_BLANK, 0x4FB2FF));
        // rework batch 2 (owner, 27 Dec): its essence is Crown Essence, the shared top ingredient in every set ingot (the id stays)
        registry.register(crop("crownflower", CropTier.FIVE, CropTextures.FLOWER_INGOT_BLANK, CropTextures.ESSENCE_DIAMOND_BLANK, 0xFFD54A));
        // phase 4's set hybrids: one tier above the higher parent, like the hybrids above
        registry.register(crop("cinderbloom", CropTier.THREE, CropTextures.FLOWER_INGOT_BLANK, CropTextures.ESSENCE_FLAME_BLANK, 0xE8642C));
        registry.register(crop("rimebloom", CropTier.TWO, CropTextures.FLOWER_ROCK_BLANK, CropTextures.ESSENCE_GEM_BLANK, 0x8CDDF5));
        registry.register(crop("mossbloom", CropTier.THREE, CropTextures.FLOWER_DUST_BLANK, CropTextures.ESSENCE_DUST_BLANK, 0x7DB33A));
        registry.register(crop("duskshade", CropTier.FIVE, CropTextures.FLOWER_FACE_BLANK, CropTextures.ESSENCE_QUARTZ_BLANK, 0x7A52A8));
        // batch 2's side hybrids into other mods (owner, 27 Dec), at Tertium: their recipes need their mod loaded
        registry.register(crop("goldengrain", CropTier.THREE, CropTextures.FLOWER_DUST_BLANK, CropTextures.ESSENCE_DUST_BLANK, 0xE0B84A));
        registry.register(crop("witchbloom", CropTier.THREE, CropTextures.FLOWER_FACE_BLANK, CropTextures.ESSENCE_FLAME_BLANK, 0xB0508A));
        registry.register(crop("skybloom", CropTier.THREE, CropTextures.FLOWER_ROCK_BLANK, CropTextures.ESSENCE_GEM_BLANK, 0xF2E38A));
    }

    private static Crop crop(String name, CropTier tier, ResourceLocation flower, ResourceLocation essence, int color) {
        CropTextures tex = new CropTextures(flower, essence, CropTextures.SEED_BLANK);
        return new Crop(new ResourceLocation("mysticalbees", name), tier, CropType.RESOURCE, tex, color, LazyIngredient.EMPTY);
    }
}
