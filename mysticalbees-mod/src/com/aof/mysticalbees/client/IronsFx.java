package com.aof.mysticalbees.client;

import io.redspace.ironsspellbooks.particle.ShockwaveParticleOptions;
import io.redspace.ironsspellbooks.particle.SparkParticleOptions;
import io.redspace.ironsspellbooks.particle.ZapParticleOption;
import io.redspace.ironsspellbooks.registries.ParticleRegistry;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Iron's Spellbooks lightning visuals (the same zap its Chain Lightning spell draws). Only loaded when Iron's is installed. */
final class IronsFx {
    static final Vector3f CYAN = new Vector3f(0.35f, 0.9f, 1.0f);
    static final Vector3f WHITE = new Vector3f(0.85f, 0.95f, 1.0f);

    static void zap(ClientLevel l, Vec3 a, Vec3 b) {
        l.addParticle(new ZapParticleOption(b), a.x, a.y, a.z, 0, 0, 0);
    }
    static void electric(ClientLevel l, Vec3 p, double vx, double vy, double vz) {
        l.addParticle(ParticleRegistry.ELECTRICITY_PARTICLE.get(), p.x, p.y, p.z, vx, vy, vz);
    }
    static void spark(ClientLevel l, Vec3 p, double vx, double vy, double vz) {
        l.addParticle(new SparkParticleOptions(CYAN), p.x, p.y, p.z, vx, vy, vz);
    }
    static void ring(ClientLevel l, Vec3 p, float size) {
        l.addParticle(new ShockwaveParticleOptions(CYAN, size, true), p.x, p.y, p.z, 0, 0, 0);
    }
    private IronsFx() {}
}
