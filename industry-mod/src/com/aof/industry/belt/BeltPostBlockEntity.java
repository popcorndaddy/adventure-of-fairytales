package com.aof.industry.belt;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** A post's belts, and which wheel turns them (so clients can move them in step with it). */
public class BeltPostBlockEntity extends BeltNode {
    private BlockPos wheel; private long seen; private int check;
    public BeltPostBlockEntity(BlockPos p, BlockState s) { super(Registry.BELT_POST_BE.get(), p, s); }
    public BlockPos wheel() { return wheel; }

    /** Called by the wheel each time it goes round its belts. */
    public void turnedBy(BlockPos w) {
        seen = level.getGameTime();
        if (!w.equals(wheel)) { wheel = w; linksChanged(); }
    }
    static void serverTick(Level level, BlockPos pos, BlockState s, BeltPostBlockEntity be) {
        if (--be.check > 0) return;
        be.check = 20;
        if (!be.links.isEmpty()) be.checkEnds();
        if (be.wheel != null && level.getGameTime() - be.seen > 40) { be.wheel = null; be.linksChanged(); }
    }
    @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); if (wheel != null) t.putLong("Wheel", wheel.asLong()); }
    @Override public void load(CompoundTag t) { super.load(t); wheel = t.contains("Wheel") ? BlockPos.of(t.getLong("Wheel")) : null; }
}
