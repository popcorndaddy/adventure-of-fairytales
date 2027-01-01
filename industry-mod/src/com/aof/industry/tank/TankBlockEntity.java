package com.aof.industry.tank;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * A tank's liquid (any one liquid), and its Wisdom Sigil. With the sigil it draws experience as liquid experience: from the work of
 * our machines within reach (the recipe's experience, like a furnace's), from the Arcane Quarry, and from loose orbs nearby, which
 * drift to it. Without the sigil it still takes orbs that land on its top.
 */
public class TankBlockEntity extends BlockEntity {
    public static final TagKey<Fluid> EXPERIENCE = TagKey.create(Registries.FLUID, new ResourceLocation("forge", "experience"));
    /** Loaded tanks with a Wisdom Sigil, for the machines and the Quarry to find quickly. */
    private static final Set<TankBlockEntity> WISE = Collections.newSetFromMap(new WeakHashMap<>());

    private final FluidTank tank = new FluidTank(1000) {
        @Override protected void onContentsChanged() { changed(false); }
    };
    private LazyOptional<IFluidHandler> cap = LazyOptional.of(() -> tank);
    private boolean wisdom;
    private int sentLevel = -1; private Fluid sentFluid;

    public TankBlockEntity(BlockPos p, BlockState s) {
        super(Registry.TANK_BE.get(), p, s);
        tank.setCapacity(capacity(s));
    }
    static int capacity(BlockState s) {
        int tier = s.getBlock() instanceof TankBlock t ? t.tier : 0;
        return TankRules.capacity(switch (tier) { case 1 -> ServerConfig.TANK_EMBERBRASS.get(); case 2 -> ServerConfig.TANK_MOONSILVER.get(); case 3 -> ServerConfig.TANK_CINDERITE.get(); case 4 -> ServerConfig.TANK_VOID.get(); default -> ServerConfig.TANK_COPPER.get(); });
    }
    public FluidTank tank() { return tank; }
    public boolean wisdom() { return wisdom; }
    public void setWisdom(boolean w) { wisdom = w; if (w) WISE.add(this); else WISE.remove(this); changed(true); }

    // ---- experience -----------------------------------------------------------------------------------------------------------
    static boolean isExperience(FluidStack f) { return !f.isEmpty() && (f.getFluid().is(EXPERIENCE) || f.getFluid().isSame(LiquidExperience.STILL_FLUID.get())); }
    /** Points of experience it holds (0 if it holds another liquid). */
    public int experience() { return isExperience(tank.getFluid()) ? tank.getFluidAmount() / TankRules.MB_PER_POINT : 0; }
    /** Pours in experience; returns the points that fit (all or part). */
    public int addExperience(int points, boolean simulate) {
        if (points <= 0) return 0;
        FluidStack in = isExperience(tank.getFluid()) ? new FluidStack(tank.getFluid().getFluid(), points * TankRules.MB_PER_POINT)
                : new FluidStack(LiquidExperience.STILL_FLUID.get(), points * TankRules.MB_PER_POINT);
        int filled = tank.fill(in, simulate ? IFluidHandler.FluidAction.SIMULATE : IFluidHandler.FluidAction.EXECUTE);
        return filled / TankRules.MB_PER_POINT;
    }
    /** Takes up to {@code points}; returns how many it gave. */
    public int takeExperience(int points) {
        int n = Math.min(points, experience()); if (n <= 0) return 0;
        tank.drain(n * TankRules.MB_PER_POINT, IFluidHandler.FluidAction.EXECUTE);
        return n;
    }
    /** Sends experience to the nearest tank with a Wisdom Sigil within reach that takes all of it; false if none does. */
    public static boolean giveWisdom(Level level, BlockPos from, int points) {
        if (level == null || level.isClientSide || points <= 0) return false;
        int r = ServerConfig.WISDOM_RANGE.get(); TankBlockEntity best = null; double bd = (double) r * r;
        for (TankBlockEntity t : WISE) {
            if (t.isRemoved() || t.level != level || !t.wisdom) continue;
            double d = t.worldPosition.distSqr(from);
            if (d <= bd && t.addExperience(points, true) == points) { bd = d; best = t; }
        }
        if (best == null) return false;
        best.addExperience(points, false);
        best.mote(Vec3.atCenterOf(from));
        return true;
    }
    /** A little green light from where the experience came from (the client draws it from the block event). */
    void mote(Vec3 from) {
        if (level instanceof net.minecraft.server.level.ServerLevel sl)
            sl.sendParticles(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, from.x, from.y + .6, from.z, 2, .2, .2, .2, 0);
    }

