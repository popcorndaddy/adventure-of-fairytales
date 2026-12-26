package com.aof.mysticalbees.ember;

import com.aof.mysticalbees.storm.StormAbilities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The Brazier Staff's ember: flies slowly and straight, drawn as flame particles. It burns the mob it hits, then bursts
 *  into a patch of fire where it lands. It never places fire blocks, so it can't burn down a base. */
public class BrazierEmber extends Projectile {
    private static final int LIFE = 80;   // about 48 blocks at its speed, then it fizzles out

    public BrazierEmber(EntityType<? extends BrazierEmber> type, Level level) { super(type, level); setNoGravity(true); }

    static void throwFrom(ServerLevel level, Player p) {
        BrazierEmber e = Ember.BRAZIER_EMBER.get().create(level);
        if (e == null) return;
        Vec3 eye = p.getEyePosition().add(p.getLookAngle().scale(0.8));
        e.moveTo(eye.x, eye.y - 0.1, eye.z);
        e.setOwner(p);
        e.setDeltaMovement(p.getLookAngle().scale(EmberRules.EMBER_SPEED));
        level.addFreshEntity(e);
    }

    @Override protected void defineSynchedData() {}

    @Override public void tick() {
        super.tick();
        if (level().isClientSide) {
            level().addParticle(ParticleTypes.FLAME, getX(), getY(), getZ(), 0, 0.01, 0);
            if (random.nextInt(2) == 0) level().addParticle(ParticleTypes.SMOKE, getX(), getY(), getZ(), 0, 0.02, 0);
            if (random.nextInt(4) == 0) level().addParticle(ParticleTypes.LAVA, getX(), getY(), getZ(), 0, 0, 0);
        }
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS && !net.minecraftforge.event.ForgeEventFactory.onProjectileImpact(this, hit)) onHit(hit);
        if (isRemoved()) return;
        setPos(position().add(getDeltaMovement()));
        if (!level().isClientSide && (tickCount > LIFE || isInWater())) burst(position(), false);   // out of range or in water: it fizzles
    }

    @Override protected boolean canHitEntity(Entity e) {
        return super.canHitEntity(e) && e instanceof LivingEntity le && StormAbilities.validTarget(le);
    }

    @Override protected void onHitEntity(EntityHitResult r) {
        if (level().isClientSide || !(r.getEntity() instanceof LivingEntity t)) return;
        Entity owner = getOwner();
        boolean wasBurning = t.isOnFire();
        t.hurt(damageSources().indirectMagic(this, owner == null ? this : owner), EmberRules.EMBER_DAMAGE);
        t.setSecondsOnFire(EmberRules.PATCH_FIRE_SECONDS);
        if (!wasBurning && owner instanceof net.minecraft.server.level.ServerPlayer sp) EmberAbilities.ignited(sp);
    }

    @Override protected void onHit(HitResult r) {
        super.onHit(r);
        if (!level().isClientSide) burst(r.getLocation(), true);
    }

    private void burst(Vec3 at, boolean landed) {
        if (level() instanceof ServerLevel sl) {
            if (landed && !isInWater()) FirePatch.spawn(sl, at, getOwner());
            sl.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 8, 0.3, 0.2, 0.3, 0.1);
            sl.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 20, 0.4, 0.2, 0.4, 0.06);
            playSound(isInWater() ? SoundEvents.FIRE_EXTINGUISH : SoundEvents.FIRECHARGE_USE, 0.8f, 0.9f);
        }
        discard();
    }

    @Override public boolean isPickable() { return false; }
    @Override public boolean shouldBeSaved() { return false; }
}
