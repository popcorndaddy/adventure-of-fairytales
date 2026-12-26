package com.aof.mysticalbees.verdant;

import com.aof.mysticalbees.sets.Meters;
import com.aof.mysticalbees.sets.SetArmor;
import com.aof.mysticalbees.sets.SetRules;
import com.aof.mysticalbees.sets.SetShield;
import com.aof.mysticalbees.sets.SetWeapon;
import com.aof.mysticalbees.storm.StormAbilities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/** Verdantforged on the server: Bloom, Rooted, Verdant Grace, the daggers' fourth-hit roots and Vine Lunge, the sickle's and
 *  Tinkers' Entangling's chance to root, the Bramble Ward, and the daggers' empty off hand. */
public class VerdantAbilities {
    static final String FIGHT = "mysticalbees_verdant_fight", HITS = "mysticalbees_dagger_hits", LUNGE_UNTIL = "mysticalbees_lunge_until",
            LUNGE_HIT = "mysticalbees_lunge_hit", ROOTED_UNTIL = "mysticalbees_rooted_until", GRACE = "mysticalbees_grace_seconds";
    /** Mobs held by roots right now, held weakly so an unloaded mob is simply forgotten. */
    static final Set<LivingEntity> ROOTED = Collections.newSetFromMap(new WeakHashMap<>());
    private static boolean quiet;

    static boolean full(Player p) { return SetArmor.fullSet(p, SetRules.SetId.VERDANT); }

    static boolean verdantGear(Player p) {
        for (var st : List.of(p.getMainHandItem(), p.getOffhandItem()))
            if (st.getItem() instanceof SetWeapon w && w.setId() == SetRules.SetId.VERDANT) return true;
        return SetArmor.pieces(p, SetRules.SetId.VERDANT) > 0;
    }

    static void fought(Player p) { p.getPersistentData().putLong(FIGHT, p.level().getGameTime()); }

