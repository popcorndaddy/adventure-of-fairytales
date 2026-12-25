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
        SetMagic.perPiece(b, i, set);
        return b.build();
    }

    /** How many pieces of this set the player wears; pass null to count every set. */
    public static int pieces(Player p, SetRules.SetId set) {
        int n = 0;
        for (EquipmentSlot s : ARMOUR)
            if (p.getItemBySlot(s).getItem() instanceof Piece piece && (set == null || piece.setId() == set)) n++;
        return n;
    }

    public static boolean fullSet(Player p, SetRules.SetId set) { return SetRules.fullSet(pieces(p, set)); }

    /** Called from each piece's inventoryTick, onCraftedBy and getDefaultInstance. */
    public static void tick(ItemStack st, Level l, EquipmentSlot mine) { SetEnchants.tick(st, l, null, SetEnchants.forSlot(mine)); }
    public static ItemStack enchant(ItemStack st, EquipmentSlot mine) { return SetEnchants.apply(st, SetEnchants.forSlot(mine)); }

    private SetArmor() {}
}
