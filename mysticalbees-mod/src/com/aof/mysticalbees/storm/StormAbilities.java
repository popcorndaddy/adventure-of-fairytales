package com.aof.mysticalbees.storm;

import com.aof.mysticalbees.MBConfig;
import com.aof.mysticalbees.sets.MeterRules;
import com.aof.mysticalbees.sets.Meters;
import com.aof.mysticalbees.sets.SetArmor;
import com.aof.mysticalbees.sets.SetRules;
import com.aof.mysticalbees.sets.SetShield;
import com.aof.mysticalbees.sets.SetWeapon;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Stormforged on the server: Charge, chain lightning, the hammer's slam, the Bulwark's thunderclap, and set magic resistance. */
public class StormAbilities {
    private static final String SWING = "mysticalbees_swing", SLAM_CD = "mysticalbees_slam_cd";
    private static boolean chaining;

    /** Hostile mobs only: never players, pets, villagers or golems. */
    public static boolean validTarget(LivingEntity e) {
        if (!e.isAlive() || e instanceof Player) return false;
        if (e instanceof TamableAnimal t && t.isTame()) return false;
        return e instanceof Enemy;
    }

    public static float chainDamage() { return MBConfig.CHAIN_DAMAGE.get().floatValue(); }

    static Vec3 mid(LivingEntity e) { return e.position().add(0, e.getBbHeight() * 0.55, 0); }

    /** Holding a Stormforged weapon or shield, or wearing any Stormforged piece. */
    static boolean stormGear(Player p) {
        for (var st : List.of(p.getMainHandItem(), p.getOffhandItem()))
            if (st.getItem() instanceof SetWeapon w && w.setId() == SetRules.SetId.STORM) return true;
        return SetArmor.pieces(p, SetRules.SetId.STORM) > 0;
    }

    static void gain(ServerPlayer p, MeterRules.Source s) { Meters.addCharge(p, MeterRules.chargeGain(s, p.level().isRainingAt(p.blockPosition()))); }

    /**
     * Chain lightning: a bolt from {@code from} into {@code first}, then hops to the nearest hostile not yet hit, up to
     * {@code hops} more times, so the bolts visibly travel through the crowd. Every hostile it hops to takes {@code dmg}.
     */
    public static void chain(ServerLevel level, Player p, Vec3 from, LivingEntity first, int hops, float dmg, boolean hitFirst) {
        double r = MBConfig.CHAIN_RADIUS.get();
        List<Vec3[]> segs = new ArrayList<>();
        segs.add(new Vec3[]{from, mid(first)});
        List<LivingEntity> left = new ArrayList<>(level.getEntitiesOfClass(LivingEntity.class, first.getBoundingBox().inflate(r * (hops + 1)), StormAbilities::validTarget));
        left.remove(first);
        chaining = true;
        try {
            if (hitFirst) { first.invulnerableTime = 0; first.hurt(level.damageSources().playerAttack(p), dmg); }
            Vec3 at = mid(first);
            for (int i = 0; i < hops && !left.isEmpty(); i++) {
                final Vec3 f = at;
                LivingEntity next = Collections.min(left, Comparator.comparingDouble(e -> mid(e).distanceToSqr(f)));
                if (mid(next).distanceToSqr(f) > r * r) break;
                left.remove(next);
                segs.add(new Vec3[]{at, mid(next)});
                next.invulnerableTime = 0;
                next.hurt(level.damageSources().playerAttack(p), dmg);
                at = mid(next);
            }
        } finally {
            chaining = false;
        }
        Vec3 end = segs.get(segs.size() - 1)[1];
        for (int i = 0; i < 2; i++)   // a couple of stray arcs off the last target for extra crackle
            segs.add(new Vec3[]{end, end.add((level.random.nextDouble() - 0.5) * 2.4, (level.random.nextDouble() - 0.3) * 1.4, (level.random.nextDouble() - 0.5) * 2.4)});
        com.aof.mysticalbees.net.MBNetwork.sendBolts(level, first.position(), segs);
        level.playSound(null, first.getX(), first.getY(), first.getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.7f, 1.7f);
    }

