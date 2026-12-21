package com.aof.industry.crate;

import com.aof.industry.Registry;
import com.aof.industry.conveyor.ConveyorBlockEntity;
import com.aof.industry.pipe.ItemPipeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.wrapper.InvWrapper;

/** 54 slots. Twice a second it sends items out to touching pipes and belts, and pulls from a backpack placed on top. */
public class SortingCrateBlockEntity extends BaseContainerBlockEntity {
    public static final int SIZE = 54, EVERY = 10, BACKPACK_PULL = 16;
    private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private int clock;

    public SortingCrateBlockEntity(BlockPos p, BlockState s) { super(Registry.SORTING_CRATE_BE.get(), p, s); }

    static boolean isBackpack(ItemStack s) {
        return !s.isEmpty() && "sophisticatedbackpacks".equals(BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace())
                && s.getCapability(ForgeCapabilities.ITEM_HANDLER).isPresent();
    }
    /** Moves everything it can out of a backpack held in hand; returns how many items moved. */
    int emptyBackpack(ItemStack pack) {
        return pack.getCapability(ForgeCapabilities.ITEM_HANDLER).map(h -> drain(h, Integer.MAX_VALUE)).orElse(0);
    }
    boolean hasRoom() { for (ItemStack s : items) if (s.isEmpty()) return true; return false; }

    private int drain(IItemHandler from, int most) {
        IItemHandler to = new InvWrapper(this); int moved = 0;
        for (int i = 0; i < from.getSlots() && moved < most; i++) {
            ItemStack s = from.extractItem(i, Math.min(64, most - moved), true);
            if (s.isEmpty()) continue;
            int fits = s.getCount() - ItemHandlerHelper.insertItemStacked(to, s, true).getCount();
            if (fits <= 0) continue;
            ItemStack got = from.extractItem(i, fits, false);
            ItemHandlerHelper.insertItemStacked(to, got, false);
            moved += got.getCount();
        }
        if (moved > 0) setChanged();
        return moved;
    }

    public static void tick(Level l, BlockPos pos, BlockState s, SortingCrateBlockEntity c) {
        if (++c.clock < EVERY) return;
        c.clock = 0;
        BlockEntity above = l.getBlockEntity(pos.above());                 // a backpack placed on top empties into it
        if (above != null && "sophisticatedbackpacks".equals(BuiltInRegistries.BLOCK.getKey(l.getBlockState(pos.above()).getBlock()).getNamespace()))
            above.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.DOWN).ifPresent(h -> c.drain(h, BACKPACK_PULL));
        c.sendOut(l, pos);
    }
    /** Hands the first stack each touching pipe or belt will take. Items nothing takes wait here. */
    private void sendOut(Level l, BlockPos pos) {
        for (Direction d : Direction.values()) {
            BlockEntity be = l.getBlockEntity(pos.relative(d));
            if (be == null) continue;
            for (int i = 0; i < SIZE; i++) {
                ItemStack s = items.get(i);
                if (s.isEmpty()) continue;
                ItemStack left;
                if (be instanceof ItemPipeBlockEntity pipe) left = pipe.accept(s.copy(), d.getOpposite(), true);
                else if (be instanceof ConveyorBlockEntity) left = be.getCapability(ForgeCapabilities.ITEM_HANDLER, d.getOpposite())
                        .map(h -> ItemHandlerHelper.insertItem(h, s.copy(), false)).orElse(s);
                else break;                                                // only pipes and belts
                if (left.getCount() != s.getCount()) { items.set(i, left); setChanged(); break; }
            }
        }
    }

    // a plain 54-slot container
    @Override public int getContainerSize() { return SIZE; }
    @Override public boolean isEmpty() { for (ItemStack s : items) if (!s.isEmpty()) return false; return true; }
    @Override public ItemStack getItem(int i) { return items.get(i); }
    @Override public ItemStack removeItem(int i, int n) { ItemStack s = ContainerHelper.removeItem(items, i, n); if (!s.isEmpty()) setChanged(); return s; }
    @Override public ItemStack removeItemNoUpdate(int i) { return ContainerHelper.takeItem(items, i); }
    @Override public void setItem(int i, ItemStack s) { items.set(i, s); if (s.getCount() > getMaxStackSize()) s.setCount(getMaxStackSize()); setChanged(); }
    @Override public boolean stillValid(Player p) { return net.minecraft.world.Container.stillValidBlockEntity(this, p); }
    @Override public void clearContent() { items.clear(); }
    @Override protected Component getDefaultName() { return Component.translatable("block.aof_industry.sorting_crate"); }
    @Override protected AbstractContainerMenu createMenu(int id, Inventory inv) { return ChestMenu.sixRows(id, inv, this); }
    @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); ContainerHelper.saveAllItems(t, items); }
    @Override public void load(CompoundTag t) { super.load(t); items = NonNullList.withSize(SIZE, ItemStack.EMPTY); ContainerHelper.loadAllItems(t, items); }
}
