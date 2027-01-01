package com.aof.industry.bin;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import com.aof.industry.assembler.StorageNet;
import com.aof.industry.filter.ChestFilter;
import com.aof.industry.pipe.ItemPipeBlock;
import com.aof.industry.pipe.ItemPipeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Puts things away into the Bins and chests its pipes reach (owner, 29 Dec). An item goes to the spot it's remembered by, then a
 * Bin that has it, then a chest whose filter lets it in. What has no place waits here; take it out and put it where you want it once,
 * and that spot is remembered for good, even after it runs out.
 */
public final class BinControllerBlockEntity extends BlockEntity implements MenuProvider {
    private final SimpleContainer waiting = new SimpleContainer(27) { @Override public void setChanged() { super.setChanged(); BinControllerBlockEntity.this.setChanged(); }
        @Override public boolean stillValid(Player p) { return !remove && p.distanceToSqr(worldPosition.getX() + .5, worldPosition.getY() + .5, worldPosition.getZ() + .5) < 64; } };
    private final Map<Item, BlockPos> homes = new HashMap<>();
    private ItemStack bag = ItemStack.EMPTY; private int wait, slot, scan;
    private List<BlockPos> places = List.of(); private List<IItemHandler> stores = List.of();
    private LazyOptional<IItemHandler> handler = LazyOptional.of(this::inlet);

    public BinControllerBlockEntity(BlockPos p, BlockState s) { super(Registry.BIN_CONTROLLER_BE.get(), p, s); }
    public SimpleContainer waiting() { return waiting; }
    public ItemStack bag() { return bag; }
    public Map<Item, BlockPos> homes() { return Collections.unmodifiableMap(homes); }

