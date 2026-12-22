package com.aof.industry.resonance;

import com.aof.industry.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.joml.Vector3f;

/** A Resonance crystal (sliver, bloom, cluster, and the Echo Bloom): vanilla's cluster behaviour, plus a few pale motes that
 *  drift off the bigger ones so a pocket looks alive in the dark. */
public class ResonanceCrystalBlock extends AmethystClusterBlock {
    private static final DustParticleOptions MOTE = new DustParticleOptions(new Vector3f(0.72f, 0.86f, 1f), 0.55f);
    private final int motes;   // 1 in this many animation ticks lets a mote go; 0 for none

    public ResonanceCrystalBlock(int height, int offset, int motes, Properties p) { super(height, offset, p); this.motes = motes; }

    protected int motes(BlockState state) { return motes; }

    @Override public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource r) {
        int m = motes(state);
        if (m <= 0 || r.nextInt(m) != 0) return;
        var n = state.getValue(FACING).getNormal();
        level.addParticle(MOTE, pos.getX() + 0.5 + n.getX() * 0.3 + (r.nextDouble() - 0.5) * 0.4,
                pos.getY() + 0.5 + n.getY() * 0.3 + (r.nextDouble() - 0.5) * 0.4, pos.getZ() + 0.5 + n.getZ() * 0.3 + (r.nextDouble() - 0.5) * 0.4,
                0, 0.01, 0);
    }

    /**
     * A sliver, bloom or cluster: it holds Raw Resonance that a Resonance Extractor can draw out (owner, 22 Dec). DRAIN is how far
     * it has been drawn: 0 full, 1 dim (half gone), 2 dark (empty for good). A dimmer crystal gives less light and fewer motes.
     */
    public static class Drainable extends ResonanceCrystalBlock {
        public static final IntegerProperty DRAIN = IntegerProperty.create("drain", 0, 2);
        private final ResonanceRules.Stage stage;

        public Drainable(ResonanceRules.Stage stage, int height, int offset, int motes, Properties p) { super(height, offset, motes, p); this.stage = stage; }

        public ResonanceRules.Stage stage() { return stage; }
        /** mB of Raw Resonance a full crystal of this size holds (server config). */
        public double holds() {
            return switch (stage) { case SLIVER -> ServerConfig.SLIVER_MB.get(); case BLOOM -> ServerConfig.BLOOM_MB.get(); case CLUSTER -> ServerConfig.CLUSTER_MB.get(); default -> 0; };
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(DRAIN); }
        @Override protected int motes(BlockState state) {
            int d = state.getValue(DRAIN), m = super.motes(state);
            return d == 2 || m <= 0 ? 0 : m * (1 + d * 2);
        }
        /** Light for the Registry: full crystals glow at light, dim at half, dark not at all. */
        public static int light(BlockState s, int light) { return s.hasProperty(DRAIN) ? light * (2 - s.getValue(DRAIN)) / 2 : light; }
    }
}
