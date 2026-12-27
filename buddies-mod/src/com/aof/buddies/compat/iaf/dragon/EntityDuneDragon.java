/*
 * Parts of this file (the attack logic in aiStep, doHurtTarget, shootSandAtMob, riderShootFire and stimulateFire) are
 * adapted from Ice and Fire's EntityFireDragon (https://github.com/AlexModGuy/Ice_and_Fire), licensed under the GNU
 * Lesser General Public License v3.0. This file is therefore also available under the LGPL v3.0. See CREDITS-ART.md.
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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;

/** The Dune dragon: deserts and badlands, a blast of scouring sand instead of fire (owner-approved concept, 26 Dec 2026).
 *  Ice and Fire's fire dragon body, animations and AI; its own type, breath, textures and items. */
public class EntityDuneDragon extends EntityDragonBase implements NewDragon {
    public static final ResourceLocation FEMALE_LOOT = new ResourceLocation("iceandfire", "entities/dragon/dune_dragon_female");
    public static final ResourceLocation MALE_LOOT = new ResourceLocation("iceandfire", "entities/dragon/dune_dragon_male");
    public static final ResourceLocation SKELETON_LOOT = new ResourceLocation("iceandfire", "entities/dragon/dune_dragon_skeleton");
    static final String[] VARIANTS = {"sandstone_", "red_sand_", "saffron_", "ashen_"};

    public EntityDuneDragon(EntityType<? extends EntityDuneDragon> t, Level level) {
        super(t, level, NewDragons.DUNE, 1.0, 1 + IafConfig.dragonAttackDamage, IafConfig.dragonHealth * 0.04, IafConfig.dragonHealth, 0.15f, 0.4f);
        // Ice and Fire keeps its dragons' animations in shared static fields that each dragon type sets as it is made
        ANIMATION_SPEAK = Animation.create(20);
        ANIMATION_BITE = Animation.create(35);
        ANIMATION_SHAKEPREY = Animation.create(65);
        ANIMATION_TAILWHACK = Animation.create(40);
        ANIMATION_FIRECHARGE = Animation.create(30);
        ANIMATION_WINGBLAST = Animation.create(50);
        ANIMATION_ROAR = Animation.create(40);
        ANIMATION_EPIC_ROAR = Animation.create(60);
    }

    @Override public String textureFolder() { return "dunedragon"; }
    @Override public int body() { return 0; }

    @Override protected void registerGoals() { super.registerGoals(); this.goalSelector.addGoal(0, new FloatGoal(this)); }

    @Override
    protected boolean shouldTarget(Entity e) {
        if (e instanceof EntityDragonBase other && !this.isTame())
            return e.getType() != this.getType() && this.getBbWidth() >= e.getBbWidth() && !other.isMobDead();
        return e instanceof Player || DragonUtils.isDragonTargetable(e, IafTagRegistry.FIRE_DRAGON_TARGETS) || !this.isTame() && DragonUtils.isVillager(e);
    }

