package com.aof.mysticalbees.soul;

import com.aof.mysticalbees.combos.GhostBee;
import com.aof.mysticalbees.sets.MeterRules;
import com.aof.mysticalbees.sets.Meters;
import com.aof.mysticalbees.sets.SetArmor;
import com.aof.mysticalbees.sets.SetRules;
import com.aof.mysticalbees.sets.SetShield;
import com.aof.mysticalbees.sets.SetWeapon;
import com.aof.mysticalbees.storm.StormAbilities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Soulforged on the server: Souls, the scythe's sweep, the bow's wisps, the Bone Ward and Last Breath. */
public class SoulAbilities {
    private static final String SWING = "mysticalbees_soul_swing", WAILING = "mysticalbees_wailing", LAST_BREATH = "mysticalbees_last_breath";
    private static boolean sweeping;

    static boolean full(Player p) { return SetArmor.fullSet(p, SetRules.SetId.SOUL); }

    /** Holding a Soulforged weapon or shield, or wearing any Soulforged piece. */
    static boolean soulGear(Player p) {
        for (var st : java.util.List.of(p.getMainHandItem(), p.getOffhandItem()))
            if (st.getItem() instanceof SetWeapon w && w.setId() == SetRules.SetId.SOUL) return true;
        return SetArmor.pieces(p, SetRules.SetId.SOUL) > 0;
    }

    /** Add Souls; the gain that fills the meter lets the souls out as 3 ghost bees for 15 seconds and empties it. */
    static void gainSouls(ServerPlayer p, int n) {
        Meters.addSouls(p, n);
        if (Meters.souls(p) >= MeterRules.SOULS_MAX) {
            Meters.spendSouls(p, MeterRules.SOULS_MAX);
            GhostBee.summon(p.serverLevel(), p, SoulRules.FULL_BURST_BEES, SoulRules.BEE_STING, SoulRules.BURST_TICKS);
            p.level().playSound(null, p.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.2f, 0.7f);
        }
    }

    @SubscribeEvent public void onSwing(AttackEntityEvent e) {
        e.getEntity().getPersistentData().putFloat(SWING, e.getEntity().getAttackStrengthScale(0.5f));
    }

    /** Scythe: a full swing also cuts every hostile in a wide arc in front of you, and heals you 1 health for each mob hit (at most 3). */
    @SubscribeEvent(priority = EventPriority.LOW)
    public void onHurt(LivingHurtEvent e) {
        if (sweeping || !(e.getSource().getDirectEntity() instanceof ServerPlayer p) || !(p.getMainHandItem().getItem() instanceof SoulScythe)) return;
        LivingEntity first = e.getEntity();
        if (!(p.level() instanceof ServerLevel level) || !StormAbilities.validTarget(first)) return;
        int hit = 1;
        if (p.getPersistentData().getFloat(SWING) > 0.9f) {
            Vec3 look = p.getLookAngle().multiply(1, 0, 1).normalize();
            sweeping = true;
            try {
                for (LivingEntity m : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(SoulRules.SCYTHE_REACH, 1, SoulRules.SCYTHE_REACH),
                        StormAbilities::validTarget)) {
                    if (m == first || m.distanceToSqr(p) > SoulRules.SCYTHE_REACH * SoulRules.SCYTHE_REACH) continue;
                    Vec3 to = m.position().subtract(p.position()).multiply(1, 0, 1);
                    if (to.lengthSqr() > 1e-4 && to.normalize().dot(look) < 0.2) continue;   // only the arc in front
                    m.hurt(level.damageSources().playerAttack(p), e.getAmount() * 0.75f);
                    hit++;
                }
            } finally {
                sweeping = false;
            }
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, p.getX() + look.x * 1.4, p.getY(0.6), p.getZ() + look.z * 1.4, 1, 0, 0, 0, 0);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.getX() + look.x * 1.6, p.getY(0.6), p.getZ() + look.z * 1.6, 10, 0.9, 0.2, 0.9, 0.02);
            level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0f, 0.7f);
        }
        p.heal(SoulRules.swingHeal(hit));
    }

    /** Kills give Souls: 1 for anyone with Soulforged gear, 2 for a Soul Scythe kill. */
    @SubscribeEvent
    public void onKill(LivingDeathEvent e) {
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || !(e.getEntity() instanceof net.minecraft.world.entity.monster.Enemy) || !soulGear(p)) return;
        boolean scythe = e.getSource().getDirectEntity() == p && p.getMainHandItem().getItem() instanceof SoulScythe;
        gainSouls(p, MeterRules.soulGain(scythe ? MeterRules.SoulSource.SCYTHE_KILL : MeterRules.SoulSource.KILL));
    }

    /** Bone Ward: a blocked hit gives a Soul. */
    @SubscribeEvent
    public void onShieldBlock(ShieldBlockEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && p.getUseItem().getItem() instanceof SetShield s && s.setId() == SetRules.SetId.SOUL)
            gainSouls(p, MeterRules.soulGain(MeterRules.SoulSource.BLOCK));
    }

    /** Arrows fired from the Wailing Bow are marked when they leave it. */
    @SubscribeEvent
    public void onArrow(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide() || !(e.getEntity() instanceof AbstractArrow a) || a.tickCount != 0) return;
        if (a.getOwner() instanceof Player p && (p.getMainHandItem().getItem() instanceof WailingBow || p.getOffhandItem().getItem() instanceof WailingBow))
            a.getPersistentData().putBoolean(WAILING, true);
    }

    /** A marked arrow that hits a mob leaves a soul wisp behind to hunt the next one. */
    @SubscribeEvent
    public void onArrowHit(ProjectileImpactEvent e) {
        if (!(e.getProjectile() instanceof AbstractArrow a) || !a.getPersistentData().getBoolean(WAILING) || !(a.level() instanceof ServerLevel level)) return;
        if (!(e.getRayTraceResult() instanceof EntityHitResult hit)) return;
        a.getPersistentData().putBoolean(WAILING, false);   // one wisp an arrow, even if it pierces
        Entity t = hit.getEntity();
        SoulWisp.spawn(level, t.position().add(0, t.getBbHeight() + 0.3, 0), a.getOwner(), t);
    }

    /** Last Breath (full set): a killing blow leaves you at 4 hearts instead, once every 5 minutes, and lets the ghost bees out.
     *  It runs after other mods' death saves and never when a totem already caught the hit (vanilla totems stop the death event). */
    @SubscribeEvent(priority = EventPriority.LOW)
    public void onDeath(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        long now = p.level().getGameTime();
        long last = p.getPersistentData().contains(LAST_BREATH) ? p.getPersistentData().getLong(LAST_BREATH) : -1;
        if (!SoulRules.lastBreath(full(p), now, last, false)) return;
        e.setCanceled(true);
        p.getPersistentData().putLong(LAST_BREATH, now);
        p.setHealth(SoulRules.LAST_BREATH_HEALTH);
        p.clearFire();
        ServerLevel level = p.serverLevel();
        level.sendParticles(ParticleTypes.SOUL, p.getX(), p.getY(1.0), p.getZ(), 40, 0.6, 0.8, 0.6, 0.08);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY(0.5), p.getZ(), 30, 0.8, 0.6, 0.8, 0.05);
        level.playSound(null, p.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.8f, 0.6f);
        level.playSound(null, p.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.2f, 0.5f);
        GhostBee.summon(level, p, SoulRules.FULL_BURST_BEES, SoulRules.BEE_STING, SoulRules.BURST_TICKS);
        p.displayClientMessage(Component.translatable("message.mysticalbees.last_breath"), true);
    }
}
