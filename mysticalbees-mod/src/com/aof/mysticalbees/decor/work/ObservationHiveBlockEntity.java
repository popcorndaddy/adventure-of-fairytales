package com.aof.mysticalbees.decor.work;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** How many bees the Observation Hive shows, and whether that is a real hive's count. Checked every 2 seconds. */
public class ObservationHiveBlockEntity extends SyncedBlockEntity {
    public static final int MAX_SHOWN = 6, OWN_COLONY = 3, CHECK_EVERY = 40;
    public int bees = OWN_COLONY;
    public boolean linked;

    public ObservationHiveBlockEntity(BlockPos pos, BlockState s) { super(Work.OBSERVATION_BE.get(), pos, s); }

    void serverTick(ServerLevel level, BlockPos pos) {
        if ((level.getGameTime() + pos.asLong()) % CHECK_EVERY != 0) return;
        int n = -1;
        for (Direction d : Direction.values())   // Productive Bees' hives are vanilla hive block entities underneath
            if (level.getBlockEntity(pos.relative(d)) instanceof BeehiveBlockEntity h) n = Math.max(n, h.getOccupantCount());
        boolean l = n >= 0;
        int b = l ? Math.min(MAX_SHOWN, n) : OWN_COLONY;
        if (b != bees || l != linked) {
            bees = b; linked = l;
            changed();
            level.updateNeighbourForOutputSignal(pos, getBlockState().getBlock());
        }
    }

    @Override public void load(CompoundTag t) { super.load(t); bees = t.contains("Bees") ? t.getInt("Bees") : OWN_COLONY; linked = t.getBoolean("Linked"); }
    @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); t.putInt("Bees", bees); t.putBoolean("Linked", linked); }
}
