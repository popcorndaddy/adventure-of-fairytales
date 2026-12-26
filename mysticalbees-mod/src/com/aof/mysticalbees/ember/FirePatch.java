package com.aof.mysticalbees.ember;

import com.aof.mysticalbees.storm.StormAbilities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/** A short-lived patch of fire on the ground (Brazier Staff): for 3 seconds, hostile mobs standing in it burn.
 *  Only particles, no fire blocks. Never hurts players, pets or villagers. */
public class FirePatch extends Entity {
    private UUID owner;
    private int age;   // its own count, so a tick called by hand (the self-test) counts too

    public FirePatch(EntityType<? extends FirePatch> type, Level level) { super(type, level); }

    public static void spawn(ServerLevel level, Vec3 at, Entity owner) {
        FirePatch f = Ember.FIRE_PATCH.get().create(level);
        if (f == null) return;
        f.moveTo(at.x, Math.floor(at.y + 0.01), at.z);
        f.owner = owner == null ? null : owner.getUUID();
        level.addFreshEntity(f);
    }

    @Override protected void defineSynchedData() {}

    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel sl)) return;
        if (++age > EmberRules.PATCH_TICKS) { discard(); return; }
        double r = EmberRules.PATCH_RADIUS;
        if (age % 2 == 0) {
            sl.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.1, getZ(), 4, r * 0.45, 0.05, r * 0.45, 0.01);
            sl.sendParticles(ParticleTypes.SMALL_FLAME, getX(), getY() + 0.1, getZ(), 2, r * 0.5, 0.05, r * 0.5, 0.01);
        }
        if (age % 10 == 0) sl.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 0.3, getZ(), 3, r * 0.4, 0.1, r * 0.4, 0.01);
        if (age % 10 != 1) return;
        Entity who = owner == null ? null : sl.getEntity(owner);
        DamageSource fire = new DamageSource(sl.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.IN_FIRE), this, who);
        for (LivingEntity m : sl.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(r, 1, r), StormAbilities::validTarget)) {
            if (m.position().subtract(position()).multiply(1, 0, 1).lengthSqr() > r * r) continue;
            boolean wasBurning = m.isOnFire();
            m.hurt(fire, EmberRules.PATCH_DAMAGE);
            m.setSecondsOnFire(EmberRules.PATCH_FIRE_SECONDS);
            if (!wasBurning && who instanceof ServerPlayer sp) EmberAbilities.ignited(sp);
        }
    }

    @Override public boolean isPickable() { return false; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override protected void readAdditionalSaveData(CompoundTag t) {}
    @Override protected void addAdditionalSaveData(CompoundTag t) {}
}
