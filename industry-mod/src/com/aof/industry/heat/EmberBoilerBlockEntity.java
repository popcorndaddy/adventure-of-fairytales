package com.aof.industry.heat;

import com.aof.industry.Registry;
import com.aof.industry.machine.MachineBlock;
import com.aof.industry.machine.MachineBlockEntity;
import com.aof.industry.machine.Upgrade;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The Ember Boiler (redesign v2 §3, Ch 4). Burns fuel and heats our machines touching it, and machines touching the
 * Brass Heat Pipes joined to it (up to 16 pipes away, 6 machines). It burns only while a heated machine has work, and
 * 20% less than those machines would burn on their own (heat/HeatNet). Heated machines don't light their own fuel.
 * Slot 0 = fuel, slot 1 = Efficiency upgrades.
 */
public final class EmberBoilerBlockEntity extends MachineBlockEntity {
    public static final int FUEL = 0, UPG = 1, SIZE = 2;

    /** A machine or a pipe, here or through a Void Link in any dimension. */
    private record Spot(Level level, BlockPos pos) { net.minecraft.world.level.block.entity.BlockEntity machine() { return level.isLoaded(pos) && level.getBlockEntity(pos) instanceof MachineBlockEntity m ? m : null; } }
    private final List<Spot> machines = new ArrayList<>();
    private Set<Spot> pipes = new HashSet<>(), hotPipes = new HashSet<>();
    private int rescan, heating;
    private double using;
    /** When each machine last had work, and how long it's kept warm afterwards. */
    private final java.util.Map<Spot, Long> lastWork = new java.util.HashMap<>();
    private static final int COOL_TICKS = 40;


    public EmberBoilerBlockEntity(BlockPos pos, BlockState state) { super(Registry.EMBER_BOILER_BE.get(), pos, state, SIZE); }

    // ---- turning (owner, 29 Dec: the two fuel burners are one): a Flywheel on its back turns machines while the fire burns ----
    private int spinTicks;
    /** The piece burning now is a Blazing Charge: its heat reaches further. */
    private boolean blazing;
    @Override protected void saveAdditional(net.minecraft.nbt.CompoundTag t) { super.saveAdditional(t); if (blazing) t.putBoolean("Blazing", true); }
    @Override public void load(net.minecraft.nbt.CompoundTag t) { super.load(t); blazing = t.getBoolean("Blazing"); }
    public boolean takesFlywheel(Direction face) { return face == getBlockState().getValue(MachineBlock.FACING).getOpposite(); }
    /** A Flywheel wants turning for {@code ticks} ticks. Returns whether there's fuel for it. */
    public boolean spin(int ticks) {
        if (burnLeft <= 0 && burnTime(items.get(FUEL)) <= 0 && !kindle()) return false;
        spinTicks = Math.max(spinTicks, ticks); return true;
    }
    public boolean spinning() { return spinTicks > 0; }
    @Override public boolean acceptsHeat() { return false; }
    @Override protected boolean coreRuns() { return false; }   // it makes heat; the Core runs the machines themselves
    @Override public boolean acceptsRotation() { return false; }
    @Override protected int fuelSlot() { return FUEL; }
    @Override public boolean hasScreen() { return true; }
    /** How many machines it heats now (for the screen). */
    public int heatedCount() { return heating; }
    @Override protected int upgradeSlot(Upgrade u) { return u == Upgrade.EFFICIENCY ? UPG : -1; }
    @Override protected int[] outputSlots() { return new int[0]; }
    @Override protected boolean hasWork() { return heating > 0 || spinning(); }
    @Override protected void work(double amount) {}
    @Override protected boolean hasInputs() { return !machines.isEmpty(); }

    /** What it burns for all its machines together, and their items between them. */
    @Override public com.aof.industry.power.PowerReading power() {
        double perTick = 0, cost = HeatNet.SHARED * Upgrade.fuelRate(0, upgrades(Upgrade.EFFICIENCY)), spent = 0; boolean waiting = false;
        for (Spot p : machines) if (p.machine() instanceof MachineBlockEntity m) {
            double t = m.ticksEach(1);
            if (t > 0) { waiting = true; perTick += 1 / t; spent += Upgrade.fuelRate(m.upgrades(Upgrade.SPEED), m.upgrades(Upgrade.EFFICIENCY)) * cost; }
        }
        var s = heating > 0 || spinning() ? com.aof.industry.power.PowerReading.State.BURNING : waiting && fuelLeft() <= 0 ? com.aof.industry.power.PowerReading.State.EMPTY : com.aof.industry.power.PowerReading.State.IDLE;
        return new com.aof.industry.power.PowerReading(fuelLeft(), fuelFull(), using * 20, perTick <= 0 ? 0 : spent / perTick, s);
    }

