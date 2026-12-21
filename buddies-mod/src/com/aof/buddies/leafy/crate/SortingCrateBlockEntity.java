package com.aof.buddies.leafy.crate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.wrapper.RangedWrapper;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

/**
 * 54 slots: 45 inbox slots that players, hoppers and backpacks fill and Leafy empties, and 9 "unsure" slots (the
 * bottom row) where Leafy leaves what he couldn't place. Players can take from the unsure row but not put into it.
 */
public class SortingCrateBlockEntity extends BlockEntity implements MenuProvider {
    public static final int SIZE = 54, INBOX = 45;
    private boolean leafyWriting;
    private final SimpleContainer items = new SimpleContainer(SIZE) {
        @Override public void setChanged() { super.setChanged(); SortingCrateBlockEntity.this.setChanged(); }
        @Override public boolean canPlaceItem(int slot, ItemStack s) { return slot < INBOX || leafyWriting; }
        @Override public boolean stillValid(Player p) {
            return level != null && level.getBlockEntity(worldPosition) == SortingCrateBlockEntity.this
                    && p.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= 64;
        }
    };
    private final InvWrapper all = new InvWrapper(items);
    private final IItemHandler inbox = new RangedWrapper(all, 0, INBOX);
    private final IItemHandler unsureFace = new RangedWrapper(all, INBOX, SIZE) {
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            leafyWriting = true;
            try { return super.insertItem(slot, stack, simulate); } finally { leafyWriting = false; }
        }
    };
    private final LazyOptional<IItemHandler> cap = LazyOptional.of(() -> inbox), unsureCap = LazyOptional.of(() -> unsureFace);

    public SortingCrateBlockEntity(BlockPos pos, BlockState state) { super(Crates.CRATE_BE.get(), pos, state); }

    public SimpleContainer container() { return items; }
    /** The slots players and machines fill, and Leafy empties. */
    public IItemHandler inbox() { return inbox; }
    /** The bottom row, for what Leafy couldn't place. Only Leafy writes here. */
    public IItemHandler unsure() { return unsureFace; }
    public boolean inboxEmpty() {
        for (int i = 0; i < INBOX; i++) if (!items.getItem(i).isEmpty()) return false;
        return true;
    }

    /** Once a second: empties a Sophisticated Backpack placed on top of the crate into the inbox. */
    public static void serverTick(Level level, BlockPos pos, BlockState state, SortingCrateBlockEntity crate) {
        if (level.getGameTime() % 20 != (pos.asLong() & 15)) return;
        BlockPos up = pos.above();
        var key = ForgeRegistries.BLOCKS.getKey(level.getBlockState(up).getBlock());
        if (key == null || !key.getNamespace().equals("sophisticatedbackpacks")) return;
        BlockEntity be = level.getBlockEntity(up);
        if (be == null) return;
        be.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.DOWN).ifPresent(h -> {
            for (int i = 0; i < h.getSlots(); i++) {
                ItemStack s = h.extractItem(i, 64, true);
                if (s.isEmpty()) continue;
                int fits = s.getCount() - ItemHandlerHelper.insertItemStacked(crate.inbox, s, true).getCount();
                if (fits <= 0) continue;
                ItemHandlerHelper.insertItemStacked(crate.inbox, h.extractItem(i, fits, false), false);
            }
        });
    }

    @Override public Component getDisplayName() { return Component.translatable("container.aof_buddies.sorting_crate"); }

    @Override @Nullable
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) { return new ChestMenu(Crates.MENU.get(), id, inv, items, 6); }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        NonNullList<ItemStack> list = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        for (int i = 0; i < SIZE; i++) list.set(i, items.getItem(i));
        ContainerHelper.saveAllItems(tag, list);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        NonNullList<ItemStack> list = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, list);
        for (int i = 0; i < SIZE; i++) items.setItem(i, list.get(i));
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> c, @Nullable Direction side) {
        if (c == ForgeCapabilities.ITEM_HANDLER) return (side == Direction.DOWN ? unsureCap : cap).cast();   // bottom = unsure row
        return super.getCapability(c, side);
    }

    @Override public void invalidateCaps() { super.invalidateCaps(); cap.invalidate(); unsureCap.invalidate(); }
}
