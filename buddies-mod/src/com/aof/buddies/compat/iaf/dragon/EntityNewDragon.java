/*
 * Parts of this file (the attack logic in aiStep, doHurtTarget, shootBreathAtMob, riderShootFire and stimulateFire, the
 * per-body animation lengths, sounds and targets) are adapted from Ice and Fire's EntityFireDragon, EntityIceDragon and
 * EntityLightningDragon (https://github.com/AlexModGuy/Ice_and_Fire), licensed under the GNU Lesser General Public
 * License v3.0. This file is therefore also available under the LGPL v3.0. See CREDITS-ART.md.
 */
package com.aof.buddies.compat.iaf.dragon;

import com.github.alexthe666.citadel.animation.Animation;
import com.github.alexthe666.citadel.animation.IAnimatedEntity;
import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.api.event.DragonFireEvent;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.IafDragonAttacks;
import com.github.alexthe666.iceandfire.entity.util.DragonUtils;
import com.github.alexthe666.iceandfire.message.MessageDragonSyncFire;
import com.github.alexthe666.iceandfire.misc.IafSoundRegistry;
import com.github.alexthe666.iceandfire.misc.IafTagRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;

/**
 * One of our dragon types on Ice and Fire's dragon (approved concepts, 26 Dec 2026): Ice and Fire's body, animations
 * and AI for the body it borrows (fire for Dune, lightning for Astral, ice for Thorn and Umbral), with its own type,
 * breath (DragonBreath), textures, drops and eggs. Each type is a small subclass at the bottom.
 */
public abstract class EntityNewDragon extends EntityDragonBase implements NewDragon {
    public final DragonKind kind;
    private final DragonBreath breath;
    private final ResourceLocation female, male, skeleton;

    protected EntityNewDragon(EntityType<? extends EntityNewDragon> t, Level level, DragonKind k) {
        super(t, level, k.type, 1.0, 1 + IafConfig.dragonAttackDamage, IafConfig.dragonHealth * 0.04, IafConfig.dragonHealth, 0.15f, 0.4f);
        this.kind = k; this.breath = DragonBreath.of(k);
        female = new ResourceLocation("iceandfire", "entities/dragon/" + k.id + "_dragon_female");
        male = new ResourceLocation("iceandfire", "entities/dragon/" + k.id + "_dragon_male");
        skeleton = new ResourceLocation("iceandfire", "entities/dragon/" + k.id + "_dragon_skeleton");
        // Ice and Fire keeps its dragons' animations in shared static fields that each dragon type sets as it is made
        ANIMATION_SPEAK = Animation.create(20);
        ANIMATION_BITE = Animation.create(35);
        ANIMATION_SHAKEPREY = Animation.create(65);
        ANIMATION_TAILWHACK = Animation.create(40);
        ANIMATION_FIRECHARGE = Animation.create(k.body == DragonKind.Body.ICE ? 25 : 30);
        ANIMATION_WINGBLAST = Animation.create(50);
        ANIMATION_ROAR = Animation.create(40);
        ANIMATION_EPIC_ROAR = Animation.create(60);
    }

    @Override public String textureFolder() { return kind.folder(); }
    @Override public int body() { return kind.body.iafInt(); }
    @Override protected void registerGoals() { super.registerGoals(); this.goalSelector.addGoal(0, new FloatGoal(this)); }

    /** Astral and Umbral dragons are night dragons, waking at dusk as Ice and Fire's lightning dragons do. */
    @Override public boolean isTimeToWake() {
        boolean night = kind == DragonKind.ASTRAL || kind == DragonKind.UMBRAL;
        return (night ? !this.level().isDay() : this.level().isDay()) || this.getCommand() == 2;
    }

    /** Umbral dragons never break blocks underground (owner, 27 Dec: no cave damage, no lag). Ice and Fire's dragons
     *  break soft blocks they fly through and dig when stuck; an Umbral one does that only out under the open sky. */
    @Override public boolean canDestroyBlock(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        if (kind == DragonKind.UMBRAL && !this.level().canSeeSky(this.blockPosition().above((int) Math.ceil(this.getBbHeight())))) return false;
        return super.canDestroyBlock(pos, state);
    }

