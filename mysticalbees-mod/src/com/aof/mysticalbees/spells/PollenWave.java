package com.aof.mysticalbees.spells;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;
import org.joml.Vector3f;

/**
 * The Pollen Burst spell's visible wave: a ring of golden pollen that rolls out from the caster over 12 ticks, fast at
 * first and slowing as it spreads (ease out), with a lift of spore blossom drifting up behind it. The healing itself
 * happens all at once when the spell is cast; this only shows its reach. Client particles only, nothing saved.
 */
public class PollenWave extends Entity {
    public static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(PollenWave.class, EntityDataSerializers.FLOAT);
    public static final int LIFE = 12;
    static final DustParticleOptions POLLEN = new DustParticleOptions(new Vector3f(1f, 0.84f, 0.3f), 1.1f);

    public PollenWave(EntityType<? extends PollenWave> type, Level level) { super(type, level); noPhysics = true; }
    public void setup(float radius) { entityData.set(RADIUS, radius); }
    @Override protected void defineSynchedData() { entityData.define(RADIUS, 6f); }

    /** How far the ring has rolled at a tick: an ease-out, so it bursts out and then settles at the edge. */
    public static float reach(float t, float radius) { float k = Math.min(1f, t / LIFE); return radius * (1 - (1 - k) * (1 - k) * (1 - k)); }

    @Override public void tick() {
        super.tick();
        if (!level().isClientSide) { if (tickCount > LIFE) discard(); return; }
        float r = reach(tickCount, entityData.get(RADIUS));
        int n = (int) (12 + r * 6);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n + tickCount * 0.21;
            double x = getX() + Math.cos(a) * r, z = getZ() + Math.sin(a) * r;
            level().addParticle(POLLEN, x, getY() + 0.15 + random.nextDouble() * 0.2, z, 0, 0, 0);
            if (i % 4 == 0) level().addParticle(ParticleTypes.FALLING_SPORE_BLOSSOM, x, getY() + 0.6, z, 0, 0, 0);
        }
    }

    @Override protected void readAdditionalSaveData(CompoundTag t) {}
    @Override protected void addAdditionalSaveData(CompoundTag t) {}
    @Override public boolean shouldBeSaved() { return false; }
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
