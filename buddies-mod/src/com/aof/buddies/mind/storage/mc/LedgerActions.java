package com.aof.buddies.mind.storage.mc;

import com.aof.buddies.mind.mc.SortRulesData;
import com.aof.buddies.mind.storage.Storerooms;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/**
 * Everything the Storage Ledger can change, done on the server and checked there (the screen only asks). Shared by
 * every player (owner, 13 Dec). Each returns a short plain message, or null if it couldn't be done.
 * The /storage commands call the same methods, so the bench tests exercise exactly what the screen does.
 */
public final class LedgerActions {
    private LedgerActions() {}

    public static final int NAME_MAX = 24;

    private static String clean(String s) {
        if (s == null) return null;
        s = s.strip().replaceAll("[\\p{Cntrl}§]", "");
        return s.isEmpty() ? null : s.length() > NAME_MAX ? s.substring(0, NAME_MAX) : s;
    }

    private static String done(ServerLevel level, StoreroomData d, String msg) { d.changed(level); return msg; }

    public static String renameRoom(ServerLevel level, int room, String name) {
        StoreroomData d = StoreroomData.get(level); String n = clean(name);
        return n != null && d.rooms().rename(room, n) ? done(level, d, "Renamed to " + n) : null;
    }

    /** A room's purpose: a kind of thing or things of one shape (a single item is for chests only). */
    public static String roomPurpose(ServerLevel level, int room, Storerooms.Purpose p) {
        StoreroomData d = StoreroomData.get(level);
        if (p != null && p.isItem()) return null;
        return d.rooms().setPurpose(room, p) ? done(level, d, p == null ? "No purpose" : "For " + p.describe()) : null;
    }

    public static String chestPurpose(ServerLevel level, BlockPos chest, Storerooms.Purpose p) {
        StoreroomData d = StoreroomData.get(level);
        long at = StorageIndexData.canonical(level, chest).asLong();
        Storerooms.Purpose old = d.rooms().chestPurpose(at);
        SortRulesData rules = SortRulesData.get(level);
        if (old != null && old.isItem()) rules.forget(old.value());                      // its old one-item rule goes
        d.rooms().setChestPurpose(at, p);
        if (p != null && p.isItem()) rules.teachChest(level, p.value(), at);
        return done(level, d, p == null ? "No purpose" : "For " + p.describe());
    }

    public static String overflow(ServerLevel level, int room, BlockPos chest) {
        StoreroomData d = StoreroomData.get(level);
        Long at = chest == null ? null : StorageIndexData.canonical(level, chest).asLong();
        return d.rooms().setOverflow(room, at) ? done(level, d, at == null ? "No overflow chest" : "Overflow: " + d.rooms().chestName(at)) : null;
    }

    public static String nameChest(ServerLevel level, BlockPos chest, String name) {
        StoreroomData d = StoreroomData.get(level); String n = clean(name);
        if (n == null) return null;
        d.rooms().nameChest(StorageIndexData.canonical(level, chest).asLong(), n);
        return done(level, d, "Renamed to " + n);
    }

    public static String unmark(ServerLevel level, BlockPos chest) {
        StoreroomData d = StoreroomData.get(level);
        return d.rooms().unmark(StorageIndexData.canonical(level, chest).asLong()) ? done(level, d, "Chest unmarked") : null;
    }

    public static String merge(ServerLevel level, int from, int into) {
        StoreroomData d = StoreroomData.get(level);
        return d.rooms().merge(from, into) ? done(level, d, "Merged into " + d.rooms().room(into).name()) : null;
    }

    public static String removeBox(ServerLevel level, int room, int box) {
        StoreroomData d = StoreroomData.get(level);
        return d.rooms().removeBox(room, box) ? done(level, d, "Box removed") : null;
    }

    public static String network(ServerLevel level, int room, String network) {
        StoreroomData d = StoreroomData.get(level);
        String n = network == null ? null : clean(network);
        return d.rooms().setNetwork(room, n) ? done(level, d, n == null ? "Not in a network" : "In " + n) : null;
    }

    public static String renameNetwork(ServerLevel level, String from, String to) {
        StoreroomData d = StoreroomData.get(level); String n = clean(to);
        if (n == null || !d.rooms().networks().contains(from)) return null;
        d.rooms().renameNetwork(from, n);
        return done(level, d, "Renamed to " + n);
    }

    public static String forgetLesson(ServerLevel level, String scope, String key) {
        return SortRulesData.get(level).forgetLesson(scope, key) ? "Forgotten" : null;
    }

    public static String widenLesson(ServerLevel level, String scope, String key) {
        return SortRulesData.get(level).widenLesson(scope, key) ? "Applies everywhere now" : null;
    }
}
