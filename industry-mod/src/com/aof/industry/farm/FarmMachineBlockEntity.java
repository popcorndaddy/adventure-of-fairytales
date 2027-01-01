package com.aof.industry.farm;

import com.aof.industry.machine.MachineBlock;
import com.aof.industry.machine.MachineBlockEntity;
import com.aof.industry.machine.Upgrade;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * What the Harvester, Tree Feller and Rancher share (the full pass, batch 7): turning machines that find a job in their area, take
 * their time over it, and keep what they gather in their own slots for a pipe, a Bin or a chest beside them. What doesn't fit
 * waits inside, and no new job starts until there's room for it.
 */
public abstract class FarmMachineBlockEntity extends MachineBlockEntity {
    protected final int ins, outs; private final int[] in, out;
    private final List<ItemStack> waiting = new ArrayList<>();
    private double progress; private int look; private boolean job;

    /** Slots: what it takes in, what it gathers, then Speed and Efficiency. */
    protected FarmMachineBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState s, int ins, int outs) {
        super(t, p, s, ins + outs + 2); this.ins = ins; this.outs = outs;
        in = java.util.stream.IntStream.range(0, ins).toArray(); out = java.util.stream.IntStream.range(ins, ins + outs).toArray();
    }
    /** Looks for the next job (every second or so while there's none); true when there is one. */
    protected abstract boolean find();
    /** Does the job found. */
    protected abstract void act();
    /** Seconds one job takes at the plain turning speed. */
    protected abstract double seconds();

    protected Direction front() { return getBlockState().getValue(MachineBlock.FACING); }
    /** A square {@code size} across whose near edge touches this machine's front, {@code down} to {@code up} blocks from its level. */
    protected Iterable<BlockPos> ahead(int size, int down, int up) {
        Direction f = front(), r = f.getClockWise(); BlockPos a = worldPosition.relative(f).relative(r, -(size / 2)), b = a.relative(f, size - 1).relative(r, size - 1);
        return BlockPos.betweenClosed(a.below(down), b.above(up));
    }
    protected void gather(List<ItemStack> got) { int n = 0; for (ItemStack s : got) if (!s.isEmpty()) { n += s.getCount(); stow(s.copy()); } madeItems(Math.max(1, n)); setChanged(); syncToClients(); }
    private void stow(ItemStack s) { if (!(s = fit(s)).isEmpty()) waiting.add(s); }
    private ItemStack fit(ItemStack s) {
        for (int pass = 0; pass < 2; pass++) for (int i : out) {
            ItemStack o = items.get(i); if (s.isEmpty()) return s;
            if (pass == 0 && ItemStack.isSameItemSameTags(o, s)) { int n = Math.min(s.getCount(), o.getMaxStackSize() - o.getCount()); if (n > 0) { o.grow(n); s.shrink(n); } }
            else if (pass == 1 && o.isEmpty()) { items.set(i, s); return ItemStack.EMPTY; }
        }
        return s;
    }
    @Override protected boolean hasWork() {
        if (!waiting.isEmpty()) { List<ItemStack> w = new ArrayList<>(waiting); waiting.clear(); for (ItemStack s : w) stow(s); if (!waiting.isEmpty()) return false; }
        if (--look <= 0) { job = find(); look = job ? 40 : 20; if (!job) progress = 0; }
        return job;
    }
    @Override protected void work(double amount) {
        progress += amount; if (progress < 20 * seconds()) return;
        progress = 0; if (find()) act(); look = 0;
    }
    public double progress() { return progress / (20 * seconds()); }
    @Override protected double unitsEach() { return 20 * seconds(); }
    @Override protected boolean hasInputs() { return job; }
    @Override protected boolean pushesOutputs() { return true; }
    @Override public boolean acceptsHeat() { return false; }
    @Override public boolean goesWithInputs(ItemStack s) { for (int i : in) if (canPlaceItem(i, s)) return true; return false; }
    @Override protected int fuelSlot() { return -1; }
    @Override protected int upgradeSlot(Upgrade u) { return ins + outs + u.ordinal(); }
    @Override protected int[] outputSlots() { return out; }
    @Override public int[] getSlotsForFace(Direction d) { return d == Direction.DOWN || ins == 0 ? out : d == Direction.UP ? in : java.util.stream.IntStream.range(0, ins + outs).toArray(); }
    /** What may go in slot {@code i} of those it takes things in by. */
    protected boolean takes(int i, ItemStack s) { return false; }
    @Override public boolean canPlaceItem(int i, ItemStack s) { int u = i - ins - outs; return u >= 0 ? u < Upgrade.values().length && Upgrade.values()[u].is(s) : i < ins && takes(i, s); }
    @Override public boolean canPlaceItemThroughFace(int i, ItemStack s, Direction d) { return i < ins && canPlaceItem(i, s); }
    @Override public boolean canTakeItemThroughFace(int i, ItemStack s, Direction d) { return i >= ins && i < ins + outs; }
    @Override protected Component getDefaultName() { return getBlockState().getBlock().getName(); }
    /** Broken: what was waiting inside drops too. */
    public void dropWaiting() { for (ItemStack s : waiting) net.minecraft.world.level.block.Block.popResource(level, worldPosition, s); waiting.clear(); }
    @Override public void dropSigils() { super.dropSigils(); if (level != null && !level.isClientSide) dropWaiting(); }

    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t); if (progress > 0) t.putDouble("Progress", progress);
        if (!waiting.isEmpty()) { ListTag l = new ListTag(); for (ItemStack s : waiting) l.add(s.save(new CompoundTag())); t.put("Waiting", l); }
    }
    @Override public void load(CompoundTag t) { super.load(t); progress = t.getDouble("Progress"); waiting.clear(); for (var x : t.getList("Waiting", 10)) waiting.add(ItemStack.of((CompoundTag) x)); }
    /** Client: how fast its moving part turns when it's at work, in degrees a tick. */
    protected double spin() { return 9; }
    @Override public void clientTick() { motion.flywheel.tick(animState() == com.aof.industry.anim.AnimState.OPERATE, spin()); }
}
