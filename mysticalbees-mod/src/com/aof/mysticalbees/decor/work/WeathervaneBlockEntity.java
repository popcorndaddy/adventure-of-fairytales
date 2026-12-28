package com.aof.mysticalbees.decor.work;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The vane's swing is all client side: a spring with a little overshoot chases the wind's direction, so it swings round
 * with weight and settles, rather than snapping; gusts give it small jitters; in a storm it is driven round and round
 * at a speed that rises and falls with the gusts. The server only tells comparators when a storm starts or stops.
 */
public class WeathervaneBlockEntity extends BlockEntity {
    public final Motion.Spring yaw = new Motion.Spring(0.04f, 0.45f);
    public float spin;
    boolean storm;

    public WeathervaneBlockEntity(BlockPos pos, BlockState s) { super(Work.VANE_BE.get(), pos, s); }

    void serverTick(Level level, BlockPos pos, BlockState s) {
        if ((level.getGameTime() & 31) != 0) return;
        boolean st = level.isThundering();
        if (st != storm) { storm = st; level.updateNeighbourForOutputSignal(pos, s.getBlock()); }
    }
}
