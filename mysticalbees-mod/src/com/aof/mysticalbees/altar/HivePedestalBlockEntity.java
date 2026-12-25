package com.aof.mysticalbees.altar;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** A Hive Pedestal: one whole stack, so the altar can run up to 8 crafts from it at once. */
public class HivePedestalBlockEntity extends StackHolder {
    public HivePedestalBlockEntity(BlockPos p, BlockState s) { super(HiveAltar.PEDESTAL_BE.get(), p, s); }
}
