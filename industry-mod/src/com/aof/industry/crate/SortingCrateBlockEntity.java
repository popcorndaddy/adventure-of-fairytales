package com.aof.industry.crate;

import com.aof.industry.Registry;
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

/**
 * The Sorting Crate, in four tiers (see {@link CrateTier}): the first slots are the inbox that players, hoppers and backpacks fill; the bottom row
 * of 9 is the "unsure" row where a sorter (Leafy) leaves what it couldn't place. Players can take from that row but
 * not put into it. Faces for automation and sorters: top and sides = the inbox, bottom = the unsure row.
 */
public class SortingCrateBlockEntity extends BlockEntity implements MenuProvider {
    /** Wooden sizes, kept for code that predates tiers. */
    public static final int SIZE = 54, INBOX = 45;
    private final CrateTier tier;
    private boolean sorterWriting;
    private final SimpleContainer items;
    /** One upgrade per slot (Speed or Reach); only the tier's first {@code upgradeSlots} are usable. */
    private final SimpleContainer upgrades = new SimpleContainer(4) {
        @Override public void setChanged() { super.setChanged(); SortingCrateBlockEntity.this.setChanged(); }
        @Override public int getMaxStackSize() { return 1; }
        @Override public boolean canPlaceItem(int slot, ItemStack s) { return slot < tier.upgradeSlots() && isCrateUpgrade(s); }
    };
    private final InvWrapper all;
    private final IItemHandler inbox, unsure;
    private LazyOptional<IItemHandler> inboxCap, unsureCap;

    public static boolean isCrateUpgrade(ItemStack s) { return s.is(Registry.SPEED_UPGRADE.get()) || s.is(Registry.REACH_UPGRADE.get()); }

    public SortingCrateBlockEntity(BlockPos pos, BlockState state) {
        super(Registry.SORTING_CRATE_BE.get(), pos, state);
        tier = state.getBlock() instanceof SortingCrateBlock b ? b.tier() : CrateTier.WOODEN;
        int size = tier.size(), in = tier.inbox();
        items = new SimpleContainer(size) {
            @Override public void setChanged() { super.setChanged(); SortingCrateBlockEntity.this.setChanged(); }
            @Override public boolean canPlaceItem(int slot, ItemStack s) { return slot < in || sorterWriting; }
            @Override public boolean stillValid(Player p) {
                return level != null && level.getBlockEntity(worldPosition) == SortingCrateBlockEntity.this
                        && p.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= 64;
            }
        };
        all = new InvWrapper(items);
        inbox = new RangedWrapper(all, 0, in);
        unsure = new RangedWrapper(all, in, size) {
            @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                sorterWriting = true;
                try { return super.insertItem(slot, stack, simulate); } finally { sorterWriting = false; }
            }
        };
        inboxCap = LazyOptional.of(() -> inbox); unsureCap = LazyOptional.of(() -> unsure);
    }

    public CrateTier tier() { return tier; }
    public SimpleContainer upgradeContainer() { return upgrades; }
    /** How many of an upgrade item are installed. */
    public int upgrades(net.minecraft.world.item.Item it) {
        int n = 0;
        for (int i = 0; i < tier.upgradeSlots(); i++) if (upgrades.getItem(i).is(it)) n++;
        return n;
    }
    public double speedFactor() { return Math.pow(1.5, Math.min(4, upgrades(Registry.SPEED_UPGRADE.get()))); }
    public int gatherRadius() { return 4 + 4 * Math.min(4, upgrades(Registry.REACH_UPGRADE.get())); }

    public SimpleContainer container() { return items; }
    public IItemHandler inbox() { return inbox; }
    public IItemHandler unsure() { return unsure; }

    /** Once a second: empties a Sophisticated Backpack placed on top of the crate into the inbox. */
    public static void serverTick(Level level, BlockPos pos, BlockState state, SortingCrateBlockEntity crate) {
        if (level.getGameTime() % 20 != (pos.asLong() & 15)) return;
        BlockPos up = pos.above();
        var key = ForgeRegistries.BLOCKS.getKey(level.getBlockState(up).getBlock());
        if (key == null || !key.getNamespace().equals("sophisticatedbackpacks")) return;
        BlockEntity be = level.getBlockEntity(up);
        if (be == null) return;
        be.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.DOWN).ifPresent(h -> pour(h, crate.inbox));
    }

    /** Moves everything that fits from {@code from} into {@code to}; returns how many stacks moved. */
    public static int pour(IItemHandler from, IItemHandler to) {
        int n = 0;
        for (int i = 0; i < from.getSlots(); i++) {
            ItemStack s = from.extractItem(i, 64, true);
            if (s.isEmpty()) continue;
            int fits = s.getCount() - ItemHandlerHelper.insertItemStacked(to, s, true).getCount();
            if (fits <= 0) continue;
            ItemHandlerHelper.insertItemStacked(to, from.extractItem(i, fits, false), false);
            n++;
        }
        return n;
    }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) { return new ChestMenu(Registry.SORTING_CRATE_MENU.get(), id, inv, items, 6); }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        NonNullList<ItemStack> list = NonNullList.withSize(tier.size(), ItemStack.EMPTY);
        for (int i = 0; i < tier.size(); i++) list.set(i, items.getItem(i));
        ContainerHelper.saveAllItems(tag, list);
        tag.put("Upgrades", saveList(upgrades));
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        NonNullList<ItemStack> list = NonNullList.withSize(tier.size(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, list);
        for (int i = 0; i < tier.size(); i++) items.setItem(i, list.get(i));
        for (int i = 0; i < 4; i++) upgrades.setItem(i, ItemStack.EMPTY);
        net.minecraft.nbt.ListTag ups = tag.getList("Upgrades", 10);
        for (int i = 0; i < ups.size(); i++) {
            CompoundTag t = ups.getCompound(i);
            int slot = t.getByte("Slot") & 255;
            ItemStack s = ItemStack.of(t);
            if (slot < tier.upgradeSlots() && isCrateUpgrade(s)) { s.setCount(1); upgrades.setItem(slot, s); }
        }
    }

    static net.minecraft.nbt.ListTag saveList(SimpleContainer c) {
        net.minecraft.nbt.ListTag l = new net.minecraft.nbt.ListTag();
        for (int i = 0; i < c.getContainerSize(); i++) {
            if (c.getItem(i).isEmpty()) continue;
            CompoundTag t = new CompoundTag(); t.putByte("Slot", (byte) i); c.getItem(i).save(t); l.add(t);
        }
        return l;
    }

    @Override public <T> LazyOptional<T> getCapability(Capability<T> c, Direction side) {
        if (c == ForgeCapabilities.ITEM_HANDLER) return (side == Direction.DOWN ? unsureCap : inboxCap).cast();
        return super.getCapability(c, side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); inboxCap.invalidate(); unsureCap.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); inboxCap = LazyOptional.of(() -> inbox); unsureCap = LazyOptional.of(() -> unsure); }
}
