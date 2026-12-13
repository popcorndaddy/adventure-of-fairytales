package com.aof.buddies.mind.storage;

import com.aof.buddies.mind.Tree;

import java.util.*;

/**
 * The players' marks on their storage, shared by everyone in the world (owner, 13 Dec): which chests are marked with
 * the staff, each chest's name in the ledger ("Chest 4" until renamed), and what a chest is for, if a player said so.
 * (Rooms, networks and overflow chests were tried and dropped on 13 Dec as too much for players: older saves' rooms
 * are simply not read.)
 */
public final class StorageMarks {
    /** What a chest is for: a kind of thing (a sorting category), things of one shape (an item tag), or one item. */
    public record Purpose(String kind, String value) {
        public static Purpose category(String c) { return new Purpose("category", c); }
        public static Purpose shape(String tag) { return new Purpose("shape", tag); }
        public static Purpose item(String id) { return new Purpose("item", id); }
        public boolean isCategory() { return kind.equals("category"); }
        public boolean isShape() { return kind.equals("shape"); }
        public boolean isItem() { return kind.equals("item"); }
        /** In plain words for the ledger: "Building", "Logs", "Iron bars". */
        public String describe() {
            String v = value.substring(value.indexOf(':') + 1);
            v = v.substring(v.lastIndexOf('/') + 1).replace('_', ' ');
            return v.isEmpty() ? v : Character.toUpperCase(v.charAt(0)) + v.substring(1);
        }
        Tree save() { return new Tree().put("kind", kind).put("value", value); }
        static Purpose load(Tree t) { return t.has("kind") ? new Purpose(t.s("kind", "category"), t.s("value", "misc")) : null; }
    }

    private final Set<Long> marked = new HashSet<>();
    private final Map<Long, String> names = new HashMap<>();
    private final Map<Long, Purpose> purposes = new HashMap<>();
    private int nextChest = 1;

    /** Marks a chest, or unmarks it if it was marked. Returns whether it is marked now. */
    public boolean toggleMark(long pos) {
        if (marked.remove(pos)) return false;
        marked.add(pos);
        return true;
    }
    public boolean isMarked(long pos) { return marked.contains(pos); }
    public boolean unmark(long pos) { return marked.remove(pos); }
    public Set<Long> marked() { return Collections.unmodifiableSet(marked); }

    /** A chest's name in the ledger; one it hasn't listed before gets the next number ("Chest 4"), and keeps it. */
    public String chestName(long pos) { return names.computeIfAbsent(pos, k -> "Chest " + nextChest++); }
    public void nameChest(long pos, String name) { if (name != null && !name.isBlank()) names.put(pos, name.strip()); }
    public Purpose purpose(long pos) { return purposes.get(pos); }
    public void setPurpose(long pos, Purpose p) { if (p == null) purposes.remove(pos); else purposes.put(pos, p); }
    /** A chest that's gone: forget its mark, name and purpose. */
    public void forgetChest(long pos) { marked.remove(pos); names.remove(pos); purposes.remove(pos); }
    public void clearMarks() { marked.clear(); }

    public Tree save() {
        List<Tree> ms = new ArrayList<>();
        for (long m : marked) ms.add(new Tree().put("p", m));
        List<Tree> cs = new ArrayList<>();
        Set<Long> chests = new HashSet<>(names.keySet()); chests.addAll(purposes.keySet());
        for (long c : chests) {
            Tree ct = new Tree().put("p", c).put("name", names.get(c));
            if (purposes.get(c) != null) ct.put("purpose", purposes.get(c).save());
            cs.add(ct);
        }
        return new Tree().put("nextChest", nextChest).putList("marked", ms).putList("chests", cs);
    }

    public static StorageMarks load(Tree t) {
        StorageMarks s = new StorageMarks();
        for (Tree mt : t.list("marked")) s.marked.add(mt.l("p", 0));
        s.nextChest = Math.max(1, t.i("nextChest", 1));
        for (Tree ct : t.list("chests")) {
            long c = ct.l("p", 0);
            if (ct.has("name")) s.names.put(c, ct.s("name", "Chest"));
            Purpose p = Purpose.load(ct.t("purpose"));
            if (p != null) s.purposes.put(c, p);
        }
        return s;
    }
}
