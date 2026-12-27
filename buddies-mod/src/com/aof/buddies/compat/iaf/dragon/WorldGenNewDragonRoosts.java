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
 * Our dragons' roosts, built by Ice and Fire's own roost generator (the same shape, treasure, chest and sleeping adult
 * as its roosts, and the same spacing rules, so roosts of every kind keep apart). Where a fire roost is charred:
 *   Dune: scoured, soil coarse, sand packed into sandstone, plants stripped, sand mounds; gold.
 *   Astral: starstruck high on the peaks, ground turned to pale calcite and snow, plants gone, calcite cairns; silver.
 *   Thorn: overgrown, grass to moss, stone mossy, leaves in flower, moss mounds; gold.
 */
public class WorldGenNewDragonRoosts extends WorldGenDragonRoosts {
    private final DragonKind kind;
    private final ResourceLocation chest;

    public WorldGenNewDragonRoosts(Codec<NoneFeatureConfiguration> c, DragonKind k) {
        super(c, k == DragonKind.ASTRAL ? IafBlockRegistry.SILVER_PILE.get() : IafBlockRegistry.GOLD_PILE.get());
        kind = k; chest = new ResourceLocation("iceandfire", "chest/" + k.id + "_dragon_roost");
    }

    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (kind == DragonKind.ASTRAL && context.random().nextInt(2) != 0) return false;   // the rarest of the four
        return IafConfig.roosts() && super.place(context);
    }
    @Override protected EntityType<? extends EntityDragonBase> getDragonType() { return NewDragons.entity(kind); }
    @Override protected ResourceLocation getRoostLootTable() { return chest; }

    @Override protected BlockState transform(BlockState s) {
        Block b = null;
        boolean plant = s.is(Blocks.GRASS) || s.is(BlockTags.FLOWERS) || s.is(BlockTags.CROPS) || s.is(Blocks.TALL_GRASS) || s.is(Blocks.FERN);
        if (kind == DragonKind.DUNE) {
            if (s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.DIRT_PATH) || s.is(BlockTags.DIRT)) b = Blocks.COARSE_DIRT;
            else if (s.is(Blocks.SAND) || s.is(Tags.Blocks.GRAVEL)) b = Blocks.SANDSTONE;
            else if (s.is(Blocks.RED_SAND)) b = Blocks.RED_SANDSTONE;
            else if (s.is(Tags.Blocks.STONE) || s.is(Tags.Blocks.COBBLESTONE)) b = Blocks.SMOOTH_SANDSTONE;
            else if (s.is(BlockTags.LOGS) || s.is(BlockTags.PLANKS)) b = Blocks.SAND;       // where fire leaves ash, sand drifts in
            else if (plant || s.is(BlockTags.LEAVES)) b = Blocks.AIR;
        } else if (kind == DragonKind.ASTRAL) {
            if (s.is(Blocks.GRASS_BLOCK) || s.is(BlockTags.DIRT) || s.is(Tags.Blocks.GRAVEL)) b = Blocks.CALCITE;
            else if (s.is(Tags.Blocks.STONE) || s.is(Tags.Blocks.COBBLESTONE)) b = s.is(Blocks.STONE) ? Blocks.CALCITE : Blocks.SMOOTH_BASALT;
            else if (s.is(BlockTags.LOGS) || s.is(BlockTags.PLANKS)) b = Blocks.SNOW_BLOCK;
            else if (plant || s.is(BlockTags.LEAVES)) b = Blocks.AIR;
        } else {
            if (s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.PODZOL)) b = Blocks.MOSS_BLOCK;
            else if (s.is(Blocks.DIRT) || s.is(Blocks.COARSE_DIRT)) b = Blocks.ROOTED_DIRT;
            else if (s.is(Blocks.COBBLESTONE)) b = Blocks.MOSSY_COBBLESTONE;
            else if (s.is(Blocks.STONE)) b = Blocks.MOSSY_COBBLESTONE;
            else if (s.is(BlockTags.LEAVES)) return Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true);
        }
        return b != null ? b.defaultBlockState() : s;
    }
    @Override protected void handleCustomGeneration(FeaturePlaceContext<NoneFeatureConfiguration> context, BlockPos position, double distance) {
        if (context.random().nextInt(1000) == 0)                 // now and then a small mound, as fire roosts get ash
            this.generateRoostPile(context.level(), context.random(), this.getSurfacePosition(context.level(), position),
                    kind == DragonKind.DUNE ? Blocks.SAND : kind == DragonKind.ASTRAL ? Blocks.CALCITE : Blocks.MOSS_BLOCK);
    }
}
