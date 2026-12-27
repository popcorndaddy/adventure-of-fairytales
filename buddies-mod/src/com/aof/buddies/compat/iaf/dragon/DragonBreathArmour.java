/*
 * Parts of this file (the breath protection rule) are adapted from Ice and Fire's ServerEvents (https://github.com/AlexModGuy/Ice_and_Fire),
 * licensed under the GNU Lesser General Public License v3.0. This file is therefore also available under the LGPL v3.0.
 * See CREDITS-ART.md.
 */
package com.aof.buddies.compat.iaf.dragon;

import com.github.alexthe666.iceandfire.item.ItemDragonsteelArmor;
import com.github.alexthe666.iceandfire.item.ItemScaleArmor;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

/**
 * Our breaths' damage types (iceandfire:dragon_sand, dragon_starfire, dragon_thorn, dragon_shadow) and the armour that shields from them, by Ice and Fire's own rule
 * for its breaths: any dragon scale or dragonsteel armour, ours included, takes 10 % off for the helmet, 30 % for the
 * chestplate, 20 % for the leggings and 10 % for the boots.
 */
public final class DragonBreathArmour {
    static ResourceKey<DamageType> key(String n) { return ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("iceandfire", n)); }
    public static final ResourceKey<DamageType> SAND = key("dragon_sand"), STARFIRE = key("dragon_starfire"), THORN = key("dragon_thorn"), SHADOW = key("dragon_shadow");
    static final java.util.List<ResourceKey<DamageType>> ALL = java.util.List.of(SAND, STARFIRE, THORN, SHADOW);

    /** Our breath damage: one damage type per type, like Ice and Fire's dragon_fire, dragon_ice and dragon_lightning. */
    public static DamageSource source(DragonKind k, LivingEntity dragon) {
        ResourceKey<DamageType> t = k == DragonKind.ASTRAL ? STARFIRE : k == DragonKind.THORN ? THORN : k == DragonKind.UMBRAL ? SHADOW : SAND;
        return new DamageSource(dragon.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(t), dragon);
    }

    static void onHurt(LivingHurtEvent e) {
        if (ALL.stream().noneMatch(e.getSource()::is)) return;
        LivingEntity t = e.getEntity();
        float multi = 1f;
        if (shields(t, EquipmentSlot.HEAD)) multi -= .1f;
        if (shields(t, EquipmentSlot.CHEST)) multi -= .3f;
        if (shields(t, EquipmentSlot.LEGS)) multi -= .2f;
        if (shields(t, EquipmentSlot.FEET)) multi -= .1f;
        e.setAmount(e.getAmount() * multi);
    }
    private static boolean shields(LivingEntity t, EquipmentSlot s) {
        var i = t.getItemBySlot(s).getItem();
        return i instanceof ItemScaleArmor || i instanceof ItemDragonsteelArmor;
    }
    private DragonBreathArmour() {}
}
