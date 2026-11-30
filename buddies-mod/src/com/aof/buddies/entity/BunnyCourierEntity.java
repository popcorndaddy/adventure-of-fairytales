package com.aof.buddies.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * The Bunny Courier. Wanders and hops about; tame him with carrots and he follows you,
 * sits when told to, toots his horn now and then, and hands you a letter when you sneak + right-click him.
 */
public class BunnyCourierEntity extends TamableAnimal implements GeoEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.bunny_courier.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.bunny_courier.walk");
    private static final RawAnimation RUN = RawAnimation.begin().thenLoop("animation.bunny_courier.run");
    private static final RawAnimation SPRINT = RawAnimation.begin().thenLoop("animation.bunny_courier.courier_sprint");
    private static final Ingredient FOOD = Ingredient.of(Items.CARROT, Items.GOLDEN_CARROT);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int hornCooldown = 600;

    // ---- messenger: brings a lost letter to one player, then runs off and vanishes
    private java.util.UUID messengerFor;
    private String letter;
    private int stage, stageTicks, lifeTicks;           // 0 running in, 1 handing over, 2 leaving
    private boolean blewHorn;
    private net.minecraft.world.phys.Vec3 fleeTo;

    public boolean isMessenger() { return messengerFor != null; }
    public boolean isFor(Player p) { return p.getUUID().equals(messengerFor); }

    /** Sets him up to deliver {@code letter} to {@code player}. */
    public void makeMessenger(Player player, String letter) {
        this.messengerFor = player.getUUID();
        this.letter = letter;
        this.stage = 0; this.stageTicks = 0; this.lifeTicks = 0; this.blewHorn = false;
        setPersistenceRequired();
        goalSelector.disableControlFlag(net.minecraft.world.entity.ai.goal.Goal.Flag.MOVE);
    }

    private void messengerTick() {
        lifeTicks++; stageTicks++;
        Player p = messengerFor == null ? null : level().getPlayerByUUID(messengerFor);
        // the player left, died or changed dimension: the letter stays waiting and a new courier comes later
        if (p == null || !p.isAlive() || p.level() != level() || lifeTicks > 20 * 120) { discard(); return; }
        double d = distanceTo(p);
        if (stage == 0) {
            if (!blewHorn && d < 7) {
                blewHorn = true;
                navigation.stop();
                getLookControl().setLookAt(p, 30, 30);
                triggerAnim("main", "horn");
                playHorn();
                stageTicks = -30;                 // a moment to toot before the last few steps
                return;
            }
            if (stageTicks < 0) { getLookControl().setLookAt(p, 30, 30); return; }
            if (d < 2.2) { navigation.stop(); stage = 1; stageTicks = 0; triggerAnim("main", "letter"); return; }
            if (stageTicks % 10 == 0) navigation.moveTo(p, d > 10 ? 1.6 : 1.25);
            // can't find a way to you (water, cliffs, a cave): hop over closer
            if (lifeTicks > 20 * 40 && lifeTicks % 100 == 0) {
                var spot = com.aof.buddies.courier.Couriers.spotNear((ServerLevel) level(), p, 3, 5, false);
                if (spot != null) teleportTo(spot.x, spot.y, spot.z);
            }
            return;
        }
        if (stage == 1) {
            navigation.stop();
            getLookControl().setLookAt(p, 30, 30);
            setYRot((float) (net.minecraft.util.Mth.atan2(p.getZ() - getZ(), p.getX() - getX()) * (180 / Math.PI)) - 90f);
            yBodyRot = getYRot();
            if (stageTicks == 26) {
                // the letter changes hands: the pack's story script turns this into the page and its fanfare
                net.minecraft.nbt.ListTag got = p.getPersistentData().getList("fairytale_delivered", net.minecraft.nbt.Tag.TAG_STRING);
                got.add(net.minecraft.nbt.StringTag.valueOf(letter));
                p.getPersistentData().put("fairytale_delivered", got);
                playSound(SoundEvents.BOOK_PAGE_TURN, 1.0f, 1.0f);
                if (level() instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 1, getZ(), 6, 0.3, 0.3, 0.3, 0);
            }
            if (stageTicks >= 46) {                // the hand-off animation is 2.3 s
                stage = 2; stageTicks = 0;
                net.minecraft.world.phys.Vec3 away = position().subtract(p.position()).multiply(1, 0, 1);
                if (away.lengthSqr() < 1e-3) away = new net.minecraft.world.phys.Vec3(1, 0, 0);
                fleeTo = position().add(away.normalize().scale(28));
            }
            return;
        }
        // leaving: run off, and vanish once you're not looking (or he's well away)
        if (stageTicks % 10 == 0 && fleeTo != null) navigation.moveTo(fleeTo.x, fleeTo.y, fleeTo.z, 1.6);
        net.minecraft.world.phys.Vec3 look = p.getViewVector(1f);
        net.minecraft.world.phys.Vec3 to = position().add(0, 0.6, 0).subtract(p.getEyePosition()).normalize();
        boolean unseen = look.dot(to) < 0.35 || !p.hasLineOfSight(this);
        if ((unseen && d > 6 && stageTicks > 20) || d > 28 || stageTicks > 20 * 20) discard();
    }

    @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource src, float amount) {
        boolean r = super.hurt(src, amount);
        if (r && isMessenger() && isAlive() && stage < 2) {   // spooked: drop the errand and bolt (the letter will come again)
            stage = 2; stageTicks = 0;
            fleeTo = position().add(position().subtract(src.getSourcePosition() != null ? src.getSourcePosition() : position().add(1, 0, 0)).multiply(1, 0, 1).normalize().scale(28));
        }
        return r;
    }

    @Override public boolean removeWhenFarAway(double d) { return isMessenger() || super.removeWhenFarAway(d); }
    @Override public boolean shouldBeSaved() { return !isMessenger() && super.shouldBeSaved(); }

    public BunnyCourierEntity(EntityType<? extends TamableAnimal> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return TamableAnimal.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 1.5));
        goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.25, 6, 2, false));
        goalSelector.addGoal(4, new TemptGoal(this, 1.1, FOOD, false));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (isMessenger()) return InteractionResult.PASS;
        if (level().isClientSide) return isOwnedBy(player) || (!isTame() && FOOD.test(held)) ? InteractionResult.CONSUME : InteractionResult.PASS;
        if (!isTame() && FOOD.test(held)) {
            if (!player.getAbilities().instabuild) held.shrink(1);
            if (random.nextInt(3) == 0) {
                tame(player);
                navigation.stop();
                setOrderedToSit(false);
                level().broadcastEntityEvent(this, (byte) 7);
                triggerAnim("main", "horn");
                playHorn();
            } else level().broadcastEntityEvent(this, (byte) 6);
            return InteractionResult.SUCCESS;
        }
        if (isOwnedBy(player)) {
            if (FOOD.test(held) && getHealth() < getMaxHealth()) {
                if (!player.getAbilities().instabuild) held.shrink(1);
                heal(6);
                return InteractionResult.SUCCESS;
            }
            if (player.isShiftKeyDown()) {
                triggerAnim("main", "letter");
                playSound(SoundEvents.BOOK_PAGE_TURN, 1.0f, 1.1f);
                return InteractionResult.SUCCESS;
            }
            setOrderedToSit(!isOrderedToSit());
            navigation.stop();
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    private void playHorn() {
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.NOTE_BLOCK_DIDGERIDOO.get(), SoundSource.NEUTRAL, 0.6f, 1.6f);
        if (level() instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.NOTE, getX(), getY() + 1.0, getZ(), 2, 0.2, 0.1, 0.2, 0.5);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && isMessenger()) { messengerTick(); return; }
        if (!level().isClientSide && --hornCooldown <= 0) {
            hornCooldown = 900 + random.nextInt(1800);
            if (getDeltaMovement().horizontalDistanceSqr() < 1e-4) { triggerAnim("main", "horn"); playHorn(); }
        }
    }

    @Override public boolean isFood(ItemStack stack) { return false; }
    @Override public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) { return null; }
    @Override public boolean canBeLeashed(Player p) { return true; }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 4, state -> {
            if (state.isMoving()) {
                double sp = getDeltaMovement().horizontalDistance();
                return state.setAndContinue(sp > 0.16 ? SPRINT : sp > 0.1 ? RUN : WALK);
            }
            return state.setAndContinue(IDLE);
        }).triggerableAnim("horn", RawAnimation.begin().thenPlay("animation.bunny_courier.horn_blow"))
          .triggerableAnim("letter", RawAnimation.begin().thenPlay("animation.bunny_courier.letter_handoff")));
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