    @Override public String getVariantName(int v) { return VARIANTS[Math.floorMod(v, VARIANTS.length)]; }
    // its own drops and breeding, like each of Ice and Fire's types (DragonItems)
    private static DragonItems.Set set() { return DragonItems.of(DragonKind.DUNE); }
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
        egg.setKind(DragonKind.DUNE, this.getRandom().nextInt(4));
        egg.setPos(net.minecraft.util.Mth.floor(this.getX()) + .5, net.minecraft.util.Mth.floor(this.getY()) + 1, net.minecraft.util.Mth.floor(this.getZ()) + .5);
        com.aof.buddies.compat.iaf.IafSkins.eggLaid(egg, this, partner);
        return egg;
    }
    /** Dragons breed through eggs (Ice and Fire's own returns null here too; ours has to say so under the vanilla name). */
    @Override public net.minecraft.world.entity.AgeableMob getBreedOffspring(net.minecraft.server.level.ServerLevel l, net.minecraft.world.entity.AgeableMob other) { return null; }

    @Override
    public ResourceLocation getDeadLootTable() {
        if (this.getDeathStage() >= this.getAgeInDays() / 5 / 2) return SKELETON_LOOT;
        return this.isMale() ? MALE_LOOT : FEMALE_LOOT;
    }

    // ---- attacks (adapted from EntityFireDragon) ----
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
            if (this.groundAttack == IafDragonAttacks.Ground.FIRE && (this.usingGroundAttack || this.onGround())) this.shootSandAtMob(target);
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

    private void shootSandAtMob(LivingEntity e) {
        if (this.usingGroundAttack && this.groundAttack == IafDragonAttacks.Ground.FIRE
                || !this.usingGroundAttack && (this.airAttack == IafDragonAttacks.Air.SCORCH_STREAM || this.airAttack == IafDragonAttacks.Air.HOVER_BLAST)) {
            if (this.usingGroundAttack && this.getRandom().nextInt(5) == 0 || !this.usingGroundAttack && this.airAttack == IafDragonAttacks.Air.HOVER_BLAST) {
                if (this.getAnimation() != ANIMATION_FIRECHARGE) this.setAnimation(ANIMATION_FIRECHARGE);
                else if (this.getAnimationTick() == 20) {
                    this.setYRot(this.yBodyRot);
                    this.playSound(IafSoundRegistry.FIREDRAGON_BREATH, 4, .6f);
                    DuneBreath.burst(this.level(), e.position(), this);          // a sand burst where a fire dragon would throw a fireball
                    if (!e.isAlive()) this.setBreathingFire(false);
                    this.randomizeAttacks();
                }
            } else if (this.isBreathingFire()) {
                if (this.isActuallyBreathingFire()) {
                    this.setYRot(this.yBodyRot);
                    if (this.tickCount % 5 == 0) this.playSound(IafSoundRegistry.FIREDRAGON_BREATH, 4, .6f);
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
                if (this.tickCount % 5 == 0) this.playSound(IafSoundRegistry.FIREDRAGON_BREATH, 4, .6f);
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
                this.playSound(IafSoundRegistry.FIREDRAGON_BREATH, 4, .6f);
                HitResult hit = this.rayTraceRider(controller, 10 * this.getDragonStage(), 1);
                if (hit != null && !this.level().isClientSide) DuneBreath.burst(this.level(), hit.getLocation(), this);
            }
        } else if (this.isBreathingFire()) {
            if (this.isActuallyBreathingFire()) {
                this.setYRot(this.yBodyRot);
                if (this.tickCount % 5 == 0) this.playSound(IafSoundRegistry.FIREDRAGON_BREATH, 4, .6f);
                HitResult hit = this.rayTraceRider(controller, 10 * this.getDragonStage(), 1);
                if (hit != null) this.stimulateFire(hit.getLocation().x, hit.getLocation().y, hit.getLocation().z, 1);
            }
        } else this.setBreathingFire(true);
    }

    /** The breath stream, run on both sides (Ice and Fire syncs it to players with MessageDragonSyncFire): sand particles
     *  along it on clients, DuneBreath.hit where it reaches something on the server. */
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
                this.playSound(IafSoundRegistry.FIREDRAGON_BREATH, 4, .6f);
                if (!this.level().isClientSide) DuneBreath.burst(this.level(), new Vec3(x, y, z), this);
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
                    this.level().addParticle(DuneBreath.SAND, head.x, head.y, head.z, dx / len * v + this.random.nextGaussian() * .04, dy / len * v + this.random.nextGaussian() * .04, dz / len * v + this.random.nextGaussian() * .04);
                    if (this.random.nextInt(3) == 0) this.level().addParticle(DuneBreath.DUST, px, py, pz, 0, .01, 0);
                }
            } else if (!this.level().isClientSide) {
                BlockHitResult r = this.level().clip(new ClipContext(new Vec3(this.getX(), this.getY() + this.getEyeHeight(), this.getZ()), new Vec3(px, py, pz), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
                DuneBreath.hit(this.level(), BlockPos.containing(r.getLocation()), this);
            }
        }
        if (this.burnProgress >= 40 && this.canPositionBeSeen(x, y, z) && !this.level().isClientSide)
            DuneBreath.hit(this.level(), BlockPos.containing(x + this.random.nextFloat() * 3 - 1.5, y + this.random.nextFloat() * 3 - 1.5, z + this.random.nextFloat() * 3 - 1.5), this);
    }

    // sounds: Ice and Fire's fire dragon voice, lower, until the Dune dragon has its own. Ice and Fire picks adult sounds
    // with the method that maps to shouldDropLoot (it overrides it as its adult check), so the same call is used here
    @Override protected SoundEvent getAmbientSound() { return this.isTeen() ? IafSoundRegistry.FIREDRAGON_TEEN_IDLE : this.shouldDropLoot() ? IafSoundRegistry.FIREDRAGON_ADULT_IDLE : IafSoundRegistry.FIREDRAGON_CHILD_IDLE; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return this.isTeen() ? IafSoundRegistry.FIREDRAGON_TEEN_HURT : this.shouldDropLoot() ? IafSoundRegistry.FIREDRAGON_ADULT_HURT : IafSoundRegistry.FIREDRAGON_CHILD_HURT; }
    @Override protected SoundEvent getDeathSound() { return this.isTeen() ? IafSoundRegistry.FIREDRAGON_TEEN_DEATH : this.shouldDropLoot() ? IafSoundRegistry.FIREDRAGON_ADULT_DEATH : IafSoundRegistry.FIREDRAGON_CHILD_DEATH; }
    @Override public SoundEvent getRoarSound() { return this.isTeen() ? IafSoundRegistry.FIREDRAGON_TEEN_ROAR : this.shouldDropLoot() ? IafSoundRegistry.FIREDRAGON_ADULT_ROAR : IafSoundRegistry.FIREDRAGON_CHILD_ROAR; }
    @Override public float getVoicePitch() { return super.getVoicePitch() * .85f; }

    @Override
    public Animation[] getAnimations() {
        return new Animation[]{IAnimatedEntity.NO_ANIMATION, ANIMATION_EAT, ANIMATION_SPEAK, ANIMATION_BITE, ANIMATION_SHAKEPREY, ANIMATION_TAILWHACK, ANIMATION_FIRECHARGE, ANIMATION_WINGBLAST, ANIMATION_ROAR, ANIMATION_EPIC_ROAR};
    }

    @Override
    protected void spawnDeathParticles() {
        if (!this.level().isClientSide) return;
        for (int k = 0; k < 3; k++)
            this.level().addParticle(DuneBreath.SAND, this.getX() + (this.random.nextFloat() * this.getBbWidth() * 2) - this.getBbWidth(), this.getY() + this.random.nextFloat() * this.getBbHeight(),
                    this.getZ() + (this.random.nextFloat() * this.getBbWidth() * 2) - this.getBbWidth(), 0, .02, 0);
    }

    @Override
    protected void spawnBabyParticles() {
        for (int i = 0; i < 5; i++) {
            float r = 1.8f * this.getRenderSize() * (.3f + i * .15f), a = (float) ((this.getYRot() + 90) * Math.PI / 180);
            this.level().addParticle(DuneBreath.DUST, this.getX() + r * Math.cos(a), this.getY() + .5 * this.getRenderSize() * .3f, this.getZ() + r * Math.sin(a), 0, 0, 0);
        }
    }
}
