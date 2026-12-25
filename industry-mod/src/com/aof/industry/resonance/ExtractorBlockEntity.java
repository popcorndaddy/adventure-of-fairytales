package com.aof.industry.resonance;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The Resonance Extractor at work. Every crystal within reach (6 blocks) still holding energy is drawn at the same pace, up to 8 at
 * once, nearest first. A crystal dims when half of it is gone and goes dark when it's empty. A dark crystal on a plain Block of
 * Resonance stays dark for good; one on a Budding Resonance breaks away, and the budding block slowly grows a new one, so a geode's
 * budding blocks never run out (walkthrough, 23 Dec). The tank holds 8 buckets and stays with the block when it's broken.
 */
public class ExtractorBlockEntity extends BlockEntity {
    public enum State { DRAWING, NO_CRYSTALS, FULL;
        public String key() { return "block.aof_industry.resonance_extractor." + name().toLowerCase(java.util.Locale.ROOT); } }
    private static final DustParticleOptions THREAD = new DustParticleOptions(new Vector3f(0.66f, 0.52f, 0.92f), 0.6f);

    final FluidTank tank = new FluidTank(8000, f -> f.getFluid() == RawResonance.STILL_FLUID.get()) {
        @Override protected void onContentsChanged() { setChanged(); }
    };
    private final Map<BlockPos, Double> drawn = new HashMap<>();   // mB taken so far from each crystal being drawn
    private final List<BlockPos> targets = new ArrayList<>();      // the crystals being drawn now (sent to clients for the threads)
    private double owed;                                           // part of a mB drawn but not yet in the tank
    private int look;
    private State state = State.NO_CRYSTALS;

    public ExtractorBlockEntity(BlockPos p, BlockState s) { super(Registry.RESONANCE_EXTRACTOR_BE.get(), p, s); }

    public State state() { return state; }
    public int drawing() { return targets.size(); }
    public List<BlockPos> targets() { return targets; }
    @Override public net.minecraft.world.phys.AABB getRenderBoundingBox() { return new net.minecraft.world.phys.AABB(worldPosition).inflate(13); }               // the most reach the config allows, plus one
    public FluidTank tank() { return tank; }

    public static void serverTick(Level level, BlockPos pos, BlockState s, ExtractorBlockEntity e) { e.work(); }

    private void work() {
        if (--look <= 0) { look = 40; find(); }
        State now = tank.getSpace() <= 0 ? State.FULL : targets.isEmpty() ? State.NO_CRYSTALS : State.DRAWING;
        if (now == State.DRAWING) {
            double per = ServerConfig.EXTRACTOR_DRAW.get();
            boolean changed = false;
            for (var it = targets.iterator(); it.hasNext(); ) {
                BlockPos p = it.next();
                BlockState c = level.getBlockState(p);
                if (!(c.getBlock() instanceof ResonanceCrystalBlock.Drainable d) || c.getValue(ResonanceCrystalBlock.Drainable.DRAIN) == ResonanceCrystalBlock.Drainable.EMPTY) {
                    it.remove(); drawn.remove(p); changed = true; continue;
                }
                double holds = d.holds(), was = drawn.getOrDefault(p, ResonanceFlow.startingDrawn(c.getValue(ResonanceCrystalBlock.Drainable.DRAIN), holds));
                double take = Math.min(per, holds - was);
                drawn.put(p, was + take);
                owed += take;
                int step = ResonanceFlow.drainStep(was + take, holds);
                if (step != c.getValue(ResonanceCrystalBlock.Drainable.DRAIN)) {
                    level.setBlockAndUpdate(p, c.setValue(ResonanceCrystalBlock.Drainable.DRAIN, step));
                    level.playSound(null, p, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.BLOCKS, step == ResonanceCrystalBlock.Drainable.EMPTY ? 0.7f : 0.25f, step == ResonanceCrystalBlock.Drainable.EMPTY ? 0.6f : 1.0f + step * 0.05f);
                    if (step == ResonanceCrystalBlock.Drainable.EMPTY) { BuddingResonanceBlock.exhaust(level, p, c); it.remove(); drawn.remove(p); changed = true; }
                }
            }
            int whole = (int) (owed + 1e-9);
            if (whole > 0) { owed -= tank.fill(new FluidStack(RawResonance.STILL_FLUID.get(), whole), IFluidHandler.FluidAction.EXECUTE); }
            if (changed) sync();
        }
        if (now != state) { state = now; sync(); }
        BlockState b = getBlockState();
        int lv = ResonanceFlow.bellyLevel(tank.getFluidAmount(), tank.getCapacity());
        boolean on = now == State.DRAWING;
        if (b.getValue(ExtractorBlock.LEVEL) != lv || b.getValue(ExtractorBlock.DRAWING) != on)
            level.setBlock(worldPosition, b.setValue(ExtractorBlock.LEVEL, lv).setValue(ExtractorBlock.DRAWING, on), 3);
    }

