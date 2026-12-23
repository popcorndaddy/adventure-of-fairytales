package com.aof.mysticalbees.storm;

import com.aof.mysticalbees.MBConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** The three Stormforged lightning abilities. Server-side only. */
public class StormAbilities {
    private static final String ARMOR_CD = "mysticalbees_armor_cd", WEAPON_CD = "mysticalbees_weapon_cd", FROM_BOW = "mysticalbees_bow", BUFFED = "mysticalbees_bow_buffed",
            SHIELD_CD = "mysticalbees_shield_cd";
    private static boolean chaining;

    /** Hostile mobs only: never players, pets, villagers or golems. */
    public static boolean validTarget(LivingEntity e) {
        if (!e.isAlive() || e instanceof Player) return false;
        if (e instanceof TamableAnimal t && t.isTame()) return false;
        return e instanceof Enemy;
    }

    private static boolean ready(Player p, String key, int cd) {
        long now = p.level().getGameTime();
        if (now < p.getPersistentData().getLong(key)) return false;
        p.getPersistentData().putLong(key, now + cd);
        return true;
    }


    private static Vec3 mid(LivingEntity e) { return e.position().add(0, e.getBbHeight() * 0.55, 0); }

    /**
     * Chain lightning: hops from the source to the nearest hostile, then on to the next nearest,
     * so the bolts visibly travel through the crowd. Every hostile hit takes dmg, crediting the player.
     */
    private static void chain(Player p, ServerLevel level, Vec3 centre, double radius, float dmg, Entity skip) {
        java.util.List<LivingEntity> left = new java.util.ArrayList<>(level.getEntitiesOfClass(LivingEntity.class,
                new net.minecraft.world.phys.AABB(centre, centre).inflate(radius), StormAbilities::validTarget));
        left.removeIf(e -> e == skip || e.distanceToSqr(centre) > radius * radius);
        java.util.List<Vec3[]> segs = new java.util.ArrayList<>();
        Vec3 from = skip instanceof LivingEntity le ? mid(le) : centre.add(0, 1.1, 0);
        chaining = true;
        try {
            while (!left.isEmpty() && segs.size() < 24) {
                final Vec3 f = from;
                LivingEntity next = java.util.Collections.min(left, java.util.Comparator.comparingDouble(e -> mid(e).distanceToSqr(f)));
                left.remove(next);
                Vec3 to = mid(next);
                segs.add(new Vec3[]{from, to});
                next.invulnerableTime = 0;
                next.hurt(level.damageSources().playerAttack(p), dmg);
                from = to;
            }
        } finally {
            chaining = false;
        }
        // a couple of stray arcs scattering off the last target for extra crackle
        if (!segs.isEmpty()) {
            Vec3 end = segs.get(segs.size() - 1)[1];
            for (int i = 0; i < 2; i++)
                segs.add(new Vec3[]{end, end.add((level.random.nextDouble() - 0.5) * 2.4, (level.random.nextDouble() - 0.3) * 1.4, (level.random.nextDouble() - 0.5) * 2.4)});
        }
        com.aof.mysticalbees.net.MBNetwork.sendBolts(level, centre, segs);
        if (!segs.isEmpty()) level.playSound(null, centre.x, centre.y, centre.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.7f, 1.7f);
    }

