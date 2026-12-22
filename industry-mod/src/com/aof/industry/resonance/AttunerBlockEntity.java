package com.aof.industry.resonance;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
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
import org.joml.Vector3f;

import javax.annotation.Nullable;

/**
 * The Resonance Attuner: pour Raw Resonance in (bucket or any pipe) or drop shards in (100 mB each), and it turns it into
 * Resonance, 10 for each mB, 200 a second, with no fuel. What it makes drifts through the air as a ribbon of light to the nearest
 * Cell stack with room within 12 blocks. A Phial fills from it directly too.
 */
public class AttunerBlockEntity extends BlockEntity {
    private static final DustParticleOptions LIGHT = new DustParticleOptions(new Vector3f(0.62f, 0.9f, 0.95f), 0.7f),
            DEEP = new DustParticleOptions(new Vector3f(0.42f, 0.5f, 0.84f), 0.6f);
    public static final long BUFFER = 2000;

    final FluidTank tank = new FluidTank(4000, f -> f.getFluid() == RawResonance.STILL_FLUID.get()) {
        @Override protected void onContentsChanged() { setChanged(); }
    };
    private long buffer;
    private double owed;
    private boolean attuning, sending;
    @Nullable private BlockPos target;
    private int look;

    public AttunerBlockEntity(BlockPos p, BlockState s) { super(Registry.RESONANCE_ATTUNER_BE.get(), p, s); }

    public long buffer() { return buffer; }
    public FluidTank tank() { return tank; }

    /** Takes Resonance for a Phial. */
    public long take(long amount, boolean simulate) {
        long t = Math.min(amount, buffer);
        if (!simulate && t > 0) { buffer -= t; setChanged(); }
        return t;
    }

    /** A shard dropped in melts to 100 mB, if there's room. */
    public boolean addShard() {
        int mb = ServerConfig.SHARD_MB.get();
        if (tank.getSpace() < mb) return false;
        tank.fill(new FluidStack(RawResonance.STILL_FLUID.get(), mb), IFluidHandler.FluidAction.EXECUTE);
        return true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState s, AttunerBlockEntity a) { a.work(); }

    private void work() {
        int rate = ServerConfig.ATTUNE_RATE.get(), perMb = ServerConfig.RESONANCE_PER_MB.get();
        boolean nowAttuning = false;
        double need = (double) rate / perMb;                                   // mB this tick
        if (buffer + rate <= BUFFER && tank.getFluidAmount() >= Math.ceil(owed + need - 1e-9)) {
            owed += need;
            int whole = (int) (owed + 1e-9);
            if (whole > 0) { owed -= whole; tank.drain(whole, IFluidHandler.FluidAction.EXECUTE); }
            buffer += rate; nowAttuning = true; setChanged();
        }
        boolean nowSending = false;
        if (buffer > 0) {
            if (--look <= 0 || target == null || !(level.getBlockEntity(target) instanceof CellBlockEntity)) {
                look = 20;
                CellBlockEntity c = CellBlockEntity.nearestWithRoom(level, worldPosition, ServerConfig.STREAM_REACH.get());
                BlockPos t = c == null ? null : c.getBlockPos();
                if (!java.util.Objects.equals(t, target)) { target = t; sync(); }
            }
            if (target != null && level.getBlockEntity(target) instanceof CellBlockEntity c) {
                long moved = c.insert(Math.min(buffer, rate * 2L), false);
                if (moved > 0) { buffer -= moved; nowSending = true; setChanged(); }
            }
        }
        if (nowAttuning != attuning || nowSending != sending) { attuning = nowAttuning; sending = nowSending; sync(); }
    }