    @Override
    protected boolean shouldTarget(Entity e) {
        if (e instanceof EntityDragonBase other && !this.isTame())
            return e.getType() != this.getType() && this.getBbWidth() >= e.getBbWidth() && !other.isMobDead();
        var tag = kind.body == DragonKind.Body.ICE ? IafTagRegistry.ICE_DRAGON_TARGETS : kind.body == DragonKind.Body.LIGHTNING ? IafTagRegistry.LIGHTNING_DRAGON_TARGETS : IafTagRegistry.FIRE_DRAGON_TARGETS;
        return e instanceof Player || DragonUtils.isDragonTargetable(e, tag) || !this.isTame() && DragonUtils.isVillager(e);
    }

    @Override public String getVariantName(int v) { return kind.variant(v); }
    // its own drops and breeding, like each of Ice and Fire's types (DragonItems)
    private DragonItems.Set set() { return DragonItems.of(kind); }
    @Override public Item getVariantScale(int v) { return set().scales.get(Math.floorMod(v, 4)).get(); }
    @Override public Item getVariantEgg(int v) { return set().eggs.get(Math.floorMod(v, 4)).get(); }
    @Override public Item getSummoningCrystal() { return set().crystal.get(); }
    @Override public Item getBloodItem() { return set().blood.get(); }
    @Override public Item getFleshItem() { return set().flesh.get(); }
    @Override public ItemLike getHeartItem() { return set().heart.get(); }
    @Override public ItemStack getSkull() { return new ItemStack(set().skull.get()); }
    @Override public boolean isFood(ItemStack s) { return !s.isEmpty() && s.getItem() == set().stew.get(); }
    /** Bred eggs are our egg, of one of the four colours, carrying a skinned parent's skin like Ice and Fire's own. */
    @Override public com.github.alexthe666.iceandfire.entity.EntityDragonEgg createEgg(EntityDragonBase partner) {
        EntityNewDragonEgg egg = new EntityNewDragonEgg(NewDragons.EGG.get(), this.level());
        egg.setKind(kind, this.getRandom().nextInt(4));
        egg.setPos(net.minecraft.util.Mth.floor(this.getX()) + .5, net.minecraft.util.Mth.floor(this.getY()) + 1, net.minecraft.util.Mth.floor(this.getZ()) + .5);
        com.aof.buddies.compat.iaf.IafSkins.eggLaid(egg, this, partner);
        return egg;
    }
    /** Dragons breed through eggs (Ice and Fire's own returns null here too; ours has to say so under the vanilla name). */
    @Override public net.minecraft.world.entity.AgeableMob getBreedOffspring(net.minecraft.server.level.ServerLevel l, net.minecraft.world.entity.AgeableMob other) { return null; }

    @Override
    public ResourceLocation getDeadLootTable() {
        if (this.getDeathStage() >= this.getAgeInDays() / 5 / 2) return skeleton;
        return this.isMale() ? male : female;
    }

