package com.aof.industry.runecore;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

/** A Wisp Lantern (Ch 12): stands or hangs like vanilla's lantern, gives full light, and stretches a Rune Core's range around itself
 *  when it stands inside the range (they chain). The wisp inside drifts; motes rise from it now and then. */
public class WispLanternBlock extends LanternBlock implements EntityBlock {
    private static final DustParticleOptions MOTE = new DustParticleOptions(new Vector3f(0.86f, 0.78f, 1f), 0.5f);
    public WispLanternBlock(Properties p) { super(p); }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new WispLanternBlockEntity(p, s); }
    @Override public void animateTick(BlockState s, Level l, BlockPos p, RandomSource r) {
        if (r.nextInt(3) != 0) return;
        double y = p.getY() + (s.getValue(HANGING) ? 0.45 : 0.32);
        l.addParticle(MOTE, p.getX() + 0.5 + (r.nextDouble() - .5) * .2, y, p.getZ() + 0.5 + (r.nextDouble() - .5) * .2, 0, 0.01, 0);
    }
}
