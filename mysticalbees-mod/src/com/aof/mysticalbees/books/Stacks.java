// Copied from books-lib/src/com/aof/books by tools/book_style/sync_lib.py: edit it there, not here.
package com.aof.mysticalbees.books;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Items and creatures written the way Patchouli books write them: "mod:item", "mod:item{nbt}", "mod:item#4",
 *  "tag:forge:ingots/iron", or several of those separated by commas (the page cycles through them). */
public final class Stacks {
    private Stacks() {}

    private static final Map<String, List<ItemStack>> CACHE = new HashMap<>();

    public static List<ItemStack> list(String s) {
        if (s == null || s.isBlank()) return List.of();
        return CACHE.computeIfAbsent(s, Stacks::parseList);
    }

    /** The one to show now, when a slot cycles through several (one a second, like Patchouli). */
    public static ItemStack current(List<ItemStack> l) {
        if (l.isEmpty()) return ItemStack.EMPTY;
        return l.get((int) ((System.currentTimeMillis() / 1000) % l.size()));
    }

    public static ItemStack one(String s) {
        List<ItemStack> l = list(s);
        return l.isEmpty() ? ItemStack.EMPTY : l.get(0);
    }

    private static List<ItemStack> parseList(String s) {
        List<ItemStack> out = new ArrayList<>();
        int depth = 0, start = 0;
        for (int i = 0; i <= s.length(); i++) {
            char c = i < s.length() ? s.charAt(i) : ',';
            if (c == '{' || c == '[') depth++;
            else if (c == '}' || c == ']') depth--;
            else if (c == ',' && depth == 0) {
                String part = s.substring(start, i).trim();
                start = i + 1;
                if (part.startsWith("tag:") || part.startsWith("#")) {                    // "tag:ns:id" as Patchouli writes it, or "#ns:id"
                    ResourceLocation tag = ResourceLocation.tryParse(part.substring(part.startsWith("#") ? 1 : 4));
                    if (tag != null && ForgeRegistries.ITEMS.tags() != null)
                        ForgeRegistries.ITEMS.tags().getTag(ItemTags.create(tag)).forEach(it -> out.add(new ItemStack(it)));
                } else {
                    ItemStack st = parseOne(part);
                    if (!st.isEmpty()) out.add(st);
                }
            }
        }
        return out;
    }

    private static ItemStack parseOne(String s) {
        if (s.isEmpty()) return ItemStack.EMPTY;
        String id = s, nbt = null;
        int count = 1;
        int brace = s.indexOf('{');
        String tail;
        if (brace >= 0) {
            int end = s.lastIndexOf('}');
            id = s.substring(0, brace);
            nbt = s.substring(brace, end + 1);
            tail = s.substring(end + 1);
        } else {
            int hash = s.indexOf('#');
            id = hash >= 0 ? s.substring(0, hash) : s;
            tail = hash >= 0 ? s.substring(hash) : "";
        }
        if (tail.startsWith("#")) {
            try { count = Integer.parseInt(tail.substring(1).trim()); } catch (NumberFormatException ignored) { }
        }
        ResourceLocation rl = ResourceLocation.tryParse(id.trim());
        Item item = rl == null ? null : ForgeRegistries.ITEMS.getValue(rl);
        if (item == null || item == Items.AIR) return ItemStack.EMPTY;
        ItemStack st = new ItemStack(item, Math.max(1, count));
        if (nbt != null) {
            try {
                st.setTag(TagParser.parseTag(nbt));
            } catch (Exception e) {
                BookModel.LOG.warn("book item {}: bad NBT ({})", s, e.getMessage());
            }
        }
        return st;
    }

    /** A creature for the page, made in the client's world: "mod:mob" or "mod:mob{nbt}". Null if it can't be made. */
    public static Entity entity(String s, Level level) {
        if (s == null || level == null) return null;
        try {
            String id = s, nbt = "{}";
            int brace = s.indexOf('{');
            if (brace >= 0) { id = s.substring(0, brace); nbt = s.substring(brace, s.lastIndexOf('}') + 1); }
            CompoundTag tag = TagParser.parseTag(nbt);
            tag.putString("id", id.trim());
            Optional<EntityType<?>> type = EntityType.by(tag);
            if (type.isEmpty()) return null;
            return EntityType.loadEntityRecursive(tag, level, e -> e);
        } catch (Exception e) {
            BookModel.LOG.warn("book creature {} couldn't be made: {}", s, e.toString());
            return null;
        }
    }
}
