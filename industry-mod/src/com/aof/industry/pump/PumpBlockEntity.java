package com.aof.industry.pump;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import com.aof.industry.machine.MachineBlockEntity;
import com.aof.industry.machine.Upgrade;
import com.aof.industry.pipe.FluidPipeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The Pump (owner, 29 and 30 Dec): a turning machine that draws liquid from the world into a tank or Fluid Pipe beside it. It finds
 * the first pool under or beside it, up to 8 blocks away. Water from a 2x2 pool never runs out; a lava source gives 2 buckets
 * and is then used up; any other liquid gives the bucket it is.
 */
public final class PumpBlockEntity extends MachineBlockEntity {
    private final FluidTank tank = new FluidTank(4000) { @Override protected void onContentsChanged() { setChanged(); } };
    private LazyOptional<IFluidHandler> handler = LazyOptional.of(() -> tank);
    private double progress; private int look; private BlockPos source; private Fluid what = Fluids.EMPTY; private boolean endless;
    /** Lava sources part used: buckets taken so far. */
    private final Map<BlockPos, Integer> used = new HashMap<>();

    public PumpBlockEntity(BlockPos p, BlockState s) { super(Registry.PUMP_BE.get(), p, s, 2); }
    public FluidTank tank() { return tank; }

    /** Looks for a pool: straight down first, then beside the pump. */
    private void search() {
        source = null; what = Fluids.EMPTY; endless = false; int reach = ServerConfig.PUMP_REACH.get();
        List<BlockPos> starts = new ArrayList<>();
        for (int y = 1; y <= reach; y++) {
            BlockPos p = worldPosition.below(y); starts.add(p);
            BlockState s = level.getBlockState(p);
            if (!s.getFluidState().isEmpty() || !s.isAir() && !(s.getBlock() instanceof com.aof.industry.pipe.FluidPipeBlock)) break;
        }
        for (Direction d : Direction.Plane.HORIZONTAL) { starts.add(worldPosition.relative(d)); starts.add(worldPosition.relative(d).below()); }
        for (BlockPos p : starts) {
            FluidState f = level.isLoaded(p) ? level.getFluidState(p) : Fluids.EMPTY.defaultFluidState();
            if (f.isEmpty() || !tank.isEmpty() && !still(f).isSame(tank.getFluid().getFluid())) continue;
            if (pool(p, still(f), reach)) return;
        }
    }
    private static Fluid still(FluidState f) { return f.getType() instanceof net.minecraft.world.level.material.FlowingFluid x ? x.getSource() : f.getType(); }
    /** Walks a pool from {@code p}; takes its farthest source, so the pool empties from its edge. */
    private boolean pool(BlockPos p, Fluid kind, int reach) {
        ArrayDeque<BlockPos> q = new ArrayDeque<>(); Set<BlockPos> seen = new HashSet<>(); Set<BlockPos> sources = new HashSet<>(); BlockPos last = null;
        q.add(p); seen.add(p);
        while (!q.isEmpty() && seen.size() < 2000) {
            BlockPos at = q.poll(); FluidState f = level.getFluidState(at);
            if (f.isEmpty() || !still(f).isSame(kind)) continue;
            if (f.isSource() && level.getBlockState(at).getBlock() instanceof BucketPickup) { last = at; sources.add(at); }
            for (Direction d : Direction.values()) {
                BlockPos n = at.relative(d);
                if (Math.abs(n.getX() - p.getX()) <= reach && Math.abs(n.getZ() - p.getZ()) <= reach && p.getY() - n.getY() <= reach && n.getY() <= p.getY() && level.isLoaded(n) && seen.add(n)) q.add(n);
            }
        }
        if (last == null) return false;
        source = last; what = kind;
        if (kind.defaultFluidState().is(FluidTags.WATER) && ServerConfig.PUMP_ENDLESS.get())
            for (BlockPos s : sources) if (sources.contains(s.east()) && sources.contains(s.south()) && sources.contains(s.east().south())) { endless = true; break; }
        return true;
    }
    private boolean lava() { return what.defaultFluidState().is(FluidTags.LAVA); }
    private double seconds() { return lava() ? ServerConfig.PUMP_LAVA_SECONDS.get() : ServerConfig.PUMP_WATER_SECONDS.get(); }

