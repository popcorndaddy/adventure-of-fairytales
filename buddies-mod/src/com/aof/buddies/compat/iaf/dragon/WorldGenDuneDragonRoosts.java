/*
 * Parts of this file (the block transform and roost piles) are adapted from Ice and Fire's WorldGenFireDragonRoosts (https://github.com/AlexModGuy/Ice_and_Fire),
 * licensed under the GNU Lesser General Public License v3.0. This file is therefore also available under the LGPL v3.0.
 * See CREDITS-ART.md.
 */
package com.aof.buddies.compat.iaf.dragon;

import com.aof.buddies.compat.iaf.IafConfig;
import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.world.gen.WorldGenDragonRoosts;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.common.Tags;

/**
 * A Dune dragon's roost in the desert, built by Ice and Fire's own roost generator (the same shape, gold piles, chest and
 * sleeping adult as its fire dragon roosts, and the same spacing rules, so roosts of every kind keep apart). Where a
 * fire roost is charred, a Dune roost is scoured: soil turns coarse, sand packs into sandstone, plants are stripped away.
 */
public class WorldGenDuneDragonRoosts extends WorldGenDragonRoosts {
    private static final ResourceLocation CHEST = new ResourceLocation("iceandfire", "chest/dune_dragon_roost");

    public WorldGenDuneDragonRoosts(Codec<NoneFeatureConfiguration> c) { super(c, IafBlockRegistry.GOLD_PILE.get()); }

    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        return IafConfig.roosts() && super.place(context);
    }
    @Override protected EntityType<? extends EntityDragonBase> getDragonType() { return NewDragons.DUNE_DRAGON.get(); }
    @Override protected ResourceLocation getRoostLootTable() { return CHEST; }

    @Override protected BlockState transform(BlockState s) {
        Block b = null;
        if (s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.DIRT_PATH) || s.is(BlockTags.DIRT)) b = Blocks.COARSE_DIRT;
        else if (s.is(Blocks.SAND) || s.is(Tags.Blocks.GRAVEL)) b = Blocks.SANDSTONE;
        else if (s.is(Blocks.RED_SAND)) b = Blocks.RED_SANDSTONE;
        else if (s.is(Tags.Blocks.STONE) || s.is(Tags.Blocks.COBBLESTONE)) b = Blocks.SMOOTH_SANDSTONE;
        else if (s.is(BlockTags.LOGS) || s.is(BlockTags.PLANKS)) b = Blocks.SAND;       // where fire leaves ash, sand drifts in
        else if (s.is(Blocks.GRASS) || s.is(BlockTags.LEAVES) || s.is(BlockTags.FLOWERS) || s.is(BlockTags.CROPS)) b = Blocks.AIR;
        return b != null ? b.defaultBlockState() : s;
    }
    @Override protected void handleCustomGeneration(FeaturePlaceContext<NoneFeatureConfiguration> context, BlockPos position, double distance) {
        if (context.random().nextInt(1000) == 0)                 // now and then a small mound of sand, as fire roosts get ash
            this.generateRoostPile(context.level(), context.random(), this.getSurfacePosition(context.level(), position), Blocks.SAND);
    }
}
