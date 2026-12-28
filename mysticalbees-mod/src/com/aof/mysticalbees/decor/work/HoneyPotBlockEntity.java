package com.aof.mysticalbees.decor.work;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.registries.ForgeRegistries;

/** The Honey Pot's honey, in millibuckets (a bottle is 250), and a fluid handler so honey pipes can use it. */
public class HoneyPotBlockEntity extends SyncedBlockEntity {
    public static final int BOTTLE = 250, SPOON = 125, CAPACITY = 8 * BOTTLE;
    public static final TagKey<Fluid> HONEY = FluidTags.create(new ResourceLocation("forge", "honey"));
    /** Honey fluids, in the order a pot reports one when pipes drain it. */
    static final String[] HONEY_FLUIDS = {"productivebees:honey", "create:honey"};
    public int honey;
    /** Client only: the level the renderer shows, easing toward the real one. */
    public float shown = -1;
    private final LazyOptional<IFluidHandler> tank = LazyOptional.of(() -> new Tank());

    public HoneyPotBlockEntity(BlockPos pos, BlockState s) { super(Work.POT_BE.get(), pos, s); }

    public int room() { return CAPACITY - honey; }
    public void fill(int mb) { honey = Math.min(CAPACITY, honey + mb); changed(); }
    public void drain(int mb) { honey = Math.max(0, honey - mb); changed(); }
    public int signal() { return honey <= 0 ? 0 : 1 + honey * 14 / CAPACITY; }

    static Fluid honeyFluid() {
        for (String id : HONEY_FLUIDS) {
            Fluid f = ForgeRegistries.FLUIDS.getValue(new ResourceLocation(id));
            if (f != null && f != Fluids.EMPTY) return f;
        }
        return Fluids.EMPTY;
    }

    static boolean isHoney(FluidStack s) {
        if (s.isEmpty()) return false;
        ResourceLocation id = ForgeRegistries.FLUIDS.getKey(s.getFluid());
        return s.getFluid().is(HONEY) || (id != null && id.getPath().equals("honey"));
    }

    @Override public void load(CompoundTag t) { super.load(t); honey = t.getInt("Honey"); }
    @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); t.putInt("Honey", honey); }

    @Override public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        return cap == ForgeCapabilities.FLUID_HANDLER ? tank.cast() : super.getCapability(cap, side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); tank.invalidate(); }

    class Tank implements IFluidHandler {
        @Override public int getTanks() { return 1; }
        @Override public FluidStack getFluidInTank(int t) { Fluid f = honeyFluid(); return honey <= 0 || f == Fluids.EMPTY ? FluidStack.EMPTY : new FluidStack(f, honey); }
        @Override public int getTankCapacity(int t) { return CAPACITY; }
        @Override public boolean isFluidValid(int t, FluidStack s) { return isHoney(s); }
        @Override public int fill(FluidStack s, FluidAction a) {
            if (!isHoney(s)) return 0;
            int n = Math.min(room(), s.getAmount());
            if (a.execute() && n > 0) HoneyPotBlockEntity.this.fill(n);
            return n;
        }
        @Override public FluidStack drain(FluidStack s, FluidAction a) { return isHoney(s) ? drain(s.getAmount(), a) : FluidStack.EMPTY; }
        @Override public FluidStack drain(int max, FluidAction a) {
            Fluid f = honeyFluid();
            int n = Math.min(max, honey);
            if (f == Fluids.EMPTY || n <= 0) return FluidStack.EMPTY;
            if (a.execute()) HoneyPotBlockEntity.this.drain(n);
            return new FluidStack(f, n);
        }
    }
}