    /** Under open sky, or within 4 blocks of a flower. */
    static boolean outdoors(Player p) {
        if (p.level().canSeeSky(p.blockPosition().above())) return true;
        return flowersWithin(p, 4);
    }
    static boolean flowersWithin(Player p, int r) {
        BlockPos at = p.blockPosition();
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-r, -1, -r), at.offset(r, 1, r)))
            if (p.level().getBlockState(q).is(BlockTags.FLOWERS)) return true;
        return false;
    }

    static void gain(ServerPlayer p, VerdantRules.BloomSource s) {
        if (!verdantGear(p)) return;
        Meters.addBloom(p, VerdantRules.bloomGain(s, s == VerdantRules.BloomSource.HIT && outdoors(p)));
        fought(p);
    }

    public static boolean rooted(LivingEntity m) { return ROOTED.contains(m); }

    /** Vines hold a hostile mob in place for 2 seconds (it can still swing at what's beside it). Bosses are only slowed. */
    public static boolean root(LivingEntity m) {
        if (!m.isAlive() || !StormAbilities.validTarget(m) || !(m.level() instanceof ServerLevel level)) return false;
        long now = level.getGameTime();
        CompoundTag d = m.getPersistentData();
        if (rooted(m) || !VerdantRules.canRoot(now, d.contains(ROOTED_UNTIL) ? d.getLong(ROOTED_UNTIL) : -1)) return false;
        d.putLong(ROOTED_UNTIL, now + VerdantRules.ROOT_TICKS);
        boolean boss = m.getType().is(Tags.EntityTypes.BOSSES);
        m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, VerdantRules.ROOT_TICKS, boss ? VerdantRules.BOSS_SLOW_LEVEL : 6, false, false));
        if (!boss) {
            ROOTED.add(m);
            if (m instanceof Mob mob) mob.getNavigation().stop();
            m.setDeltaMovement(0, Math.min(0, m.getDeltaMovement().y), 0);
        }
        // vines curling up out of the ground round its feet, and leaves shaken loose
        for (int i = 0; i < 12; i++) {
            double a = Math.PI * 2 * i / 12, r = m.getBbWidth() * 0.6 + 0.2;
            level.sendParticles(ParticleTypes.COMPOSTER, m.getX() + Math.cos(a) * r, m.getY() + 0.1 + (i % 3) * 0.25, m.getZ() + Math.sin(a) * r, 1, 0, 0.05, 0, 0);
        }
        level.sendParticles(ParticleTypes.CHERRY_LEAVES, m.getX(), m.getY(0.6), m.getZ(), 8, 0.3, 0.3, 0.3, 0.02);
        level.playSound(null, m.getX(), m.getY(), m.getZ(), SoundEvents.CAVE_VINES_PLACE, SoundSource.PLAYERS, 1.0f, 0.8f);
        level.playSound(null, m.getX(), m.getY(), m.getZ(), SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.PLAYERS, 0.8f, 1.0f);
        return true;
    }

    /** Every tick: rooted mobs stay put and their roots rustle; each lets go when its time is up. */
    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || ROOTED.isEmpty()) return;
        for (LivingEntity m : List.copyOf(ROOTED)) {
            if (m.isRemoved() || !m.isAlive() || m.level().getGameTime() >= m.getPersistentData().getLong(ROOTED_UNTIL)) { release(m); continue; }
            m.setDeltaMovement(0, Math.min(0, m.getDeltaMovement().y), 0);
            if (m instanceof Mob mob) mob.getNavigation().stop();
            if (m.level() instanceof ServerLevel sl && (m.tickCount + m.getId()) % 6 == 0)
                sl.sendParticles(ParticleTypes.COMPOSTER, m.getX(), m.getY() + 0.2, m.getZ(), 2, m.getBbWidth() * 0.4, 0.1, m.getBbWidth() * 0.4, 0);
        }
    }

    public static void release(LivingEntity m) {
        ROOTED.remove(m);
        if (m.isAlive()) m.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
    }

    /** Tinkers' Construct tools keep their modifiers as a list in the stack's NBT; this reads Entangling's level from it. */
    static int entangling(ItemStack st) {
        CompoundTag t = st.getTag();
        if (t == null || !t.contains("tic_modifiers", Tag.TAG_LIST)) return 0;
        ListTag l = t.getList("tic_modifiers", Tag.TAG_COMPOUND);
        for (int i = 0; i < l.size(); i++)
            if ("mysticalbees:entangling".equals(l.getCompound(i).getString("name"))) return l.getCompound(i).getInt("level");
        return 0;
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onHurt(LivingHurtEvent e) {
        DamageSource src = e.getSource();
        LivingEntity hurt = e.getEntity();
        if (hurt instanceof ServerPlayer wearer && verdantGear(wearer)) fought(wearer);
        if (quiet || !(src.getEntity() instanceof ServerPlayer p) || !StormAbilities.validTarget(hurt)) return;
        boolean melee = src.getDirectEntity() == p && src.is(DamageTypes.PLAYER_ATTACK);
        if (!melee) return;
        ItemStack main = p.getMainHandItem();
        if (verdantGear(p)) gain(p, VerdantRules.BloomSource.HIT);
        if (main.getItem() instanceof ThornfangDaggers) {
            int n = p.getPersistentData().getInt(HITS) + 1;
            p.getPersistentData().putInt(HITS, n % 1000);
            if (VerdantRules.daggerRoots(n)) root(hurt);
        } else if (main.getItem() instanceof VerdantSickle && p.getRandom().nextDouble() < VerdantRules.SICKLE_ROOT_CHANCE) root(hurt);
        int ent = entangling(main);
        if (ent > 0 && p.getRandom().nextDouble() < VerdantRules.entangleChance(ent)) root(hurt);
    }

    @SubscribeEvent
    public void onDeath(LivingDeathEvent e) {
        if (e.getSource().getEntity() instanceof ServerPlayer p && StormAbilities.validTarget(e.getEntity())) gain(p, VerdantRules.BloomSource.KILL);
    }

    /** Bramble Ward: a block gives Bloom and roots the attacker; a block at full Bloom heals 4 hearts and empties the bar. */
    @SubscribeEvent
    public void onShieldBlock(ShieldBlockEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !(p.getUseItem().getItem() instanceof SetShield s) || s.setId() != SetRules.SetId.VERDANT) return;
        if (VerdantRules.wardHeals(Meters.bloom(p))) {
            Meters.setBloom(p, 0);
            p.heal(VerdantRules.WARD_HEAL);
            p.serverLevel().sendParticles(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY(0.6), p.getZ(), 16, 0.4, 0.5, 0.4, 0.02);
            p.serverLevel().sendParticles(ParticleTypes.CHERRY_LEAVES, p.getX(), p.getY(0.8), p.getZ(), 20, 0.6, 0.5, 0.6, 0.02);
            p.level().playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0f, 1.2f);
            fought(p);
            return;
        }
        gain(p, VerdantRules.BloomSource.BLOCK);
        Entity by = e.getDamageSource().getDirectEntity() instanceof LivingEntity le ? le : e.getDamageSource().getEntity();
        if (by instanceof LivingEntity le) root(le);
    }

    /** Vine Lunge: a dash along where the player looks; for 6 ticks every hostile it passes is cut and rooted. Public for the self-test. */
    public static boolean lunge(ServerPlayer p) {
        if (!Meters.spendBloom(p, VerdantRules.LUNGE_COST)) return false;
        Vec3 look = p.getLookAngle().multiply(1, 0, 1);
        if (look.lengthSqr() < 1e-6) look = Vec3.directionFromRotation(0, p.getYRot());
        look = look.normalize();
        p.setDeltaMovement(look.x * VerdantRules.LUNGE_SPEED, 0.15, look.z * VerdantRules.LUNGE_SPEED);
        p.hurtMarked = true;
        p.getPersistentData().putLong(LUNGE_UNTIL, p.level().getGameTime() + VerdantRules.LUNGE_TICKS);
        p.getPersistentData().put(LUNGE_HIT, new ListTag());
        fought(p);
        p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0f, 1.4f);
        p.level().playSound(null, p.blockPosition(), SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.PLAYERS, 1.0f, 1.2f);
        lungeTick(p);
        return true;
    }

    /** One tick of the lunge: cuts and roots each hostile within reach once. Returns how many it cut this tick. */
    public static int lungeTick(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        ListTag done = p.getPersistentData().getList(LUNGE_HIT, Tag.TAG_INT);
        int n = 0;
        quiet = true;
        try {
            double r = VerdantRules.LUNGE_HIT_RADIUS;
            for (LivingEntity m : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(r, 0.5, r), StormAbilities::validTarget)) {
                if (done.contains(net.minecraft.nbt.IntTag.valueOf(m.getId()))) continue;
                done.add(net.minecraft.nbt.IntTag.valueOf(m.getId()));
                m.invulnerableTime = 0;
                m.hurt(level.damageSources().playerAttack(p), VerdantRules.LUNGE_DAMAGE);
                root(m);
                n++;
            }
        } finally { quiet = false; }
        p.getPersistentData().put(LUNGE_HIT, done);
        level.sendParticles(ParticleTypes.CHERRY_LEAVES, p.getX(), p.getY(0.5), p.getZ(), 4, 0.3, 0.3, 0.3, 0.01);
        return n;
    }

    @SubscribeEvent
    public void onTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p)) return;
        CompoundTag d = p.getPersistentData();
        if (d.contains(LUNGE_UNTIL)) {
            if (p.level().getGameTime() <= d.getLong(LUNGE_UNTIL)) lungeTick(p);
            else { d.remove(LUNGE_UNTIL); d.remove(LUNGE_HIT); }
        }
        twoHanded(p);
        if ((p.tickCount + p.getId()) % 20 == 0) second(p);
    }

    /** The daggers take both hands (owner, 26 Dec): anything in the off hand goes back to the inventory, with a message. A dagger
     *  pair put in the off hand goes back too. */
    public static boolean twoHanded(ServerPlayer p) {
        ItemStack off = p.getOffhandItem();
        boolean daggersMain = p.getMainHandItem().getItem() instanceof ThornfangDaggers;
        if (off.isEmpty() || !(daggersMain || off.getItem() instanceof ThornfangDaggers)) return false;
        ItemStack moved = off.copy();
        p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        if (!p.getInventory().add(moved)) p.drop(moved, false);
        p.displayClientMessage(Component.translatable("message.mysticalbees.daggers_two_handed"), true);
        return true;
    }

    /** One second of Bloom and Verdant Grace for this player (public for the self-test). */
    public static void second(ServerPlayer p) {
        boolean gear = verdantGear(p);
        int bloom = Meters.bloom(p);
        if (gear || bloom > 0) {
            long now = p.level().getGameTime();
            long last = p.getPersistentData().contains(FIGHT) ? p.getPersistentData().getLong(FIGHT) : -1;
            Meters.setBloom(p, VerdantRules.secondTick(bloom, VerdantRules.inCombat(now, last), gear && flowersWithin(p, 2)));
        }
        if (!full(p)) { p.getPersistentData().remove(GRACE); return; }
        long worn = p.getPersistentData().getLong(GRACE);
        p.getPersistentData().putLong(GRACE, worn + 1);
        if (VerdantRules.gracePulse(worn)) grace(p);
    }

    /** Verdant Grace: Regeneration I for the wearer and every player within 6 blocks, and an extra growth tick for some crops within 4. */
    public static int grace(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        for (Player q : level.getEntitiesOfClass(Player.class, p.getBoundingBox().inflate(VerdantRules.GRACE_RADIUS))) {
            if (q.distanceToSqr(p) > VerdantRules.GRACE_RADIUS * VerdantRules.GRACE_RADIUS) continue;
            q.addEffect(new MobEffectInstance(MobEffects.REGENERATION, VerdantRules.GRACE_REGEN_TICKS, 0, true, true));
        }
        int grown = 0;
        int r = (int) VerdantRules.GROW_RADIUS;
        BlockPos at = p.blockPosition();
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-r, -2, -r), at.offset(r, 2, r))) {
            BlockState st = level.getBlockState(q);
            if (!(st.getBlock() instanceof CropBlock crop) || crop.isMaxAge(st) || level.random.nextDouble() >= VerdantRules.GROW_CHANCE) continue;
            st.randomTick(level, q.immutable(), level.random);
            grown++;
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, q.getX() + 0.5, q.getY() + 0.5, q.getZ() + 0.5, 1, 0.2, 0.2, 0.2, 0);
        }
        level.sendParticles(ParticleTypes.CHERRY_LEAVES, p.getX(), p.getY(1.0), p.getZ(), 6, 1.2, 0.4, 1.2, 0.01);
        return grown;
    }
}
