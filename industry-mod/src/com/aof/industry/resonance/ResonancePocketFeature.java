package com.aof.industry.resonance;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.GeodeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.GeodeConfiguration;

/**
 * A Resonance pocket: vanilla's geode with our blocks (the shape and layers are in
 * data/aof_industry/worldgen/configured_feature/resonance_pocket.json), so it comes out round and as reliably as amethyst
 * geodes. Two things are ours: how rare pockets are comes from the server config, and about one pocket in five gets an Echo
 * Bloom standing on its floor.
 */
public class ResonancePocketFeature extends GeodeFeature {
    public ResonancePocketFeature(Codec<GeodeConfiguration> codec) { super(codec); }

    @Override public boolean place(FeaturePlaceContext<GeodeConfiguration> ctx) {
        if (!ServerConfig.POCKETS.get()) return false;
        RandomSource r = ctx.random();
        int rarity = ServerConfig.POCKET_RARITY.get();
        if (rarity > 1 && r.nextInt(rarity) != 0) return false;
        if (!super.place(ctx)) return false;
        if (r.nextDouble() < ServerConfig.ECHO_BLOOM_CHANCE.get()) echoBloom(ctx.level(), ctx.origin(), ctx.config(), r);
        return true;
    }

    /** The geode's hollow sits about outer_wall_distance from its origin on each axis; find floor there, nearest its middle. */
    private static void echoBloom(WorldGenLevel level, BlockPos origin, GeodeConfiguration cfg, RandomSource r) {
        int mid = (cfg.outerWallDistance.getMinValue() + cfg.outerWallDistance.getMaxValue()) / 2;
        BlockPos centre = origin.offset(mid, mid, mid), best = null;
        double bestD = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(centre.offset(-4, -5, -4), centre.offset(4, 3, 4))) {
            if (!level.getBlockState(p).isAir() || !level.getBlockState(p.above()).isAir()) continue;
            BlockState below = level.getBlockState(p.below());
            if (!below.is(Registry.RESONANCE_BLOCK.get()) && !below.is(Registry.BUDDING_RESONANCE.get())) continue;
            double d = p.distSqr(centre) + r.nextDouble();
            if (d < bestD) { bestD = d; best = p.immutable(); }
        }
        if (best != null)
            level.setBlock(best, Registry.ECHO_BLOOM.get().defaultBlockState().setValue(AmethystClusterBlock.FACING, Direction.UP), 2);
    }
}
