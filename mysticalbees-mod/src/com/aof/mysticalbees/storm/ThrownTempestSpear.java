package com.aof.mysticalbees.storm;

import com.aof.mysticalbees.sets.MeterRules;
import com.aof.mysticalbees.sets.Meters;
import com.aof.mysticalbees.sets.SetWeapons;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** The thrown Tempest Spear. Works like a trident with Loyalty III built in; if the thrower is gone it drops as an item. */
public class ThrownTempestSpear extends AbstractArrow {
    private static final int RETURN_SPEED = 3;
    private ItemStack spear = ItemStack.EMPTY;
    private boolean dealtDamage, calledLightning;
    private int returnTicks;

    public ThrownTempestSpear(EntityType<? extends ThrownTempestSpear> type, Level level) { super(type, level); }

    public ThrownTempestSpear(Level level, LivingEntity owner, ItemStack stack) {
        super(com.aof.mysticalbees.species.MBEntities.TEMPEST_SPEAR.get(), owner, level);
        this.spear = stack.copy();
    }

    public ItemStack spear() { return spear; }

    @Override protected ItemStack getPickupItem() { return spear.copy(); }
    @Override protected SoundEvent getDefaultHitGroundSoundEvent() { return SoundEvents.TRIDENT_HIT_GROUND; }
    @Override protected float getWaterInertia() { return 0.99f; }
    @Override public boolean shouldRender(double x, double y, double z) { return true; }

    @Override public void tick() {
        if (inGroundTime > 4) dealtDamage = true;
        Entity owner = getOwner();
        if (dealtDamage || isNoPhysics()) {
            if (owner == null || !owner.isAlive() || owner.isSpectator() || owner.level() != level()) {
                // nobody to return to: leave it on the ground where it is
                if (!level().isClientSide && pickup == Pickup.ALLOWED) spawnAtLocation(getPickupItem(), 0.1f);
                discard();
                return;
            }
            setNoPhysics(true);
            Vec3 to = owner.getEyePosition().subtract(position());
            setPosRaw(getX(), getY() + to.y * 0.015 * RETURN_SPEED, getZ());
            if (level().isClientSide) yOld = getY();
            setDeltaMovement(getDeltaMovement().scale(0.95).add(to.normalize().scale(0.05 * RETURN_SPEED)));
            if (returnTicks++ == 0) playSound(SoundEvents.TRIDENT_RETURN, 10.0f, 1.0f);
        }
        super.tick();
    }

    @Override protected EntityHitResult findHitEntity(Vec3 a, Vec3 b) { return dealtDamage ? null : super.findHitEntity(a, b); }

    @Override protected void onHitEntity(EntityHitResult r) {
        Entity target = r.getEntity();
        Entity owner = getOwner();
        DamageSource src = damageSources().trident(this, owner == null ? this : owner);
        dealtDamage = true;
        if (target.hurt(src, SetWeapons.SPEAR_THROWN_DAMAGE) && target instanceof LivingEntity le) {
            if (owner instanceof LivingEntity lo) { net.minecraft.world.item.enchantment.EnchantmentHelper.doPostHurtEffects(le, lo); net.minecraft.world.item.enchantment.EnchantmentHelper.doPostDamageEffects(lo, le); }
            doPostHurtEffects(le);
        }
        setDeltaMovement(getDeltaMovement().multiply(-0.01, -0.1, -0.01));
        strike(target.position());
        if (owner instanceof ServerPlayer sp && target instanceof LivingEntity le && StormAbilities.validTarget(le))
            Meters.addCharge(sp, MeterRules.chargeGain(MeterRules.Source.HIT, level().isRainingAt(sp.blockPosition())));
        playSound(SoundEvents.TRIDENT_HIT, 1.0f, 1.0f);
    }

    @Override protected void onHitBlock(BlockHitResult r) {
        super.onHitBlock(r);
        strike(r.getLocation());
    }

    /** At full Charge the first landing calls down a lightning bolt and spends the Charge. */
    private void strike(Vec3 at) {
        if (calledLightning || !(level() instanceof ServerLevel sl) || !(getOwner() instanceof ServerPlayer sp)) return;
        calledLightning = true;
        if (!StormRules.spearCallsLightning(Meters.charge(sp)) || !Meters.spendCharge(sp, MeterRules.CHARGE_MAX)) return;
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(sl);
        if (bolt == null) return;
        bolt.moveTo(at);
        bolt.setCause(sp);
        sl.addFreshEntity(bolt);
    }

    @Override protected boolean tryPickup(Player p) {
        return super.tryPickup(p) || isNoPhysics() && ownedBy(p) && p.getInventory().add(getPickupItem());
    }
    @Override public void playerTouch(Player p) { if (ownedBy(p) || getOwner() == null) super.playerTouch(p); }
    @Override protected void tickDespawn() { if (pickup != Pickup.ALLOWED) super.tickDespawn(); }

    @Override public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        if (t.contains("Spear", 10)) spear = ItemStack.of(t.getCompound("Spear"));
        dealtDamage = t.getBoolean("DealtDamage");
        calledLightning = t.getBoolean("Called");
    }
    @Override public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.put("Spear", spear.save(new CompoundTag()));
        t.putBoolean("DealtDamage", dealtDamage);
        t.putBoolean("Called", calledLightning);
    }
}