    // ---- attacks (adapted from Ice and Fire's dragons) ----
    @Override
    public boolean doHurtTarget(Entity target) {
        this.getLookControl().setLookAt(target, 30, 30);
        if (!this.isPlayingAttackAnimation()) {
            switch (this.groundAttack) {
                case BITE -> this.setAnimation(ANIMATION_BITE);
                case TAIL_WHIP -> this.setAnimation(ANIMATION_TAILWHACK);
                case SHAKE_PREY -> {
                    boolean shake = this.getRandom().nextInt(2) == 0
                            && this.isDirectPathBetweenPoints(this, this.position().add(0, this.getBbHeight() / 2, 0), target.position().add(0, target.getBbHeight() / 2, 0))
                            && target.getBbWidth() < this.getBbWidth() * .5f && this.getControllingPassenger() == null && this.getDragonStage() > 1
                            && !(target instanceof EntityDragonBase) && !DragonUtils.isAnimaniaMob(target);
                    if (shake) { this.setAnimation(ANIMATION_SHAKEPREY); target.startRiding(this); }
                    else { this.groundAttack = IafDragonAttacks.Ground.BITE; this.setAnimation(ANIMATION_BITE); }
                }
                case WING_BLAST -> this.setAnimation(ANIMATION_WINGBLAST);
                default -> {}
            }
        }
        return false;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        LivingEntity target = this.getTarget();
        if (!this.level().isClientSide && target != null) {
            float reach = 2.5f + this.getRenderSize() * .33f;
            if (this.getBoundingBox().inflate(reach).intersects(target.getBoundingBox())) this.doHurtTarget(target);
            if (this.groundAttack == IafDragonAttacks.Ground.FIRE && (this.usingGroundAttack || this.onGround())) this.shootBreathAtMob(target);
            if (this.airAttack == IafDragonAttacks.Air.TACKLE && !this.usingGroundAttack && this.distanceToSqr(target) < 100) {
                double dx = target.getX() - this.getX(), dy = target.getY() + target.getBbHeight() - this.getY(), dz = target.getZ() - this.getZ();
                this.setDeltaMovement(this.getDeltaMovement().add(dx * .1, dy * .1, dz * .1));
                float hit = 1 + this.getRenderSize() * .5f;
                if (this.getBoundingBox().inflate(hit).intersects(target.getBoundingBox())) {
                    this.doHurtTarget(target); this.usingGroundAttack = true; this.randomizeAttacks(); this.setFlying(false); this.setHovering(false);
                }
            }
        }
    }

    private SoundEvent breathSound() {
        return kind.body == DragonKind.Body.ICE ? IafSoundRegistry.ICEDRAGON_BREATH : kind.body == DragonKind.Body.LIGHTNING ? IafSoundRegistry.LIGHTNINGDRAGON_BREATH : IafSoundRegistry.FIREDRAGON_BREATH;
    }

    private void shootBreathAtMob(LivingEntity e) {
        if (this.usingGroundAttack && this.groundAttack == IafDragonAttacks.Ground.FIRE
                || !this.usingGroundAttack && (this.airAttack == IafDragonAttacks.Air.SCORCH_STREAM || this.airAttack == IafDragonAttacks.Air.HOVER_BLAST)) {
            if (this.usingGroundAttack && this.getRandom().nextInt(5) == 0 || !this.usingGroundAttack && this.airAttack == IafDragonAttacks.Air.HOVER_BLAST) {
                if (this.getAnimation() != ANIMATION_FIRECHARGE) this.setAnimation(ANIMATION_FIRECHARGE);
                else if (this.getAnimationTick() == 20) {
                    this.setYRot(this.yBodyRot);
                    this.playSound(breathSound(), 4, .6f);
                    breath.burst(this.level(), e.position(), this);          // a burst where Ice and Fire's dragons throw a charge
                    if (!e.isAlive()) this.setBreathingFire(false);
                    this.randomizeAttacks();
                }
            } else if (this.isBreathingFire()) {
                if (this.isActuallyBreathingFire()) {
                    this.setYRot(this.yBodyRot);
                    if (this.tickCount % 5 == 0) this.playSound(breathSound(), 4, .6f);
                    this.stimulateFire(e.getX(), e.getY(), e.getZ(), 1);
                    if (!e.isAlive()) { this.setBreathingFire(false); this.randomizeAttacks(); }
                }
            } else this.setBreathingFire(true);
        }
        this.lookAt(e, 360, 360);
    }

    @Override
    protected void breathFireAtPos(BlockPos at) {
        if (this.isBreathingFire()) {
            if (this.isActuallyBreathingFire()) {
                this.setYRot(this.yBodyRot);
                if (this.tickCount % 5 == 0) this.playSound(breathSound(), 4, .6f);
                this.stimulateFire(at.getX() + .5, at.getY() + .5, at.getZ() + .5, 1);
            }
        } else this.setBreathingFire(true);
    }

