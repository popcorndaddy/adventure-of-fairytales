package com.aof.buddies.mind.storage.mc;

import com.aof.buddies.mind.mc.SortRulesData;
import com.aof.buddies.mind.storage.StorageMarks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/**
 * Everything the Storage Ledger can change, done on the server and checked there (the screen only asks). Shared by
 * every player. Each returns a short plain message, or null if it couldn't be done. The /storage commands call the
 * same methods, so the bench tests exercise exactly what the screen does.
 */
public final class LedgerActions {
    private LedgerActions() {}

    public static final int NAME_MAX = 24;

    private static String clean(String s) {
        if (s == null) return null;
        s = s.strip().replaceAll("[\\p{Cntrl}§]", "");
        return s.isEmpty() ? null : s.length() > NAME_MAX ? s.substring(0, NAME_MAX) : s;
    }

    /** What a chest is for: a kind of thing, things of one shape, one item, or nothing (null). */
    public static String chestPurpose(ServerLevel level, BlockPos chest, StorageMarks.Purpose p) {
        StorageMarksData d = StorageMarksData.get(level);
        long at = StorageIndexData.canonical(level, chest).asLong();
        StorageMarks.Purpose old = d.marks().purpose(at);
        SortRulesData rules = SortRulesData.get(level);
        if (old != null && old.isItem()) rules.forget(old.value());                      // its old one-item rule goes
        d.marks().setPurpose(at, p);
        if (p != null && p.isItem()) rules.teachChest(level, p.value(), at);
        d.changed();
        StorageIndexData.changed(level, chest);
        return p == null ? "No purpose" : "For " + p.describe();
    }

    public static String nameChest(ServerLevel level, BlockPos chest, String name) {
        StorageMarksData d = StorageMarksData.get(level); String n = clean(name);
        if (n == null) return null;
        d.marks().nameChest(StorageIndexData.canonical(level, chest).asLong(), n);
        d.changed();
        return "Renamed to " + n;
    }

    public static String unmark(ServerLevel level, BlockPos chest) {
        StorageMarksData d = StorageMarksData.get(level);
        boolean ok = d.marks().unmark(StorageIndexData.canonical(level, chest).asLong());
        d.changed();
        return ok ? "Chest unmarked" : null;
    }

    public static String forgetLesson(ServerLevel level, String key) {
        return SortRulesData.get(level).forgetLesson(key) ? "Forgotten" : null;
    }
}
