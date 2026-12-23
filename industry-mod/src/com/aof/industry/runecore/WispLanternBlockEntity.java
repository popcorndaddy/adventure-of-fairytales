package com.aof.industry.runecore;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Holds nothing: it lets a Rune Core find its lanterns quickly (cores scan block entities, not every block in range). */
public class WispLanternBlockEntity extends BlockEntity {
    public WispLanternBlockEntity(BlockPos p, BlockState s) { super(Registry.WISP_LANTERN_BE.get(), p, s); }
}
