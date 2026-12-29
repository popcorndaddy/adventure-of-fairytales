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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * The dens of our own dragons deep underground, where the grown ones (stage 4 and 5) sleep on their hoards, built by Ice and
 * Fire's own dragon cave generator: its depth, size, hoard, chests and sleeping dragon, and the same spacing as its caves.
 * Umbral: deepslate and blackstone, anywhere in the Overworld. Dune: sandstone under deserts and badlands. Thorn: mossy stone
 * and moss under jungles and dark forests. Astral: pale calcite and diorite glinting with amethyst under the high peaks (owner's ask, 27 Dec: a cave for
 * each new dragon, like the Umbral one).
 */
public class WorldGenNewDragonCaves extends WorldGenDragonCave {
    private final DragonKind kind;
    public WorldGenNewDragonCaves(Codec<NoneFeatureConfiguration> c, DragonKind kind) {
        super(c);
        this.kind = kind;
        this.DRAGON_CHEST = new ResourceLocation("iceandfire", "chest/" + kind.id + "_dragon_female_cave");
        this.DRAGON_MALE_CHEST = new ResourceLocation("iceandfire", "chest/" + kind.id + "_dragon_male_cave");
        Block teeth, wall, wall2, pile;
        if (kind == DragonKind.DUNE) { teeth = Blocks.SANDSTONE; wall = Blocks.SANDSTONE; wall2 = Blocks.SMOOTH_SANDSTONE; pile = IafBlockRegistry.GOLD_PILE.get(); }
        else if (kind == DragonKind.THORN) { teeth = Blocks.MOSSY_COBBLESTONE; wall = Blocks.MOSSY_COBBLESTONE; wall2 = Blocks.MOSS_BLOCK; pile = IafBlockRegistry.COPPER_PILE.get(); }
        else if (kind == DragonKind.ASTRAL) { teeth = Blocks.CALCITE; wall = Blocks.CALCITE; wall2 = Blocks.DIORITE; pile = IafBlockRegistry.SILVER_PILE.get(); }
        else { teeth = Blocks.BLACKSTONE; wall = Blocks.DEEPSLATE; wall2 = Blocks.BLACKSTONE; pile = IafBlockRegistry.SILVER_PILE.get(); }
        this.CEILING_DECO = new WorldGenCaveStalactites(teeth, 3);
        this.PALETTE_BLOCK1 = wall.defaultBlockState();
        this.PALETTE_BLOCK2 = wall2.defaultBlockState();
        this.TREASURE_PILE = pile.defaultBlockState();
        this.dragonTypeOreTag = TagKey.create(Registries.BLOCK, new ResourceLocation("iceandfire", kind.id + "_dragon_cave_ores"));
    }
    /** The Umbral's cave can be anywhere, so it is a third as common as one of Ice and Fire's; the others keep to a few biomes, so every other try. */
    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        return IafConfig.roosts() && context.random().nextInt(kind == DragonKind.UMBRAL ? 3 : 2) == 0 && super.place(context);
    }
    /** Roomier than Ice and Fire's caves (owner, 27 Dec: open enough for the dragon to fly about a little): each chamber
     *  a quarter wider, and one more chamber joined on. */
    @Override public void generateCave(net.minecraft.world.level.LevelAccessor level, int radius, int amount, net.minecraft.core.BlockPos center, net.minecraft.util.RandomSource rand) {
        super.generateCave(level, Math.round(radius * 1.25f), amount + 1, center, rand);
    }
    @Override public EntityType<? extends EntityDragonBase> getDragonType() { return NewDragons.entity(kind); }
}
