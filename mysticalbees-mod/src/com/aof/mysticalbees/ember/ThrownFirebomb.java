package com.aof.mysticalbees.ember;

import com.aof.mysticalbees.storm.StormAbilities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A thrown Firebomb: bursts on impact into burning honey that sets hostile mobs alight and slows them.
 *  It places no fire blocks and never hurts players, pets or villagers. */
public class ThrownFirebomb extends ThrowableItemProjectile {
    public ThrownFirebomb(EntityType<? extends ThrownFirebomb> type, Level level) { super(type, level); }
    public ThrownFirebomb(Level level, LivingEntity owner) { super(Ember.THROWN_FIREBOMB.get(), owner, level); }
    public ThrownFirebomb(Level level, double x, double y, double z) { super(Ember.THROWN_FIREBOMB.get(), x, y, z, level); }

    @Override protected Item getDefaultItem() { return Ember.FIREBOMB.get(); }
    @Override protected float getGravity() { return 0.05F; }

    @Override protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (level() instanceof ServerLevel sl) splash(sl, hit.getLocation(), getOwner());
        discard();
    }

    /** The burst: every hostile mob within 2.5 blocks takes 4 damage, burns for 5 seconds and gets Slowness II for 4. */
    public static int splash(ServerLevel sl, Vec3 at, Entity owner) {
        double r = EmberRules.BOMB_RADIUS;
        int caught = 0;
        for (LivingEntity m : sl.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(r, r * 0.8, r), StormAbilities::validTarget)) {
            if (m.position().add(0, m.getBbHeight() * 0.5, 0).distanceToSqr(at) > r * r * 1.2) continue;
            boolean wasBurning = m.isOnFire();
            m.hurt(sl.damageSources().thrown(null, owner), EmberRules.BOMB_DAMAGE);
            m.setSecondsOnFire(EmberRules.BOMB_FIRE_SECONDS);
            m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, EmberRules.BOMB_SLOW_TICKS, EmberRules.BOMB_SLOW_LEVEL), owner);
            if (!wasBurning && owner instanceof ServerPlayer sp) EmberAbilities.ignited(sp);
            caught++;
        }
        sl.levelEvent(2002, net.minecraft.core.BlockPos.containing(at), 0xF08A1E);   // the splash potion's glass break and burst, in honey orange
        sl.sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.2, at.z, 30, r * 0.4, 0.2, r * 0.4, 0.04);
        sl.sendParticles(ParticleTypes.LANDING_HONEY, at.x, at.y + 0.2, at.z, 16, r * 0.4, 0.1, r * 0.4, 0);
        sl.sendParticles(ParticleTypes.LAVA, at.x, at.y + 0.2, at.z, 6, r * 0.3, 0.1, r * 0.3, 0.1);
        sl.playSound(null, at.x, at.y, at.z, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.8f, 1.1f);
        return caught;
    }
}
