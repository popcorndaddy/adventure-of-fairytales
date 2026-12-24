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
        // a double chest is one store from either half (owner, 24 Dec: pipes only worked on one side)
        var st = be.getBlockState();
        if (be instanceof net.minecraft.world.level.block.entity.ChestBlockEntity && be.getLevel() != null && st.getBlock() instanceof net.minecraft.world.level.block.ChestBlock cb
                && st.getValue(net.minecraft.world.level.block.ChestBlock.TYPE) != net.minecraft.world.level.block.state.properties.ChestType.SINGLE) {
            net.minecraft.world.Container both = net.minecraft.world.level.block.ChestBlock.getContainer(cb, st, be.getLevel(), be.getBlockPos(), true);
            if (both != null) return new net.minecraftforge.items.wrapper.InvWrapper(both);
        }
        return be.getCapability(ForgeCapabilities.ITEM_HANDLER, side).orElse(null);
    }

    /** Whether two positions are the same store: the same block, or the two halves of one double chest. */
    public static boolean sameStore(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos a, net.minecraft.core.BlockPos b) {
        if (a.equals(b)) return true;
        var st = level.getBlockState(a);
        return st.getBlock() instanceof net.minecraft.world.level.block.ChestBlock && st.getValue(net.minecraft.world.level.block.ChestBlock.TYPE) != net.minecraft.world.level.block.state.properties.ChestType.SINGLE
                && a.relative(net.minecraft.world.level.block.ChestBlock.getConnectedDirection(st)).equals(b);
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
