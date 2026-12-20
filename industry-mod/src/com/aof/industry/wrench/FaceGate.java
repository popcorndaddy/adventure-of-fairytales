package com.aof.industry.wrench;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

import java.util.function.Supplier;

/** One face's view of an inventory, as the wrench set it: In only refuses extraction, Out only refuses insertion. */
public final class FaceGate implements IItemHandler {
    private final IItemHandler inner;
    private final Supplier<FaceMode> mode;

    public FaceGate(IItemHandler inner, Supplier<FaceMode> mode) { this.inner = inner; this.mode = mode; }

    @Override public int getSlots() { return inner.getSlots(); }
    @Override public ItemStack getStackInSlot(int slot) { return inner.getStackInSlot(slot); }
    @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return mode.get().in() ? inner.insertItem(slot, stack, simulate) : stack;
    }
    @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return mode.get().out() ? inner.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
    }
    @Override public int getSlotLimit(int slot) { return inner.getSlotLimit(slot); }
    @Override public boolean isItemValid(int slot, ItemStack stack) { return mode.get().in() && inner.isItemValid(slot, stack); }
}
