package com.aof.industry.resonance;

import com.aof.industry.tank.TankBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Where Resonance is kept: in tanks (owner, 26 Dec, replacing the Resonance Cell). The Attuner streams it into the nearest tank
 * that holds Resonance or nothing; the Rune Table, sigils, Kindling and the Quarry draw it from the tanks around them.
 * One mB of the liquid is 25 Resonance (owner's pick, 26 Dec): a bucket of Raw Resonance attunes into a bucket of Resonance, the
 * way Tinkers measures metal by what it makes. Costs stay in Resonance; what's less than one mB is kept as change by whoever drew it.
 */
public final class ResonanceStore {
    private ResonanceStore() {}
    /** Resonance in one mB of the liquid. */
    public static final int PER_MB = 25;
    /** Resonance already taken out of a tank but not yet used, by the block that drew it (less than one mB each). */
    private static final java.util.Map<String, Integer> CHANGE = new java.util.concurrent.ConcurrentHashMap<>();
    private static String key(Level level, BlockPos pos) { return level.dimension().location() + "@" + pos.asLong(); }

    static boolean holdsResonance(TankBlockEntity t) { return t.tank().getFluid().getFluid().isSame(ResonanceFluid.STILL_FLUID.get()); }

    private static List<TankBlockEntity> tanks(Level level, BlockPos pos, int reach) {
        List<TankBlockEntity> out = new ArrayList<>();
        int cr = (reach >> 4) + 1;
        for (int cx = (pos.getX() >> 4) - cr; cx <= (pos.getX() >> 4) + cr; cx++)
            for (int cz = (pos.getZ() >> 4) - cr; cz <= (pos.getZ() >> 4) + cr; cz++) {
                var chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (BlockEntity be : chunk.getBlockEntities().values())
                    if (be instanceof TankBlockEntity t && t.getBlockPos().distSqr(pos) <= (double) reach * reach) out.add(t);
            }
        out.sort(Comparator.comparingDouble(t -> t.getBlockPos().distSqr(pos)));
        return out;
    }

    /** The nearest tank within reach that takes Resonance (one that holds some with room first, then an empty one); null if none. */
    @Nullable public static TankBlockEntity nearestWithRoom(Level level, BlockPos pos, int reach) {
        TankBlockEntity empty = null;
        for (TankBlockEntity t : tanks(level, pos, reach)) {
            if (t.tank().fill(new FluidStack(ResonanceFluid.STILL_FLUID.get(), 1), IFluidHandler.FluidAction.SIMULATE) <= 0) continue;
            if (holdsResonance(t)) return t;
            if (empty == null) empty = t;
        }
        return empty;
    }

    /** Puts Resonance into a tank in whole mB; returns how much Resonance went in (a multiple of PER_MB). */
    public static long insert(TankBlockEntity t, long amount, boolean simulate) {
        int mb = (int) Math.min(Integer.MAX_VALUE, amount / PER_MB);
        if (mb <= 0) return 0;
        return (long) PER_MB * t.tank().fill(new FluidStack(ResonanceFluid.STILL_FLUID.get(), mb), simulate ? IFluidHandler.FluidAction.SIMULATE : IFluidHandler.FluidAction.EXECUTE);
    }

    /** Takes up to amount Resonance for the block at pos from the tanks within reach, nearest first (all or nothing when whole is
     *  true); returns how much it got. */
    public static long draw(Level level, BlockPos pos, int reach, long amount, boolean whole) {
        if (amount <= 0) return 0;
        String k = key(level, pos);
        long change = CHANGE.getOrDefault(k, 0);
        if (change >= amount) { CHANGE.put(k, (int) (change - amount)); return amount; }
        List<TankBlockEntity> found = new ArrayList<>();
        for (TankBlockEntity t : tanks(level, pos, reach)) if (holdsResonance(t)) found.add(t);
        long needMb = (amount - change + PER_MB - 1) / PER_MB;
        if (whole) {
            long haveMb = 0;
            for (TankBlockEntity t : found) haveMb += t.tank().getFluidAmount();
            if (haveMb < needMb) return 0;
        }
        long gotMb = 0;
        for (TankBlockEntity t : found) {
            if (gotMb >= needMb) break;
            gotMb += t.tank().drain((int) Math.min(Integer.MAX_VALUE, needMb - gotMb), IFluidHandler.FluidAction.EXECUTE).getAmount();
        }
        long have = change + gotMb * PER_MB, used = Math.min(amount, have);
        if (have - used > 0) CHANGE.put(k, (int) (have - used)); else CHANGE.remove(k);
        return used;
    }
}
