package com.aof.mysticalbees.client;

import com.aof.mysticalbees.altar.HiveAltarForming;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.Level;

/** The Hive Altar upgrade's particles on the client, beside what HiveAltarRenderer draws: wax glints rising off the
 *  dissolving offering and along the pollen streams (the beats are HiveAltarForming's). */
public final class HiveAltarFx {
    private HiveAltarFx() {}

    public static void tick(Level level, BlockPos pos, long t) {
        if (t % 3 != 0) return;
        var f = HiveAltarForming.frame(t);
        var r = level.random;
        for (var m : f.motes())
            if (r.nextFloat() < 0.12f)
                level.addParticle(ParticleTypes.WAX_ON, pos.getX() + m.x(), pos.getY() + m.y(), pos.getZ() + m.z(), 0, 0.01, 0);
    }
}
