package com.aof.industry.filter;

import com.aof.industry.sorting.Families;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The items an Item Filter lets through (owner, 20 Dec: a clip-on plate, no screen). Broad by default (owner, 21 Dec 15:55):
 * one item stands for its whole family ("a chestplate should mean ANY chestplate"; families are data files, see
 * {@link Families}), and clicking the filter with the same item again switches it to only that item. Only the item counts,
 * never its data: enchantments, damage, affixes and stats don't matter. An empty filter lets everything through.
 */
public final class ItemFilter {
    public static final int MOST = 9;
    private final List<Item> items = new ArrayList<>();
    private final Set<Item> only = new HashSet<>();

    public List<Item> items() { return items; }
    public boolean isEmpty() { return items.isEmpty(); }
    public boolean has(Item i) { return items.contains(i); }
    /** Whether {@code i} stands for only itself rather than its family. */
    public boolean only(Item i) { return only.contains(i) || Families.of(i) == null; }
    /** Whether this item may pass. */
    public boolean allows(ItemStack s) { return items.isEmpty() || names(s); }
    /** Whether the filter names this item, itself or through its family (an empty filter names nothing). */
    public boolean names(ItemStack s) {
        if (s.isEmpty()) return false;
        Item it = s.getItem(); ResourceLocation fam = null; boolean looked = false;
        for (Item i : items) {
            if (i == it) return true;
            if (only.contains(i)) continue;
            ResourceLocation f = Families.of(i);
            if (f == null) continue;
            if (!looked) { fam = Families.of(it); looked = true; }
            if (f.equals(fam)) return true;
        }
        return false;
    }
    /** Add an item (standing for its family); false when the filter is full. */
    public boolean add(ItemStack s) {
        if (s.isEmpty() || items.size() >= MOST || items.contains(s.getItem())) return false;
        items.add(s.getItem()); return true;
    }
    /** Switch an item between its family and only itself; returns true when it now means only itself. */
    public boolean toggle(Item i) { if (!only.remove(i)) only.add(i); return only(i); }
    /** Take off the last item added; empty when there was none. */
    public ItemStack removeLast() {
        if (items.isEmpty()) return ItemStack.EMPTY;
        Item i = items.remove(items.size() - 1); only.remove(i); return new ItemStack(i);
    }
    /** What one entry takes, in words: "Ingots (all)" or "Iron Ingot (only)". */
    public Component describe(Item i) {
        ResourceLocation f = Families.of(i);
        if (f == null) return new ItemStack(i).getHoverName();
        if (only.contains(i)) return Component.translatable("filter.aof_industry.only", new ItemStack(i).getHoverName());
        return Component.translatable("filter.aof_industry.family", Component.translatable("family." + f.getNamespace() + "." + f.getPath()), new ItemStack(i).getHoverName());
    }

    public ListTag save() {
        ListTag l = new ListTag();
        for (Item i : items) l.add(StringTag.valueOf((only.contains(i) ? "=" : "") + ForgeRegistries.ITEMS.getKey(i)));
        return l;
    }
    public static ItemFilter load(ListTag l) {
        ItemFilter f = new ItemFilter();
        for (Tag t : l) {
            String s = t.getAsString(); boolean exact = s.startsWith("=");
            Item i = ForgeRegistries.ITEMS.getValue(ResourceLocation.tryParse(exact ? s.substring(1) : s));
            if (i != null && i != Items.AIR && f.items.size() < MOST && !f.items.contains(i)) { f.items.add(i); if (exact) f.only.add(i); }
        }
        return f;
    }
}