    // ---- ticking: orbs ---------------------------------------------------------------------------------------------------------
    public static void serverTick(Level level, BlockPos pos, BlockState s, TankBlockEntity t) {
        if (level.getGameTime() % 4 != 0) return;
        double reach = t.wisdom ? ServerConfig.WISDOM_RANGE.get() : 0;
        AABB box = t.wisdom ? new AABB(pos).inflate(reach) : new AABB(pos.above()).inflate(0, .3, 0);
        Vec3 top = Vec3.atBottomCenterOf(pos).add(0, 1.05, 0);
        for (ExperienceOrb orb : level.getEntitiesOfClass(ExperienceOrb.class, box)) {
            if (!orb.isAlive()) continue;
            double d = orb.position().distanceTo(top);
            if (d < 1.2) {
                int points = orb.getValue() * count(orb);
                int took = t.addExperience(points, false);
                if (took >= points) orb.discard();
                else if (took > 0) { orb.discard(); ExperienceOrb.award((net.minecraft.server.level.ServerLevel) level, orb.position(), points - took); }
            } else if (t.wisdom && t.addExperience(1, true) == 1) {                // the orbs drift to it, like to a player
                Vec3 pull = top.subtract(orb.position()).normalize().scale(0.25);
                orb.setDeltaMovement(orb.getDeltaMovement().scale(0.5).add(pull));
            }
        }
    }
    /** How many orbs this one stands for (vanilla merges them). */
    static int count(ExperienceOrb orb) {
        CompoundTag tag = new CompoundTag(); orb.saveWithoutId(tag);
        return Math.max(1, tag.getInt("Count"));
    }

    // ---- saving, syncing, the capability ---------------------------------------------------------------------------------------
    @Override public void onLoad() { super.onLoad(); tank.setCapacity(capacity(getBlockState())); if (wisdom && level != null && !level.isClientSide) WISE.add(this); }
    @Override public void setRemoved() { super.setRemoved(); WISE.remove(this); }
    private void changed(boolean always) {
        setChanged();
        if (level == null || level.isClientSide) return;
        int lv = tank.getCapacity() == 0 ? 0 : tank.getFluidAmount() * 64 / tank.getCapacity();
        Fluid f = tank.getFluid().getFluid();
        if (always || lv != sentLevel || f != sentFluid) {
            sentLevel = lv; sentFluid = f;
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }
    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t);
        if (!tank.isEmpty()) t.put("TankFluid", tank.writeToNBT(new CompoundTag()));
        if (wisdom) t.putBoolean("Wisdom", true);
    }
    @Override public void load(CompoundTag t) {
        super.load(t);
        tank.setFluid(t.contains("TankFluid") ? FluidStack.loadFluidStackFromNBT(t.getCompound("TankFluid")) : FluidStack.EMPTY);
        wisdom = t.getBoolean("Wisdom");
    }
    @Override public CompoundTag getUpdateTag() { CompoundTag t = new CompoundTag(); saveAdditional(t); return t; }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public <T> LazyOptional<T> getCapability(Capability<T> c, @Nullable Direction side) {
        return c == ForgeCapabilities.FLUID_HANDLER ? cap.cast() : super.getCapability(c, side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); cap.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); cap = LazyOptional.of(() -> tank); }
}
