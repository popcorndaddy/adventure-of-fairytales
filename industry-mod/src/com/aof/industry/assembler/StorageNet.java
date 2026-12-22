package com.aof.industry.assembler;

import com.aof.industry.Industry;
import com.aof.industry.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.wrapper.InvWrapper;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * The storage an Assembler can reach, found the way Sophisticated Storage's controller does it (owner, 20 Dec): storage touching
 * the Assembler joins, and the connection spreads block to block through touching storage and Storage Bridges, within
 * {@link ServerConfig#ASSEMBLER_RANGE} blocks of it. What counts as storage is the block tag {@code aof_industry:assembler_storage}
 * (chests, barrels, shulker boxes, our crates, other mods' storage), so pack makers can add or take away blocks; machines are
 * never read as storage; the ones the Assembler knows ({@link MachineKinds}) are noted as machines.
 */
public final class StorageNet {
    public static final TagKey<Block> STORAGE = TagKey.create(Registries.BLOCK, new ResourceLocation(Industry.MODID, "assembler_storage"));
    public static final TagKey<Block> BRIDGE = TagKey.create(Registries.BLOCK, new ResourceLocation(Industry.MODID, "assembler_bridge"));
    /** Most storage blocks one Assembler reads, so a huge warehouse can't stall the server. */
    public static final int MOST = 512;

    private final List<BlockPos> blocks;
    private final List<IItemHandler> stores;
    private final List<MachineBook.Machine> machines;
    private StorageNet(List<BlockPos> blocks, List<IItemHandler> stores, List<MachineBook.Machine> machines) { this.blocks = blocks; this.stores = stores; this.machines = machines; }

    public List<BlockPos> blocks() { return Collections.unmodifiableList(blocks); }
    /** Machines touching the Assembler, its storage or a bridge (they join, but the connection doesn't pass through them). */
    public List<MachineBook.Machine> machines() { return Collections.unmodifiableList(machines); }
    public int size() { return stores.size(); }

    /** Walks out from every face of the Assembler's six blocks. */
    public static StorageNet find(Level level, BlockPos controller, Direction front) {
        int range = ServerConfig.ASSEMBLER_RANGE.get();
        Set<BlockPos> own = new HashSet<>(), seen = new HashSet<>();
        for (int part = 0; part < 6; part++) own.add(AssemblerBlock.partPos(controller, front, part));
        seen.addAll(own);
        ArrayDeque<BlockPos> queue = new ArrayDeque<>(own);
        List<BlockPos> blocks = new ArrayList<>(); List<IItemHandler> stores = new ArrayList<>(); List<MachineBook.Machine> machines = new ArrayList<>();
        Set<IItemHandler> had = Collections.newSetFromMap(new IdentityHashMap<>());
        while (!queue.isEmpty() && stores.size() < MOST) {
            BlockPos p = queue.poll();
            for (Direction d : Direction.values()) {
                BlockPos n = p.relative(d).immutable();
                if (!seen.add(n) || !near(n, controller, range) || !level.isLoaded(n)) continue;
                BlockState s = level.getBlockState(n);
                if (s.is(BRIDGE)) { queue.add(n); continue; }
                if (!s.is(STORAGE)) {
                    MachineKinds.Kind k = MachineKinds.of(level, n, s);
                    if (k != null && machines.size() < 64) machines.add(new MachineBook.Machine(n, k));
                    continue;
                }
                IItemHandler h = handler(level, n, s);
                if (h == null) continue;
                queue.add(n);
                if (had.add(h)) { blocks.add(n); stores.add(h); }
            }
        }
        return new StorageNet(blocks, stores, machines);
    }
    private static boolean near(BlockPos a, BlockPos b, int r) {
        return Math.abs(a.getX() - b.getX()) <= r && Math.abs(a.getY() - b.getY()) <= r && Math.abs(a.getZ() - b.getZ()) <= r;
    }
    /** A double chest's halves each give the whole chest through Forge, so each half is read on its own here. */
    private static IItemHandler handler(Level level, BlockPos pos, BlockState s) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null) return null;
        if (be instanceof ChestBlockEntity chest && s.hasProperty(ChestBlock.TYPE) && s.getValue(ChestBlock.TYPE) != ChestType.SINGLE) return new InvWrapper(chest);
        return be.getCapability(ForgeCapabilities.ITEM_HANDLER, null).orElse(null);
    }

    /** How many of the matching items the storage holds. */
    public long count(Predicate<ItemStack> match) {
        long n = 0;
        for (IItemHandler h : stores) for (int i = 0; i < h.getSlots(); i++) { ItemStack s = h.getStackInSlot(i); if (!s.isEmpty() && match.test(s)) n += s.getCount(); }
        return n;
    }
    /** Takes up to {@code n} matching items, all the same kind as the first found; returns them (empty if none). */
    public ItemStack take(Predicate<ItemStack> match, int n, boolean simulate) {
        ItemStack got = ItemStack.EMPTY;
        for (IItemHandler h : stores) for (int i = 0; i < h.getSlots() && got.getCount() < n; i++) {
            ItemStack s = h.getStackInSlot(i);
            if (s.isEmpty() || !match.test(s) || (!got.isEmpty() && !ItemStack.isSameItemSameTags(got, s))) continue;
            ItemStack out = h.extractItem(i, n - got.getCount(), simulate);
            if (out.isEmpty()) continue;
            if (got.isEmpty()) got = out.copy(); else got.grow(out.getCount());
        }
        return got;
    }
    /** The storage block holding a matching item (the first found), or null: where a floating item lifts off from. */
    public BlockPos holding(Predicate<ItemStack> match) {
        for (int k = 0; k < stores.size(); k++) { IItemHandler h = stores.get(k); for (int i = 0; i < h.getSlots(); i++) { ItemStack s = h.getStackInSlot(i); if (!s.isEmpty() && match.test(s)) return blocks.get(k); } }
        return null;
    }
    /** Puts a stack away, filling matching stacks first; returns what didn't fit. */
    public ItemStack put(ItemStack stack, boolean simulate) {
        for (IItemHandler h : stores) {
            if (stack.isEmpty()) break;
            for (int i = 0; i < h.getSlots() && !stack.isEmpty(); i++)
                if (ItemStack.isSameItemSameTags(h.getStackInSlot(i), stack)) stack = h.insertItem(i, stack, simulate);
        }
        for (IItemHandler h : stores) { if (stack.isEmpty()) break; stack = ItemHandlerHelper.insertItem(h, stack, simulate); }
        return stack;
    }
    /** Everything held, one stack per kind with the full count (for the screen and the planner). */
    public List<ItemStack> contents() {
        List<ItemStack> out = new ArrayList<>();
        for (IItemHandler h : stores) for (int i = 0; i < h.getSlots(); i++) {
            ItemStack s = h.getStackInSlot(i);
            if (s.isEmpty()) continue;
            boolean merged = false;
            for (ItemStack o : out) if (ItemStack.isSameItemSameTags(o, s)) { o.grow(s.getCount()); merged = true; break; }
            if (!merged) out.add(s.copy());
        }
        return out;
    }
}
