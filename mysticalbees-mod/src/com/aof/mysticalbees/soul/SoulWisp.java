package com.aof.mysticalbees.soul;

import com.aof.mysticalbees.storm.StormAbilities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;

/** A soul wisp left by a Wailing Bow arrow: drifts to the nearest hostile mob within 12 blocks and bites it once.
 *  Never players, pets or villagers. Fades after 5 seconds if it finds nothing. */
public class SoulWisp extends Projectile {
    private static final int LIFE = 100;
    private int age;
    private LivingEntity target;

    public SoulWisp(EntityType<? extends SoulWisp> type, Level level) { super(type, level); setNoGravity(true); }

    public static void spawn(ServerLevel level, Vec3 at, Entity owner, Entity skip) {
        SoulWisp w = com.aof.mysticalbees.species.MBEntities.SOUL_WISP.get().create(level);
        if (w == null) return;
        w.moveTo(at.x, at.y, at.z);
        w.setOwner(owner);
        w.skip = skip == null ? null : skip.getUUID();
        level.addFreshEntity(w);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 0.7f, 1.3f);
    }

    private java.util.UUID skip;

    @Override protected void defineSynchedData() {}

    @Override public void tick() {
        super.tick();
        if (level().isClientSide) {
            level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY(), getZ(), 0, 0.01, 0);
            if (random.nextInt(3) == 0) level().addParticle(ParticleTypes.SOUL, getX(), getY(), getZ(), 0, 0.02, 0);
            return;
        }
        if (++age > LIFE) { discard(); return; }
        if (target == null || !target.isAlive() || target.distanceToSqr(this) > SoulRules.WISP_RANGE * SoulRules.WISP_RANGE) target = find();
        Vec3 v = getDeltaMovement().scale(0.85);
        if (target != null) {
            Vec3 to = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(position());
            if (to.lengthSqr() < 0.5) { bite(); return; }
            v = v.add(to.normalize().scale(0.12));
            if (v.length() > 0.6) v = v.normalize().scale(0.6);
        } else v = v.add(0, 0.004, 0);
        setDeltaMovement(v);
        setPos(position().add(v));
    }

    private LivingEntity find() {
        return level().getEntitiesOfClass(LivingEntity.class, new AABB(blockPosition()).inflate(SoulRules.WISP_RANGE),
                        e -> StormAbilities.validTarget(e) && !e.getUUID().equals(skip) && e.distanceToSqr(this) <= SoulRules.WISP_RANGE * SoulRules.WISP_RANGE)
                .stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(this))).orElse(null);
    }

    private void bite() {
        Entity owner = getOwner();
        target.invulnerableTime = 0;
        target.hurt(damageSources().indirectMagic(this, owner == null ? this : owner), SoulRules.WISP_DAMAGE);
        if (level() instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.SOUL, getX(), getY(), getZ(), 8, 0.2, 0.2, 0.2, 0.04);
        playSound(SoundEvents.VEX_HURT, 0.5f, 1.6f);
        discard();
    }

    @Override public boolean isPickable() { return false; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override protected void readAdditionalSaveData(CompoundTag t) { super.readAdditionalSaveData(t); }
    @Override protected void addAdditionalSaveData(CompoundTag t) { super.addAdditionalSaveData(t); }
}
