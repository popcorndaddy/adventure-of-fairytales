package com.aof.mysticalbees.sets;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

/** One armour material per set, all on the shared baseline (unbreakable, so no durability or repair item). */
public final class SetMaterial implements ArmorMaterial {
    public static final SetMaterial STORM = new SetMaterial("mysticalbees:stormforged");
    public static final SetMaterial SOUL = new SetMaterial("mysticalbees:soulforged");
    public static final SetMaterial EMBER = new SetMaterial("mysticalbees:emberforged");
    public static final SetMaterial FROST = new SetMaterial("mysticalbees:frostforged");
    public static final SetMaterial VERDANT = new SetMaterial("mysticalbees:verdantforged");
    private final String name;
    private SetMaterial(String name) { this.name = name; }

    @Override public int getDurabilityForType(ArmorItem.Type t) { return 0; }
    @Override public int getDefenseForType(ArmorItem.Type t) {
        return switch (t) { case HELMET -> SetRules.DEFENCE[0]; case CHESTPLATE -> SetRules.DEFENCE[1]; case LEGGINGS -> SetRules.DEFENCE[2]; case BOOTS -> SetRules.DEFENCE[3]; };
    }
    @Override public int getEnchantmentValue() { return SetRules.ENCHANTABILITY; }
    @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_NETHERITE; }
    @Override public Ingredient getRepairIngredient() { return Ingredient.EMPTY; }
    @Override public String getName() { return name; }
    @Override public float getToughness() { return SetRules.TOUGHNESS_PER_PIECE; }
    @Override public float getKnockbackResistance() { return 0f; }    // given as a modifier in SetArmor instead
}
