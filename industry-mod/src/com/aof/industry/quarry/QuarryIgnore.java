package com.aof.industry.quarry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The Quarry's ignore list entries (walkthrough, 23 Dec, after Mekanism's Digital Miner): an item id ({@code minecraft:tuff}), an
 * item tag ({@code #forge:stone}) or a whole mod ({@code @create}). Whatever matches is thrown away instead of kept.
 */
public final class QuarryIgnore {
    private QuarryIgnore() {}
    public enum Kind { ITEM, TAG, MOD }
    public static Kind kind(String e) { return e.startsWith("#") ? Kind.TAG : e.startsWith("@") ? Kind.MOD : Kind.ITEM; }

    /** Whether the entry names something that exists: a registered item, a tag with at least one item in it, or a loaded mod. */
    public static boolean valid(String e) {
        return switch (kind(e)) {
            case MOD -> e.length() > 1 && ModList.get().isLoaded(e.substring(1));
            case TAG -> { ResourceLocation id = ResourceLocation.tryParse(e.substring(1)); var tags = ForgeRegistries.ITEMS.tags();
                          yield id != null && tags != null && !tags.getTag(TagKey.create(Registries.ITEM, id)).isEmpty(); }
            case ITEM -> { ResourceLocation id = ResourceLocation.tryParse(e); yield id != null && ForgeRegistries.ITEMS.containsKey(id); }
        };
    }
    public static boolean matches(String e, ItemStack s) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(s.getItem()); if (id == null) return false;
        return switch (kind(e)) {
            case MOD -> id.getNamespace().equals(e.substring(1));
            case TAG -> { ResourceLocation t = ResourceLocation.tryParse(e.substring(1)); yield t != null && s.is(TagKey.create(Registries.ITEM, t)); }
            case ITEM -> id.toString().equals(e);
        };
    }
    /** An item to show beside the entry in the list: the item, the tag's first item, or nothing for a mod. */
    public static ItemStack icon(String e) {
        return switch (kind(e)) {
            case ITEM -> { ResourceLocation id = ResourceLocation.tryParse(e); Item it = id == null ? null : ForgeRegistries.ITEMS.getValue(id); yield it == null ? ItemStack.EMPTY : new ItemStack(it); }
            case TAG -> { ResourceLocation id = ResourceLocation.tryParse(e.substring(1)); var tags = ForgeRegistries.ITEMS.tags();
                          yield id == null || tags == null ? ItemStack.EMPTY : tags.getTag(TagKey.create(Registries.ITEM, id)).stream().findFirst().map(ItemStack::new).orElse(ItemStack.EMPTY); }
            case MOD -> ItemStack.EMPTY;
        };
    }
}
