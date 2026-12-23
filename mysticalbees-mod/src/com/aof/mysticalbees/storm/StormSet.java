package com.aof.mysticalbees.storm;

import com.aof.mysticalbees.sets.Meters;
import com.aof.mysticalbees.sets.SetArmor;
import com.aof.mysticalbees.sets.SetRules;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

/** The full Stormforged set: Storm Dash, no harm from lightning, and Thunder Bees nearby fight for you. */
public class StormSet {
    private static final String LAST_DASH = "mysticalbees_dash", LAST_GUARD = "mysticalbees_bee_guard";

    static boolean full(Player p) { return SetArmor.fullSet(p, SetRules.SetId.STORM); }

    /** Forward on a lightning trail; spends 30 Charge. */
    public static void dash(ServerPlayer p) {
        long now = p.level().getGameTime();
        if (!full(p) || p.isPassenger() || p.isFallFlying() || p.getAbilities().flying || p.isInWater()) return;
        if (!StormRules.dashAllowed(Meters.charge(p), now, p.getPersistentData().getLong(LAST_DASH), p.onGround())) return;
        Meters.spendCharge(p, StormRules.DASH_COST);
        p.getPersistentData().putLong(LAST_DASH, now);
        Vec3 look = p.getLookAngle().multiply(1, 0, 1);
        look = look.lengthSqr() > 1e-4 ? look.normalize() : new Vec3(0, 0, 1);
        Vec3 from = p.position().add(0, 0.9, 0);
        p.setDeltaMovement(look.x * StormRules.DASH_SPEED, 0.25, look.z * StormRules.DASH_SPEED);
        p.hurtMarked = true;   // sends the new motion to the player's client
        p.fallDistance = 0;
        ServerLevel level = p.serverLevel();
        List<Vec3[]> trail = new ArrayList<>();
        Vec3 a = from;
        for (int i = 1; i <= 4; i++) {
            Vec3 b = from.add(look.scale(i * 1.1)).add((level.random.nextDouble() - 0.5) * 0.5, (level.random.nextDouble() - 0.5) * 0.4, (level.random.nextDouble() - 0.5) * 0.5);
            trail.add(new Vec3[]{a, b});
            a = b;
        }
        com.aof.mysticalbees.net.MBNetwork.sendBolts(level, from, trail);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, from.x, from.y, from.z, 14, 0.3, 0.4, 0.3, 0.2);
        level.playSound(null, from.x, from.y, from.z, SoundEvents.TRIDENT_RIPTIDE_1, SoundSource.PLAYERS, 0.8f, 1.4f);
    }

    /** Lightning does the full set no harm (Charge still fills: StormAbilities.onStruck runs first). */
    @SubscribeEvent(priority = EventPriority.LOW)
    public void onStruck(EntityStruckByLightningEvent e) {
        if (e.getEntity() instanceof Player p && full(p)) e.setCanceled(true);
    }

    @SubscribeEvent
    public void onAttacked(LivingAttackEvent e) {
        if (e.getEntity() instanceof Player p && e.getSource().is(DamageTypes.LIGHTNING_BOLT) && full(p)) e.setCanceled(true);
    }

    /** Storm guard: Thunder Bees within 16 blocks of a full-set wearer strike whatever hostile hurts them. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onWearerHurt(LivingHurtEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !full(p) || !(e.getSource().getEntity() instanceof LivingEntity attacker)) return;
        if (!StormAbilities.validTarget(attacker)) return;
        long now = p.level().getGameTime();
        if (now - p.getPersistentData().getLong(LAST_GUARD) < com.aof.mysticalbees.species.jobs.JobRules.GUARD_COOLDOWN / 2) return;
        ServerLevel level = p.serverLevel();
        var type = com.aof.mysticalbees.species.SpeciesItems.THUNDER_BEE.get();
        List<Bee> bees = level.getEntitiesOfClass(Bee.class, new AABB(p.blockPosition()).inflate(StormRules.GUARD_RANGE), b -> b.getType() == type && b.isAlive());
        if (bees.isEmpty()) return;
        p.getPersistentData().putLong(LAST_GUARD, now);
        List<Vec3[]> segs = new ArrayList<>();
        Vec3 at = StormAbilities.mid(attacker);
        for (Bee b : bees.subList(0, Math.min(3, bees.size()))) segs.add(new Vec3[]{b.position().add(0, 0.2, 0), at});
        com.aof.mysticalbees.net.MBNetwork.sendBolts(level, at, segs);
        attacker.invulnerableTime = 0;
        attacker.hurt(level.damageSources().lightningBolt(), 6.0f * segs.size());
        level.playSound(null, at.x, at.y, at.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.NEUTRAL, 0.6f, 1.8f);
    }
}
