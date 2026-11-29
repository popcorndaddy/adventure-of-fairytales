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
