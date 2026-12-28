package com.aof.mysticalbees.combos;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.EnumSet;
import java.util.UUID;

/**
 * A ghost bee from the Raise Swarm spell (the start of the necromancy path; owner, 22 Dec: look B, soul light with the
 * Grave Bee's bones). It stings what its caster fights, or the nearest hostile mob near them, for 15 seconds, then
 * fades. Its stings don't kill it. It never targets its caster, other players, pets or anything they own, takes no
 * hive and drops nothing.
 */
public class GhostBee extends Bee {
    /** How long a ghost bee lasts (15 seconds), and how far from its caster it looks for enemies. */
    public static final int LIFE = 300, SEEK = 16;

    /** True for Ars Nouveau's Summon Swarm: a living bee of golden light, not a ghost (drawn and sparkling differently). */
    public static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> CONJURED =
            net.minecraft.network.syncher.SynchedEntityData.defineId(GhostBee.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
    private UUID owner;
    private float damage = 2F;
    private int life = LIFE;

    public GhostBee(EntityType<? extends Bee> type, Level level) {
        super(type, level);
        xpReward = 0;
    }

    public void setup(LivingEntity caster, float stingDamage) {
        owner = caster.getUUID();
        damage = stingDamage;
    }

    /** Raise {@code n} ghost bees in a ring around {@code owner} that fight for it for {@code lifeTicks}. */
    public static void summon(ServerLevel sl, LivingEntity owner, int n, float stingDamage, int lifeTicks) {
        summon(sl, owner, n, stingDamage, lifeTicks, false);
    }

    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(CONJURED, false); }
    public boolean conjured() { return entityData.get(CONJURED); }

    /** As {@link #summon(ServerLevel, LivingEntity, int, float, int)}; conjured bees are golden and sparkle with wax, not soul fire. */
    public static void summon(ServerLevel sl, LivingEntity owner, int n, float stingDamage, int lifeTicks, boolean conjured) {
        for (int i = 0; i < n; i++) {
            GhostBee bee = com.aof.mysticalbees.species.MBEntities.GHOST_BEE.get().create(sl);
            if (bee == null) continue;
            double a = Math.PI * 2 * i / Math.max(1, n) + owner.getYRot() * Math.PI / 180;
            bee.moveTo(owner.getX() + Math.cos(a) * 1.5, owner.getY() + 1.2 + sl.getRandom().nextDouble() * 0.6,
                    owner.getZ() + Math.sin(a) * 1.5, owner.getYRot(), 0);
            bee.setup(owner, stingDamage);
            bee.life = lifeTicks;
            bee.entityData.set(CONJURED, conjured);
            sl.addFreshEntity(bee);
            sl.sendParticles(conjured ? net.minecraft.core.particles.ParticleTypes.WAX_ON : net.minecraft.core.particles.ParticleTypes.SOUL,
                    bee.getX(), bee.getY(), bee.getZ(), 5, 0.15, 0.15, 0.15, 0.03);
        }
    }

    public LivingEntity owner() {
        if (owner == null || !(level() instanceof ServerLevel sl)) return null;
        return sl.getEntity(owner) instanceof LivingEntity e ? e : null;
    }

