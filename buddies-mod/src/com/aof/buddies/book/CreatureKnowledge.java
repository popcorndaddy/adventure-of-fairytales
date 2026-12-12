package com.aof.buddies.book;

import com.aof.buddies.mind.FieldGuideWriter;
import com.aof.buddies.mind.FieldGuideWriter.Knowledge;
import com.aof.buddies.mind.SpeciesProfile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * What a player knows: a level per species, and the last page written about each of their companions (so a friend
 * left at home still has a page). Kept in the player's persisted data, so it survives death.
 */
public final class CreatureKnowledge {
    private CreatureKnowledge() {}

    static final String KEY = "aof_creature_book";

    private static CompoundTag root(Player p) {
        CompoundTag data = p.getPersistentData();
        if (!data.contains(Player.PERSISTED_NBT_TAG)) data.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        CompoundTag kept = data.getCompound(Player.PERSISTED_NBT_TAG);
        if (!kept.contains(KEY)) kept.put(KEY, new CompoundTag());
        return kept.getCompound(KEY);
    }

    private static CompoundTag child(CompoundTag parent, String key) {
        if (!parent.contains(key)) parent.put(key, new CompoundTag());
        return parent.getCompound(key);
    }

    public static Knowledge get(Player p, String speciesId) {
        int i = child(root(p), "species").getByte(speciesId);
        Knowledge[] all = Knowledge.values();
        return all[Math.max(0, Math.min(all.length - 1, i))];
    }

    /** Raises what the player knows about a species (never lowers it). Tells them if they're carrying the book. */
    public static boolean raise(ServerPlayer p, SpeciesProfile sp, Knowledge k) {
        if (get(p, sp.id).ordinal() >= k.ordinal()) return false;
        child(root(p), "species").putByte(sp.id, (byte) k.ordinal());
        if (hasBook(p)) {
            String key = switch (k) {
                case GLIMPSED -> "message.aof_buddies.book.glimpsed";
                case STUDIED -> "message.aof_buddies.book.studied";
                default -> "message.aof_buddies.book.befriended";
            };
            p.displayClientMessage(Component.translatable(key, sp.name), true);
        }
        return true;
    }

    static boolean hasBook(Player p) {
        return p.getInventory().contains(new ItemStack(Books.BOOK_OF_CREATURES.get()));
    }

    // ---------------------------------------------------------------- companion pages

    public static void remember(Player p, BookContents.CompanionEntry c) {
        CompoundTag t = new CompoundTag();
        t.putString("entity", c.entity());
        t.putString("kind", c.kind());
        t.putBoolean("lost", c.lost());
        t.put("page", pageTag(c.page()));
        ListTag scales = new ListTag();
        for (BookContents.Scale s : c.scales()) {
            CompoundTag st = new CompoundTag();
            st.putString("low", s.low()); st.putString("high", s.high());
            st.putFloat("min", s.min()); st.putFloat("max", s.max()); st.putFloat("value", s.value());
            scales.add(st);
        }
        t.put("scales", scales);
        child(root(p), "companions").put(c.uuid().toString(), t);
    }

    /** A companion died: its page stays, marked as lost. */
    public static void markLost(Player p, UUID id) {
        CompoundTag all = child(root(p), "companions");
        String k = id.toString();
        if (all.contains(k)) all.getCompound(k).putBoolean("lost", true);
    }

    /** Every companion page the player has, as last written. */
    static List<BookContents.CompanionEntry> remembered(Player p) {
        List<BookContents.CompanionEntry> out = new ArrayList<>();
        CompoundTag all = child(root(p), "companions");
        for (String k : all.getAllKeys()) {
            UUID id;
            try { id = UUID.fromString(k); } catch (IllegalArgumentException e) { continue; }
            CompoundTag t = all.getCompound(k);
            List<BookContents.Scale> scales = new ArrayList<>();
            ListTag sl = t.getList("scales", Tag.TAG_COMPOUND);
            for (int i = 0; i < sl.size(); i++) {
                CompoundTag st = sl.getCompound(i);
                scales.add(new BookContents.Scale(st.getString("low"), st.getString("high"), st.getFloat("min"), st.getFloat("max"), st.getFloat("value")));
            }
            out.add(new BookContents.CompanionEntry(id, -1, t.getString("entity"), t.getString("kind"), false, t.getBoolean("lost"),
                    page(t.getCompound("page")), scales));
        }
        return out;
    }

    private static CompoundTag pageTag(FieldGuideWriter.Page pg) {
        CompoundTag t = new CompoundTag();
        t.putString("title", pg.title());
        t.putString("subtitle", pg.subtitle());
        ListTag paras = new ListTag();
        for (String s : pg.paragraphs()) paras.add(StringTag.valueOf(s));
        t.put("paragraphs", paras);
        ListTag facts = new ListTag();
        for (String[] f : pg.facts()) {
            CompoundTag ft = new CompoundTag();
            ft.putString("k", f[0]); ft.putString("v", f[1]);
            facts.add(ft);
        }
        t.put("facts", facts);
        return t;
    }

    private static FieldGuideWriter.Page page(CompoundTag t) {
        List<String> paras = new ArrayList<>();
        ListTag pl = t.getList("paragraphs", Tag.TAG_STRING);
        for (int i = 0; i < pl.size(); i++) paras.add(pl.getString(i));
        List<String[]> facts = new ArrayList<>();
        ListTag fl = t.getList("facts", Tag.TAG_COMPOUND);
        for (int i = 0; i < fl.size(); i++) facts.add(new String[]{fl.getCompound(i).getString("k"), fl.getCompound(i).getString("v")});
        return new FieldGuideWriter.Page(t.getString("title"), t.getString("subtitle"), paras, facts);
    }
}
