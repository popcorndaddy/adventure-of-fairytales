package com.aof.mysticalbees.decor.work;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** A Scarecrow's top half: where it stands (for the rabbits' fear of it) and, on the client, its sway and its gaze. */
public class ScarecrowBlockEntity extends BlockEntity {
    static final Map<ResourceKey<Level>, Set<BlockPos>> STANDING = new HashMap<>();
    /** Client only: the lean (degrees, chasing the wind), the straw's flutter and the head's turn. */
    public final Motion.Spring lean = new Motion.Spring(0.03f, 0.4f), head = new Motion.Spring(0.08f, 0.55f);
    public float flutter;
    public int lookTimer;

    public ScarecrowBlockEntity(BlockPos pos, BlockState s) { super(Work.SCARECROW_BE.get(), pos, s); }

    @Override public void onLoad() { super.onLoad(); if (level != null && !level.isClientSide) STANDING.computeIfAbsent(level.dimension(), k -> new HashSet<>()).add(worldPosition); }
    @Override public void setRemoved() { super.setRemoved(); if (level != null) { var s = STANDING.get(level.dimension()); if (s != null) s.remove(worldPosition); } }
    @Override public void onChunkUnloaded() { super.onChunkUnloaded(); if (level != null) { var s = STANDING.get(level.dimension()); if (s != null) s.remove(worldPosition); } }

    /** The nearest scarecrow within reach of a point, or null. */
    public static BlockPos near(Level level, net.minecraft.world.phys.Vec3 p, double reach) {
        Set<BlockPos> s = STANDING.get(level.dimension());
        if (s == null) return null;
        BlockPos best = null; double bd = reach * reach;
        for (BlockPos b : s) { double d = b.distToCenterSqr(p); if (d < bd) { bd = d; best = b; } }
        return best;
    }
}
