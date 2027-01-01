package com.aof.industry.ore;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/** Other mods' ores by tag (owner, 29 Dec: every ore crushed, whatever mod it's from). A raw ore in {@code forge:raw_materials/<metal>}
 *  crushes into that metal's dust when some mod has one. */
public final class OreTags {
    private OreTags() {}
    private static final String RAW = "raw_materials/", DUST = "dusts/";
    public static ItemStack crushed(ItemStack raw) {
        var tags = ForgeRegistries.ITEMS.tags();
        if (tags == null || raw.isEmpty()) return ItemStack.EMPTY;
        for (var t : raw.getTags().toList()) {
            if (!t.location().getNamespace().equals("forge") || !t.location().getPath().startsWith(RAW)) continue;
            var d = tags.getTag(ItemTags.create(new ResourceLocation("forge", DUST + t.location().getPath().substring(RAW.length()))));
            if (!d.isEmpty()) return new ItemStack(d.iterator().next());
        }
        return ItemStack.EMPTY;
    }
}
