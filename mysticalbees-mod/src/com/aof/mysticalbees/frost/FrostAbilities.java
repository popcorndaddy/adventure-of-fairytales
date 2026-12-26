package com.aof.mysticalbees.frost;

import com.aof.mysticalbees.ember.EmberAbilities;
import com.aof.mysticalbees.ember.EmberRules;
import com.aof.mysticalbees.sets.Meters;
import com.aof.mysticalbees.sets.SetArmor;
import com.aof.mysticalbees.sets.SetRules;
import com.aof.mysticalbees.sets.SetShield;
import com.aof.mysticalbees.sets.SetWeapon;
import com.aof.mysticalbees.storm.StormAbilities;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/** Frostforged on the server: Chill and freezing on mobs, Frost, Frost Shell, the chakram's and crossbow's chilling hits and the Glacier Ward. */
public class FrostAbilities {
    static final String FIGHT = "mysticalbees_frost_fight", SHELL_AT = "mysticalbees_frost_shell", RIMESHOT = "mysticalbees_rimeshot";
    static final String CHILL = "mysticalbees_chill", CHILL_AT = "mysticalbees_chill_at", FROZEN_UNTIL = "mysticalbees_frozen_until";
    /** Mobs frozen right now, held weakly so an unloaded mob is simply forgotten. */
    static final Set<LivingEntity> FROZEN = Collections.newSetFromMap(new WeakHashMap<>());

    static boolean full(Player p) { return SetArmor.fullSet(p, SetRules.SetId.FROST); }

    /** Holding a Frostforged weapon or shield, or wearing any Frostforged piece. */
    static boolean frostGear(Player p) {
        for (var st : List.of(p.getMainHandItem(), p.getOffhandItem()))
            if (st.getItem() instanceof SetWeapon w && w.setId() == SetRules.SetId.FROST) return true;
        return SetArmor.pieces(p, SetRules.SetId.FROST) > 0;
    }

    static void fought(Player p) { p.getPersistentData().putLong(FIGHT, p.level().getGameTime()); }

    static void gain(ServerPlayer p, FrostRules.FrostSource s) {
        if (!frostGear(p)) return;
        Meters.addFrost(p, FrostRules.frostGain(s));
        fought(p);
    }

    static boolean boss(LivingEntity m) { return m.getType().is(Tags.EntityTypes.BOSSES); }

    public static boolean frozen(LivingEntity m) { return FROZEN.contains(m); }

    /** Adds Chill to a hostile mob from the player's gear: +5 Frost, and at three stacks the mob freezes (+10 Frost). */
    public static void chill(ServerPlayer p, LivingEntity m, int add) {
        if (add <= 0 || !m.isAlive() || !StormAbilities.validTarget(m)) return;
        CompoundTag d = m.getPersistentData();
        long now = m.level().getGameTime();
        FrostRules.Chill c = FrostRules.chill(d.getInt(CHILL), d.contains(CHILL_AT) ? d.getLong(CHILL_AT) : -1, now,
                d.contains(FROZEN_UNTIL) ? d.getLong(FROZEN_UNTIL) : -1, add);
        if (frozen(m) || d.contains(FROZEN_UNTIL) && now < d.getLong(FROZEN_UNTIL) + FrostRules.THAW_GRACE_TICKS) return;   // frozen, or just thawed
        d.putInt(CHILL, c.stacks());
        d.putLong(CHILL_AT, now);
        gain(p, FrostRules.FrostSource.CHILL_HIT);
        if (m.level() instanceof ServerLevel sl)
            sl.sendParticles(ParticleTypes.SNOWFLAKE, m.getX(), m.getY(m.getBbHeight() > 1 ? 0.6 : 0.5), m.getZ(), 4 + 3 * c.stacks(), m.getBbWidth() * 0.4, m.getBbHeight() * 0.3, m.getBbWidth() * 0.4, 0.02);
        if (c.freezes()) { freeze(m); gain(p, FrostRules.FrostSource.FREEZE); }
    }