    /** Bee's own goals are made (its code expects them) and then replaced with a summon's. */
    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.removeAllGoals(g -> true);
        targetSelector.removeAllGoals(g -> true);
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.4, true));
        goalSelector.addGoal(2, new StayNearOwner());
        targetSelector.addGoal(1, new OwnersFight());
    }

    /** Never someone on the caster's side. */
    boolean friendly(LivingEntity e) {
        LivingEntity o = owner();
        if (e == o || e instanceof Player || e instanceof GhostBee) return true;
        if (e instanceof TamableAnimal t && t.isTame()) return true;
        if (e instanceof OwnableEntity oe && oe.getOwnerUUID() != null) return true;
        return o != null && e.isAlliedTo(o);
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return !friendly(target) && super.canAttack(target);
    }

    /** Anything that tells a bee to attack (a broken hive angers every bee near it) is ignored for a friend. */
    @Override
    public void setTarget(LivingEntity target) {
        super.setTarget(target != null && friendly(target) ? null : target);
    }

    /** A sting that doesn't cost the ghost its life (a living bee dies after stinging). */
    @Override
    public boolean doHurtTarget(Entity target) {
        if (target instanceof LivingEntity le && friendly(le)) return false;
        boolean hit = target.hurt(damageSources().mobAttack(this), damage);
        if (hit) {
            playSound(SoundEvents.BEE_STING, 1.0F, 1.2F);
            if (level() instanceof ServerLevel sl)
                sl.sendParticles(ParticleTypes.SOUL, target.getX(), target.getY() + target.getBbHeight() * 0.6, target.getZ(), 2, 0.2, 0.2, 0.2, 0.01);
        }
        return hit;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (random.nextInt(4) == 0)
                level().addParticle(conjured() ? ParticleTypes.WAX_ON : ParticleTypes.SOUL_FIRE_FLAME, getX() + (random.nextDouble() - 0.5) * 0.3, getY() + 0.2,
                        getZ() + (random.nextDouble() - 0.5) * 0.3, 0, -0.01, 0);
            return;
        }
        LivingEntity o = owner();
        if (--life <= 0 || o == null || !o.isAlive()) {
            ((ServerLevel) level()).sendParticles(conjured() ? ParticleTypes.WAX_OFF : ParticleTypes.SOUL, getX(), getY() + 0.3, getZ(), 6, 0.2, 0.2, 0.2, 0.02);
            playSound(conjured() ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.SOUL_ESCAPE, 0.6F, 1.3F);
            discard();
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) { return InteractionResult.PASS; }

    @Override
    public boolean isFood(net.minecraft.world.item.ItemStack stack) { return false; }

    @Override
    public boolean removeWhenFarAway(double distance) { return true; }

    /** Ghost bees are never saved: one loaded from a save is gone at once. */
    @Override
    public boolean shouldBeSaved() { return false; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (owner != null) tag.putUUID("GhostOwner", owner);
        tag.putInt("GhostLife", life);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("GhostOwner")) owner = tag.getUUID("GhostOwner");
        if (tag.contains("GhostLife")) life = tag.getInt("GhostLife");
    }

    /** Targets what the caster just hit, then whatever hurt the caster, then the nearest hostile mob near them. */
    class OwnersFight extends Goal {
        private int wait;

        OwnersFight() { setFlags(EnumSet.of(Flag.TARGET)); }

        /** Counts its own calls: canUse only runs on full AI ticks ((tick + id) even), so a tickCount check skipped odd ids. */
        @Override
        public boolean canUse() {
            if (wait > 0) { wait--; return false; }
            wait = com.aof.mysticalbees.soul.SoulRules.GHOST_RETARGET_WAIT;
            LivingEntity t = getTarget();
            return t == null || !t.isAlive() || friendly(t);
        }

        @Override
        public void start() {
            LivingEntity o = owner();
            if (o == null) return;
            LivingEntity pick = null;
            for (LivingEntity c : new LivingEntity[]{o.getLastHurtMob(), o.getLastHurtByMob()})
                if (c != null && c.isAlive() && !friendly(c) && c.distanceToSqr(o) < SEEK * SEEK) { pick = c; break; }
            if (pick == null) {
                double best = Double.MAX_VALUE;
                for (Mob m : level().getEntitiesOfClass(Mob.class, o.getBoundingBox().inflate(SEEK), m -> m instanceof Enemy && m.isAlive() && !friendly(m))) {
                    double d = m.distanceToSqr(o);
                    if (d < best) { best = d; pick = m; }
                }
            }
            setTarget(pick);
        }
    }

    /** With nothing to sting, it hovers near its caster. */
    class StayNearOwner extends Goal {
        StayNearOwner() { setFlags(EnumSet.of(Flag.MOVE)); }

        @Override
        public boolean canUse() {
            LivingEntity o = owner();
            return getTarget() == null && o != null && distanceToSqr(o) > 9;
        }

        @Override
        public void tick() {
            LivingEntity o = owner();
            if (o != null) getNavigation().moveTo(o.getX(), o.getY() + 1.5, o.getZ(), 1.2);
        }
    }
}
