package com.aof.mysticalbees.sets;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.UUID;

/** Shared weapon numbers and attribute helpers. Base damage set by the owner, 26 Dec: 50 to 85 before abilities, enchantments and other stats. */
public final class SetWeapons {
    public static final float HAMMER_DAMAGE = 85, HAMMER_SPEED = 0.9f;
    public static final float SCYTHE_DAMAGE = 72, SCYTHE_SPEED = 1.1f;
    public static final float AXE_DAMAGE = 80, AXE_SPEED = 0.95f;   // between the hammer and the scythe: heavy, and every hit burns
    public static final float CHAKRAM_DAMAGE = 55, CHAKRAM_SPEED = 1.6f;   // light and fast: control, not raw damage
    public static final float DAGGER_DAMAGE = 50, DAGGER_SPEED = 2.6f;   // very fast, short reach (owner, 26 Dec)
    public static final float SICKLE_DAMAGE = 58, SICKLE_SPEED = 1.4f;
    public static final float SPEAR_DAMAGE = 62, SPEAR_SPEED = 1.1f, SPEAR_THROWN_DAMAGE = 68;
    public static final float STAFF_DAMAGE = 50, STAFF_SPEED = 1.0f;

    /** The weapons' tool tier: Awakened Supremium's uses and mining, enchantability 30. Damage comes from the numbers above. */
    public static final net.minecraft.world.item.Tier TOOL = new net.minecraft.world.item.Tier() {
        private final net.minecraft.world.item.Tier base = com.blakebr0.mysticalagriculture.lib.ModItemTier.AWAKENED_SUPREMIUM;
        @Override public int getUses() { return base.getUses(); }
        @Override public float getSpeed() { return base.getSpeed(); }
        @Override public float getAttackDamageBonus() { return 0; }
        @Override public int getLevel() { return base.getLevel(); }
        @Override public int getEnchantmentValue() { return 30; }
        @Override public net.minecraft.world.item.crafting.Ingredient getRepairIngredient() { return net.minecraft.world.item.crafting.Ingredient.EMPTY; }
    };

    private static final UUID SCHOOL = UUID.fromString("4b8f2d1e-6a3c-4e7b-9f10-2c5d8e1a3b70"),
            POWER = UUID.fromString("4b8f2d1e-6a3c-4e7b-9f10-2c5d8e1a3b71"),
            MANA = UUID.fromString("4b8f2d1e-6a3c-4e7b-9f10-2c5d8e1a3b72");

    /** Main-hand damage and speed as the tooltip shows them (the player's own 1 damage and 4 speed are taken off). */
    public static void base(ImmutableMultimap.Builder<Attribute, AttributeModifier> b, UUID dmgId, UUID speedId, float damage, float speed) {
        b.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(dmgId, "Weapon modifier", damage - 1, AttributeModifier.Operation.ADDITION));
        b.put(Attributes.ATTACK_SPEED, new AttributeModifier(speedId, "Weapon modifier", speed - 4, AttributeModifier.Operation.ADDITION));
    }

    /** A staff in the main hand counts as an Iron's Spells staff of its set's school: +25% school power, +10% spell power, +200 mana (skipped without Iron's). */
    public static void staff(ImmutableMultimap.Builder<Attribute, AttributeModifier> b, SetRules.SetId set) {
        put(b, SetMagic.attr("irons_spellbooks", set.school() + "_spell_power"), SCHOOL, 0.25);
        put(b, SetMagic.attr("irons_spellbooks", "spell_power"), POWER, 0.10);
        Attribute mana = SetMagic.attr("irons_spellbooks", "max_mana");
        if (mana != null) b.put(mana, new AttributeModifier(MANA, "Weapon modifier", 200, AttributeModifier.Operation.ADDITION));
    }

    private static void put(ImmutableMultimap.Builder<Attribute, AttributeModifier> b, Attribute a, UUID id, double v) {
        if (a != null) b.put(a, new AttributeModifier(id, "Weapon modifier", v, AttributeModifier.Operation.MULTIPLY_BASE));
    }

    /** Replace an item's base damage and speed in a modifier map built by its parent class, keeping everything else (augments). */
    public static Multimap<Attribute, AttributeModifier> rebase(Multimap<Attribute, AttributeModifier> from, UUID dmgId, UUID speedId, float damage, float speed) {
        ImmutableMultimap.Builder<Attribute, AttributeModifier> b = ImmutableMultimap.builder();
        from.forEach((a, m) -> { if (!m.getId().equals(dmgId) && !m.getId().equals(speedId)) b.put(a, m); });
        base(b, dmgId, speedId, damage, speed);
        return b.build();
    }

    private SetWeapons() {}
}