    @Override
    public void riderShootFire(Entity controller) {
        if (this.getRandom().nextInt(5) == 0 && !this.isBaby()) {
            if (this.getAnimation() != ANIMATION_FIRECHARGE) this.setAnimation(ANIMATION_FIRECHARGE);
            else if (this.getAnimationTick() == 20) {
                this.setYRot(this.yBodyRot);
                this.playSound(breathSound(), 4, .6f);
                HitResult hit = this.rayTraceRider(controller, 10 * this.getDragonStage(), 1);
                if (hit != null && !this.level().isClientSide) breath.burst(this.level(), hit.getLocation(), this);
            }
        } else if (this.isBreathingFire()) {
            if (this.isActuallyBreathingFire()) {
                this.setYRot(this.yBodyRot);
                if (this.tickCount % 5 == 0) this.playSound(breathSound(), 4, .6f);
                HitResult hit = this.rayTraceRider(controller, 10 * this.getDragonStage(), 1);
                if (hit != null) this.stimulateFire(hit.getLocation().x, hit.getLocation().y, hit.getLocation().z, 1);
            }
        } else this.setBreathingFire(true);
    }

    /** The breath stream, run on both sides (Ice and Fire syncs it to players with MessageDragonSyncFire): particles
     *  along it on clients, DragonBreath.hit where it reaches something on the server. */
    @Override
    public void stimulateFire(double x, double y, double z, int sync) {
        if (MinecraftForge.EVENT_BUS.post(new DragonFireEvent(this, x, y, z))) return;
        if (sync == 1 && !this.level().isClientSide) IceAndFire.sendMSGToAll(new MessageDragonSyncFire(this.getId(), x, y, z, 0));
        if (sync == 2 && this.level().isClientSide) IceAndFire.NETWORK_WRAPPER.sendToServer(new MessageDragonSyncFire(this.getId(), x, y, z, 0));
        if (sync == 3 && !this.level().isClientSide) IceAndFire.sendMSGToAll(new MessageDragonSyncFire(this.getId(), x, y, z, 5));
        if (sync == 4 && this.level().isClientSide) IceAndFire.NETWORK_WRAPPER.sendToServer(new MessageDragonSyncFire(this.getId(), x, y, z, 5));
        if (sync > 2 && sync < 6) {
            if (this.getAnimation() != ANIMATION_FIRECHARGE) this.setAnimation(ANIMATION_FIRECHARGE);
            else if (this.getAnimationTick() == 20) {
                this.setYRot(this.yBodyRot);
                this.playSound(breathSound(), 4, .6f);
                if (!this.level().isClientSide) breath.burst(this.level(), new Vec3(x, y, z), this);
                this.randomizeAttacks();
            }
            return;
        }
        this.getNavigation().stop();
        this.burnParticleX = x; this.burnParticleY = y; this.burnParticleZ = z;
        Vec3 head = this.getHeadPosition();
        double dx = x - head.x, dy = y - head.y, dz = z - head.z;
        double distance = Math.max(2.5 * this.distanceToSqr(x, y, z), 0);
        double reached = this.burnProgress / 40.0 * distance;
        int step = (int) Math.ceil(reached / 100.0);
        int every = this.getDragonStage() <= 3 ? 6 : 3;
        for (int i = 0; i < reached; i += Math.max(1, step)) {
            double px = head.x + dx * (i / distance), py = head.y + dy * (i / distance), pz = head.z + dz * (i / distance);
            if (this.canPositionBeSeen(px, py, pz)) {
                if (this.level().isClientSide && this.random.nextInt(every) == 0) {
                    double v = .35 + this.random.nextDouble() * .25, len = Math.sqrt(dx * dx + dy * dy + dz * dz) + 1e-6;
                    this.level().addParticle(breath.stream, head.x, head.y, head.z, dx / len * v + this.random.nextGaussian() * .04, dy / len * v + this.random.nextGaussian() * .04, dz / len * v + this.random.nextGaussian() * .04);
                    if (this.random.nextInt(3) == 0) this.level().addParticle(breath.trail, px, py, pz, 0, .01, 0);
                }
            } else if (!this.level().isClientSide) {
                BlockHitResult r = this.level().clip(new ClipContext(new Vec3(this.getX(), this.getY() + this.getEyeHeight(), this.getZ()), new Vec3(px, py, pz), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
                breath.hit(this.level(), BlockPos.containing(r.getLocation()), this);
            }
        }
        if (this.burnProgress >= 40 && this.canPositionBeSeen(x, y, z) && !this.level().isClientSide)
            breath.hit(this.level(), BlockPos.containing(x + this.random.nextFloat() * 3 - 1.5, y + this.random.nextFloat() * 3 - 1.5, z + this.random.nextFloat() * 3 - 1.5), this);
    }

    /** The test command's breath: a full stream at a point, as the AI or a rider would breathe. */
    public void testBreath(Vec3 at) { stimulateFire(at.x, at.y, at.z, 1); }
    public DragonBreath breath() { return breath; }

    // sounds: the voice of the body it borrows, pitched to the type, until each has its own. Ice and Fire picks adult
    // sounds with the method that maps to shouldDropLoot (it overrides it as its adult check), so the same call is used
    @Override protected SoundEvent getAmbientSound() { return pick(IafSoundRegistry.FIREDRAGON_TEEN_IDLE, IafSoundRegistry.FIREDRAGON_ADULT_IDLE, IafSoundRegistry.FIREDRAGON_CHILD_IDLE, IafSoundRegistry.ICEDRAGON_TEEN_IDLE, IafSoundRegistry.ICEDRAGON_ADULT_IDLE, IafSoundRegistry.ICEDRAGON_CHILD_IDLE, IafSoundRegistry.LIGHTNINGDRAGON_TEEN_IDLE, IafSoundRegistry.LIGHTNINGDRAGON_ADULT_IDLE, IafSoundRegistry.LIGHTNINGDRAGON_CHILD_IDLE); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return pick(IafSoundRegistry.FIREDRAGON_TEEN_HURT, IafSoundRegistry.FIREDRAGON_ADULT_HURT, IafSoundRegistry.FIREDRAGON_CHILD_HURT, IafSoundRegistry.ICEDRAGON_TEEN_HURT, IafSoundRegistry.ICEDRAGON_ADULT_HURT, IafSoundRegistry.ICEDRAGON_CHILD_HURT, IafSoundRegistry.LIGHTNINGDRAGON_TEEN_HURT, IafSoundRegistry.LIGHTNINGDRAGON_ADULT_HURT, IafSoundRegistry.LIGHTNINGDRAGON_CHILD_HURT); }
    @Override protected SoundEvent getDeathSound() { return pick(IafSoundRegistry.FIREDRAGON_TEEN_DEATH, IafSoundRegistry.FIREDRAGON_ADULT_DEATH, IafSoundRegistry.FIREDRAGON_CHILD_DEATH, IafSoundRegistry.ICEDRAGON_TEEN_DEATH, IafSoundRegistry.ICEDRAGON_ADULT_DEATH, IafSoundRegistry.ICEDRAGON_CHILD_DEATH, IafSoundRegistry.LIGHTNINGDRAGON_TEEN_DEATH, IafSoundRegistry.LIGHTNINGDRAGON_ADULT_DEATH, IafSoundRegistry.LIGHTNINGDRAGON_CHILD_DEATH); }
    @Override public SoundEvent getRoarSound() { return pick(IafSoundRegistry.FIREDRAGON_TEEN_ROAR, IafSoundRegistry.FIREDRAGON_ADULT_ROAR, IafSoundRegistry.FIREDRAGON_CHILD_ROAR, IafSoundRegistry.ICEDRAGON_TEEN_ROAR, IafSoundRegistry.ICEDRAGON_ADULT_ROAR, IafSoundRegistry.ICEDRAGON_CHILD_ROAR, IafSoundRegistry.LIGHTNINGDRAGON_TEEN_ROAR, IafSoundRegistry.LIGHTNINGDRAGON_ADULT_ROAR, IafSoundRegistry.LIGHTNINGDRAGON_CHILD_ROAR); }
    private SoundEvent pick(SoundEvent ft, SoundEvent fa, SoundEvent fc, SoundEvent it, SoundEvent ia, SoundEvent ic, SoundEvent lt, SoundEvent la, SoundEvent lc) {
        boolean teen = this.isTeen(), adult = this.shouldDropLoot();
        return switch (kind.body) {
            case ICE -> teen ? it : adult ? ia : ic;
            case LIGHTNING -> teen ? lt : adult ? la : lc;
            default -> teen ? ft : adult ? fa : fc;
        };
    }
    @Override public float getVoicePitch() {
        float p = kind == DragonKind.DUNE ? .85f : kind == DragonKind.ASTRAL ? 1.1f : kind == DragonKind.THORN ? .92f : .75f;
        return super.getVoicePitch() * p;
    }

    @Override
    public Animation[] getAnimations() {
        if (kind.body == DragonKind.Body.ICE)   // Ice and Fire's ice dragons have no epic roar
            return new Animation[]{IAnimatedEntity.NO_ANIMATION, ANIMATION_EAT, ANIMATION_SPEAK, ANIMATION_BITE, ANIMATION_SHAKEPREY, ANIMATION_TAILWHACK, ANIMATION_FIRECHARGE, ANIMATION_WINGBLAST, ANIMATION_ROAR};
        return new Animation[]{IAnimatedEntity.NO_ANIMATION, ANIMATION_EAT, ANIMATION_SPEAK, ANIMATION_BITE, ANIMATION_SHAKEPREY, ANIMATION_TAILWHACK, ANIMATION_FIRECHARGE, ANIMATION_WINGBLAST, ANIMATION_ROAR, ANIMATION_EPIC_ROAR};
    }

    @Override
    protected void spawnDeathParticles() {
        if (!this.level().isClientSide) return;
        for (int k = 0; k < 3; k++)
            this.level().addParticle(breath.stream, this.getX() + (this.random.nextFloat() * this.getBbWidth() * 2) - this.getBbWidth(), this.getY() + this.random.nextFloat() * this.getBbHeight(),
                    this.getZ() + (this.random.nextFloat() * this.getBbWidth() * 2) - this.getBbWidth(), 0, .02, 0);
    }

    @Override
    protected void spawnBabyParticles() {
        for (int i = 0; i < 5; i++) {
            float r = 1.8f * this.getRenderSize() * (.3f + i * .15f), a = (float) ((this.getYRot() + 90) * Math.PI / 180);
            this.level().addParticle(breath.trail, this.getX() + r * Math.cos(a), this.getY() + .5 * this.getRenderSize() * .3f, this.getZ() + r * Math.sin(a), 0, 0, 0);
        }
    }

    // ---- the four types ----
    /** Deserts and badlands: a blast of scouring sand. Fire body. */
    public static class Dune extends EntityNewDragon { public Dune(EntityType<? extends Dune> t, Level l) { super(t, l, DragonKind.DUNE); } }
    /** The highest peaks, by night: violet starfire. Lightning body. */
    public static class Astral extends EntityNewDragon { public Astral(EntityType<? extends Astral> t, Level l) { super(t, l, DragonKind.ASTRAL); } }
    /** Jungles and dark forests: a cloud of thorns and spores. Ice body. */
    public static class Thorn extends EntityNewDragon { public Thorn(EntityType<? extends Thorn> t, Level l) { super(t, l, DragonKind.THORN); } }
    /** Deep caves, shunning daylight: shadow mist. Ice body. */
    public static class Umbral extends EntityNewDragon { public Umbral(EntityType<? extends Umbral> t, Level l) { super(t, l, DragonKind.UMBRAL); } }
}
