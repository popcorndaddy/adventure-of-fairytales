package com.aof.buddies.compat.iaf.dragon;

import com.aof.buddies.compat.iaf.IafConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * What our dragon weapons do on a hit, built like Ice and Fire's: its fire dragonsteel sets the target alight for
 * 15 seconds and knocks it back; its flamed bone sword does the same for 5 seconds. Ours, by type:
 *   Dune: sand in the eyes (the Sand-Blind haze, not Blindness), slowness, knockback.
 *   Astral: drags the target in towards you through a trail of starlight and marks it Glowing; the bone sword strikes a
 *     second, starfire blow at night.
 *   Thorn: roots the target for a moment (slowness III, no jumping away) and lightly poisons it.
 *   Umbral: a brief Darkness and a drain that heals you a little; the bone sword withers.
 */
public final class DragonWeapons {
    static void hit(DragonKind k, LivingEntity target, LivingEntity attacker, boolean dragonsteel) {
        if (!IafConfig.newDragonWeaponAbility()) return;
        int ticks = dragonsteel ? 15 * 20 : 5 * 20;           // matching Ice and Fire's fire weapons: 15 s and 5 s
        if (k == DragonKind.DUNE) {
            target.addEffect(new MobEffectInstance(NewDragons.SAND_BLIND.get(), ticks, 0));
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, dragonsteel ? 1 : 0));
            target.knockback(1.0, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
        } else if (k == DragonKind.ASTRAL) {
            Vec3 in = attacker.position().subtract(target.position());
            if (in.lengthSqr() > 1) target.setDeltaMovement(target.getDeltaMovement().add(in.normalize().scale(.45)));
            target.hurtMarked = true;
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, ticks, 0));
            if (target.level() instanceof ServerLevel sl)
                for (int i = 0; i < 10; i++) { double f = i / 10.0; Vec3 p = target.position().add(in.scale(f)).add(0, target.getBbHeight() * .6, 0);
                    sl.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, .05, .05, .05, 0); }
            if (!dragonsteel && !target.level().isDay())                     // the bone sword is stronger under the stars
                target.hurt(target.damageSources().indirectMagic(attacker, attacker), 4f);
        } else if (k == DragonKind.THORN) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, dragonsteel ? 40 : 30, 2));
            target.addEffect(new MobEffectInstance(MobEffects.JUMP, dragonsteel ? 40 : 30, 128, false, false));   // can't jump free
            if (!target.hasEffect(MobEffects.POISON)) target.addEffect(new MobEffectInstance(MobEffects.POISON, dragonsteel ? 60 : 50, 0));
        } else if (k == DragonKind.UMBRAL) {
            target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, dragonsteel ? 60 : 40, 0));
            if (dragonsteel) attacker.heal(1.5f);
            else if (!target.hasEffect(MobEffects.WITHER)) target.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
        }
    }

    /** The tooltip line, worded like Ice and Fire's ("Ignites and knocks back targets"). */
    public static void tooltip(DragonKind k, List<Component> tip) {
        if (IafConfig.newDragonWeaponAbility()) tip.add(Component.translatable("dragon_sword_" + k.id + ".hurt2").withStyle(ChatFormatting.GOLD));
    }
    public static void boneTooltip(DragonKind k, List<Component> tip) {
        if (IafConfig.newDragonWeaponAbility()) tip.add(Component.translatable("dragonbone_sword_" + k.id + ".hurt1").withStyle(ChatFormatting.GOLD));
    }
    private DragonWeapons() {}
}
