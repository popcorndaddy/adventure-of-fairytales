package com.aof.mysticalbees.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import org.joml.Vector3f;

/** One place for lightning visuals: Iron's Spellbooks assets when present, vanilla particles otherwise. */
public final class Fx {
    private static Boolean irons;
    private static final DustParticleOptions CORE = new DustParticleOptions(new Vector3f(0.86f, 0.95f, 1.0f), 0.45f);
    static boolean irons() { if (irons == null) irons = ModList.get().isLoaded("irons_spellbooks"); return irons; }

    /** A jagged arc from a to b. */
    public static void arc(ClientLevel l, Vec3 a, Vec3 b, RandomSource r) {
        if (irons()) { IronsFx.zap(l, a, b); return; }
        double len = a.distanceTo(b); int n = Math.max(2, (int) (len / 0.08));
        Vec3 off = Vec3.ZERO;
        for (int i = 0; i <= n; i++) {
            if (i % 4 == 0) off = new Vec3(r.nextGaussian(), r.nextGaussian(), r.nextGaussian()).scale(len * 0.04);
            Vec3 v = a.add(b.subtract(a).scale(i / (double) n)).add(off);
            l.addParticle(CORE, v.x, v.y, v.z, 0, 0, 0);
        }
    }
    public static void spark(ClientLevel l, Vec3 p, RandomSource r, double speed) {
        double vx = r.nextGaussian() * speed, vy = r.nextGaussian() * speed, vz = r.nextGaussian() * speed;
        if (irons()) { if (r.nextBoolean()) IronsFx.electric(l, p, vx, vy, vz); else IronsFx.spark(l, p, vx, vy + speed, vz); }
        else l.addParticle(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, vx, vy, vz);
    }
    /** A single tiny electric flicker that stays where it spawns. */
    public static void flash(ClientLevel l, Vec3 p, RandomSource r) {
        if (irons()) IronsFx.electric(l, p, 0, 0, 0);
        else l.addParticle(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 0, 0, 0);
    }

    public static void ring(ClientLevel l, Vec3 p, float size) {
        if (irons()) IronsFx.ring(l, p, size);
    }
    private Fx() {}
}
