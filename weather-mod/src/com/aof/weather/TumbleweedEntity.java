package com.aof.weather;

import com.aof.weather.storm.Director;
import com.aof.weather.storm.StormType;
import com.aof.weather.storm.WeatherData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;

/**
 * A tumbleweed: bounces and rolls across deserts and badlands with the wind, breaks apart when it hits water, fire, a
 * player's hand or a wall it can't get past, and crumbles on its own after a minute or two. Moves the same way on both
 * sides; the server's position eases the client's back in line.
 */
public class TumbleweedEntity extends Entity {
    private int life, stuck, lerpSteps;
    private double lx, ly, lz;
    /** Client only: how far it has rolled, for drawing. */
    public float roll, prevRoll;

    public TumbleweedEntity(EntityType<? extends TumbleweedEntity> t, Level l) { super(t, l); }

    @Override protected void defineSynchedData() {}
    @Override protected void readAdditionalSaveData(CompoundTag t) { life = t.getInt("Life"); }
    @Override protected void addAdditionalSaveData(CompoundTag t) { t.putInt("Life", life); }
    @Override public boolean isPickable() { return !isRemoved(); }
    @Override public boolean isPushable() { return false; }
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 96 * 96; }

    @Override public void tick() {
        super.tick();
        Level l = level();
        if (l.isClientSide && lerpSteps > 0) {                                   // ease toward where the server says it is
            setPos(getX() + (lx - getX()) / lerpSteps, getY() + (ly - getY()) / lerpSteps, getZ() + (lz - getZ()) / lerpSteps);
            lerpSteps--;
        }
        float wind = windHere();
        double angle = windAngle();
        double want = .06 + wind * .4;
        Vec3 v = getDeltaMovement();
        double vx = v.x + (Math.cos(angle) * want - v.x) * .06, vz = v.z + (Math.sin(angle) * want - v.z) * .06, vy = v.y - .04;
        if (onGround() && vy <= 0) vy = (.12 + random.nextFloat() * .22) * (.5 + wind);   // it bounces along, never quite still
        if (isInWater()) { vy = .03; vx *= .6; vz *= .6; }
        setDeltaMovement(vx * .99, vy * .98, vz * .99);
        move(MoverType.SELF, getDeltaMovement());
        if (horizontalCollision) { setDeltaMovement(getDeltaMovement().multiply(-.35, 1, -.35)); stuck++; } else stuck = Math.max(0, stuck - 1);
        if (l.isClientSide) {
            prevRoll = roll;
            roll += (float) Math.sqrt(vx * vx + vz * vz) / .4f * Mth.RAD_TO_DEG;
            return;
        }
        life++;
        if (life > 1600 + (getId() % 600) || stuck > 30 || isInWaterOrBubble() || isInLava() || isOnFire()) breakApart(false);
    }
    private float windHere() {
        if (level() instanceof ServerLevel s) return Director.windAt(WeatherData.get(s), getX(), getZ());
        return com.aof.weather.client.ClientWeather.windAtLocal(getX(), getZ());
    }
    private double windAngle() {
        if (level() instanceof ServerLevel s) return WeatherData.get(s).wind.angle;
        return com.aof.weather.client.ClientWeather.windAngle();
    }

    @Override public void lerpTo(double x, double y, double z, float yr, float xr, int steps, boolean tp) { lx = x; ly = y; lz = z; lerpSteps = 4; }

    @Override public boolean hurt(DamageSource src, float amount) {
        if (isInvulnerableTo(src) || level().isClientSide) return !level().isClientSide;
        breakApart(src.getEntity() instanceof net.minecraft.world.entity.player.Player);
        return true;
    }
    private void breakApart(boolean byHand) {
        if (level() instanceof ServerLevel s) {
            s.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DEAD_BUSH.defaultBlockState()), getX(), getY() + .4, getZ(), 18, .3, .3, .3, .05);
            s.playSound(null, getX(), getY(), getZ(), SoundEvents.GRASS_BREAK, SoundSource.NEUTRAL, .8f, .8f + random.nextFloat() * .3f);
            if (byHand && random.nextFloat() < .4f) s.addFreshEntity(new ItemEntity(s, getX(), getY() + .3, getZ(), new ItemStack(random.nextBoolean() ? Items.STICK : Items.DEAD_BUSH)));
        }
        discard();
    }

    /** Now and then, starts a tumbleweed upwind of a player in a desert or badlands when the wind is up. */
    public static void trySpawn(ServerLevel l, ServerPlayer p, WeatherData d, RandomSource r) {
        int most = WeatherConfig.MOST_TUMBLEWEEDS.get();
        if (most <= 0 || p.isSpectator()) return;
        var b = l.getBiome(p.blockPosition());
        if (!b.is(Tags.Biomes.IS_DESERT) && !b.is(BiomeTags.IS_BADLANDS)) return;
        float wind = Director.windAt(d, p.getX(), p.getZ());
        float sand = Director.felt(d, StormType.SANDSTORM, p.getX(), p.getZ());
        if (wind < .3f || r.nextFloat() > .35f + sand) return;
        if (l.getEntitiesOfClass(TumbleweedEntity.class, p.getBoundingBox().inflate(64)).size() >= most) return;
        double dist = 26 + r.nextDouble() * 22, side = (r.nextDouble() - .5) * 40;
        BlockPos at = l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                BlockPos.containing(p.getX() - d.wind.dx() * dist - d.wind.dz() * side, 0, p.getZ() - d.wind.dz() * dist + d.wind.dx() * side));
        if (!l.isLoaded(at) || !l.getFluidState(at.below()).isEmpty() || !l.getBlockState(at).isAir()) return;
        var b2 = l.getBiome(at);
        if (!b2.is(Tags.Biomes.IS_DESERT) && !b2.is(BiomeTags.IS_BADLANDS)) return;
        TumbleweedEntity t = WeatherMod.TUMBLEWEED.get().create(l);
        if (t == null) return;
        t.moveTo(at.getX() + .5, at.getY() + .1, at.getZ() + .5, r.nextFloat() * 360, 0);
        l.addFreshEntity(t);
    }
}
