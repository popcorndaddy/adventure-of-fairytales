package com.aof.mysticalbees.sets;

import com.google.common.collect.ImmutableMultimap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.UUID;

/**
 * The sets' magic for Iron's Spells and Ars Nouveau (design bible section 13). Attributes are looked up by name, so
 * nothing happens when a magic mod isn't installed.
 */
public final class SetMagic {
    private static final UUID[] MANA = SetArmor.ids("6c1e7b02-2a4f-4b1a-8e5f-7c2d3b8f1c0");
    private static final UUID[] POWER = SetArmor.ids("6c1e7b02-2a4f-4b1a-8e5f-7c2d3b8f1d0");
    private static final UUID[] ARS = SetArmor.ids("6c1e7b02-2a4f-4b1a-8e5f-7c2d3b8f1e0");
    private static final UUID FULL_POWER = UUID.fromString("6c1e7b02-2a4f-4b1a-8e5f-7c2d3b8f1f01");
    private static final UUID FULL_RESIST = UUID.fromString("6c1e7b02-2a4f-4b1a-8e5f-7c2d3b8f1f02");

    static Attribute attr(String ns, String path) {
        return ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation(ns, path));
    }

    static void perPiece(ImmutableMultimap.Builder<Attribute, AttributeModifier> b, int slot, SetRules.SetId set) {
        Attribute mana = attr("irons_spellbooks", "max_mana");
        if (mana != null) b.put(mana, new AttributeModifier(MANA[slot], "Set mana", SetRules.MANA_PER_PIECE, AttributeModifier.Operation.ADDITION));
        Attribute power = attr("irons_spellbooks", set.school() + "_spell_power");
        if (power != null) b.put(power, new AttributeModifier(POWER[slot], "Set school power", SetRules.SCHOOL_POWER_PER_PIECE, AttributeModifier.Operation.ADDITION));
        Attribute ars = attr("ars_nouveau", "ars_nouveau.perk.max_mana");
        if (ars != null) b.put(ars, new AttributeModifier(ARS[slot], "Set Ars mana", SetRules.ARS_MANA_PER_PIECE, AttributeModifier.Operation.ADDITION));
    }

    /** The full-set school bonus: added while all four pieces of one set are worn, removed as soon as one comes off. */
    @SubscribeEvent
    public static void onEquip(LivingEquipmentChangeEvent e) {
        if (!(e.getEntity() instanceof Player p) || p.level().isClientSide || !e.getSlot().isArmor()) return;
        for (SetRules.SetId set : SetRules.SetId.values()) {
            boolean full = SetArmor.fullSet(p, set);
            apply(p, attr("irons_spellbooks", set.school() + "_spell_power"), FULL_POWER, set, SetRules.SCHOOL_POWER_FULL_SET, full);
            apply(p, attr("irons_spellbooks", set.school() + "_magic_resist"), FULL_RESIST, set, SetRules.SCHOOL_RESIST_FULL_SET, full);
        }
    }

    private static void apply(Player p, Attribute a, UUID id, SetRules.SetId set, double amount, boolean on) {
        if (a == null) return;
        AttributeInstance inst = p.getAttribute(a);
        if (inst == null) return;
        // each set's school has its own attribute, so one id per bonus is enough
        AttributeModifier had = inst.getModifier(id);
        if (on && had == null) inst.addTransientModifier(new AttributeModifier(id, "Full set " + set.name(), amount, AttributeModifier.Operation.ADDITION));
        else if (!on && had != null) inst.removeModifier(id);
    }

    private SetMagic() {}
}