    /** The hammer's ground slam: every hostile within 5 blocks is struck from the sky and thrown back. Spends all Charge. */
    public static boolean slam(ServerLevel level, ServerPlayer p) {
        long now = level.getGameTime();
        if (now < p.getPersistentData().getLong(SLAM_CD) || !Meters.spendCharge(p, StormRules.SLAM_COST)) return false;
        p.getPersistentData().putLong(SLAM_CD, now + 10);
        Vec3 c = p.position();
        double r = StormRules.SLAM_RADIUS;
        List<Vec3[]> segs = new ArrayList<>();
        chaining = true;
        try {
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r), StormAbilities::validTarget)) {
                if (e.distanceToSqr(c) > r * r) continue;
                segs.add(new Vec3[]{mid(e).add(0.4, 7, -0.3), mid(e)});
                e.invulnerableTime = 0;
                e.hurt(level.damageSources().playerAttack(p), MBConfig.SLAM_DAMAGE.get().floatValue());
                Vec3 d = e.position().subtract(c).multiply(1, 0, 1);
                d = d.lengthSqr() > 1e-4 ? d.normalize() : new Vec3(1, 0, 0);
                e.setDeltaMovement(d.x * 1.3, 0.5, d.z * 1.3);
                e.hurtMarked = true;
            }
        } finally {
            chaining = false;
        }
        com.aof.mysticalbees.net.MBNetwork.sendBolts(level, c, segs);
        StormEffects.shockwave(level, c, r);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1.2f, 1.1f);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.9f, 0.7f);
        return true;
    }

    /** Remember how charged each swing was: only full swings chain or slam. */
    @SubscribeEvent public void onSwing(AttackEntityEvent e) {
        Player p = e.getEntity();
        p.getPersistentData().putFloat(SWING, p.getAttackStrengthScale(0.5f));
    }

    /** Crouch and strike the ground with the hammer at full Charge. */
    @SubscribeEvent public void onGroundStrike(PlayerInteractEvent.LeftClickBlock e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;   // the slam cooldown stops a start and stop of the same click both slamming
        if (!(p.getMainHandItem().getItem() instanceof ThunderHammer) || !StormRules.slamReady(Meters.charge(p), p.isCrouching(), p.onGround())) return;
        if (slam(p.serverLevel(), p)) e.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onHurt(LivingHurtEvent e) {
        if (chaining) return;
        LivingEntity target = e.getEntity();
        if (!(target.level() instanceof ServerLevel level) || !validTarget(target)) return;
        if (!(e.getSource().getEntity() instanceof ServerPlayer p)) return;
        Entity direct = e.getSource().getDirectEntity();

        if (direct == p) {
            var held = p.getMainHandItem().getItem();
            boolean full = p.getPersistentData().getFloat(SWING) > 0.9f;
            if (held instanceof ThunderHammer) {
                if (StormRules.slamReady(Meters.charge(p), p.isCrouching(), p.onGround()) && slam(level, p)) return;
                gain(p, MeterRules.Source.HAMMER_HIT);
                if (full) chain(level, p, p.getEyePosition().add(p.getLookAngle().scale(0.8)), target, StormRules.HAMMER_CHAIN, chainDamage(), false);
            } else if (held instanceof SetWeapon w && w.setId() == SetRules.SetId.STORM) {
                gain(p, MeterRules.Source.HIT);
            }
            return;
        }
        // Stormcharged Arrows (any bow): the arrow's lightning jumps to 2 more hostiles
        if (direct instanceof Projectile pr && pr.getPersistentData().getBoolean(StormchargedArrowItem.TAG)) {
            Vec3 dir = direct.getDeltaMovement().lengthSqr() > 1e-4 ? direct.getDeltaMovement().normalize() : p.getLookAngle();
            chain(level, p, mid(target).subtract(dir.scale(2.5)), target, 2, chainDamage(), false);
        }
    }

    /** Bulwark: a blocked hit adds Charge; blocking at full Charge lets out a thunderclap that throws attackers back. */
    @SubscribeEvent
    public void onShieldBlock(ShieldBlockEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !(p.getUseItem().getItem() instanceof SetShield s) || s.setId() != SetRules.SetId.STORM) return;
        ServerLevel level = p.serverLevel();
        if (!StormRules.bulwarkClap(Meters.charge(p))) { gain(p, MeterRules.Source.BLOCK); return; }
        Meters.spendCharge(p, MeterRules.CHARGE_MAX);
        Vec3 c = p.position();
        double r = StormRules.CLAP_RADIUS;
        List<Vec3[]> segs = new ArrayList<>();
        for (LivingEntity m : level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r), StormAbilities::validTarget)) {
            if (m.distanceToSqr(c) > r * r) continue;
            segs.add(new Vec3[]{p.position().add(0, 1.1, 0).add(p.getLookAngle().scale(0.5)), mid(m)});
            Vec3 d = m.position().subtract(c).multiply(1, 0, 1);
            d = d.lengthSqr() > 1e-4 ? d.normalize() : p.getLookAngle().multiply(1, 0, 1).normalize();
            m.setDeltaMovement(d.x * 1.6, 0.45, d.z * 1.6);
            m.hurtMarked = true;
        }
        com.aof.mysticalbees.net.MBNetwork.sendBolts(level, c, segs);
        level.sendParticles(ParticleTypes.SONIC_BOOM, c.x, c.y + 1.1, c.z, 1, 0, 0, 0, 0);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.9f, 1.4f);
    }

    /** A thunderstorm overhead, or a lightning strike, fills Charge at once for anyone carrying Stormforged gear. */
    @SubscribeEvent
    public void onTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || p.tickCount % 20 != 0) return;
        if (p.level().isThundering() && p.level().isRainingAt(p.blockPosition().above()) && Meters.charge(p) < MeterRules.CHARGE_MAX && stormGear(p))
            Meters.addCharge(p, MeterRules.THUNDER);
    }

    @SubscribeEvent
    public void onStruck(EntityStruckByLightningEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && stormGear(p)) Meters.addCharge(p, MeterRules.THUNDER);
    }

    /** Set armour (any set): 10% less magic damage per piece worn (spells, potions, wither, dragon breath...). */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onMagicHurt(LivingHurtEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        int n = SetArmor.pieces(p, null);
        if (n == 0 || !isMagic(e.getSource())) return;
        e.setAmount(e.getAmount() * (float) (1 - SetRules.magicResist(n)));
    }

    public static boolean isMagicPublic(net.minecraft.world.damagesource.DamageSource s) { return isMagic(s); }

    static boolean isMagic(net.minecraft.world.damagesource.DamageSource s) {
        if (s.is(net.minecraft.tags.DamageTypeTags.WITCH_RESISTANT_TO)) return true;     // magic, indirect magic, sonic boom, thorns
        if (s.is(net.minecraft.world.damagesource.DamageTypes.WITHER) || s.is(net.minecraft.world.damagesource.DamageTypes.DRAGON_BREATH)) return true;
        return s.typeHolder().unwrapKey().map(k -> {
            String ns = k.location().getNamespace(), path = k.location().getPath();
            return ns.equals("irons_spellbooks") || ns.equals("ars_nouveau") || path.contains("magic") || path.contains("spell");
        }).orElse(false);
    }
}
