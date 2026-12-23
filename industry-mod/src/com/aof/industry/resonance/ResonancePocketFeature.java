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
 * geodes. What's ours: how rare pockets are comes from the server config; each pocket has 10 to 30 crystals and only 1 to 4 Budding
 * Resonance (walkthrough, 23 Dec: the budding ones regrow, the rest are finite); and about one pocket in five gets an Echo Bloom
 * standing on its floor.
 */
public class ResonancePocketFeature extends GeodeFeature {
    public ResonancePocketFeature(Codec<GeodeConfiguration> codec) { super(codec); }

    @Override public boolean place(FeaturePlaceContext<GeodeConfiguration> ctx) {
        if (!ServerConfig.POCKETS.get()) return false;
        RandomSource r = ctx.random();
        int rarity = ServerConfig.POCKET_RARITY.get();
        if (rarity > 1 && r.nextInt(rarity) != 0) return false;
        if (!super.place(ctx)) return false;
        settle(ctx.level(), ctx.origin(), ctx.config(), r);
        if (r.nextDouble() < ServerConfig.ECHO_BLOOM_CHANCE.get()) echoBloom(ctx.level(), ctx.origin(), ctx.config(), r);
        return true;
    }

    /** Most and fewest crystals and Budding Resonance in one pocket. */
    public static final int FEWEST_CRYSTALS = 10, MOST_CRYSTALS = 30, FEWEST_BUDDING = 1, MOST_BUDDING = 4;

    /** Bring the pocket to 1 to 4 Budding Resonance and 10 to 30 crystals: extra budding blocks turn plain, missing ones are made
     *  from the inner wall; extra crystals go, missing ones grow on open faces of the inner wall. */
    private static void settle(WorldGenLevel level, BlockPos origin, GeodeConfiguration cfg, RandomSource r) {
        int mid = (cfg.outerWallDistance.getMinValue() + cfg.outerWallDistance.getMaxValue()) / 2;
        BlockPos centre = origin.offset(mid, mid, mid);
        java.util.List<BlockPos> budding = new java.util.ArrayList<>(), wall = new java.util.ArrayList<>(), crystals = new java.util.ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(centre.offset(-9, -9, -9), centre.offset(9, 9, 9))) {
            BlockState s = level.getBlockState(p);
            if (s.is(Registry.BUDDING_RESONANCE.get())) budding.add(p.immutable());
            else if (s.is(Registry.RESONANCE_BLOCK.get())) wall.add(p.immutable());
            else if (s.getBlock() instanceof ResonanceCrystalBlock.Drainable) crystals.add(p.immutable());
        }
        if (budding.isEmpty() && wall.isEmpty()) return;
        int wantBudding = FEWEST_BUDDING + r.nextInt(MOST_BUDDING - FEWEST_BUDDING + 1);
        shuffle(budding, r); shuffle(wall, r);
        while (budding.size() > wantBudding) { BlockPos p = budding.remove(budding.size() - 1); level.setBlock(p, Registry.RESONANCE_BLOCK.get().defaultBlockState(), 2); wall.add(p); }
        for (int i = 0; i < wall.size() && budding.size() < wantBudding; i++) {
            BlockPos p = wall.get(i);
            if (openFace(level, p) == null) continue;
            level.setBlock(p, Registry.BUDDING_RESONANCE.get().defaultBlockState(), 2); budding.add(p); wall.remove(i--);
        }
        int wantCrystals = FEWEST_CRYSTALS + r.nextInt(MOST_CRYSTALS - FEWEST_CRYSTALS + 1);
        shuffle(crystals, r);
        while (crystals.size() > wantCrystals) level.setBlock(crystals.remove(crystals.size() - 1), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        java.util.List<BlockPos> roots = new java.util.ArrayList<>(budding); roots.addAll(wall); shuffle(roots, r);
        for (int i = 0; i < roots.size() && crystals.size() < wantCrystals; i++) {
            Direction d = openFace(level, roots.get(i));
            if (d == null) continue;
            BlockPos at = roots.get(i).relative(d);
            var kind = switch (r.nextInt(3)) { case 0 -> Registry.RESONANCE_SLIVER.get(); case 1 -> Registry.RESONANCE_BLOOM.get(); default -> Registry.RESONANCE_CLUSTER.get(); };
            level.setBlock(at, kind.defaultBlockState().setValue(AmethystClusterBlock.FACING, d), 2); crystals.add(at);
        }
    }
    /** A face of the wall block that opens into the pocket's hollow, or null. */
    private static Direction openFace(WorldGenLevel level, BlockPos p) {
        for (Direction d : Direction.values()) if (level.getBlockState(p.relative(d)).isAir()) return d;
        return null;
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

    /** Fisher-Yates with the world's random (1.20.1's Util.shuffle only takes an ObjectArrayList). */
    private static <T> void shuffle(java.util.List<T> list, net.minecraft.util.RandomSource r) {
        for (int i = list.size() - 1; i > 0; i--) java.util.Collections.swap(list, i, r.nextInt(i + 1));
    }
}
