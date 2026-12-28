package com.aof.mysticalbees.sets;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import java.util.UUID;

/**
 * What every set piece shares. Each set's four armour classes extend Mystical Agriculture's essence armour (so they keep
 * augment slots), implement {@link Piece} and call these helpers.
 */
public final class SetArmor {
    public static final int TIER = 5, SLOTS = 3;
    private static final EquipmentSlot[] ARMOUR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final UUID[] HEALTH = ids("5b0d6a91-1f3e-4f0a-9d4e-6b1c2a7e0b0");
    private static final UUID[] KNOCKBACK = ids("5b0d6a91-1f3e-4f0a-9d4e-6b1c2a7e0c0");
    private static final UUID[] LEAN = ids("5b0d6a91-1f3e-4f0a-9d4e-6b1c2a7e0d0"), LEAN2 = ids("5b0d6a91-1f3e-4f0a-9d4e-6b1c2a7e0e0");

    /** Marks an armour item as a piece of a set. */
    public interface Piece { SetRules.SetId setId(); }

    static UUID[] ids(String prefix) {
        UUID[] u = new UUID[4];
        for (int i = 0; i < 4; i++) u[i] = UUID.fromString(prefix + (i + 1));
        return u;
    }

    /** The piece's own modifiers: base armour plus health, footing and the per-piece magic. */
    public static Multimap<Attribute, AttributeModifier> modifiers(Multimap<Attribute, AttributeModifier> base, EquipmentSlot slot,
                                                                   EquipmentSlot mine, SetRules.SetId set) {
        if (slot != mine) return base;
        ImmutableMultimap.Builder<Attribute, AttributeModifier> b = ImmutableMultimap.builder();
        b.putAll(base);
        int i = mine.getIndex();
        b.put(Attributes.MAX_HEALTH, new AttributeModifier(HEALTH[i], "Set health", SetRules.HEALTH_PER_PIECE, AttributeModifier.Operation.ADDITION));
        b.put(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(KNOCKBACK[i], "Set footing", SetRules.KNOCKBACK_PER_PIECE, AttributeModifier.Operation.ADDITION));
        lean(b, i, set);
        SetMagic.perPiece(b, i, set);
        return b.build();
    }

    /** The set's own lean, a quarter a piece: Storm speed, Ember attack, Frost armour and toughness, Verdant hearts, Soul spells. */
    private static void lean(ImmutableMultimap.Builder<Attribute, AttributeModifier> b, int i, SetRules.SetId set) {
        AttributeModifier.Operation add = AttributeModifier.Operation.ADDITION, base = AttributeModifier.Operation.MULTIPLY_BASE;
        switch (set) {
            case STORM -> b.put(Attributes.MOVEMENT_SPEED, new AttributeModifier(LEAN[i], "Stormforged speed", SetRules.STORM_SPEED / 4, base));
            case EMBER -> b.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(LEAN[i], "Emberforged attack", SetRules.EMBER_ATTACK / 4, base));
            case FROST -> {
                b.put(Attributes.ARMOR, new AttributeModifier(LEAN[i], "Frostforged armour", SetRules.FROST_ARMOUR / 4, add));
                b.put(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(LEAN2[i], "Frostforged toughness", SetRules.FROST_TOUGHNESS / 4, add));
            }
            case VERDANT -> b.put(Attributes.MAX_HEALTH, new AttributeModifier(LEAN[i], "Verdantforged health", SetRules.VERDANT_HEALTH / 4, add));
            case SOUL -> {
                Attribute power = SetMagic.attr("irons_spellbooks", "spell_power");
                if (power != null) b.put(power, new AttributeModifier(LEAN[i], "Soulforged spell power", SetRules.SOUL_SPELL_POWER / 4, base));
            }
        }
    }

    /** How many pieces of this set the player wears; pass null to count every set. */
    public static int pieces(Player p, SetRules.SetId set) {
        int n = 0;
        for (EquipmentSlot s : ARMOUR)
            if (p.getItemBySlot(s).getItem() instanceof Piece piece && (set == null || piece.setId() == set)) n++;
        return n;
    }

    /** The NBT key a Dragon Upgrade Template sets on an armour piece: "fire", "ice" or "lightning". */
    public static final String DRAGON_TAG = "mysticalbees_dragon";

    public static String dragon(ItemStack st) { return st.hasTag() ? st.getTag().getString(DRAGON_TAG) : ""; }

    /** Pieces of this set worn with the upgrade of the set's own dragon. */
    public static int dragonPieces(Player p, SetRules.SetId set) {
        String want = SetRules.dragonOf(set);
        if (want == null) return 0;
        int n = 0;
        for (EquipmentSlot s : ARMOUR) {
            ItemStack st = p.getItemBySlot(s);
            if (st.getItem() instanceof Piece piece && piece.setId() == set && want.equals(dragon(st))) n++;
        }
        return n;
    }

    /** Whether any worn piece of this set carries this dragon's upgrade (the Dune and Astral templates fit any set). */
    public static boolean hasDragon(Player p, SetRules.SetId set, String kind) {
        for (EquipmentSlot s : ARMOUR) {
            ItemStack st = p.getItemBySlot(s);
            if (st.getItem() instanceof Piece piece && piece.setId() == set && kind.equals(dragon(st))) return true;
        }
        return false;
    }

    public static boolean fullSet(Player p, SetRules.SetId set) { return SetRules.fullSet(pieces(p, set)); }

    private SetArmor() {}
}
