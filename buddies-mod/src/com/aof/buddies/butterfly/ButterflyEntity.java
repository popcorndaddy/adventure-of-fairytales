package com.aof.buddies.butterfly;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import javax.annotation.Nullable;

/** A butterfly: drifts around the spot it appeared, never strays far, glows softly and leaves a faint shimmer.
 *  Wild ones come in nine colours and despawn like bats; the goddess garden's stay purple and stay put. */
public class ButterflyEntity extends AmbientCreature {
    public static final String[] COLORS = {"purple", "blue", "monarch", "yellow", "pink", "red", "emerald", "cyan", "white"};
    private static final float[][] RGB = {{.72f,.42f,.95f},{.35f,.55f,.95f},{.98f,.6f,.25f},{.98f,.9f,.35f},{.98f,.55f,.8f},
            {.9f,.3f,.3f},{.35f,.85f,.5f},{.4f,.9f,.95f},{.95f,.93f,1f}};
    private static final DustParticleOptions[] SHIMMER = new DustParticleOptions[COLORS.length];
    static { for (int i = 0; i < COLORS.length; i++) SHIMMER[i] = new DustParticleOptions(new Vector3f(RGB[i][0], RGB[i][1], RGB[i][2]), .6f); }
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> VARIANT =
            net.minecraft.network.syncher.SynchedEntityData.defineId(ButterflyEntity.class, net.minecraft.network.syncher.EntityDataSerializers.INT);
    private boolean wild;
    @Nullable private BlockPos home;
    @Nullable private Vec3 target;

    public ButterflyEntity(EntityType<? extends ButterflyEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(VARIANT, 0); }
    public int variant() { return Mth.clamp(entityData.get(VARIANT), 0, COLORS.length - 1); }

    /** Eggs and natural spawns roll a random colour; structure-placed ones (the goddess garden) keep the purple they were saved with. */
    @Override
    public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor lvl, net.minecraft.world.DifficultyInstance d,
            MobSpawnType why, @Nullable net.minecraft.world.entity.SpawnGroupData g, @Nullable CompoundTag tag) {
        if (why != MobSpawnType.STRUCTURE) entityData.set(VARIANT, random.nextInt(COLORS.length));
        wild = why == MobSpawnType.NATURAL || why == MobSpawnType.CHUNK_GENERATION;
        return super.finalizeSpawn(lvl, d, why, g, tag);
    }

    /** Daytime, in the open, over grass or flowers. */
    public static boolean canSpawn(EntityType<ButterflyEntity> t, net.minecraft.world.level.ServerLevelAccessor lvl, MobSpawnType why, BlockPos pos, RandomSource r) {
        if (why != MobSpawnType.NATURAL && why != MobSpawnType.CHUNK_GENERATION) return true;
        return lvl.getLevel().isDay() && !lvl.getLevel().isRaining() && lvl.canSeeSky(pos)
                && lvl.getBlockState(pos.below()).is(net.minecraft.tags.BlockTags.ANIMALS_SPAWNABLE_ON) && r.nextInt(3) == 0;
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
    @Override public boolean removeWhenFarAway(double d) { return wild; }
    @Override public boolean requiresCustomPersistence() { return !wild; }
    @Override protected float getSoundVolume() { return 0; }

    @Override
    public void tick() {
        super.tick();
        setDeltaMovement(getDeltaMovement().multiply(1, .6, 1));
        if (level().isClientSide && random.nextFloat() < .12f)
            level().addParticle(SHIMMER[variant()], getX() + (random.nextDouble() - .5) * .3, getY() + .1, getZ() + (random.nextDouble() - .5) * .3, 0, 0, 0);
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

    @Override public void addAdditionalSaveData(CompoundTag t) { super.addAdditionalSaveData(t); if (home != null) t.putLong("Home", home.asLong()); t.putInt("Variant", variant()); t.putBoolean("Wild", wild); }
    @Override public void readAdditionalSaveData(CompoundTag t) { super.readAdditionalSaveData(t); if (t.contains("Home")) home = BlockPos.of(t.getLong("Home")); entityData.set(VARIANT, t.getInt("Variant")); wild = t.getBoolean("Wild"); }
}
