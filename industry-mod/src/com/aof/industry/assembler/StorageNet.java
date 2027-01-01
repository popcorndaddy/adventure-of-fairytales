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
 * the Assembler joins, and the connection spreads block to block through touching storage and Item Pipes, within
 * {@link ServerConfig#ASSEMBLER_RANGE} blocks of it. What counts as storage is the block tag {@code aof_industry:assembler_storage}
 * (chests, barrels, shulker boxes, our crates, other mods' storage), so pack makers can add or take away blocks; machines are
 * never read as storage. Machines the Assembler knows ({@link MachineKinds}) join by themselves within 24 blocks (walkthrough, 23 Dec).
 */
public final class StorageNet {
    public static final TagKey<Block> STORAGE = TagKey.create(Registries.BLOCK, new ResourceLocation(Industry.MODID, "assembler_storage"));
    /** Most storage blocks one Assembler reads, so a huge warehouse can't stall the server. */
    public static final int MOST = 512;

    private final List<BlockPos> blocks;
    private final List<IItemHandler> stores;
    private final List<MachineBook.Machine> machines;
    /** Ch 13: an awake Rune Core whose range reaches the Assembler; its storage (gems and every container it joins) comes first. */
    @javax.annotation.Nullable private final com.aof.industry.runecore.RuneCoreBlockEntity core;
    private StorageNet(List<BlockPos> blocks, List<IItemHandler> stores, List<MachineBook.Machine> machines, com.aof.industry.runecore.RuneCoreBlockEntity core) {
        this.blocks = blocks; this.stores = stores; this.machines = machines; this.core = core;
    }
    @javax.annotation.Nullable public com.aof.industry.runecore.RuneCoreBlockEntity core() { return core != null && !core.isRemoved() && core.awake() ? core : null; }
    private com.aof.industry.runecore.CoreStore coreStore() { var c = core(); return c == null ? null : c.storeNow(); }

    public List<BlockPos> blocks() { return Collections.unmodifiableList(blocks); }
    /** Machines the Assembler can use: touching it, its storage or a bridge, and any within range. */
    public List<MachineBook.Machine> machines() { return Collections.unmodifiableList(machines); }
    public int size() { return stores.size() + (core() == null ? 0 : core().joined().size() + 1); }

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
                if (s.getBlock() instanceof com.aof.industry.pipe.ItemPipeBlock) { piped(level, n, seen, had, blocks, stores, machines); continue; }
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
        // in a Rune Core's range the Assembler reaches everything the Core does: its gems, every container it joins and every
        // machine in its range (touching storage the Core already joins is read through the Core, so nothing counts twice)
        var core = com.aof.industry.runecore.RuneCoreBlockEntity.covering(level, controller);
        if (core != null) {
            Set<BlockPos> theirs = new HashSet<>(core.joined());
            List<BlockPos> b2 = new ArrayList<>(); List<IItemHandler> s2 = new ArrayList<>();
            for (int i = 0; i < blocks.size(); i++) if (!theirs.contains(blocks.get(i))) { b2.add(blocks.get(i)); s2.add(stores.get(i)); }
            Set<BlockPos> have = new HashSet<>(); for (var m : machines) have.add(m.pos());
            for (var m : core.machines()) if (machines.size() < 128 && have.add(m.pos())) machines.add(m);
            nearby(level, controller, machines);
            return new StorageNet(b2, s2, machines, core);
        }
        nearby(level, controller, machines);
        return new StorageNet(blocks, stores, machines, null);
    }
    /** Walkthrough, 23 Dec: every machine the Assembler can work with within {@link ServerConfig#ASSEMBLER_MACHINES} blocks each way
     *  joins by itself, ours and other mods' alike (no wrench linking). Read from the loaded chunks' block entities, nearest first. */
    private static void nearby(Level level, BlockPos at, List<MachineBook.Machine> machines) {
        int r = ServerConfig.ASSEMBLER_MACHINES.get();
        Set<BlockPos> have = new HashSet<>(); for (var m : machines) have.add(m.pos());
        List<MachineBook.Machine> found = new ArrayList<>();
        for (int cx = (at.getX() - r) >> 4; cx <= (at.getX() + r) >> 4; cx++)
            for (int cz = (at.getZ() - r) >> 4; cz <= (at.getZ() + r) >> 4; cz++) {
                if (!level.hasChunk(cx, cz)) continue;
                for (BlockEntity be : level.getChunk(cx, cz).getBlockEntities().values()) {
                    BlockPos p = be.getBlockPos();
                    if (!near(p, at, r) || have.contains(p)) continue;
                    MachineKinds.Kind k = MachineKinds.of(level, p, be.getBlockState());
                    if (k != null) { found.add(new MachineBook.Machine(p.immutable(), k)); have.add(p); }
                }
            }
        found.sort(java.util.Comparator.comparingDouble(m -> m.pos().distSqr(at)));
        for (var m : found) { if (machines.size() >= 128) break; machines.add(m); }
    }
    /** A run of Item Pipes is a storage network (owner, 29 Dec): every container one of its ends is on joins, however far. */
    public static void piped(Level level, BlockPos pipe, Set<BlockPos> seen, Set<IItemHandler> had, List<BlockPos> blocks, List<IItemHandler> stores, List<MachineBook.Machine> machines) {
        ArrayDeque<BlockPos> q = new ArrayDeque<>(); q.add(pipe); int walked = 0;
        while (!q.isEmpty() && walked++ < ServerConfig.PIPE_LENGTH.get() && stores.size() < MOST) {
            BlockPos p = q.poll(); BlockState s = level.getBlockState(p);
            if (!(s.getBlock() instanceof com.aof.industry.pipe.ItemPipeBlock)) continue;
            for (Direction d : Direction.values()) {
                var link = com.aof.industry.pipe.ItemPipeBlock.link(s, d); BlockPos n = p.relative(d).immutable();
                if (link == com.aof.industry.pipe.Link.NONE || !level.isLoaded(n) || !seen.add(n)) continue;
                if (link == com.aof.industry.pipe.Link.PIPE) { q.add(n); continue; }
                BlockState at = level.getBlockState(n); BlockEntity be = level.getBlockEntity(n);
                if (!at.is(STORAGE)) {
                    MachineKinds.Kind k = MachineKinds.of(level, n, at);
                    if (k != null) { if (machines != null && machines.size() < 64) machines.add(new MachineBook.Machine(n, k)); continue; }
                    if (be instanceof com.aof.industry.machine.MachineBlockEntity || be instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity || be instanceof com.aof.industry.conveyor.ConveyorBlockEntity) continue;
                }
                IItemHandler h = handler(level, n, at);
                if (h != null && had.add(h)) { blocks.add(n); stores.add(h); }
            }
        }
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
        var cs = coreStore(); if (cs != null) for (var k : cs.kinds()) if (match.test(k.key())) n += k.count();
        for (IItemHandler h : stores) for (int i = 0; i < h.getSlots(); i++) { ItemStack s = h.getStackInSlot(i); if (!s.isEmpty() && match.test(s)) n += s.getCount(); }
        return n;
    }
    /** Takes up to {@code n} matching items, all the same kind as the first found; returns them (empty if none). */
    public ItemStack take(Predicate<ItemStack> match, int n, boolean simulate) {
        ItemStack got = ItemStack.EMPTY;
        var cs = coreStore();
        if (cs != null) for (var k : cs.kinds()) {
            if (got.getCount() >= n) break;
            if (!match.test(k.key()) || (!got.isEmpty() && !ItemStack.isSameItemSameTags(got, k.key()))) continue;
            ItemStack out = cs.extract(k.key(), n - got.getCount(), simulate);
            if (out.isEmpty()) continue;
            if (got.isEmpty()) got = out.copy(); else got.grow(out.getCount());
        }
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
        var cs = coreStore(); if (cs != null) for (var k : cs.kinds()) if (match.test(k.key())) return core.getBlockPos().above();   // floats from the Core
        for (int k = 0; k < stores.size(); k++) { IItemHandler h = stores.get(k); for (int i = 0; i < h.getSlots(); i++) { ItemStack s = h.getStackInSlot(i); if (!s.isEmpty() && match.test(s)) return blocks.get(k); } }
        return null;
    }
    /** Puts a stack away, filling matching stacks first; returns what didn't fit. */
    public ItemStack put(ItemStack stack, boolean simulate) {
        var cs = coreStore(); if (cs != null) stack = cs.insert(stack, simulate);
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
        var cs = coreStore();
        if (cs != null) for (var k : cs.kinds()) out.add(k.key().copyWithCount((int) Math.min(Integer.MAX_VALUE, k.count())));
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
