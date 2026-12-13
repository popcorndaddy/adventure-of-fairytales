package com.aof.buddies.cavedweller;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * The Cave Dweller. It crawls the deep caves on all fours, twitching. When it first sees a player it rears up and
 * screams (nearby players are plunged into Darkness), then chases them down and slams them with both claws.
 */
public class CaveDwellerEntity extends Monster implements GeoEntity, com.aof.buddies.mind.mc.MindBody {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.cave_dweller.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.cave_dweller.walk");
    private static final RawAnimation RUN = RawAnimation.begin().thenLoop("animation.cave_dweller.run");

    static final int ATTACK_TICKS = 20, ATTACK_HIT = 10;     // attack animation: 1.0 s, the claws land on tick 10
    static final int SCREAM_TICKS = 40, SCREAM_COOLDOWN = 600;
    static final int DEATH_TICKS = 44;                        // death animation is 2.0 s, then it crumbles

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int attackTicks, screamTicks, screamCooldown;

    public CaveDwellerEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 15;
        this.setMaxUpStep(1.0f);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 70.0)
                .add(Attributes.ATTACK_DAMAGE, 9.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.26)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0);
    }

    /**
     * Natural spawns: only underground in the Overworld - below y 40, no view of the sky, no sky light at all, dark enough
     * for monsters - and even then only 1 in 4 attempts pass, and never within 64 blocks of another Cave Dweller.
     * Spawn eggs, spawners and commands are not limited.
     */
    public static boolean canSpawn(EntityType<CaveDwellerEntity> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource rand) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) return false;
        if (reason != MobSpawnType.NATURAL && reason != MobSpawnType.CHUNK_GENERATION) return Monster.checkMonsterSpawnRules(type, level, reason, pos, rand);
        if (level.getLevel().dimension() != Level.OVERWORLD) return false;
        if (pos.getY() >= 40 || level.canSeeSky(pos) || level.getBrightness(LightLayer.SKY, pos) > 0) return false;
        if (rand.nextInt(4) != 0) return false;
        if (!Monster.checkMonsterSpawnRules(type, level, reason, pos, rand)) return false;
        return level.getEntitiesOfClass(CaveDwellerEntity.class, new AABB(pos).inflate(64)).isEmpty();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new ClawAttackGoal(this));
        // the Creature Mind: warns trespassers with a scream, drives out those who stay, stalks, backs off when badly
        // hurt, keeps out of bright light. The claw attack above still lands the hits.
        this.goalSelector.addGoal(3, new com.aof.buddies.mind.mc.MindHost.MindGoal(this));
        // its old fixed rules (attack every player on sight), used only while minds are switched off
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8) { @Override public boolean canUse() { return !mindOn() && super.canUse(); } });
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f) { @Override public boolean canUse() { return !mindOn() && super.canUse(); } });
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this) { @Override public boolean canUse() { return !mindOn() && super.canUse(); } });
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true) { @Override public boolean canUse() { return !mindOn() && super.canUse(); } });
    }

    static boolean mindOn() { return com.aof.buddies.mind.mc.MindHost.ENABLED; }
    private boolean warning;          // screaming because the mind chose to warn someone

    /** The mind's verbs this body does its own way. */
    @Override
    public boolean perform(com.aof.buddies.mind.Intent i) {
        var m = com.aof.buddies.mind.mc.MindHost.of(this);
        if (m == null) return false;
        long now = this.level().getGameTime();
        var who = i.target() == null ? null : ((ServerLevel) this.level()).getEntity(i.target());
        switch (i.action()) {
            case "scream" -> {                                  // the warning: rear up and scream, once
                if (who != null) this.getLookControl().setLookAt(who, 30f, 30f);
                if (!this.warning && this.screamTicks <= 0) { startScream(); this.warning = true; }
                else if (this.warning && this.screamTicks <= 0) { this.warning = false; m.report(true, "warn", now); }
                return true;
            }
            case "attack" -> {                                  // drive them out: the claw attack goal chases and hits
                if (who instanceof LivingEntity le && le.isAlive() && this.getTarget() != le) this.setTarget(le);
                return true;
            }
            case "retreat", "flee" -> { if (this.getTarget() != null) this.setTarget(null); return false; }
            case "sniff" -> {                                   // curious: creeps up and sniffs at it
                if (who != null) { this.getNavigation().moveTo(who, 0.5); this.getLookControl().setLookAt(who, 20f, 20f); }
                else if (i.hasPlace()) { var c = net.minecraft.world.phys.Vec3.atCenterOf(BlockPos.of(i.place())); this.getNavigation().moveTo(c.x, c.y, c.z, 0.5); }
                return true;
            }
            default -> { return false; }
        }
    }

    boolean isBusy() { return this.attackTicks > 0 || this.screamTicks > 0; }

    /** First sight of a player: rear up and scream. */
    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        // old rules only: with a mind, it screams when it decides to warn someone (see perform)
        if (!mindOn() && !this.level().isClientSide && target instanceof Player && old == null && this.screamCooldown <= 0 && this.isAlive()) startScream();
    }

    private void startScream() {
        this.screamTicks = SCREAM_TICKS; this.screamCooldown = SCREAM_COOLDOWN;
        this.triggerAnim("main", "scream");
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean hit = super.hurt(src, amount);
        if (hit && !this.level().isClientSide && mindOn()) {
            var m = com.aof.buddies.mind.mc.MindHost.of(this);
            if (m != null) m.event(com.aof.buddies.mind.Event.of(com.aof.buddies.mind.Event.Kind.HURT,
                    src.getEntity() instanceof LivingEntity le ? le.getUUID() : null), this.level().getGameTime());
        }
        return hit;
    }



    void startAttack() {
        if (this.isBusy()) return;
        this.attackTicks = ATTACK_TICKS;
        this.triggerAnim("main", "attack");
        this.playSound(SoundEvents.RAVAGER_ATTACK, 1.2f, 0.6f);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.screamCooldown > 0) this.screamCooldown--;
        if (this.screamTicks > 0) {
            int t = SCREAM_TICKS - this.screamTicks;
            if (t == 7) {
                this.playSound(SoundEvents.WARDEN_ROAR, 2.5f, 0.75f);
                this.playSound(SoundEvents.ENDERMAN_SCREAM, 2.0f, 0.5f);
                for (Player p : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(20))) {
                    if (!p.isCreative() && !p.isSpectator()) p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160, 0, false, false), this);
                }
            }
            this.holdStill();
            this.screamTicks--;
        }
        if (this.attackTicks > 0) {
            int t = ATTACK_TICKS - this.attackTicks;
            if (t < ATTACK_HIT) this.holdStill();
            if (t == ATTACK_HIT) {
                LivingEntity tgt = this.getTarget();
                this.playSound(SoundEvents.WARDEN_ATTACK_IMPACT, 1.4f, 0.8f);
                if (tgt != null && tgt.isAlive() && this.distanceToSqr(tgt) <= this.reachSqr(tgt) + 2.0 && this.hasLineOfSight(tgt)) {
                    this.doHurtTarget(tgt);
                }
                if (this.level() instanceof ServerLevel sl) {
                    double a = Math.toRadians(this.getYRot());
                    sl.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX() - Math.sin(a) * 2.0, this.getY() + 0.6, this.getZ() + Math.cos(a) * 2.0, 1, 0, 0, 0, 0);
                }
            }
            this.attackTicks--;
        }
    }

    double reachSqr(LivingEntity tgt) {
        double r = this.getBbWidth() * 2.0;
        return r * r + tgt.getBbWidth();
    }

    private void holdStill() {
        this.getNavigation().stop();
        this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0);
        this.setDeltaMovement(this.getDeltaMovement().multiply(0, 1, 0));
        if (this.getTarget() != null) this.getLookControl().setLookAt(this.getTarget(), 30f, 30f);
    }

    // ---------------------------------------------------------------- death: its own animation, then it crumbles
    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!this.level().isClientSide) {
            this.attackTicks = 0; this.screamTicks = 0;
            this.triggerAnim("main", "death");
        }
    }

    @Override
    protected void tickDeath() {
        ++this.deathTime;
        if (this.deathTime >= DEATH_TICKS && !this.level().isClientSide && !this.isRemoved()) {
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 0.4, this.getZ(), 40, 1.0, 0.3, 1.0, 0.02);
            }
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(RemovalReason.KILLED);
        }
    }

    // ---------------------------------------------------------------- sounds: deep, wet and wrong
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.WARDEN_AMBIENT; }
    @Override public int getAmbientSoundInterval() { return 160; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.RAVAGER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.WARDEN_DEATH; }
    @Override protected void playStepSound(BlockPos pos, BlockState state) { this.playSound(SoundEvents.SPIDER_STEP, 0.35f, 0.5f); }
    @Override public float getVoicePitch() { return 0.65f + this.random.nextFloat() * 0.15f; }
    @Override public SoundSource getSoundSource() { return SoundSource.HOSTILE; }

    /** Pack mods that hand out random names (Villager Names) would make it "Joanna" - and named mobs never despawn. */
    @Override public void setCustomName(@Nullable Component name) { super.setCustomName(null); }
    @Override @Nullable public Component getCustomName() { return null; }
    @Override public boolean hasCustomName() { return false; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ScreamCooldown", this.screamCooldown);
        if (!this.level().isClientSide && com.aof.buddies.mind.mc.MindHost.of(this) != null) {     // its mind travels with it
            com.aof.buddies.mind.mc.MindHost.save(this);
            tag.put("AofMind", this.getPersistentData().getCompound(com.aof.buddies.mind.mc.MindHost.KEY).copy());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.screamCooldown = tag.getInt("ScreamCooldown");
        if (tag.contains("AofMind")) this.getPersistentData().put(com.aof.buddies.mind.mc.MindHost.KEY, tag.getCompound("AofMind").copy());
    }

    // ---------------------------------------------------------------- GeckoLib
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 4, state -> {
            if (state.isMoving()) return state.setAndContinue(this.isAggressive() ? RUN : WALK);
            return state.setAndContinue(IDLE);
        })
                .triggerableAnim("attack", RawAnimation.begin().thenPlay("animation.cave_dweller.attack"))
                .triggerableAnim("scream", RawAnimation.begin().thenPlay("animation.cave_dweller.scream"))
                .triggerableAnim("death", RawAnimation.begin().thenPlayAndHold("animation.cave_dweller.death")));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    /** Chases at a run; waits for its claws (the attack animation) instead of the vanilla instant hit. */
    static class ClawAttackGoal extends MeleeAttackGoal {
        private final CaveDwellerEntity dweller;

        ClawAttackGoal(CaveDwellerEntity mob) {
            super(mob, 1.45, true);
            this.dweller = mob;
        }

        @Override public boolean canUse() { return this.dweller.screamTicks <= 0 && super.canUse(); }
        @Override public boolean canContinueToUse() { return this.dweller.screamTicks <= 0 && super.canContinueToUse(); }

        @Override
        protected void checkAndPerformAttack(LivingEntity target, double distSqr) {
            if (distSqr <= this.dweller.reachSqr(target) && this.getTicksUntilNextAttack() <= 0 && !this.dweller.isBusy()) {
                this.resetAttackCooldown();
                this.dweller.startAttack();
            }
        }
    }
}
