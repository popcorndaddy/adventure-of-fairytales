/*
 * Parts of this file (the cave palette set-up) are adapted from Ice and Fire's WorldGenIceDragonCave
 * (https://github.com/AlexModGuy/Ice_and_Fire), licensed under the GNU Lesser General Public License v3.0. This file is
 * therefore also available under the LGPL v3.0. See CREDITS-ART.md.
 */
package com.aof.buddies.compat.iaf.dragon;

import com.aof.buddies.compat.iaf.IafConfig;
import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.world.gen.WorldGenCaveStalactites;
import com.github.alexthe666.iceandfire.world.gen.WorldGenDragonCave;
import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * An Umbral dragon's den deep underground, built by Ice and Fire's own dragon cave generator (its depth, size, hoard,
 * chests and sleeping dragon, and the same spacing as its caves): deepslate and blackstone walls, blackstone teeth from
 * the ceiling, silver piles glinting in the dark, deepslate ores. A third as common as one of Ice and Fire's cave types.
 */
public class WorldGenUmbralDragonCave extends WorldGenDragonCave {
    public WorldGenUmbralDragonCave(Codec<NoneFeatureConfiguration> c) {
        super(c);
        this.DRAGON_CHEST = new ResourceLocation("iceandfire", "chest/umbral_dragon_female_cave");
        this.DRAGON_MALE_CHEST = new ResourceLocation("iceandfire", "chest/umbral_dragon_male_cave");
        this.CEILING_DECO = new WorldGenCaveStalactites(Blocks.BLACKSTONE, 3);
        this.PALETTE_BLOCK1 = Blocks.DEEPSLATE.defaultBlockState();
        this.PALETTE_BLOCK2 = Blocks.BLACKSTONE.defaultBlockState();
        this.TREASURE_PILE = IafBlockRegistry.SILVER_PILE.get().defaultBlockState();
        this.dragonTypeOreTag = TagKey.create(Registries.BLOCK, new ResourceLocation("iceandfire", "umbral_dragon_cave_ores"));
    }
    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        return IafConfig.roosts() && context.random().nextInt(3) == 0 && super.place(context);
    }
    /** Roomier than Ice and Fire's caves (owner, 27 Dec: open enough for the dragon to fly about a little): each chamber
     *  a quarter wider, and one more chamber joined on. */
    @Override public void generateCave(net.minecraft.world.level.LevelAccessor level, int radius, int amount, net.minecraft.core.BlockPos center, net.minecraft.util.RandomSource rand) {
        super.generateCave(level, Math.round(radius * 1.25f), amount + 1, center, rand);
    }
    @Override public EntityType<? extends EntityDragonBase> getDragonType() { return NewDragons.UMBRAL_DRAGON.get(); }
}
