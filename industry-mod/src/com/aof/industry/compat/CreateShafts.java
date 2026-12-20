package com.aof.industry.compat;

import com.aof.industry.ServerConfig;
import com.aof.industry.machine.MachineBlockEntity;
import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

/**
 * Create (optional; only loaded when Create is): any turning Create shaft that runs into a machine's face turns the
 * machine, whatever powers it. Our machines aren't part of Create's network, so the shaft carries their stress: the
 * cost is written on the shaft's own entry in its network. Create can rewrite that entry (a chunk loading, a network
 * joining another), so it's checked every time and put right when it differs.
 */
public final class CreateShafts {
    private CreateShafts() {}

    /** True when a shaft turns {@code m} through face {@code d} right now. Also keeps the shaft's stress up to date. */
    public static boolean drives(MachineBlockEntity m, Direction d) {
        Level level = m.getLevel();
        BlockPos at = m.getBlockPos().relative(d);
        if (level == null || !level.isLoaded(at) || !(level.getBlockEntity(at) instanceof KineticBlockEntity k)) return false;
        if (!shaft(k, d.getOpposite())) return false;
        recharge(level, at);
        return m.canTurnFrom(d) && Math.abs(k.getSpeed()) >= ServerConfig.CREATE_MIN_SPEED.get();   // 0 when overstressed
    }

    /** Set the stress of the shaft at {@code at} to its own plus our cost for every machine it turns. */
    public static void recharge(Level level, BlockPos at) {
        if (!level.isLoaded(at) || !(level.getBlockEntity(at) instanceof KineticBlockEntity k) || k.isRemoved() || !k.hasNetwork()) return;
        int machines = 0;
        for (Direction d : Direction.values()) {
            BlockPos p = at.relative(d);
            if (shaft(k, d) && level.isLoaded(p) && level.getBlockEntity(p) instanceof MachineBlockEntity m && m.canTurnFrom(d.getOpposite())) machines++;
        }
        KineticNetwork net = k.getOrCreateNetwork();
        if (net == null) return;
        float want = k.calculateStressApplied() + (float) (machines * ServerConfig.CREATE_STRESS.get());
        Float has = net.members.get(k);
        if (has != null && Math.abs(has - want) > 1e-4f) net.updateStressFor(k, want);
    }

    private static boolean shaft(KineticBlockEntity k, Direction towards) {
        return k.getBlockState().getBlock() instanceof IRotate r && r.hasShaftTowards(k.getLevel(), k.getBlockPos(), k.getBlockState(), towards);
    }
}
