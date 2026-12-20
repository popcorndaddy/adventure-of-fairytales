package com.aof.industry.filter;

import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * The items an Item Filter lets through (owner, 20 Dec: a clip-on plate, no screen). It matches the item only, so a damaged or
 * enchanted copy still counts. An empty filter lets everything through until something is set on it.
 */
public final class ItemFilter {
    public static final int MOST = 9;
    private final List<Item> items = new ArrayList<>();

    public List<Item> items() { return items; }
    public boolean isEmpty() { return items.isEmpty(); }
    /** Whether this item may pass. */
    public boolean allows(ItemStack s) { return items.isEmpty() || names(s); }
    /** Whether this item is one the filter names (an empty filter names nothing). */
    public boolean names(ItemStack s) { return !s.isEmpty() && items.contains(s.getItem()); }
    /** Add an item; false when it's already there or the filter is full. */
    public boolean add(ItemStack s) {
        if (s.isEmpty() || items.size() >= MOST || items.contains(s.getItem())) return false;
        items.add(s.getItem()); return true;
    }
    /** Take off the last item added; empty when there was none. */
    public ItemStack removeLast() { return items.isEmpty() ? ItemStack.EMPTY : new ItemStack(items.remove(items.size() - 1)); }

    public ListTag save() {
        ListTag l = new ListTag();
        for (Item i : items) l.add(StringTag.valueOf(String.valueOf(ForgeRegistries.ITEMS.getKey(i))));
        return l;
    }
    public static ItemFilter load(ListTag l) {
        ItemFilter f = new ItemFilter();
        for (Tag t : l) {
            Item i = ForgeRegistries.ITEMS.getValue(ResourceLocation.tryParse(t.getAsString()));
            if (i != null && i != Items.AIR && f.items.size() < MOST && !f.items.contains(i)) f.items.add(i);
        }
        return f;
    }
}
