package com.aof.mysticalbees.altar;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** A Hive Pedestal: one whole stack, so the altar can run up to 8 crafts from it at once. */
public class HivePedestalBlockEntity extends StackHolder {
    /** While the upgrade plays: when it began, this pedestal's place round the ring, and the offering that dissolves from it. */
    public long formingStart = -1;
    public int ring;
    public ItemStack offering = ItemStack.EMPTY;

    public HivePedestalBlockEntity(BlockPos p, BlockState s) { super(HiveAltar.PEDESTAL_BE.get(), p, s); }

    void beginForming(long start, int ring, ItemStack offering) { formingStart = start; this.ring = ring; this.offering = offering; changed(); }
    void endForming() { formingStart = -1; offering = ItemStack.EMPTY; formingFrom = ""; changed(); }

    @Override public void load(CompoundTag t) {
        super.load(t);
        formingStart = t.contains("FormingStart") ? t.getLong("FormingStart") : -1;
        ring = t.getInt("Ring");
        offering = ItemStack.of(t.getCompound("Offering"));
    }
    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t);
        t.putLong("FormingStart", formingStart); t.putInt("Ring", ring); t.put("Offering", offering.save(new CompoundTag()));
    }
}
