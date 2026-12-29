// Copied from books-lib/src/com/aof/books by tools/book_style/sync_lib.py: edit it there, not here.
package com.aof.mysticalbees.books;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Finds what a highlighted name on a page should open: the book's own entry or chapter of that name first, then the
 * item of that name (its recipe). "Honeycomb Blocks" finds the Honeycomb Block. Nothing found means no link.
 */
final class Names {
    private Names() {}

    /** Link targets that open an item's recipe start with this, followed by the item's id. */
    static final String ITEM = "item:";

    private static final Map<String, String> ITEMS = new HashMap<>();

    static String find(BookModel book, String here, String name) {
        List<String> forms = forms(name);
        for (BookModel.Entry e : book.entries.values())
            if (!e.id().equals(here) && e.name().toLowerCase(Locale.ROOT).equals(forms.get(0)) && Hooks.done(e.advancement())) return e.id();
        for (BookModel.Category c : book.categories) if (c.name().toLowerCase(Locale.ROOT).equals(forms.get(0))) return c.id();
        Map<String, String> items = items(book.namespace);
        for (String f : forms) if (items.containsKey(f) && Hooks.known(Stacks.one(items.get(f)))) return ITEM + items.get(f);
        return null;
    }

    static ItemStack stack(String target) { return target.startsWith(ITEM) ? Stacks.one(target.substring(ITEM.length())) : ItemStack.EMPTY; }

    /** The name as written, then its singular. */
    private static List<String> forms(String name) {
        String n = name.toLowerCase(Locale.ROOT).trim();
        while (!n.isEmpty() && ".,:;!".indexOf(n.charAt(n.length() - 1)) >= 0) n = n.substring(0, n.length() - 1);
        List<String> out = new ArrayList<>();
        out.add(n);
        if (n.endsWith("ies")) out.add(n.substring(0, n.length() - 3) + "y");
        if (n.endsWith("ves")) { out.add(n.substring(0, n.length() - 3) + "f"); out.add(n.substring(0, n.length() - 3) + "fe"); }
        if (n.endsWith("es")) out.add(n.substring(0, n.length() - 2));
        if (n.endsWith("s")) out.add(n.substring(0, n.length() - 1));
        else out.add(n + "s");
        return out;
    }

    /** Every item by its English name. When two share a name, the book's own mod wins, then Minecraft, then the first. */
    private static synchronized Map<String, String> items(String ns) {
        if (ITEMS.isEmpty()) {
            Map<String, Integer> rank = new HashMap<>();
            for (Item it : ForgeRegistries.ITEMS) {
                var id = ForgeRegistries.ITEMS.getKey(it);
                if (it == Items.AIR || id == null || id.getPath().endsWith("icon")) continue;     // a mod's creative tab picture carries the mod's name
                String name;
                try {
                    name = new ItemStack(it).getHoverName().getString().toLowerCase(Locale.ROOT);
                } catch (RuntimeException e) {
                    continue;                                 // an item that can't name itself without a player
                }
                String mod = id.getNamespace();
                int r = mod.equals(ns) ? 0 : mod.startsWith("aof_") || mod.equals("mysticalbees") ? 1 : mod.equals("minecraft") ? 2 : 3;
                if (r < rank.getOrDefault(name, 9)) { rank.put(name, r); ITEMS.put(name, id.toString()); }
            }
        }
        return ITEMS;
    }
}
