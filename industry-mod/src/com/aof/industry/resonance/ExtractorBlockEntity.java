package com.aof.industry.resonance;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import com.aof.industry.machine.MachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;

/**
 * The Resonance Extractor: set against a Singing Stone with its tap and given any furnace fuel, it
 * draws Raw Resonance out of the pocket for good: 1 mB a second for each Singing Stone within 6 blocks, up to 12. One works per
 * pocket: if another Extractor within 12 blocks was there first, this one waits. It keeps its tank (8 buckets) when broken.
 */
public class ExtractorBlockEntity extends BlockEntity implements com.aof.industry.power.PowerReading.Source {
    public enum State { WORKING, NO_STONE, NO_FUEL, FULL, ANOTHER;
        public String key() { return "block.aof_industry.resonance_extractor." + name().toLowerCase(java.util.Locale.ROOT); } }

    final FluidTank tank = new FluidTank(8000, f -> f.getFluid() == RawResonance.STILL_FLUID.get()) {
        @Override protected void onContentsChanged() { setChanged(); }
    };
    final ItemStackHandler fuel = new ItemStackHandler(1) {
        @Override public boolean isItemValid(int slot, ItemStack s) { return MachineBlockEntity.burnTime(s) > 0; }
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };
    private int burnLeft, burnTotal, stones, recount;
    private double owed;   // part of a mB drawn but not yet in the tank
    private State state = State.NO_STONE;

    public ExtractorBlockEntity(BlockPos p, BlockState s) { super(Registry.RESONANCE_EXTRACTOR_BE.get(), p, s); }

    public State state() { return state; }
    public int stones() { return stones; }
    public FluidTank tank() { return tank; }

    public static void serverTick(Level level, BlockPos pos, BlockState s, ExtractorBlockEntity e) { e.work(); }
    public static void clientTick(Level level, BlockPos pos, BlockState s, ExtractorBlockEntity e) {
        if (!s.getValue(ExtractorBlock.LIT) || level.random.nextInt(6) != 0) return;
        double[] flue = ExtractorBlock.turn(3.5, 11.5, s.getValue(ExtractorBlock.FACING));   // a thread of smoke from the flue
        level.addParticle(ParticleTypes.SMOKE, pos.getX() + flue[0] / 16, pos.getY() + 1.05, pos.getZ() + flue[1] / 16, 0, 0.02, 0);
    }

    private void work() {
        if (--recount <= 0) { recount = 100; count(); }
        double per = ResonanceFlow.extractPerTick(stones, ServerConfig.EXTRACTOR_PER_STONE.get(), ServerConfig.EXTRACTOR_MAX_STONES.get());
        State now;
        if (stones <= 0) now = State.NO_STONE;
        else if (blockedByAnother) now = State.ANOTHER;
        else if (tank.getSpace() <= 0) now = State.FULL;
        else if (burnLeft <= 0 && !light()) now = State.NO_FUEL;
        else now = State.WORKING;
        if (now == State.WORKING) {
            burnLeft--;
            owed += per;
            int whole = (int) owed;
            if (whole > 0) { owed -= whole; tank.fill(new FluidStack(RawResonance.STILL_FLUID.get(), whole), IFluidHandler.FluidAction.EXECUTE); }
        }
        if (now != state) { state = now; sync(); }
        boolean lit = now == State.WORKING;
        if (getBlockState().getValue(ExtractorBlock.LIT) != lit) level.setBlock(worldPosition, getBlockState().setValue(ExtractorBlock.LIT, lit), 3);
    }

    /** Burns the next piece of fuel; false when there's none. */
    private boolean light() {
        ItemStack s = fuel.getStackInSlot(0);
        int t = MachineBlockEntity.burnTime(s);
        if (t <= 0) return false;
        burnLeft = burnTotal = t;
        ItemStack rest = s.getCraftingRemainingItem();
        s.shrink(1);
        if (s.isEmpty() && !rest.isEmpty()) fuel.setStackInSlot(0, rest);
        setChanged();
        return true;
    }

    private boolean blockedByAnother;

