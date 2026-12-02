package com.aof.buddies.butterfly;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import javax.annotation.Nullable;

/** A purple butterfly: drifts around the spot it was placed, never strays far, glows softly and leaves a faint shimmer. */
public class ButterflyEntity extends AmbientCreature {
    private static final DustParticleOptions SHIMMER = new DustParticleOptions(new Vector3f(.72f, .42f, .95f), .6f);
    @Nullable private BlockPos home;
    @Nullable private Vec3 target;

    public ButterflyEntity(EntityType<? extends ButterflyEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 2).add(Attributes.MOVEMENT_SPEED, .2);
    }

    @Override public boolean isPushable() { return false; }
    @Override protected void doPush(Entity e) {}
    @Override protected void pushEntities() {}
    @Override public boolean causeFallDamage(float d, float m, DamageSource s) { return false; }
    @Override protected void checkFallDamage(double y, boolean onGround, net.minecraft.world.level.block.state.BlockState s, BlockPos p) {}
    @Override public boolean isIgnoringBlockTriggers() { return true; }
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override protected float getSoundVolume() { return 0; }

    @Override
    public void tick() {
        super.tick();
        setDeltaMovement(getDeltaMovement().multiply(1, .6, 1));
        if (level().isClientSide && random.nextFloat() < .12f)
            level().addParticle(SHIMMER, getX() + (random.nextDouble() - .5) * .3, getY() + .1, getZ() + (random.nextDouble() - .5) * .3, 0, 0, 0);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (home == null) home = blockPosition();
        if (target == null || distanceToSqr(target) < 1 || random.nextInt(60) == 0) {
            double x = home.getX() + .5 + (random.nextDouble() - .5) * 14, z = home.getZ() + .5 + (random.nextDouble() - .5) * 14;
            int ground = level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
            target = new Vec3(x, Math.max(ground + 1.2, home.getY() - 2) + random.nextDouble() * 4, z);
        }
        Vec3 d = target.subtract(position());
        Vec3 v = getDeltaMovement();
        double flutter = Math.sin(tickCount * .6) * .03;                         // the up-and-down bob of a butterfly
        Vec3 nv = v.add((Math.signum(d.x) * .5 - v.x) * .06, (Math.signum(d.y) * .4 - v.y) * .08 + flutter, (Math.signum(d.z) * .5 - v.z) * .06);
        setDeltaMovement(nv.scale(.9));
        float yaw = (float) (Mth.atan2(nv.z, nv.x) * (180 / Math.PI)) - 90;
        setYRot(getYRot() + Mth.wrapDegrees(yaw - getYRot()) * .2f); yBodyRot = getYRot();
    }

    @Override public void addAdditionalSaveData(CompoundTag t) { super.addAdditionalSaveData(t); if (home != null) t.putLong("Home", home.asLong()); }
    @Override public void readAdditionalSaveData(CompoundTag t) { super.readAdditionalSaveData(t); if (t.contains("Home")) home = BlockPos.of(t.getLong("Home")); }
}
