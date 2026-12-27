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
 * Our breaths' damage types (iceandfire:dragon_sand) and the armour that shields from them, by Ice and Fire's own rule
 * for its breaths: any dragon scale or dragonsteel armour, ours included, takes 10 % off for the helmet, 30 % for the
 * chestplate, 20 % for the leggings and 10 % for the boots.
 */
public final class DragonBreathArmour {
    public static final ResourceKey<DamageType> SAND = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("iceandfire", "dragon_sand"));

    public static DamageSource sand(LivingEntity dragon) {
        return new DamageSource(dragon.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(SAND), dragon);
    }

    static void onHurt(LivingHurtEvent e) {
        if (!e.getSource().is(SAND)) return;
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
