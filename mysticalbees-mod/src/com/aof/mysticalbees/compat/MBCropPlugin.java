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

/** Registers the eight Mystical Bees cultivars (hybrids) as real Mystical Agriculture crops. */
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
        registry.register(crop("wardlace", CropTier.FOUR, CropTextures.FLOWER_ROCK_BLANK, CropTextures.ESSENCE_QUARTZ_BLANK, 0x9C6BE8));
        registry.register(crop("crownflower", CropTier.FIVE, CropTextures.FLOWER_INGOT_BLANK, CropTextures.ESSENCE_DIAMOND_BLANK, 0xFFD54A));
        // phase 4's set hybrids: one tier above the higher parent, like the hybrids above
        registry.register(crop("cinderbloom", CropTier.THREE, CropTextures.FLOWER_INGOT_BLANK, CropTextures.ESSENCE_FLAME_BLANK, 0xE8642C));
        registry.register(crop("rimebloom", CropTier.TWO, CropTextures.FLOWER_ROCK_BLANK, CropTextures.ESSENCE_GEM_BLANK, 0x8CDDF5));
        registry.register(crop("mossbloom", CropTier.THREE, CropTextures.FLOWER_DUST_BLANK, CropTextures.ESSENCE_DUST_BLANK, 0x7DB33A));
        registry.register(crop("duskshade", CropTier.FIVE, CropTextures.FLOWER_FACE_BLANK, CropTextures.ESSENCE_QUARTZ_BLANK, 0x7A52A8));
    }

    private static Crop crop(String name, CropTier tier, ResourceLocation flower, ResourceLocation essence, int color) {
        CropTextures tex = new CropTextures(flower, essence, CropTextures.SEED_BLANK);
        return new Crop(new ResourceLocation("mysticalbees", name), tier, CropType.RESOURCE, tex, color, LazyIngredient.EMPTY);
    }
}