    /** Freezes a mob for 1.5 seconds: it can't move or attack while ice forms round it. Bosses are only slowed. */
    public static void freeze(LivingEntity m) {
        ServerLevel level = (ServerLevel) m.level();
        long now = level.getGameTime();
        if (boss(m)) {
            m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, FrostRules.FREEZE_TICKS, FrostRules.BOSS_SLOW_LEVEL, false, true));
            m.getPersistentData().putLong(FROZEN_UNTIL, now + FrostRules.FREEZE_TICKS);
            level.sendParticles(ParticleTypes.SNOWFLAKE, m.getX(), m.getY(0.5), m.getZ(), 30, m.getBbWidth() * 0.5, m.getBbHeight() * 0.4, m.getBbWidth() * 0.5, 0.05);
            return;
        }
        m.getPersistentData().putLong(FROZEN_UNTIL, now + FrostRules.FREEZE_TICKS);
        m.getPersistentData().putInt(CHILL, 0);
        FROZEN.add(m);
        // Slowness VII stops it walking; the tick below holds it still and stops it attacking
        m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, FrostRules.FREEZE_TICKS, 6, false, false));
        if (m instanceof Mob mob) mob.getNavigation().stop();
        m.setDeltaMovement(0, Math.min(0, m.getDeltaMovement().y), 0);
        // the ice forming: a burst of ice shards and frost round the body, and the crackle of freezing
        BlockParticleOption ice = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState());
        level.sendParticles(ice, m.getX(), m.getY(0.5), m.getZ(), 24, m.getBbWidth() * 0.45, m.getBbHeight() * 0.4, m.getBbWidth() * 0.45, 0.05);
        level.sendParticles(ParticleTypes.SNOWFLAKE, m.getX(), m.getY(0.5), m.getZ(), 20, m.getBbWidth() * 0.5, m.getBbHeight() * 0.4, m.getBbWidth() * 0.5, 0.01);
        level.playSound(null, m.getX(), m.getY(), m.getZ(), SoundEvents.PLAYER_HURT_FREEZE, SoundSource.PLAYERS, 1.0f, 0.7f);
        level.playSound(null, m.getX(), m.getY(), m.getZ(), SoundEvents.GLASS_PLACE, SoundSource.PLAYERS, 0.8f, 1.4f);
    }

    public static void thaw(LivingEntity m) {
        FROZEN.remove(m);
        if (!m.isAlive() || !(m.level() instanceof ServerLevel level)) return;
        m.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        BlockParticleOption ice = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ICE.defaultBlockState());
        level.sendParticles(ice, m.getX(), m.getY(0.5), m.getZ(), 30, m.getBbWidth() * 0.5, m.getBbHeight() * 0.45, m.getBbWidth() * 0.5, 0.15);
        level.playSound(null, m.getX(), m.getY(), m.getZ(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.6f, 1.3f);
    }

    /** Every tick: frozen mobs stay still, shiver with frost and can't light a fuse; each one thaws when its time is up. */
    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || FROZEN.isEmpty()) return;
        for (LivingEntity m : List.copyOf(FROZEN)) {
            long until = m.getPersistentData().getLong(FROZEN_UNTIL);
            if (m.isRemoved() || !m.isAlive() || m.level().getGameTime() >= until) { thaw(m); continue; }
            frozenTick(m);
        }
    }

    static void frozenTick(LivingEntity m) {
        m.setTicksFrozen(Math.max(m.getTicksFrozen(), m.getTicksRequiredToFreeze()));   // the vanilla shiver, and the frost look
        m.setDeltaMovement(0, Math.min(0, m.getDeltaMovement().y), 0);
        if (m instanceof Mob mob) mob.getNavigation().stop();
        if (m instanceof Creeper c) c.setSwellDir(-1);
        if (m.level() instanceof ServerLevel sl && (m.tickCount + m.getId()) % 5 == 0)
            sl.sendParticles(ParticleTypes.SNOWFLAKE, m.getX(), m.getY(0.6), m.getZ(), 2, m.getBbWidth() * 0.45, m.getBbHeight() * 0.35, m.getBbWidth() * 0.45, 0.0);
    }

    /** A frozen mob can't hurt anyone; the full set never takes freezing damage. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onAttack(LivingAttackEvent e) {
        DamageSource src = e.getSource();
        if (src.getEntity() instanceof LivingEntity by && frozen(by)) { e.setCanceled(true); return; }
        if (e.getEntity() instanceof Player p && src.is(DamageTypes.FREEZE) && full(p)) e.setCanceled(true);
    }

    /** Tinkers' Construct tools keep their modifiers as a list in the stack's NBT; this reads Frostbite from it without the API. */
    static boolean frostbite(ItemStack st) {
        CompoundTag t = st.getTag();
        if (t == null || !t.contains("tic_modifiers", Tag.TAG_LIST)) return false;
        ListTag l = t.getList("tic_modifiers", Tag.TAG_COMPOUND);
        for (int i = 0; i < l.size(); i++) if ("mysticalbees:frostbite".equals(l.getCompound(i).getString("name"))) return true;
        return false;
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onHurt(LivingHurtEvent e) {
        DamageSource src = e.getSource();
        LivingEntity hurt = e.getEntity();
        // the wearer: being hit gives Frost; Frost Shell halves a big hit and freezes the attacker
        if (hurt instanceof ServerPlayer wearer && frostGear(wearer)) {
            Entity by = src.getEntity();
            if (by instanceof LivingEntity && by != wearer) gain(wearer, FrostRules.FrostSource.HIT_TAKEN);
            long now = wearer.level().getGameTime();
            long last = wearer.getPersistentData().contains(SHELL_AT) ? wearer.getPersistentData().getLong(SHELL_AT) : -1;
            if (full(wearer) && FrostRules.shell(e.getAmount(), now, last)) {
                wearer.getPersistentData().putLong(SHELL_AT, now);
                e.setAmount(FrostRules.shellCut(e.getAmount()));
                shell(wearer);
                if (by instanceof LivingEntity le && StormAbilities.validTarget(le)) freeze(le);
            }
        }
        if (!(src.getEntity() instanceof ServerPlayer p) || !StormAbilities.validTarget(hurt)) return;
        boolean melee = src.getDirectEntity() == p && src.is(DamageTypes.PLAYER_ATTACK);
        ItemStack main = p.getMainHandItem();
        if (melee && main.getItem() instanceof FrostChakram) { fought(p); chill(p, hurt, 1); }
        if (melee && frostbite(main)) chill(p, hurt, FrostRules.FROSTBITE_CHILL);
        if (src.getDirectEntity() instanceof AbstractArrow a && a.getPersistentData().getBoolean(RIMESHOT)) { fought(p); chill(p, hurt, FrostRules.BOLT_CHILL); }
    }

    /** Frost Shell: a ring of ice shards round the wearer and a deep crack. */
    static void shell(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        BlockParticleOption ice = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLUE_ICE.defaultBlockState());
        for (int i = 0; i < 24; i++) {
            double a = Math.PI * 2 * i / 24;
            level.sendParticles(ice, p.getX() + Math.cos(a) * 0.8, p.getY(0.5), p.getZ() + Math.sin(a) * 0.8, 1, 0, 0.3, 0, 0.05);
        }
        level.sendParticles(ParticleTypes.SNOWFLAKE, p.getX(), p.getY(0.6), p.getZ(), 20, 0.5, 0.6, 0.5, 0.03);
        level.playSound(null, p.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0f, 0.8f);
        level.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0f, 1.2f);
    }

    /** Rimeshot Crossbow bolts are marked when they are shot, so their hits add Chill wherever they land. */
    @SubscribeEvent
    public void onJoin(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide || !(e.getEntity() instanceof AbstractArrow a) || !a.shotFromCrossbow() || !(a.getOwner() instanceof Player p)) return;
        if (p.getMainHandItem().getItem() instanceof RimeshotCrossbow || p.getOffhandItem().getItem() instanceof RimeshotCrossbow)
            a.getPersistentData().putBoolean(RIMESHOT, true);
    }

    /** Glacier Ward: a block gives Frost and chills the attacker; a block at full Frost freezes every attacker within 3 blocks. */
    @SubscribeEvent
    public void onShieldBlock(ShieldBlockEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !(p.getUseItem().getItem() instanceof SetShield s) || s.setId() != SetRules.SetId.FROST) return;
        Entity by = e.getDamageSource().getDirectEntity() instanceof LivingEntity le ? le : e.getDamageSource().getEntity();
        if (FrostRules.wardBurst(Meters.frost(p))) { wardBurst(p); return; }
        gain(p, FrostRules.FrostSource.BLOCK);
        if (by instanceof LivingEntity le && StormAbilities.validTarget(le)) chill(p, le, FrostRules.WARD_CHILL);
    }

    /** The full-Frost block: every hostile within 3 blocks freezes, and the bar empties. Public for the self-test. */
    public static int wardBurst(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        Meters.setFrost(p, 0);
        fought(p);
        int n = 0;
        double r = FrostRules.WARD_RADIUS;
        for (LivingEntity m : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(r), StormAbilities::validTarget)) {
            if (m.position().distanceToSqr(p.position()) > r * r) continue;
            freeze(m);
            n++;
        }
        for (int i = 0; i < 32; i++) {
            double a = Math.PI * 2 * i / 32;
            level.sendParticles(ParticleTypes.SNOWFLAKE, p.getX() + Math.cos(a) * r, p.getY(0.2), p.getZ() + Math.sin(a) * r, 1, 0, 0.1, 0, 0.01);
        }
        level.playSound(null, p.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0f, 0.6f);
        return n;
    }

    /** Once a second: Frost melts out of a fight (faster by fire); the full set never freezes. */
    @SubscribeEvent
    public void onTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p)) return;
        if ((p.tickCount + p.getId()) % 20 == 0) second(p);
    }

    /** One second of Frost for this player (public for the self-test). */
    public static void second(ServerPlayer p) {
        boolean gear = frostGear(p);
        int frost = Meters.frost(p);
        if (gear || frost > 0) {
            long now = p.level().getGameTime();
            long last = p.getPersistentData().contains(FIGHT) ? p.getPersistentData().getLong(FIGHT) : -1;
            boolean fire = gear && EmberAbilities.surroundings(p) != EmberRules.Surroundings.NONE;
            Meters.setFrost(p, FrostRules.secondTick(frost, FrostRules.inCombat(now, last), fire));
        }
        if (full(p) && p.getTicksFrozen() > 0) p.setTicksFrozen(0);
    }

    /** Where the Glacier Staff's wall goes: public so the self-test can place one. */
    public static Vec3 ahead(Player p, double d) { return p.getEyePosition().add(p.getLookAngle().scale(d)); }
}