    @SubscribeEvent
    public void onArrowSpawn(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide() || !(e.getEntity() instanceof AbstractArrow a)) return;
        if (a.getPersistentData().getBoolean(BUFFED)) return;          // rejoining after a chunk reload
        // any arrow fired from the Stormforged Longbow hits much harder and pierces
        if (a.getOwner() instanceof Player p
                && (p.getMainHandItem().getItem() instanceof StormWeapons.Bow || p.getOffhandItem().getItem() instanceof StormWeapons.Bow)
                && a.tickCount == 0) {
            a.getPersistentData().putBoolean(BUFFED, true);
            a.setBaseDamage(a.getBaseDamage() + MBConfig.BOW_BONUS.get());
            a.setPierceLevel((byte) Math.max(a.getPierceLevel(), 2));
            a.getPersistentData().putBoolean(FROM_BOW, true);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onHurt(LivingHurtEvent e) {
        if (chaining) return;
        LivingEntity target = e.getEntity();
        if (!(target.level() instanceof ServerLevel level)) return;

        // 1) Armour: a hostile (or its projectile) hurts a full-set wearer.
        if (target instanceof Player wearer && StormArmor.fullSet(wearer)) {
            Entity src = e.getSource().getEntity();
            if (src instanceof LivingEntity le && validTarget(le) && ready(wearer, ARMOR_CD, MBConfig.ARMOR_COOLDOWN.get())) {
                chain(wearer, level, wearer.position(), MBConfig.ARMOR_RADIUS.get(), MBConfig.ARMOR_DAMAGE.get().floatValue(), null);

            }
            return;
        }

        if (!validTarget(target) || !(e.getSource().getEntity() instanceof Player p)) return;
        Entity direct = e.getSource().getDirectEntity();
        float dmg = MBConfig.SWORD_DAMAGE.get().floatValue();
        double r = MBConfig.CHAIN_RADIUS.get();

        // 2) Sword melee hit.
        boolean melee = direct == p && p.getMainHandItem().getItem() instanceof StormWeapons.Sword;
        // 3) Stormcharged Arrow fired from the Stormforged Longbow.
        melee |= direct == p && p.getMainHandItem().getItem() instanceof StormWeapons.Axe;
        boolean arrow = direct instanceof Projectile pr && pr.getPersistentData().getBoolean(FROM_BOW);
        // Stormcharged Arrows from the Longbow chain on every hit; other arrows and melee share the weapon cooldown
        boolean charged = arrow && direct.getPersistentData().getBoolean(StormchargedArrowItem.TAG);
        if ((melee || arrow) && (charged || ready(p, WEAPON_CD, MBConfig.WEAPON_COOLDOWN.get()))) {
            e.setAmount(e.getAmount() + dmg);
            // first bolt jumps from the weapon/arrow into the target, then chains on
            java.util.List<Vec3[]> first = new java.util.ArrayList<>();
            if (melee) first.add(new Vec3[]{p.position().add(0, 1.2, 0).add(p.getLookAngle().scale(0.6)), mid(target)});
            else {
                // the arrow is already at the target when it hits: draw the bolt along its last stretch of flight,
                // plus a short strike down onto the target so a single hit always shows
                Vec3 dir = direct.getDeltaMovement().lengthSqr() > 1e-4 ? direct.getDeltaMovement().normalize() : p.getLookAngle();
                first.add(new Vec3[]{mid(target).subtract(dir.scale(2.5)), mid(target)});
                first.add(new Vec3[]{mid(target).add(0.3, target.getBbHeight() + 1.6, -0.2), mid(target)});
            }
            com.aof.mysticalbees.net.MBNetwork.sendBolts(level, target.position(), first);
            chain(p, level, target.position(), r, dmg, target);
        }
    }

    /** Set armour (any set): 10% less magic damage per piece worn (spells, potions, wither, dragon breath...). */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onMagicHurt(LivingHurtEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        int n = com.aof.mysticalbees.sets.SetArmor.pieces(p, null);
        if (n == 0 || !isMagic(e.getSource())) return;
        e.setAmount(e.getAmount() * (float) (1 - com.aof.mysticalbees.sets.SetRules.magicResist(n)));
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

    /** Stormforged Bulwark: blocking a hostile's melee hit strikes it (and its neighbours) with lightning. */
    @SubscribeEvent
    public void onShieldBlock(net.minecraftforge.event.entity.living.ShieldBlockEvent e) {
        if (!(e.getEntity() instanceof Player p) || !(p.level() instanceof ServerLevel level)) return;
        if (!(p.getUseItem().getItem() instanceof StormWeapons.Shield)) return;
        Entity src = e.getDamageSource().getEntity();
        if (!(src instanceof LivingEntity attacker) || !validTarget(attacker)) return;
        if (!ready(p, SHIELD_CD, MBConfig.SHIELD_COOLDOWN.get())) return;
        java.util.List<Vec3[]> first = new java.util.ArrayList<>();
        first.add(new Vec3[]{p.position().add(0, 1.1, 0).add(p.getLookAngle().scale(0.5)), mid(attacker)});
        com.aof.mysticalbees.net.MBNetwork.sendBolts(level, attacker.position(), first);
        attacker.invulnerableTime = 0;
        chaining = true;
        try { attacker.hurt(level.damageSources().playerAttack(p), MBConfig.SHIELD_DAMAGE.get().floatValue()); }
        finally { chaining = false; }
        chain(p, level, attacker.position(), MBConfig.CHAIN_RADIUS.get(), MBConfig.SHIELD_DAMAGE.get().floatValue(), attacker);
        Vec3 d = attacker.position().subtract(p.position()).multiply(1, 0, 1);
        if (d.lengthSqr() > 1e-4) { d = d.normalize(); attacker.setDeltaMovement(d.x * 0.9, 0.35, d.z * 0.9); attacker.hurtMarked = true; }
    }
}
