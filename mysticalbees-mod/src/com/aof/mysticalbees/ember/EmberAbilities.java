package com.aof.mysticalbees.ember;

import com.aof.mysticalbees.sets.Meters;
import com.aof.mysticalbees.sets.SetArmor;
import com.aof.mysticalbees.sets.SetRules;
import com.aof.mysticalbees.sets.SetShield;
import com.aof.mysticalbees.sets.SetWeapon;
import com.aof.mysticalbees.storm.StormAbilities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;

/** Emberforged on the server: Heat, Flashpoint, the greataxe's burning hits and spin, the Hearth Shield and the Smoulder set. */
public class EmberAbilities {
    static final String FIGHT = "mysticalbees_ember_fight";
    /** Set while this class deals its own damage (the greataxe's spin, the Flashpoint ring), so those hits don't count as melee hits. */
    private static boolean quiet;
    /** Set during a Flashpoint, so the mobs its ring sets alight don't refill the bar it just emptied. */
    private static boolean erupting;

    static boolean full(Player p) { return SetArmor.fullSet(p, SetRules.SetId.EMBER); }

    /** Holding an Emberforged weapon or shield, or wearing any Emberforged piece. */
    static boolean emberGear(Player p) {
        for (var st : List.of(p.getMainHandItem(), p.getOffhandItem()))
            if (st.getItem() instanceof SetWeapon w && w.setId() == SetRules.SetId.EMBER) return true;
        return SetArmor.pieces(p, SetRules.SetId.EMBER) > 0;
    }

    static void fought(Player p) { p.getPersistentData().putLong(FIGHT, p.level().getGameTime()); }

    static void gain(ServerPlayer p, EmberRules.HeatSource s) {
        if (erupting || !emberGear(p)) return;
        Meters.addHeat(p, EmberRules.heatGain(s));
        fought(p);
    }

    /** Something of the player's set a mob alight that wasn't burning: +4 Heat. */
    public static void ignited(ServerPlayer p) { gain(p, EmberRules.HeatSource.IGNITE); }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onHurt(LivingHurtEvent e) {
        DamageSource src = e.getSource();
        LivingEntity hurt = e.getEntity();
        // the wearer: Smoulder sets melee attackers alight; any hit keeps the fight going
        if (hurt instanceof ServerPlayer wearer && emberGear(wearer)) {
            fought(wearer);
            if (full(wearer) && src.getDirectEntity() instanceof LivingEntity attacker && attacker != wearer && !(attacker instanceof Player))
                attacker.setSecondsOnFire(EmberRules.SMOULDER_FIRE_SECONDS);
        }
        if (quiet || !(src.getEntity() instanceof ServerPlayer p) || !StormAbilities.validTarget(hurt) || !emberGear(p)) return;
        boolean melee = src.getDirectEntity() == p && src.is(DamageTypes.PLAYER_ATTACK);
        boolean burning = hurt.isOnFire();
        fought(p);
        // Flashpoint: a full bar makes this melee hit erupt, and empties the bar
        if (EmberRules.flashpoint(Meters.heat(p), melee)) {
            Meters.setHeat(p, 0);
            e.setAmount(e.getAmount() + EmberRules.FLASH_DAMAGE);
            hurt.setSecondsOnFire(EmberRules.FLASH_FIRE_SECONDS);
            flashpoint(p, hurt);
            return;
        }
        if (burning && (melee || src.getDirectEntity() instanceof AbstractArrow)) gain(p, EmberRules.HeatSource.HIT_BURNING);
        if (melee && p.getMainHandItem().getItem() instanceof EmberAxe) {
            hurt.setSecondsOnFire(EmberRules.AXE_FIRE_SECONDS);
            if (!burning) ignited(p);
        }
    }

