package com.aof.mysticalbees.flowers;

import com.aof.mysticalbees.species.SpeciesItems;
import com.aof.mysticalbees.species.jobs.JobRules;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A small wild patch of Moonpetals, only high on mountains (y 120 and up; owner, 20 Dec: "high up with a glow on it"):
 * a few tries around the spot, each on the surface where the flower can grow. Vanilla's flower patch can't check the
 * height, so this is its own feature.
 */
public class MoonpetalFeature extends Feature<NoneFeatureConfiguration> {
    static final int TRIES = 16, SPREAD = 4;

    public MoonpetalFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource random = ctx.random();
        BlockPos origin = ctx.origin();
        if (origin.getY() < JobRules.MOON_NEST_Y) return false;
        BlockState flower = SpeciesItems.MOONPETAL.get().defaultBlockState();
        int placed = 0;
        for (int i = 0; i < TRIES; i++) {
            int x = origin.getX() + random.nextInt(SPREAD * 2 + 1) - SPREAD, z = origin.getZ() + random.nextInt(SPREAD * 2 + 1) - SPREAD;
            if ((x >> 4) != (origin.getX() >> 4) || (z >> 4) != (origin.getZ() >> 4)) continue;   // stays inside this chunk
            BlockPos at = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), z);
            if (at.getY() < JobRules.MOON_NEST_Y || !level.getBlockState(at).isAir() || !flower.canSurvive(level, at)) continue;
            level.setBlock(at, flower, 2);
            placed++;
        }
        return placed > 0;
    }
}
