package com.aof.mysticalbees.still;

import com.aof.mysticalbees.dragon.DragonRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * The tonics' extras (rework batch 7), on top of each one's potion: Gale gives back half the Paragliders stamina you spend,
 * Kindling sets what you strike alight, Shared Bloom tops up nearby players and pets with Regeneration II, Steadfast stops
 * knockback (its own attribute), Haunting makes hostile mobs near you glow and Iron's summons stay half as long again, a
 * Dragonward keeps that dragon's breath off you, and the Ancient tonic's Luck II sometimes brings up a second catch from any
 * rod (vanilla's, Aquaculture's or Tide's). Echo Sense is drawn on the client (client/EchoSense).
 */
public final class TonicExtras {
    private TonicExtras() {}

    static boolean has(LivingEntity e, net.minecraftforge.registries.RegistryObject<MobEffect> fx) { return e.hasEffect(fx.get()); }

    // ---------------------------------------------------------------- Dragonward: the breath can't touch you
    @SubscribeEvent
    public static void onAttacked(LivingAttackEvent e) {
        var key = e.getSource().typeHolder().unwrapKey();
        if (key.isEmpty()) return;
        String kind = DragonRules.breathDragon(key.get().location().getNamespace(), key.get().location().getPath());
        if (kind == null) return;
        var ward = Still.DRAGONWARDS.get(kind);
        if (ward != null && e.getEntity().hasEffect(ward.get())) e.setCanceled(true);
    }

    // ---------------------------------------------------------------- Kindling: your hits set mobs alight
    @SubscribeEvent
    public static void onHurt(LivingHurtEvent e) {
        if (e.getSource().getDirectEntity() instanceof LivingEntity hitter && hitter == e.getSource().getEntity()
                && has(hitter, Still.KINDLING) && !e.getEntity().fireImmune())
            e.getEntity().setSecondsOnFire(TonicRules.KINDLE_SECONDS);
    }

    // ---------------------------------------------------------------- Shared Bloom, Haunting, Gale, a Dragonward's fire
    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player.level() instanceof ServerLevel level)) return;
        Player p = e.player;
        if (has(p, Still.SHARED_BLOOM) && p.tickCount % TonicRules.BLOOM_EVERY == 0) {
            int r = TonicRules.BLOOM_RADIUS;
            for (LivingEntity ally : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(r),
                    a -> a != p && (a instanceof Player || a instanceof TamableAnimal t && t.isTame())))
                ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, TonicRules.BLOOM_TICKS, 1, true, true));
        }
        if (has(p, Still.HAUNTING) && p.tickCount % 20 == 0) {
            int r = TonicRules.HAUNT_RADIUS;
            for (LivingEntity mob : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(r), m -> m instanceof Enemy))
                mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 30, 0, true, false));
        }
        if (has(p, Still.GALE)) com.aof.mysticalbees.compat.Paragliders.gale(p);
        if (has(p, Still.LUCID) && p.hasEffect(MobEffects.DARKNESS)) p.removeEffect(MobEffects.DARKNESS);
        var fireWard = Still.DRAGONWARDS.get("fire");
        if (fireWard != null && p.hasEffect(fireWard.get()) && p.isOnFire() && !p.isInLava()) p.clearFire();   // the breath's flames too
        if (!PENDING.isEmpty()) runPending();
    }

    // ---------------------------------------------------------------- Haunting: Iron's summons stay longer
    private record Longer(LivingEntity who, MobEffect fx, int ticks, int amp) {}
    private static final List<Longer> PENDING = new ArrayList<>();

    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added e) {
        if (e.getOldEffectInstance() != null || !has(e.getEntity(), Still.HAUNTING)) return;
        MobEffectInstance fx = e.getEffectInstance();
        var id = ForgeRegistries.MOB_EFFECTS.getKey(fx.getEffect());
        // Iron's Spells keeps each summon spell's creatures for as long as its "..._timer" effect lasts on the caster
        if (id == null || !id.getNamespace().equals("irons_spellbooks") || !id.getPath().contains("timer")) return;
        PENDING.add(new Longer(e.getEntity(), fx.getEffect(), TonicRules.hauntedSummon(fx.getDuration()), fx.getAmplifier()));
    }

    private static void runPending() {
        List<Longer> now = new ArrayList<>(PENDING);
        PENDING.clear();
        for (Longer l : now)
            if (l.who().isAlive() && l.who().hasEffect(l.fx())) l.who().addEffect(new MobEffectInstance(l.fx(), l.ticks(), l.amp(), false, false, true));
    }

    // ---------------------------------------------------------------- Lucid: no Darkness
    @SubscribeEvent
    public static void onApplicable(MobEffectEvent.Applicable e) {
        if (e.getEffectInstance().getEffect() == MobEffects.DARKNESS && e.getEntity().hasEffect(Still.LUCID.get()))
            e.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
    }

    // ---------------------------------------------------------------- Luck II: a second catch
    @SubscribeEvent
    public static void onFished(ItemFishedEvent e) {
        Player p = e.getEntity();
        var luck = p.getEffect(MobEffects.LUCK);
        if (luck == null || luck.getAmplifier() < 1 || e.getDrops().isEmpty() || p.getRandom().nextDouble() >= TonicRules.LUCKY_CATCH) return;
        ItemStack again = e.getDrops().get(p.getRandom().nextInt(e.getDrops().size())).copy();
        if (!p.getInventory().add(again)) p.drop(again, false);
    }
}
