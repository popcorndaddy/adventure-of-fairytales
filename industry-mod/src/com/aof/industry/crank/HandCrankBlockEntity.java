package com.aof.industry.crank;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Only for the client's animation: how many turns it has made and when the latest one started. Nothing is saved. */
public class HandCrankBlockEntity extends BlockEntity {
    public long turns, lastTurn = Long.MIN_VALUE / 2;
    public boolean driving;

    public HandCrankBlockEntity(BlockPos pos, BlockState state) { super(Registry.HAND_CRANK_BE.get(), pos, state); }

    @Override public boolean triggerEvent(int id, int param) {
        if (id != 1) return super.triggerEvent(id, param);
        if (level != null && level.isClientSide) { turns++; lastTurn = level.getGameTime(); driving = param == 1; }
        return true;
    }
}
