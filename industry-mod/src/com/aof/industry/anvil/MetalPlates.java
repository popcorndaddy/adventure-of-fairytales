package com.aof.industry.anvil;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Which plate an ingot becomes on the anvil: an ingot in forge:ingots/&lt;metal&gt; makes an item from forge:plates/&lt;metal&gt;.
 * Any mod's metal works. When several mods make the same plate, Create's is used first (the pack unifies plates to
 * Create's sheets), then ours, then the first one listed.
 */
public final class MetalPlates {
    private MetalPlates() {}

    public static ItemStack plateFor(ItemStack ingot) {
        if (ingot.isEmpty()) return ItemStack.EMPTY;
        var metal = ingot.getTags().map(TagKey::location)
                .filter(t -> t.getNamespace().equals("forge") && t.getPath().startsWith("ingots/")).findFirst();
        if (metal.isEmpty()) return ItemStack.EMPTY;
        var plates = TagKey.create(net.minecraft.core.registries.Registries.ITEM,
                new ResourceLocation("forge", "plates/" + metal.get().getPath().substring("ingots/".length())));
        var tags = ForgeRegistries.ITEMS.tags();
        if (tags == null) return ItemStack.EMPTY;
        Item best = null; int rank = 99;
        for (Item i : tags.getTag(plates)) {
            var id = ForgeRegistries.ITEMS.getKey(i);
            int r = id == null ? 9 : id.getNamespace().equals("create") ? 0 : id.getNamespace().equals("aof_industry") ? 1 : 2;
            if (r < rank) { rank = r; best = i; }
        }
        return best == null ? ItemStack.EMPTY : new ItemStack(best);
    }
}
