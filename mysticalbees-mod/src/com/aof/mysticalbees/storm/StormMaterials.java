package com.aof.mysticalbees.storm;

import com.blakebr0.mysticalagriculture.lib.ModItemTier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

/** Stormforged weapon tiers (armour moved onto the shared set baseline in sets/). */
public final class StormMaterials {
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