    /** The liquid swirling up in the dome while it attunes, and the ribbon of light while it sends. */
    public static void clientTick(Level level, BlockPos pos, BlockState s, AttunerBlockEntity a) {
        var r = level.random;
        long t = level.getGameTime();
        if (a.attuning && r.nextInt(2) == 0) {
            double ang = t * 0.35 + r.nextDouble(), rad = 0.22 + r.nextDouble() * 0.06, y = 0.38 + (t % 20) / 20.0 * 0.35;
            level.addParticle(DEEP, pos.getX() + 0.5 + Math.cos(ang) * rad, pos.getY() + y, pos.getZ() + 0.5 + Math.sin(ang) * rad, 0, 0.01, 0);
        }
        if (a.sending && a.target != null) {
            double[] from = {pos.getX() + 0.5, pos.getY() + 0.95, pos.getZ() + 0.5}, to = {a.target.getX() + 0.5, a.target.getY() + 0.85, a.target.getZ() + 0.5};
            for (int k = 0; k < 4; k++) {                                   // four motes spaced along the arc, moving along it over time
                double u = ((t % 40) / 40.0 + k / 4.0) % 1.0;
                double[] p = ResonanceFlow.stream(from, to, u);
                level.addParticle(k % 2 == 0 ? LIGHT : DEEP, p[0] + (r.nextDouble() - .5) * .06, p[1] + (r.nextDouble() - .5) * .06, p[2] + (r.nextDouble() - .5) * .06, 0, 0, 0);
            }
        }
    }

    public Component status() {
        return Component.translatable("block.aof_industry.resonance_attuner.status", tank.getFluidAmount(), tank.getCapacity(), buffer,
                Component.translatable(target == null ? "block.aof_industry.resonance_attuner.no_cell" : "block.aof_industry.resonance_attuner.to_cell"));
    }

    // ---- Raw Resonance and shards in
    private final IFluidHandler fillOnly = new IFluidHandler() {
        @Override public int getTanks() { return 1; }
        @Override public FluidStack getFluidInTank(int t) { return tank.getFluid(); }
        @Override public int getTankCapacity(int t) { return tank.getCapacity(); }
        @Override public boolean isFluidValid(int t, FluidStack s) { return tank.isFluidValid(s); }
        @Override public int fill(FluidStack s, FluidAction a) { return tank.fill(s, a); }
        @Override public FluidStack drain(FluidStack s, FluidAction a) { return FluidStack.EMPTY; }
        @Override public FluidStack drain(int n, FluidAction a) { return FluidStack.EMPTY; }
    };
    private final IItemHandler shardsIn = new IItemHandler() {
        @Override public int getSlots() { return 1; }
        @Override public ItemStack getStackInSlot(int s) { return ItemStack.EMPTY; }
        @Override public ItemStack insertItem(int slot, ItemStack s, boolean sim) {
            if (!s.is(Registry.RESONANCE_SHARD.get())) return s;
            int room = tank.getSpace() / ServerConfig.SHARD_MB.get(), n = Math.min(room, s.getCount());
            if (n <= 0) return s;
            if (!sim) for (int i = 0; i < n; i++) addShard();
            return s.copyWithCount(s.getCount() - n);
        }
        @Override public ItemStack extractItem(int slot, int n, boolean sim) { return ItemStack.EMPTY; }
        @Override public int getSlotLimit(int s) { return 64; }
        @Override public boolean isItemValid(int slot, ItemStack s) { return s.is(Registry.RESONANCE_SHARD.get()); }
    };
    private LazyOptional<IFluidHandler> fluids = LazyOptional.of(() -> fillOnly);
    private LazyOptional<IItemHandler> items = LazyOptional.of(() -> shardsIn);
    @Override public <T> LazyOptional<T> getCapability(Capability<T> c, @Nullable Direction side) {
        if (c == ForgeCapabilities.FLUID_HANDLER) return fluids.cast();
        if (c == ForgeCapabilities.ITEM_HANDLER) return items.cast();
        return super.getCapability(c, side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); fluids.invalidate(); items.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); fluids = LazyOptional.of(() -> fillOnly); items = LazyOptional.of(() -> shardsIn); }

    private void sync() { setChanged(); if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); }
    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t);
        t.put("Tank", tank.writeToNBT(new CompoundTag())); t.putLong("Buffer", buffer);
        t.putBoolean("Attuning", attuning); t.putBoolean("Sending", sending);
        if (target != null) t.put("Target", NbtUtils.writeBlockPos(target));
    }
    @Override public void load(CompoundTag t) {
        super.load(t);
        tank.readFromNBT(t.getCompound("Tank")); buffer = t.getLong("Buffer");
        attuning = t.getBoolean("Attuning"); sending = t.getBoolean("Sending");
        target = t.contains("Target") ? NbtUtils.readBlockPos(t.getCompound("Target")) : null;
    }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
