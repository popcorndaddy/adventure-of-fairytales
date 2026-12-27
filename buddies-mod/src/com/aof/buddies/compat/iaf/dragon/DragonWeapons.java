package com.aof.buddies.compat.iaf.dragon;

import com.aof.buddies.compat.iaf.IafConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

/**
 * What our dragon weapons do on a hit, built like Ice and Fire's: its fire dragonsteel sets the target alight for
 * 15 seconds and knocks it back; its flamed bone sword does the same for 5 seconds. The Dune versions throw sand in the
 * target's eyes (the Sand-Blind haze, not Blindness) and slow it, then knock it back.
 */
public final class DragonWeapons {
    static void duneHit(LivingEntity target, LivingEntity attacker, boolean dragonsteel) {
        if (!IafConfig.newDragonWeaponAbility()) return;
        int ticks = dragonsteel ? 15 * 20 : 5 * 20;           // matching Ice and Fire's fire weapons: 15 s and 5 s
        target.addEffect(new MobEffectInstance(NewDragons.SAND_BLIND.get(), ticks, 0));
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, dragonsteel ? 1 : 0));
        target.knockback(1.0, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
    }

    /** The tooltip lines, worded like Ice and Fire's ("Ignites and knocks back targets"). */
    public static void tooltip(DragonKind k, List<Component> tip) {
        if (IafConfig.newDragonWeaponAbility()) tip.add(Component.translatable("dragon_sword_" + k.id + ".hurt2").withStyle(ChatFormatting.GOLD));
    }
    private DragonWeapons() {}
}