    /** Which machines it heats (refreshed every second): along its pipes, and along those a Void Link on one of them leads to. */
    private void scan() {
        machines.clear(); Set<Spot> found = new HashSet<>();
        scan(level, worldPosition, found, true);
        lastWork.keySet().retainAll(machines); pipes = found;
    }
    private void scan(Level level, BlockPos from, Set<Spot> hot, boolean links) {
        HeatNet.World w = new HeatNet.World() {
            public boolean pipe(long p) { BlockPos b = BlockPos.of(p); return level.isLoaded(b) && level.getBlockState(b).getBlock() instanceof HeatPipeBlock; }
            public boolean machine(long p) {
                BlockPos b = BlockPos.of(p);
                return level.isLoaded(b) && level.getBlockEntity(b) instanceof MachineBlockEntity m && m.acceptsHeat();
            }
            public long[] around(long p) {
                BlockPos b = BlockPos.of(p); long[] out = new long[6];
                for (Direction d : Direction.values()) out[d.ordinal()] = b.relative(d).asLong();
                return out;
            }
        };
        int most = com.aof.industry.ServerConfig.FORGE_MACHINES.get() - machines.size(); if (most <= 0) return;
        HeatNet.Found f = HeatNet.find(from.asLong(), w, blazing ? com.aof.industry.ServerConfig.HEAT_REACH_BLAZING.get() : com.aof.industry.ServerConfig.HEAT_REACH.get(), most);
        for (long m : f.machines()) { Spot x = new Spot(level, BlockPos.of(m)); if (!machines.contains(x)) machines.add(x); }
        List<BlockPos> ends = new ArrayList<>(); ends.add(from);
        for (long p : f.pipes()) { ends.add(BlockPos.of(p)); hot.add(new Spot(level, BlockPos.of(p))); }
        if (!links) { if (level.getBlockState(from).getBlock() instanceof HeatPipeBlock) hot.add(new Spot(level, from)); return; }
        for (BlockPos p : ends) for (var link : com.aof.industry.voidlink.VoidLinkBlockEntity.on(level, p)) {
            var o = link.other(); if (o == null) continue;
            BlockPos at = o.host(); Level far = o.getLevel(); if (!far.isLoaded(at)) continue;
            if (far.getBlockEntity(at) instanceof MachineBlockEntity m) { Spot x = new Spot(far, at); if (m.acceptsHeat() && machines.size() < com.aof.industry.ServerConfig.FORGE_MACHINES.get() && !machines.contains(x)) machines.add(x); }
            else if (far.getBlockState(at).getBlock() instanceof HeatPipeBlock) scan(far, at, hot, false);
        }
    }

    @Override
    public void serverTick() {
        if (--rescan <= 0) {
            rescan = 20; scan();
            boolean fuelled = burnLeft > 0 || burnTime(items.get(FUEL)) > 0;
            if (fuelled) for (Spot p : machines) if (p.machine() instanceof MachineBlockEntity m) m.linked(25);
        }
        List<MachineBlockEntity> want = new ArrayList<>();
        List<Double> demand = new ArrayList<>();
        long now = level.getGameTime();
        double total = 0;
        for (Spot p : machines) {
            if (p.machine() instanceof MachineBlockEntity m) {
                double d = m.takeHeatDemand();
                if (d > 0) { lastWork.put(p, now); total += d; }
                // a machine stays warm for a moment after its last job, so pipes don't flicker between two crafts
                if (now - lastWork.getOrDefault(p, now - COOL_TICKS) < COOL_TICKS) { want.add(m); demand.add(d); }
            }
        }
        sigilTick();
        boolean wasLit = getBlockState().getValue(MachineBlock.LIT);
        heating = 0; using = 0;
        boolean spin = spinTicks > 0; if (spin) spinTicks--;
        if (!want.isEmpty() || spin) {
            if (burnLeft <= 0 && (total > 0 || spin) && !kindle()) {           // a Kindling sigil runs the whole network on Resonance
                ItemStack fuel = items.get(FUEL);
                int t = burnTime(fuel);
                if (t > 0) {
                    blazing = fuel.is(Registry.BLAZING_CHARGE.get());
                    burnLeft = burnTotal = t;
                    if (fuel.hasCraftingRemainingItem() && fuel.getCount() == 1) items.set(FUEL, fuel.getCraftingRemainingItem());
                    else fuel.shrink(1);
                }
            }
            if (burnLeft > 0) {
                using = (HeatNet.cost(demand) + (spin ? 1 : 0)) * Upgrade.fuelRate(0, upgrades(Upgrade.EFFICIENCY));
                burnLeft = Math.max(0, burnLeft - using);
                for (MachineBlockEntity m : want) m.heat(3);
                heating = want.size();
            }
        }
        boolean lit = using > 0 || heating > 0;
        if (lit != wasLit) level.setBlock(worldPosition, getBlockState().setValue(MachineBlock.LIT, lit), 3);
        glowPipes(heating > 0 ? pipes : Set.of());
        setChanged();
    }

    /** Pipes carrying heat glow; the rest go dark. Only changed pipes are touched. */
    private void glowPipes(Set<Spot> now) {
        for (Spot p : hotPipes) if (!now.contains(p) && p.level().isLoaded(p.pos())) HeatPipeBlock.setHot(p.level(), p.pos(), false);
        for (Spot p : now) if (!hotPipes.contains(p) && p.level().isLoaded(p.pos())) HeatPipeBlock.setHot(p.level(), p.pos(), true);
        hotPipes = new HashSet<>(now);
    }

    @Override public void setRemoved() { if (level != null && !level.isClientSide) glowPipes(Set.of()); super.setRemoved(); }

    @Override public int[] getSlotsForFace(Direction d) { return new int[]{FUEL}; }
    @Override public boolean canPlaceItem(int i, ItemStack s) { return i == FUEL ? burnTime(s) > 0 : i == UPG && Upgrade.EFFICIENCY.is(s); }
    @Override public boolean canPlaceItemThroughFace(int i, ItemStack s, Direction d) { return i == FUEL && burnTime(s) > 0; }
    @Override public boolean canTakeItemThroughFace(int i, ItemStack s, Direction d) { return i == FUEL && burnTime(s) <= 0; }
    @Override protected Component getDefaultName() { return getBlockState().getBlock().getName(); }
}
