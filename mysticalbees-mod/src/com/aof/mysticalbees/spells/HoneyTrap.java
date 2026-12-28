package com.aof.mysticalbees.spells;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.NetworkHooks;

import java.util.UUID;

/**
 * The Honey Trap spell's sticky patch: a pool of honey on the ground that holds every enemy standing in it, as
 * honey blocks hold your feet (Slowness IV and no jumping while inside, topped up every quarter second). It spreads out
 * over a third of a second when it lands, glistens while it lasts, and dries up and shrinks over its last second
 * (drawn by client/SpellRenderers.HoneyTrapRenderer). The caster, other players and tamed pets walk through freely.
 */
public class HoneyTrap extends Entity {
    public static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(HoneyTrap.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Integer> LIFE = SynchedEntityData.defineId(HoneyTrap.class, EntityDataSerializers.INT);
    /** Ticks it takes to spread out, and to dry up at the end. */
    public static final int SPREAD = 7, DRY = 20;
    private UUID owner;

    public HoneyTrap(EntityType<? extends HoneyTrap> type, Level level) { super(type, level); noPhysics = true; }

    public void setup(LivingEntity caster, float radius, int life) {
        owner = caster.getUUID();
        entityData.set(RADIUS, radius);
        entityData.set(LIFE, life);
    }

    public float radius() { return entityData.get(RADIUS); }
    public int life() { return entityData.get(LIFE); }

    @Override protected void defineSynchedData() { entityData.define(RADIUS, 2.5f); entityData.define(LIFE, 160); }

    boolean spared(LivingEntity e) {
        if (e.getUUID().equals(owner) || e instanceof Player) return true;
        return e instanceof TamableAnimal t && t.isTame();
    }

    @Override public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (tickCount > SPREAD && random.nextInt(3) == 0) {   // a bead of honey glistening up on the surface
                double a = random.nextDouble() * Math.PI * 2, r = Math.sqrt(random.nextDouble()) * radius() * 0.9;
                level().addParticle(ParticleTypes.DRIPPING_HONEY, getX() + Math.cos(a) * r, getY() + 0.05, getZ() + Math.sin(a) * r, 0, 0, 0);
            }
            return;
        }
        if (tickCount >= life()) { discard(); return; }
        if (tickCount % 5 != 0) return;
        float r = radius();
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, new AABB(getX() - r, getY() - 0.5, getZ() - r, getX() + r, getY() + 1.5, getZ() + r))) {
            if (spared(e) || e.distanceToSqr(getX(), e.getY(), getZ()) > r * r) continue;
            boolean fresh = !e.hasEffect(MobEffects.MOVEMENT_SLOWDOWN);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 12, 3, false, false));
            e.addEffect(new MobEffectInstance(MobEffects.JUMP, 12, 250, false, false));   // amplifier 250: no jumping out
            if (fresh) {
                level().playSound(null, e.blockPosition(), SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.PLAYERS, 0.7f, 0.8f);
                ((ServerLevel) level()).sendParticles(ParticleTypes.FALLING_HONEY, e.getX(), e.getY() + 0.3, e.getZ(), 6, 0.3, 0.2, 0.3, 0);
            }
        }
    }

    @Override protected void readAdditionalSaveData(CompoundTag t) {}
    @Override protected void addAdditionalSaveData(CompoundTag t) {}
    @Override public boolean shouldBeSaved() { return false; }
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
