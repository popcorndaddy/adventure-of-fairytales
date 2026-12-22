package com.aof.industry.resonance;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

/** A Resonance crystal (sliver, bloom, cluster, and the Echo Bloom): vanilla's cluster behaviour, plus a few pale motes that
 *  drift off the bigger ones so a pocket looks alive in the dark. */
public class ResonanceCrystalBlock extends AmethystClusterBlock {
    private static final DustParticleOptions MOTE = new DustParticleOptions(new Vector3f(0.72f, 0.86f, 1f), 0.55f);
    private final int motes;   // 1 in this many animation ticks lets a mote go; 0 for none

    public ResonanceCrystalBlock(int height, int offset, int motes, Properties p) { super(height, offset, p); this.motes = motes; }

    @Override public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource r) {
        if (motes <= 0 || r.nextInt(motes) != 0) return;
        var n = state.getValue(FACING).getNormal();
        level.addParticle(MOTE, pos.getX() + 0.5 + n.getX() * 0.3 + (r.nextDouble() - 0.5) * 0.4,
                pos.getY() + 0.5 + n.getY() * 0.3 + (r.nextDouble() - 0.5) * 0.4, pos.getZ() + 0.5 + n.getZ() * 0.3 + (r.nextDouble() - 0.5) * 0.4,
                0, 0.01, 0);
    }
}