    /** The pocket: Singing Stones within 6 blocks, and only if the tap is in one. Another Extractor within 12 that came first
     *  (the lower position, so both agree) takes the pocket. */
    private void count() {
        Direction back = getBlockState().getValue(ExtractorBlock.FACING).getOpposite();
        int n = 0;
        if (level.getBlockState(worldPosition.relative(back)).is(Registry.SINGING_STONE.get()))
            for (BlockPos p : BlockPos.betweenClosed(worldPosition.offset(-6, -6, -6), worldPosition.offset(6, 6, 6)))
                if (level.getBlockState(p).is(Registry.SINGING_STONE.get())) n++;
        stones = n;
        blockedByAnother = false;
        for (int cx = (worldPosition.getX() >> 4) - 1; cx <= (worldPosition.getX() >> 4) + 1; cx++)
            for (int cz = (worldPosition.getZ() >> 4) - 1; cz <= (worldPosition.getZ() >> 4) + 1; cz++) {
                var chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (BlockEntity be : chunk.getBlockEntities().values())
                    if (be instanceof ExtractorBlockEntity o && o != this && o.stones > 0 && be.getBlockPos().closerThan(worldPosition, 12)
                            && be.getBlockPos().asLong() < worldPosition.asLong()) blockedByAnother = true;
            }
    }

    public Component status() {
        return Component.translatable(state.key(), stones, tank.getFluidAmount(), tank.getCapacity());
    }

    @Override public com.aof.industry.power.PowerReading power() {
        var st = state == State.WORKING ? com.aof.industry.power.PowerReading.State.BURNING
                : state == State.NO_FUEL ? com.aof.industry.power.PowerReading.State.EMPTY : com.aof.industry.power.PowerReading.State.IDLE;
        double left = burnLeft + (double) MachineBlockEntity.burnTime(fuel.getStackInSlot(0)) * fuel.getStackInSlot(0).getCount();
        return new com.aof.industry.power.PowerReading(left, 0, state == State.WORKING ? 20 : 0, 0, st);
    }

    // ---- items in (fuel), Raw Resonance out
    private final IFluidHandler drainOnly = new IFluidHandler() {
        @Override public int getTanks() { return 1; }
        @Override public FluidStack getFluidInTank(int t) { return tank.getFluid(); }
        @Override public int getTankCapacity(int t) { return tank.getCapacity(); }
        @Override public boolean isFluidValid(int t, FluidStack s) { return false; }
        @Override public int fill(FluidStack s, FluidAction a) { return 0; }
        @Override public FluidStack drain(FluidStack s, FluidAction a) { return tank.drain(s, a); }
        @Override public FluidStack drain(int n, FluidAction a) { return tank.drain(n, a); }
    };
    private LazyOptional<IFluidHandler> fluids = LazyOptional.of(() -> drainOnly);
    private LazyOptional<IItemHandler> items = LazyOptional.of(() -> fuel);
    @Override public <T> LazyOptional<T> getCapability(Capability<T> c, @Nullable Direction side) {
        if (c == ForgeCapabilities.FLUID_HANDLER) return fluids.cast();
        if (c == ForgeCapabilities.ITEM_HANDLER) return items.cast();
        return super.getCapability(c, side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); fluids.invalidate(); items.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); fluids = LazyOptional.of(() -> drainOnly); items = LazyOptional.of(() -> fuel); }

    private void sync() { setChanged(); if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); }
    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t);
        t.put("Tank", tank.writeToNBT(new CompoundTag())); t.put("Fuel", fuel.serializeNBT());
        t.putInt("Burn", burnLeft); t.putInt("BurnTotal", burnTotal); t.putString("State", state.name());
    }
    @Override public void load(CompoundTag t) {
        super.load(t);
        tank.readFromNBT(t.getCompound("Tank")); if (t.contains("Fuel")) fuel.deserializeNBT(t.getCompound("Fuel"));
        burnLeft = t.getInt("Burn"); burnTotal = t.getInt("BurnTotal");
        try { state = State.valueOf(t.getString("State")); } catch (IllegalArgumentException ex) { state = State.NO_STONE; }
    }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
