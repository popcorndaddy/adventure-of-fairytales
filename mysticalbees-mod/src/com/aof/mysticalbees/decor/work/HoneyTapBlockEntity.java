package com.aof.mysticalbees.decor.work;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;

/** The Honey Tap's state: bottles drawn from a honey block so far, and when it last poured (for the handle's turn). */
public class HoneyTapBlockEntity extends SyncedBlockEntity {
    /** How often an open tap checks its hive (ticks), and how long a pour holds the handle open. */
    public static final int DRIP_EVERY = 40, POUR_TICKS = 16;
    public int drained;
    public long pouredAt = -100;
    /** Client only: the handle's spring (degrees). */
    public final Motion.Spring handle = new Motion.Spring(0.35f, 0.55f);

    public HoneyTapBlockEntity(BlockPos pos, BlockState s) { super(Work.TAP_BE.get(), pos, s); }

    public void pour() { pouredAt = now(); changed(); }
    public boolean pouring(float partial) { return now() + partial - pouredAt < POUR_TICKS; }

    void serverTick(ServerLevel level, BlockPos pos, BlockState s) {
        if (!s.getValue(HoneyTapBlock.OPEN) || (level.getGameTime() + pos.asLong()) % DRIP_EVERY != 0) return;
        BlockPos back = HoneyTapBlock.behind(s, pos);
        if (!HoneySource.ready(level.getBlockState(back))) return;
        if (!(level.getBlockEntity(pos.below()) instanceof HoneyPotBlockEntity pot) || pot.room() < HoneyPotBlockEntity.BOTTLE) return;
        int d = HoneySource.take(level, back, drained);
        if (d < 0) return;
        drained = d;
        pot.fill(HoneyPotBlockEntity.BOTTLE);
        level.playSound(null, pos, SoundEvents.HONEY_DRINK, SoundSource.BLOCKS, 0.4f, 0.55f);
        changed();
    }

    @Override public void load(CompoundTag t) { super.load(t); drained = t.getInt("Drained"); pouredAt = t.getLong("PouredAt"); }
    @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); t.putInt("Drained", drained); t.putLong("PouredAt", pouredAt); }
}
