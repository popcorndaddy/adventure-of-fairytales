package com.aof.industry.pipe;

import com.aof.industry.machine.MachineBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;

/** How an Item Pipe sees what it's joined to. */
public final class PipeAccess {
    private PipeAccess() {}

    /** The items behind {@code side} of {@code be}, or null. Our own machines don't care which side a pipe is on. */
    public static IItemHandler of(BlockEntity be, Direction side) {
        if (be instanceof MachineBlockEntity m) return new Machine(m, side);
        return be.getCapability(ForgeCapabilities.ITEM_HANDLER, side).orElse(null);
    }

    /** One of our machines: coal-strength fuel goes to the firebox, ingredients to the inputs, and only finished items
     *  come out. The side's wrench setting still counts. */
    private record Machine(MachineBlockEntity m, Direction side) implements IItemHandler {
        @Override public int getSlots() { return m.getContainerSize(); }
        @Override public ItemStack getStackInSlot(int i) { return m.getItem(i); }
        @Override public int getSlotLimit(int i) { return m.getMaxStackSize(); }
        @Override public boolean isItemValid(int i, ItemStack s) {
            if (!m.face(side).in() || !m.canPlaceItem(i, s)) return false;
            if (m.isFuelSlot(i)) return MachineBlockEntity.feedFuel(s);
            return !m.isOutputSlot(i) && m.goesWithInputs(s) && m.canPlaceItemThroughFace(i, s, Direction.UP)
                    && java.util.stream.IntStream.of(m.getSlotsForFace(Direction.UP)).anyMatch(k -> k == i);
        }
        @Override public ItemStack insertItem(int i, ItemStack s, boolean simulate) {
            if (s.isEmpty() || !isItemValid(i, s)) return s;
            ItemStack has = m.getItem(i);
            if (!has.isEmpty() && !ItemStack.isSameItemSameTags(has, s)) return s;
            int fits = Math.min(s.getCount(), Math.min(s.getMaxStackSize(), m.getMaxStackSize()) - has.getCount());
            if (fits <= 0) return s;
            if (!simulate) m.setItem(i, s.copyWithCount(has.getCount() + fits));
            return fits == s.getCount() ? ItemStack.EMPTY : s.copyWithCount(s.getCount() - fits);
        }
        @Override public ItemStack extractItem(int i, int n, boolean simulate) {
            if (!m.face(side).out() || !m.isOutputSlot(i)) return ItemStack.EMPTY;
            ItemStack has = m.getItem(i);
            if (has.isEmpty() || n <= 0) return ItemStack.EMPTY;
            return simulate ? has.copyWithCount(Math.min(n, has.getCount())) : m.removeItem(i, n);
        }
    }
}
