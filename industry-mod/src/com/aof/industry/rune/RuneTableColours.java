package com.aof.industry.rune;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The colour of the ribbon an ingredient trails as it spirals in: a few known items get their own, the rest a soft violet. */
final class RuneTableColours {
    private RuneTableColours() {}
    static int of(ItemStack s) {
        if (s.is(Items.BLAZE_ROD) || s.is(Items.BLAZE_POWDER)) return 0xFFC046;
        if (s.is(Items.ENDER_EYE) || s.is(Items.ENDER_PEARL)) return 0x5FD3B0;
        if (s.is(Items.SCULK_CATALYST)) return 0x3FB6C8;
        if (s.is(Items.EXPERIENCE_BOTTLE)) return 0xB8F06A;
        var id = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(s.getItem());
        if (id != null && id.getPath().contains("ember")) return 0xF07A2A;
        if (id != null && (id.getPath().contains("moonsilver") || id.getPath().contains("resonance"))) return 0x9FD4F5;
        return 0xB48CF0;
    }
}