    /** The Flashpoint ring: every other hostile within 3 blocks of the target takes 6 damage and burns. */
    static void flashpoint(ServerPlayer p, LivingEntity target) {
        ServerLevel level = p.serverLevel();
        Vec3 c = target.position();
        quiet = true; erupting = true;
        try {
            for (LivingEntity m : level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(EmberRules.FLASH_RADIUS), StormAbilities::validTarget)) {
                if (m == target || m.position().distanceToSqr(c) > EmberRules.FLASH_RADIUS * EmberRules.FLASH_RADIUS) continue;
                m.invulnerableTime = 0;
                m.hurt(level.damageSources().playerAttack(p), EmberRules.FLASH_DAMAGE);
                m.setSecondsOnFire(EmberRules.FLASH_FIRE_SECONDS);
            }
        } finally {
            quiet = false; erupting = false;
        }
        // a ring of fire that reads as one burst: a bright core, then three rings out to the edge, then smoke
        level.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y + 0.6, c.z, 1, 0, 0, 0, 0);
        for (double r = 1; r <= EmberRules.FLASH_RADIUS; r += 1)
            for (int i = 0; i < 16 * r; i++) {
                double a = Math.PI * 2 * i / (16 * r);
                level.sendParticles(ParticleTypes.FLAME, c.x + Math.cos(a) * r, c.y + 0.15, c.z + Math.sin(a) * r, 1, 0, 0.05, 0, 0.02);
            }
        level.sendParticles(ParticleTypes.LAVA, c.x, c.y + 0.5, c.z, 10, 1.2, 0.3, 1.2, 0.2);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, c.x, c.y + 0.5, c.z, 12, 1.5, 0.3, 1.5, 0.02);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.0f, 0.6f);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.5f, 1.4f);
    }

    static final String SPIN_AT = "mysticalbees_spin_at";

    /** The release: the animation starts for everyone in sight, and the hit lands a few ticks later, mid-turn. */
    static void startSpin(ServerPlayer p) {
        p.getPersistentData().putLong(SPIN_AT, p.level().getGameTime() + AxeMotion.HIT_TICK);
        fought(p);
        if (com.aof.mysticalbees.net.MBNetwork.CHANNEL != null)
            com.aof.mysticalbees.net.MBNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> p),
                    new com.aof.mysticalbees.net.EmberSpin(p.getId()));
        p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0f, 0.5f);
    }

    /** The Ember Greataxe's spin: 10 damage to every hostile within 3.5 blocks, all the way round, and 5 seconds of fire.
     *  Each mob it sets alight gives back 4 Heat. */
    public static int spin(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        int hit = 0;
        quiet = true;
        try {
            double r = EmberRules.SPIN_REACH;
            for (LivingEntity m : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(r, 1, r), StormAbilities::validTarget)) {
                Vec3 to = m.position().subtract(p.position());
                if (!EmberRules.inSpin(to.x, to.z)) continue;
                boolean burning = m.isOnFire();
                m.invulnerableTime = 0;
                m.hurt(level.damageSources().playerAttack(p), EmberRules.SPIN_DAMAGE);
                m.setSecondsOnFire(EmberRules.SPIN_FIRE_SECONDS);
                m.knockback(0.5, p.getX() - m.getX(), p.getZ() - m.getZ());
                if (!burning) ignited(p);
                hit++;
            }
        } finally {
            quiet = false;
        }
        fought(p);
        // a ring of fire at the axe's reach, the full way round
        for (int i = 0; i < 40; i++) {
            double a = Math.PI * 2 * i / 40;
            double rr = EmberRules.SPIN_REACH - 0.6;
            level.sendParticles(ParticleTypes.FLAME, p.getX() + Math.cos(a) * rr, p.getY(0.5), p.getZ() + Math.sin(a) * rr, 1, 0.05, 0.08, 0.05, 0.01);
            if (i % 4 == 0) level.sendParticles(ParticleTypes.SWEEP_ATTACK, p.getX() + Math.cos(a) * 1.8, p.getY(0.6), p.getZ() + Math.sin(a) * 1.8, 1, 0, 0, 0, 0);
        }
        level.sendParticles(ParticleTypes.LAVA, p.getX(), p.getY(0.4), p.getZ(), 6, 1.5, 0.2, 1.5, 0.1);
        level.playSound(null, p.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.9f, 0.6f);
        level.playSound(null, p.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.7f, 0.8f);
        return hit;
    }

    /** Hearth Shield: a blocked hit gives Heat and sets the attacker alight. */
    @SubscribeEvent
    public void onShieldBlock(ShieldBlockEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !(p.getUseItem().getItem() instanceof SetShield s) || s.setId() != SetRules.SetId.EMBER) return;
        gain(p, EmberRules.HeatSource.BLOCK);
        Entity by = e.getDamageSource().getDirectEntity() instanceof LivingEntity le ? le : e.getDamageSource().getEntity();
        if (by instanceof LivingEntity le && le != p && !(le instanceof Player)) le.setSecondsOnFire(EmberRules.SHIELD_FIRE_SECONDS);
    }

    /** Smoulder: magma never hurts the full set (Fire Resistance covers it too; this keeps it true if another mod clears the effect). */
    @SubscribeEvent
    public void onAttacked(LivingAttackEvent e) {
        if (e.getEntity() instanceof Player p && e.getSource().is(DamageTypes.HOT_FLOOR) && full(p)) e.setCanceled(true);
    }

    /** Once a second: Heat warms from fire nearby and cools out of a fight; the full set keeps Fire Resistance up. */
    @SubscribeEvent
    public void onTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p)) return;
        if (p.getPersistentData().contains(SPIN_AT) && p.level().getGameTime() >= p.getPersistentData().getLong(SPIN_AT)) {
            p.getPersistentData().remove(SPIN_AT);
            if (p.isAlive()) spin(p);
        }
        if ((p.tickCount + p.getId()) % 20 == 0) second(p);
    }

    /** One second of Heat and Smoulder for this player (public for the self-test). */
    public static void second(ServerPlayer p) {
        boolean gear = emberGear(p);
        int heat = Meters.heat(p);
        if (gear || heat > 0) {
            long now = p.level().getGameTime();
            long last = p.getPersistentData().contains(FIGHT) ? p.getPersistentData().getLong(FIGHT) : -1;
            EmberRules.Surroundings s = gear ? surroundings(p) : EmberRules.Surroundings.NONE;
            Meters.setHeat(p, EmberRules.secondTick(heat, EmberRules.inCombat(now, last), s));
        }
        if (full(p)) {
            MobEffectInstance had = p.getEffect(MobEffects.FIRE_RESISTANCE);
            if (had == null || had.getDuration() < 220)
                p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 260, 0, true, false, true));
        }
    }

    /** In fire or lava, beside fire (lit campfires, fire, lava, magma within 2 blocks), or neither. */
    public static EmberRules.Surroundings surroundings(ServerPlayer p) {
        if (p.isInLava() || p.level().getBlockState(p.blockPosition()).is(BlockTags.FIRE)) return EmberRules.Surroundings.IN_FIRE;
        BlockPos at = p.blockPosition();
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-2, -1, -2), at.offset(2, 1, 2))) {
            BlockState st = p.level().getBlockState(q);
            if (st.is(BlockTags.FIRE) || CampfireBlock.isLitCampfire(st) || st.is(Blocks.MAGMA_BLOCK) || st.getFluidState().is(FluidTags.LAVA))
                return EmberRules.Surroundings.NEAR_FIRE;
        }
        return EmberRules.Surroundings.NONE;
    }
}
