package com.aof.mysticalbees.frost;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The Glacier Staff's wall: 3 wide, 2 high and most of a block deep, solid to every creature and projectile. It rises out of
 *  the ground, stands for 6 seconds, cracks over its last 2 and shatters. It isn't saved, so no wall outlives a reload. */
public class IceWall extends Entity {
    private static final EntityDataAccessor<Boolean> ALONG_Z = SynchedEntityData.defineId(IceWall.class, EntityDataSerializers.BOOLEAN);
    static final double HALF_W = 1.5, HALF_D = 0.4, HEIGHT = 2;

    public IceWall(EntityType<? extends IceWall> type, Level level) { super(type, level); }

    /** {@code alongZ}: the wall runs north to south (the player looked east or west). Public for the self-test. */
    public static IceWall raise(ServerLevel level, Vec3 base, boolean alongZ, Player by) {
        IceWall w = Frost.ICE_WALL.get().create(level);
        if (w == null) return null;
        w.entityData.set(ALONG_Z, alongZ);
        w.setPos(base.x, base.y, base.z);
        level.addFreshEntity(w);
        // anyone standing where it rises is pushed out to the nearer side
        for (LivingEntity m : level.getEntitiesOfClass(LivingEntity.class, w.getBoundingBox())) {
            double off = alongZ ? m.getX() - base.x : m.getZ() - base.z;
            double push = (off >= 0 ? 1 : -1) * (HALF_D + m.getBbWidth() * 0.5 + 0.05) - off;
            if (alongZ) m.setPos(m.getX() + push, m.getY(), m.getZ()); else m.setPos(m.getX(), m.getY(), m.getZ() + push);
        }
        BlockParticleOption ice = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ICE.defaultBlockState());
        level.sendParticles(ice, base.x, base.y + 0.1, base.z, 30, alongZ ? 0.2 : 1.2, 0.1, alongZ ? 1.2 : 0.2, 0.1);
        level.playSound(null, base.x, base.y, base.z, SoundEvents.GLASS_PLACE, SoundSource.PLAYERS, 1.0f, 0.6f);
        level.playSound(null, base.x, base.y, base.z, SoundEvents.POWDER_SNOW_PLACE, SoundSource.PLAYERS, 1.0f, 0.8f);
        return w;
    }

    public boolean alongZ() { return entityData.get(ALONG_Z); }

    @Override protected void defineSynchedData() { entityData.define(ALONG_Z, false); }

    @Override protected AABB makeBoundingBox() {
        boolean z = entityData != null && alongZ();   // the base constructor asks before the data exists
        double hx = z ? HALF_D : HALF_W, hz = z ? HALF_W : HALF_D;
        return new AABB(getX() - hx, getY(), getZ() - hz, getX() + hx, getY() + HEIGHT, getZ() + hz);
    }

    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (ALONG_Z.equals(key)) setBoundingBox(makeBoundingBox());
    }

    @Override public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (tickCount >= FrostRules.WALL_TICKS) { shatter(); return; }
        int cracks = FrostRules.wallCracks(tickCount);
        if (cracks != FrostRules.wallCracks(tickCount - 1)) level().playSound(null, getX(), getY() + 1, getZ(), SoundEvents.GLASS_HIT, SoundSource.BLOCKS, 0.8f, 0.8f + 0.2f * cracks);
    }

    void shatter() {
        if (level() instanceof ServerLevel sl) {
            BlockParticleOption ice = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ICE.defaultBlockState());
            sl.sendParticles(ice, getX(), getY() + 1, getZ(), 60, alongZ() ? 0.3 : 1.3, 0.8, alongZ() ? 1.3 : 0.3, 0.15);
            sl.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY() + 1, getZ(), 20, alongZ() ? 0.3 : 1.3, 0.8, alongZ() ? 1.3 : 0.3, 0.02);
            sl.playSound(null, getX(), getY() + 1, getZ(), SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 1.0f, 0.9f);
        }
        discard();
    }

    /** Solid, like a boat: creatures walk into it and stop. */
    @Override public boolean canBeCollidedWith() { return true; }
    /** Projectiles hit it and stop there. */
    @Override public boolean isPickable() { return !isRemoved(); }
    @Override public boolean isPushable() { return false; }
    @Override public boolean hurt(DamageSource src, float amount) {
        if (!isInvulnerableTo(src) && !level().isClientSide)
            level().playSound(null, getX(), getY() + 1, getZ(), SoundEvents.GLASS_HIT, SoundSource.BLOCKS, 0.6f, 1.4f);
        return true;   // takes the hit (an arrow is spent on it) but never breaks early
    }
    @Override public boolean shouldBeSaved() { return false; }
    @Override protected void readAdditionalSaveData(CompoundTag t) {}
    @Override protected void addAdditionalSaveData(CompoundTag t) {}
    @Override public boolean canCollideWith(Entity e) { return false; }
    @Override public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getAddEntityPacket() {
        return net.minecraftforge.network.NetworkHooks.getEntitySpawningPacket(this);
    }
}