    /** The crystals within reach still holding energy, nearest first, as many as it draws at once. */
    private void find() {
        int r = ServerConfig.EXTRACTOR_REACH.get(), most = ServerConfig.EXTRACTOR_MOST.get();
        List<BlockPos> found = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(worldPosition.offset(-r, -r, -r), worldPosition.offset(r, r, r))) {
            BlockState c = level.getBlockState(p);
            if (c.getBlock() instanceof ResonanceCrystalBlock.Drainable && c.getValue(ResonanceCrystalBlock.Drainable.DRAIN) < ResonanceCrystalBlock.Drainable.EMPTY
                    && p.closerThan(worldPosition, r + 0.5)) found.add(p.immutable());
        }
        found.sort(Comparator.comparingDouble(p -> p.distSqr(worldPosition)));
        List<BlockPos> now = found.subList(0, Math.min(most, found.size()));
        if (!now.equals(targets)) {
            drawn.keySet().retainAll(now);
            targets.clear(); targets.addAll(now);
            sync();
        }
    }

    /** Threads of light from each crystal being drawn to the fork, and now and then the fork rings. */
    public static void clientTick(Level level, BlockPos pos, BlockState s, ExtractorBlockEntity e) {
        if (!s.getValue(ExtractorBlock.DRAWING) || e.targets.isEmpty()) return;
        var r = level.random;
        long t = level.getGameTime();
        double[] fork = {pos.getX() + 0.5, pos.getY() + 1.45, pos.getZ() + 0.5};
        for (int i = 0; i < e.targets.size(); i++) {
            if (r.nextInt(3) != 0) continue;
            BlockPos c = e.targets.get(i);
            double[] from = {c.getX() + 0.5, c.getY() + 0.5, c.getZ() + 0.5};
            double u = ((t + i * 7) % 30) / 30.0;
            double[] p = ResonanceFlow.stream(from, fork, u);
            level.addParticle(THREAD, p[0], p[1], p[2], 0, 0, 0);
        }
        if (t % 80 == 0)
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 1.4, pos.getZ() + 0.5, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 0.35f, 1.6f, false);
    }

    public Component status() {
        return Component.translatable(state.key(), targets.size(), tank.getFluidAmount(), tank.getCapacity());
    }

    // ---- Raw Resonance out (buckets or pipes), nothing in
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
    @Override public <T> LazyOptional<T> getCapability(Capability<T> c, @Nullable Direction side) {
        if (c == ForgeCapabilities.FLUID_HANDLER) return fluids.cast();
        return super.getCapability(c, side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); fluids.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); fluids = LazyOptional.of(() -> drainOnly); }

    private void sync() { setChanged(); if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); }
    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t);
        t.put("Tank", tank.writeToNBT(new CompoundTag())); t.putString("State", state.name());
        ListTag list = new ListTag();
        for (BlockPos p : targets) { CompoundTag c = new CompoundTag(); c.putLong("Pos", p.asLong()); c.putDouble("Drawn", drawn.getOrDefault(p, 0.0)); list.add(c); }
        t.put("Drawing", list);
    }
    @Override public void load(CompoundTag t) {
        super.load(t);
        tank.readFromNBT(t.getCompound("Tank"));
        try { state = State.valueOf(t.getString("State")); } catch (IllegalArgumentException ex) { state = State.NO_CRYSTALS; }
        targets.clear(); drawn.clear();
        for (Tag x : t.getList("Drawing", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) x; BlockPos p = BlockPos.of(c.getLong("Pos"));
            targets.add(p); if (c.getDouble("Drawn") > 0) drawn.put(p, c.getDouble("Drawn"));
        }
    }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
