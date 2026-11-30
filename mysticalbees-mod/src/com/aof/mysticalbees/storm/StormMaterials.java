package com.aof.mysticalbees.storm;

import com.blakebr0.mysticalagriculture.lib.ModItemTier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

/** Stormforged stats: a step above Awakened Supremium. */
public final class StormMaterials {
    public static final ArmorMaterial ARMOR = new ArmorMaterial() {
        @Override public int getDurabilityForType(ArmorItem.Type t) { return 0; }
        @Override public int getDefenseForType(ArmorItem.Type t) {
            return switch (t) { case HELMET -> 8; case CHESTPLATE -> 15; case LEGGINGS -> 12; case BOOTS -> 9; };
        }
        @Override public int getEnchantmentValue() { return 30; }
        @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_NETHERITE; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.EMPTY; }
        @Override public String getName() { return "mysticalbees:stormforged"; }
        @Override public float getToughness() { return 6.0f; }
        @Override public float getKnockbackResistance() { return 0.0f; }   // given per piece in StormArmor instead
    };

    /** Sword total = 1 (hand) + 3 (sword) + 30 = 34, like the design. */
    public static final Tier TOOL = new Tier() {
        private final Tier base = ModItemTier.AWAKENED_SUPREMIUM;
        @Override public int getUses() { return base.getUses(); }
        @Override public float getSpeed() { return base.getSpeed(); }
        @Override public float getAttackDamageBonus() { return 30.0f; }
        @Override public int getLevel() { return base.getLevel(); }
        @Override public int getEnchantmentValue() { return 30; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.EMPTY; }
    };

    /** For the shovel: same mining as the sword's tier, but a tool's damage, not a weapon's. */
    public static final Tier DIGGER = new Tier() {
        @Override public int getUses() { return TOOL.getUses(); }
        @Override public float getSpeed() { return TOOL.getSpeed(); }
        @Override public float getAttackDamageBonus() { return 8.0f; }
        @Override public int getLevel() { return TOOL.getLevel(); }
        @Override public int getEnchantmentValue() { return 30; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.EMPTY; }
    };

    private StormMaterials() {}
}
