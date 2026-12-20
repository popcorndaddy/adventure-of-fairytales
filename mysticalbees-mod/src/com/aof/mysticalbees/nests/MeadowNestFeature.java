package com.aof.mysticalbees.nests;

import com.aof.mysticalbees.species.MBEntities;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Hangs a Meadow Nest under the canopy of an oak or birch tree: from the top of the column it walks down through the
 * leaves and, at the first air below them, hangs the nest with 2 or 3 Meadow Bees inside, as vanilla's bee nests come.
 * How often it is tried is the config setting wild_bees.meadowBeeNestChunks (owner, 20 Dec); the placed feature's biome filter
 * decides where.
 */
public class MeadowNestFeature extends Feature<NoneFeatureConfiguration> {
    /** How far down through a canopy the feature looks for the first air. */
    static final int MAX_CANOPY = 8;

    public MeadowNestFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    static boolean nestLeaves(BlockState s) {
        return s.is(Blocks.OAK_LEAVES) || s.is(Blocks.BIRCH_LEAVES);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource random = ctx.random();
        if (random.nextInt(com.aof.mysticalbees.MBConfig.MEADOW_NEST_CHUNKS.get()) != 0) return false;
        BlockPos top = ctx.origin();   // the heightmap placement puts this just above the highest block
        BlockPos.MutableBlockPos p = top.below().mutable();
        if (!nestLeaves(level.getBlockState(p))) return false;
        for (int i = 0; i < MAX_CANOPY && nestLeaves(level.getBlockState(p)); i++) p.move(Direction.DOWN);
        if (!level.getBlockState(p).isAir() || !nestLeaves(level.getBlockState(p.above()))) return false;
        if (!level.getBlockState(p.below()).isAir()) return false;   // room under it for bees to fly out
        level.setBlock(p, MeadowNest.BLOCK.get().defaultBlockState(), 2);
        if (level.getBlockEntity(p) instanceof MeadowNestBlockEntity nest) {
            int bees = 2 + random.nextInt(2);
            String id = MBEntities.MEADOW_BEE.getId().toString();
            for (int i = 0; i < bees; i++) {
                CompoundTag tag = new CompoundTag();
                tag.putString("id", id);
                nest.addBee(tag, random.nextInt(599), 600, null, "Meadow Bee");
            }
        }
        return true;
    }
}
