package com.aof.buddies.mind.storage;

import com.aof.buddies.mind.Tree;

import java.util.*;

/** What the index knows about one container. The real inventory is always the truth; this is knowledge about it. */
public final class StorageRecord {
    private final StorageId id;
    Access access = Access.OK;
    long lastSeen, lastRead = Long.MIN_VALUE;
    Map<String, Integer> contents = Map.of();
    int freeSlots = -1, totalSlots = -1;
    String label, network;

    StorageRecord(StorageId id, long now) { this.id = id; this.lastSeen = now; }

    public StorageId id() { return id; }
    public Access access() { return access; }
    public long lastSeen() { return lastSeen; }
    public long lastRead() { return lastRead; }
    public Map<String, Integer> contents() { return contents; }
    public int count(String item) { return contents.getOrDefault(item, 0); }
    public int freeSlots() { return freeSlots; }
    public int totalSlots() { return totalSlots; }
    public String label() { return label; }
    public String network() { return network; }
    public Freshness freshness(long now) { return Freshness.of(lastRead, now); }
    /** Its contents can be relied on without checking: accessible and read recently. */
    public boolean verified() { return access == Access.OK && lastRead != Long.MIN_VALUE; }

    public void setLabel(String l) { label = l; }
    public void setNetwork(String n) { network = n; }

    Tree save() {
        Tree t = new Tree().put("dim", id.dimension()).put("pos", id.pos()).put("block", id.block()).put("gen", id.generation())
                .put("access", access.name()).put("seen", lastSeen).put("read", lastRead).put("free", freeSlots).put("total", totalSlots)
                .put("label", label).put("network", network);
        List<Tree> items = new ArrayList<>();
        contents.forEach((k, v) -> items.add(new Tree().put("id", k).put("n", v)));
        return t.putList("items", items);
    }

    static StorageRecord load(Tree t) {
        StorageRecord r = new StorageRecord(new StorageId(t.s("dim", "?"), t.l("pos", 0), t.s("block", "?"), t.l("gen", 0)), t.l("seen", 0));
        try { r.access = Access.valueOf(t.s("access", "OK")); } catch (IllegalArgumentException e) { r.access = Access.OK; }
        r.lastRead = t.l("read", Long.MIN_VALUE); r.freeSlots = t.i("free", -1); r.totalSlots = t.i("total", -1);
        r.label = t.s("label", null); r.network = t.s("network", null);
        Map<String, Integer> c = new HashMap<>();
        for (Tree i : t.list("items")) c.put(i.s("id", "?"), i.i("n", 0));
        r.contents = Map.copyOf(c);
        return r;
    }

    @Override public String toString() { return id.key() + " " + access + " " + contents.size() + " kinds, " + freeSlots + "/" + totalSlots + " free"; }
}