    /** Anything you carry with a store of its own inside. */
    public static boolean isBag(ItemStack s) {
        if (s.getItem() instanceof BlockItem b && b.getBlock() instanceof BinBlock) return false;
        return s.getMaxStackSize() == 1 && s.getCapability(ForgeCapabilities.ITEM_HANDLER).map(h -> h.getSlots() > 1).orElse(false) && !(s.getItem() instanceof com.aof.industry.pouch.PartsPouchItem);
    }
    public boolean hang(ItemStack s) { if (!bag.isEmpty()) return false; bag = s; slot = 0; sync(); level.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_LEATHER, net.minecraft.sounds.SoundSource.BLOCKS, 0.8f, 1f); return true; }
    public ItemStack takeBag() { ItemStack s = bag; bag = ItemStack.EMPTY; if (!s.isEmpty() && level != null) sync(); return s; }
    private void sync() { setChanged(); level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2); }

    // ---- what it reaches ----
    private void look() {
        List<BlockPos> blocks = new ArrayList<>(); List<IItemHandler> found = new ArrayList<>(); Set<BlockPos> seen = new HashSet<>(); Set<IItemHandler> had = Collections.newSetFromMap(new IdentityHashMap<>());
        seen.add(worldPosition);
        for (Direction d : Direction.values()) {
            BlockPos n = worldPosition.relative(d);
            if (!level.isLoaded(n)) continue;
            BlockState s = level.getBlockState(n);
            if (s.getBlock() instanceof ItemPipeBlock) { if (seen.add(n)) StorageNet.piped(level, n, seen, had, blocks, found, null); }
            else touching(n, seen, had, blocks, found, 0);
        }
        Set<String> colours = new HashSet<>();
        for (int i = 0; i < blocks.size(); i++) if (!com.aof.industry.compat.EnderChests.usable(level.getBlockEntity(blocks.get(i)), this, colours)) { blocks.remove(i); found.remove(i--); }
        places = blocks; stores = found;
    }
    /** Bins side by side join without pipes, like drawers do; a chest joins when it touches the controller or one of them. */
    private void touching(BlockPos p, Set<BlockPos> seen, Set<IItemHandler> had, List<BlockPos> blocks, List<IItemHandler> found, int deep) {
        if (deep > 64 || !level.isLoaded(p) || !seen.add(p.immutable())) return;
        BlockState s = level.getBlockState(p); BlockEntity be = level.getBlockEntity(p);
        boolean bin = be instanceof BinBlockEntity;
        if (be == null || !bin && !s.is(StorageNet.STORAGE)) return;
        IItemHandler h = be.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
        if (h != null && had.add(h)) { blocks.add(p.immutable()); found.add(h); }
        if (bin) for (Direction d : Direction.values()) touching(p.relative(d), seen, had, blocks, found, deep + 1);
    }
    /** Remembers where things are kept: the first place each item is seen in, for good. */
    private void learn() {
        boolean any = false;
        for (int k = 0; k < stores.size(); k++) {
            IItemHandler h = stores.get(k);
            for (int i = 0; i < h.getSlots(); i++) { ItemStack s = h.getStackInSlot(i); if (!s.isEmpty() && homes.putIfAbsent(s.getItem(), places.get(k)) == null) any = true; }
        }
        // a spot that's gone for good (the block itself was taken away) is forgotten
        any |= homes.values().removeIf(p -> level.isLoaded(p) && (level.getBlockEntity(p) == null || level.getBlockEntity(p).getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null) == null));
        if (any) setChanged();
    }

    /** Where {@code s} goes, best first: its remembered spot, a Bin with it or kept for it, a chest filtered for it. */
    private List<Integer> places(ItemStack s) {
        List<Integer> out = new ArrayList<>(); BlockPos home = homes.get(s.getItem());
        for (int k = 0; k < stores.size(); k++) if (stores.get(k) instanceof BinBlockEntity b) for (Drawer d : b.drawers) if (d.is(s)) { out.add(k); break; }
        int h = home == null ? -1 : places.indexOf(home);
        if (h >= 0 && !out.contains(h)) out.add(h);
        for (int k = 0; k < stores.size(); k++) { var f = ChestFilter.of(level, places.get(k)); if (f != null && f.allows(s) && !out.contains(k)) out.add(k); }
        return out;
    }
    /** Puts {@code s} away; returns what has no place or no room. */
    public ItemStack store(ItemStack s, boolean simulate) {
        for (int k : places(s)) {
            if (s.isEmpty()) break;
            var f = ChestFilter.of(level, places.get(k));
            if (f != null && !f.allows(s)) continue;
            if (!simulate) s = travel(s, places.get(k));
            s = stores.get(k) instanceof BinBlockEntity b ? b.put(s, -1, simulate) : ItemHandlerHelper.insertItemStacked(stores.get(k), s, simulate);
        }
        return s;
    }
    /** Down a pipe when one leads there, so you can see it go; otherwise straight in. */
    private ItemStack travel(ItemStack s, BlockPos to) {
        for (Direction d : Direction.values())
            if (level.getBlockEntity(worldPosition.relative(d)) instanceof ItemPipeBlockEntity pipe) { ItemStack left = pipe.acceptToward(s, d.getOpposite(), to); if (left.getCount() < s.getCount()) return left; }
        return s;
    }
    /** From a hand or a pipe: away at once if it has a place, or else into what's waiting. */
    public ItemStack accept(ItemStack s, boolean simulate) {
        if (stores.isEmpty() && level != null) look();
        ItemStack left = store(s, simulate);
        if (left.isEmpty()) return left;
        if (simulate) return ItemHandlerHelper.insertItemStacked(new InvWrapper(waiting), left, true);
        return waiting.addItem(left);
    }

    static void serverTick(Level level, BlockPos pos, BlockState state, BinControllerBlockEntity be) {
        if (--be.scan <= 0) { be.scan = 40; be.look(); be.learn(); }
        if (--be.wait > 0) return;
        be.wait = ServerConfig.BIN_PACE.get();
        // the backpack empties a handful at a time; what has no place stays in it until there's room here
        if (!be.bag.isEmpty()) be.bag.getCapability(ForgeCapabilities.ITEM_HANDLER).ifPresent(h -> {
            for (int k = 0; k < h.getSlots(); k++) {
                int i = (be.slot + k) % h.getSlots(); ItemStack s = h.extractItem(i, ServerConfig.BIN_LOT.get(), true);
                if (s.isEmpty()) continue;
                int n = s.getCount() - be.accept(s, true).getCount();
                if (n <= 0) continue;
                ItemStack got = h.extractItem(i, n, false), left = be.accept(got, false);
                if (!left.isEmpty()) ItemHandlerHelper.insertItemStacked(h, left, false);
                be.slot = i; be.setChanged(); return;
            }
        });
        for (int i = 0; i < be.waiting.getContainerSize(); i++) {                  // does something waiting have a place now?
            ItemStack s = be.waiting.getItem(i); if (s.isEmpty()) continue;
            ItemStack left = be.store(s, false);
            if (left.getCount() != s.getCount()) { be.waiting.setItem(i, left); break; }
        }
    }

    // ---- the screen: a plain chest of what's waiting ----
    @Override public Component getDisplayName() { return waiting.isEmpty() ? getBlockState().getBlock().getName() : Component.translatable("gui.aof_industry.bin_controller.waiting"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) { return new ChestMenu(MenuType.GENERIC_9x3, id, inv, waiting, 3); }

    /** Pipes, hoppers and machines push in here; nothing is taken out this way. */
    private IItemHandler inlet() {
        return new IItemHandler() {
            @Override public int getSlots() { return 1; }
            @Override public ItemStack getStackInSlot(int i) { return ItemStack.EMPTY; }
            @Override public ItemStack insertItem(int i, ItemStack s, boolean sim) { return accept(s, sim); }
            @Override public ItemStack extractItem(int i, int n, boolean sim) { return ItemStack.EMPTY; }
            @Override public int getSlotLimit(int i) { return 64; }
            @Override public boolean isItemValid(int i, ItemStack s) { return true; }
        };
    }
    @Override public <T> LazyOptional<T> getCapability(Capability<T> c, Direction side) { return c == ForgeCapabilities.ITEM_HANDLER && !remove ? handler.cast() : super.getCapability(c, side); }
    @Override public void invalidateCaps() { super.invalidateCaps(); handler.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); handler = LazyOptional.of(this::inlet); }

    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t); t.put("Waiting", waiting.createTag()); if (!bag.isEmpty()) t.put("Bag", bag.save(new CompoundTag()));
        CompoundTag h = new CompoundTag(); homes.forEach((i, p) -> h.putLong(BuiltInRegistries.ITEM.getKey(i).toString(), p.asLong())); t.put("Homes", h);
    }
    @Override public void load(CompoundTag t) {
        super.load(t); waiting.fromTag(t.getList("Waiting", Tag.TAG_COMPOUND)); bag = ItemStack.of(t.getCompound("Bag")); homes.clear(); CompoundTag h = t.getCompound("Homes");
        for (String k : h.getAllKeys()) { Item i = BuiltInRegistries.ITEM.get(new ResourceLocation(k)); if (i != net.minecraft.world.item.Items.AIR) homes.put(i, BlockPos.of(h.getLong(k))); }
    }
    @Override public CompoundTag getUpdateTag() { CompoundTag t = new CompoundTag(); if (!bag.isEmpty()) t.put("Bag", bag.save(new CompoundTag())); return t; }
    @Override public void handleUpdateTag(CompoundTag t) { bag = ItemStack.of(t.getCompound("Bag")); }
    @Override public void onDataPacket(net.minecraft.network.Connection c, ClientboundBlockEntityDataPacket p) { handleUpdateTag(p.getTag() == null ? new CompoundTag() : p.getTag()); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
