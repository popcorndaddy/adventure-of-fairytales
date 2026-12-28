package com.aof.mysticalbees.spells;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

/**
 * A stinger from the Stinger Volley spell: a small, fast dart that flies a little flatter than an arrow, poisons what it
 * hits for 3 seconds and can't be picked up. One that misses breaks a second after it sticks.
 */
public class Stinger extends AbstractArrow {
    public static final int POISON_TICKS = 60, STUCK_TICKS = 20;

    public Stinger(EntityType<? extends Stinger> type, Level level) { super(type, level); pickup = Pickup.DISALLOWED; }

    public Stinger(EntityType<? extends Stinger> type, LivingEntity shooter, Level level) {
        super(type, shooter, level);
        pickup = Pickup.DISALLOWED;
    }

    @Override protected ItemStack getPickupItem() { return ItemStack.EMPTY; }
    @Override protected SoundEvent getDefaultHitGroundSoundEvent() { return SoundEvents.BEE_STING; }

    @Override protected void doPostHurtEffects(LivingEntity target) {
        super.doPostHurtEffects(target);
        target.addEffect(new MobEffectInstance(MobEffects.POISON, POISON_TICKS, 0), getEffectSource());
    }

    @Override protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (!level().isClientSide) discard();
    }

    @Override public void tick() {
        super.tick();
        if (!level().isClientSide && inGround && inGroundTime > STUCK_TICKS) discard();
        else if (!inGround && !isNoGravity()) setDeltaMovement(getDeltaMovement().add(0, 0.025, 0));   // a flatter flight than an arrow's
    }
}
