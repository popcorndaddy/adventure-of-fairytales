package com.aof.industry.farm;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;

/** Draws water from a tank beside or under it, or is piped it, and spins it out over its area: farmland stays wet and crops get extra
 *  chances to grow (only in season, when Serene Seasons says so). Stops on a redstone signal. */
public final class SprinklerBlockEntity extends BlockEntity {
    private final FluidTank tank = new FluidTank(4000, f -> f.getFluid().is(FluidTags.WATER)) { @Override protected void onContentsChanged() { setChanged(); } };
    private LazyOptional<IFluidHandler> handler = LazyOptional.of(() -> tank);
    public final com.aof.industry.anim.Flywheel head = new com.aof.industry.anim.Flywheel();
    public SprinklerBlockEntity(BlockPos p, BlockState s) { super(Registry.SPRINKLER_BE.get(), p, s); }
    public FluidTank tank() { return tank; }

    void tick() {
        boolean on = getBlockState().getValue(SprinklerBlock.RUNNING);
        if (level.isClientSide) { head.tick(on, 14); if (on) spray(); return; }
        long t = level.getGameTime() + worldPosition.hashCode(); if (Math.floorMod(t, 20) != 0) return;
        if (tank.getFluidAmount() <= 3000) for (Direction d : Direction.values()) {
            if (d == Direction.UP || !level.isLoaded(worldPosition.relative(d))) continue; BlockEntity be = level.getBlockEntity(worldPosition.relative(d)); if (be == null || be instanceof SprinklerBlockEntity) continue;
            be.getCapability(ForgeCapabilities.FLUID_HANDLER, d.getOpposite()).ifPresent(h -> { FluidStack got = h.drain(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.SIMULATE); int n = tank.fill(got, IFluidHandler.FluidAction.EXECUTE); if (n > 0) h.drain(new FluidStack(got, n), IFluidHandler.FluidAction.EXECUTE); });
            if (tank.getFluidAmount() > 3000) break;
        }
        int cost = ServerConfig.SPRINKLER_WATER.get(); boolean can = tank.getFluidAmount() >= cost && !level.hasNeighborSignal(worldPosition);
        if (can) { tank.drain(cost, IFluidHandler.FluidAction.EXECUTE); water((ServerLevel) level); }
        if (can != on) level.setBlock(worldPosition, getBlockState().setValue(SprinklerBlock.RUNNING, can), 3);
        if (can && Math.floorMod(t, 60) == 0) level.playSound(null, worldPosition, SoundEvents.WEATHER_RAIN, SoundSource.BLOCKS, 0.12f, 1.6f);
    }
    private void water(ServerLevel l) {
        int r = ServerConfig.SPRINKLER_AREA.get() / 2;
        for (BlockPos p : BlockPos.betweenClosed(worldPosition.offset(-r, -2, -r), worldPosition.offset(r, 1, r))) {
            if (!l.isLoaded(p)) continue; BlockState s = l.getBlockState(p);
            if (s.getBlock() instanceof FarmBlock && s.getValue(FarmBlock.MOISTURE) < 7) l.setBlock(p, s.setValue(FarmBlock.MOISTURE, 7), 2);
            else if (l.random.nextDouble() < ServerConfig.SPRINKLER_BOOST.get() && Crops.grows(l, p, s)) s.randomTick(l, p.immutable(), l.random);
        }
    }
    /** Four arcs of drops off the turning arms. */
    private void spray() {
        var r = level.random; double a = Math.toRadians(-head.angle(1) + 90 * r.nextInt(4)), s = head.spin() * (0.12 + r.nextDouble() * 0.17);
        double x = worldPosition.getX() + .5, y = worldPosition.getY() + .84, z = worldPosition.getZ() + .5;
        for (int i = 0; i < 2; i++) level.addParticle(ParticleTypes.SPLASH, x + Math.cos(a) * (.5 + s * 9 * i), y + .15 - .5 * s * i, z + Math.sin(a) * (.5 + s * 9 * i), Math.cos(a) * s, .05, Math.sin(a) * s);
        if (r.nextInt(3) == 0) level.addParticle(ParticleTypes.FALLING_WATER, x + Math.cos(a) * (1 + r.nextDouble() * 3.4), y + .5, z + Math.sin(a) * (1 + r.nextDouble() * 3.4), 0, 0, 0);
    }
    @Override public <T> LazyOptional<T> getCapability(Capability<T> c, Direction side) { return c == ForgeCapabilities.FLUID_HANDLER && !remove ? handler.cast() : super.getCapability(c, side); }
    @Override public void invalidateCaps() { super.invalidateCaps(); handler.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); handler = LazyOptional.of(() -> tank); }
    @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); t.put("Tank", tank.writeToNBT(new CompoundTag())); }
    @Override public void load(CompoundTag t) { super.load(t); tank.readFromNBT(t.getCompound("Tank")); }
}
