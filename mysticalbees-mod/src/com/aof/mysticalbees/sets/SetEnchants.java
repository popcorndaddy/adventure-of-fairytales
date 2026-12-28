package com.aof.mysticalbees.sets;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Built-in enchantments for the elemental sets (design bible section 13: the same on every set). They are written onto the stack when it is crafted, shown in JEI and the
 * creative tab, and topped back up while the item sits in an inventory (so older pieces get them too). They sit
 * alongside anything else the player adds; incompatible pairs like Protection + Blast Protection are allowed here.
 */
public final class SetEnchants {
    // rework batch 5 (owner, 27 Dec): the armour has no built-in enchantments any more; enchanting it is the player's choice
    public static final Map<Enchantment, Integer> SHIELD = of(Enchantments.THORNS, 3);

    private static Map<Enchantment, Integer> of(Object... kv) {
        Map<Enchantment, Integer> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) m.put((Enchantment) kv[i], (Integer) kv[i + 1]);
        return m;
    }

    /** Raise the stack's enchantments to at least the built-in levels. */
    public static ItemStack apply(ItemStack stack, Map<Enchantment, Integer> wanted) {
        Map<Enchantment, Integer> has = EnchantmentHelper.getEnchantments(stack);
        boolean changed = false;
        for (Map.Entry<Enchantment, Integer> e : wanted.entrySet()) {
            if (has.getOrDefault(e.getKey(), 0) < e.getValue()) { has.put(e.getKey(), e.getValue()); changed = true; }
        }
        if (changed) EnchantmentHelper.setEnchantments(has, stack);
        return stack;
    }

    /** From inventoryTick: once a second, server side only. */
    public static void tick(ItemStack stack, Level level, Entity holder, Map<Enchantment, Integer> wanted) {
        if (!level.isClientSide && level.getGameTime() % 20 == 0) apply(stack, wanted);
    }

    private SetEnchants() {}
}