    @Override protected boolean hasInputs() { return source != null; }
    @Override protected boolean hasWork() {
        if (tank.getFluidAmount() > tank.getCapacity() - 1000) return false;
        if (--look <= 0) { look = source == null ? 40 : 100; search(); }
        return source != null && (tank.isEmpty() || tank.getFluid().getFluid().isSame(what));
    }
    /** At the plain turning speed a bucket of water takes a second, so a slower crank or wheel is a little slower. */
    @Override protected void work(double amount) {
        progress += amount;
        if (progress < 20 * seconds()) return;
        progress = 0;
        if (source == null || !still(level.getFluidState(source)).isSame(what) || !level.getFluidState(source).isSource()) { look = 0; return; }
        if (!endless) {
            int n = lava() ? used.merge(source, 1, Integer::sum) : 1;
            if (!lava() || n >= ServerConfig.PUMP_LAVA_BUCKETS.get()) {
                used.remove(source); BlockState s = level.getBlockState(source);
                if (((BucketPickup) s.getBlock()).pickupBlock(level, source, s).isEmpty()) { look = 0; return; }
                look = 0;
            }
        }
        tank.fill(new FluidStack(what, 1000), IFluidHandler.FluidAction.EXECUTE);
        madeItems(1);
        level.playSound(null, worldPosition, lava() ? net.minecraft.sounds.SoundEvents.BUCKET_FILL_LAVA : net.minecraft.sounds.SoundEvents.BUCKET_FILL, net.minecraft.sounds.SoundSource.BLOCKS, 0.25f, 0.8f);
    }
    @Override protected double unitsEach() { return source == null ? 0 : 20 * seconds(); }

    @Override public void serverTick() {
        super.serverTick();
        if (tank.isEmpty() || level.getGameTime() % 4 != 0) return;
        for (Direction d : Direction.values()) {
            if (tank.isEmpty() || !face(d).out()) continue;
            BlockPos at = worldPosition.relative(d); var be = level.getBlockEntity(at);
            if (be instanceof PumpBlockEntity || be == null) continue;
            if (be instanceof FluidPipeBlockEntity pipe) { tank.drain(pipe.send(tank.getFluid(), worldPosition, false), IFluidHandler.FluidAction.EXECUTE); continue; }
            be.getCapability(ForgeCapabilities.FLUID_HANDLER, d.getOpposite()).ifPresent(h -> tank.drain(h.fill(tank.getFluid().copy(), IFluidHandler.FluidAction.EXECUTE), IFluidHandler.FluidAction.EXECUTE));
        }
    }

    @Override public boolean acceptsHeat() { return false; }
    @Override public boolean goesWithInputs(ItemStack s) { return false; }
    @Override protected int fuelSlot() { return -1; }
    @Override protected int upgradeSlot(Upgrade u) { return u.ordinal(); }
    @Override protected int[] outputSlots() { return new int[0]; }
    @Override public int[] getSlotsForFace(Direction d) { return new int[0]; }
    @Override public boolean canPlaceItem(int i, ItemStack s) { return Upgrade.values()[i].is(s); }
    @Override public boolean canPlaceItemThroughFace(int i, ItemStack s, Direction d) { return false; }
    @Override public boolean canTakeItemThroughFace(int i, ItemStack s, Direction d) { return false; }
    @Override protected Component getDefaultName() { return getBlockState().getBlock().getName(); }
    @Override public <T> LazyOptional<T> getCapability(Capability<T> c, Direction side) { return c == ForgeCapabilities.FLUID_HANDLER && !remove ? handler.cast() : super.getCapability(c, side); }
    @Override public void invalidateCaps() { super.invalidateCaps(); handler.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); handler = LazyOptional.of(() -> tank); }
    @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); if (!tank.isEmpty()) t.put("Tank", tank.writeToNBT(new CompoundTag())); }
    @Override public void load(CompoundTag t) { super.load(t); tank.readFromNBT(t.getCompound("Tank")); }
    @Override public void clientTick() { motion.flywheel.tick(animState() == com.aof.industry.anim.AnimState.OPERATE, 4); }
}
