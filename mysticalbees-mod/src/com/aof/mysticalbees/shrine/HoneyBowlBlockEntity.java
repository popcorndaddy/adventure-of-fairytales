package com.aof.mysticalbees.shrine;

import com.aof.mysticalbees.altar.StackHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** A Honey Bowl's one ingredient, and when a ritual began (its item drifts to the jar, drawn by the core). */
public class HoneyBowlBlockEntity extends StackHolder {
    long started = -1;

    public HoneyBowlBlockEntity(BlockPos p, BlockState s) { super(Shrine.BOWL_BE.get(), p, s); }

    public long started() { return started; }

    void begin(long when) { started = when; changed(); }

    /** Uses up {@code n} of the ingredient. */
    void use(int n) { ItemStack s = stack.copy(); s.shrink(n); setStack(s.isEmpty() ? ItemStack.EMPTY : s); }

    @Override public void load(CompoundTag t) { super.load(t); started = t.contains("Started") ? t.getLong("Started") : -1; }
    @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); t.putLong("Started", started); }
}
