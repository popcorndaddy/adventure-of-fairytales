package com.aof.buddies.mind.storage;

import com.aof.buddies.mind.Tree;

import java.util.*;

/**
 * Every container the index knows, with a reverse index (item -> containers holding it) for "where is X" without
 * looking at the world. Bounded: past its cap, missing containers are forgotten first, then the least recently seen.
 * Pure Java: the game layer feeds it observations (what is where, what it holds, when it's unloaded or broken).
 */
public final class StorageRegistry {
    private final int cap;
    private long nextGeneration = 1;
    private final Map<String, StorageRecord> byKey = new HashMap<>();
    private final Map<String, StorageRecord> current = new HashMap<>();      // dimension|pos -> the container there now
    private final Map<String, Set<String>> holding = new HashMap<>();         // item -> record keys

    public StorageRegistry(int cap) { this.cap = Math.max(1, cap); }

    private static String spot(String dim, long pos) { return dim + "|" + pos; }

    /** Storage seen at a spot. Same block as before: the same container. A different one: new storage. */
    public StorageRecord observe(String dim, long pos, String block, long now) {
        StorageRecord r = current.get(spot(dim, pos));
        if (r != null && r.id().block().equals(block) && r.access != Access.MISSING) {
            r.lastSeen = now; if (r.access == Access.UNLOADED) r.access = Access.OK;
            return r;
        }
        if (r != null) retire(r);
        r = new StorageRecord(new StorageId(dim, pos, block, nextGeneration++), now);
        byKey.put(r.id().key(), r);
        current.put(spot(dim, pos), r);
        bound(now);
        return r;
    }

    /** What a container holds, read from the real inventory just now. */
    public void read(StorageId id, Map<String, Integer> contents, int freeSlots, int totalSlots, long now) {
        StorageRecord r = byKey.get(id.key());
        if (r == null) return;
        unindex(r);
        r.contents = Map.copyOf(contents); r.freeSlots = freeSlots; r.totalSlots = totalSlots;
        r.lastRead = now; r.lastSeen = now; r.access = Access.OK;
        for (String item : r.contents.keySet()) holding.computeIfAbsent(item, k -> new HashSet<>()).add(r.id().key());
    }

    /** Its chunk unloaded: keep what we know, but it can't be checked or used. */
    public void unloaded(String dim, long pos, long now) {
        StorageRecord r = current.get(spot(dim, pos));
        if (r != null && r.access == Access.OK) r.access = Access.UNLOADED;
    }

    /** It was broken or is no longer storage. */
    public void removed(String dim, long pos, long now) {
        StorageRecord r = current.get(spot(dim, pos));
        if (r != null) retire(r);
    }

    private void retire(StorageRecord r) {
        unindex(r);
        r.access = Access.MISSING;
        current.remove(spot(r.id().dimension(), r.id().pos()));
    }

    private void unindex(StorageRecord r) {
        for (String item : r.contents.keySet()) {
            Set<String> s = holding.get(item);
            if (s != null) { s.remove(r.id().key()); if (s.isEmpty()) holding.remove(item); }
        }
    }

    private void bound(long now) {
        while (byKey.size() > cap) {
            StorageRecord worst = null;
            for (StorageRecord r : byKey.values()) {
                if (worst == null) { worst = r; continue; }
                boolean rMissing = r.access == Access.MISSING, wMissing = worst.access == Access.MISSING;
                if (rMissing != wMissing) { if (rMissing) worst = r; continue; }
                if (r.lastSeen < worst.lastSeen) worst = r;
            }
            if (worst.access != Access.MISSING) unindex(worst);
            byKey.remove(worst.id().key());
            current.remove(spot(worst.id().dimension(), worst.id().pos()), worst);
        }
    }

    public StorageRecord get(StorageId id) { return byKey.get(id.key()); }
    public StorageRecord at(String dim, long pos) { return current.get(spot(dim, pos)); }
    public int size() { return byKey.size(); }
    public Collection<StorageRecord> all() { return Collections.unmodifiableCollection(byKey.values()); }

    /** Containers known to hold an item, the most first. Unloaded ones are included but say they aren't verified. */
    public List<StorageRecord> find(String item) {
        List<StorageRecord> out = new ArrayList<>();
        for (String k : holding.getOrDefault(item, Set.of())) { StorageRecord r = byKey.get(k); if (r != null && r.access != Access.MISSING) out.add(r); }
        out.sort(Comparator.comparingInt((StorageRecord r) -> -r.count(item)));
        return out;
    }

    /** Containers now present within a box around a position (block coordinates packed as Minecraft's BlockPos.asLong). */
    /**
     * For background reconciliation (spec 8): up to {@code limit} records in this dimension that are no longer fresh,
     * the longest unread first. Records known to be gone, or whose chunk isn't loaded, are left out: they can't be
     * read now, and they are checked again when seen or asked about.
     */
    public List<StorageRecord> stalest(String dim, long now, int limit) {
        List<StorageRecord> out = new ArrayList<>();
        for (StorageRecord r : byKey.values())
            if (r.id().dimension().equals(dim) && r.access != Access.MISSING && r.access != Access.UNLOADED && r.freshness(now) != Freshness.FRESH) out.add(r);
        out.sort(Comparator.comparingLong(StorageRecord::lastRead));
        return out.size() > limit ? new ArrayList<>(out.subList(0, limit)) : out;
    }

    public List<StorageRecord> near(String dim, long centre, int radius) {
        int cx = x(centre), cy = y(centre), cz = z(centre);
        List<StorageRecord> out = new ArrayList<>();
        for (StorageRecord r : current.values()) {
            if (!r.id().dimension().equals(dim)) continue;
            long p = r.id().pos();
            if (Math.abs(x(p) - cx) <= radius && Math.abs(z(p) - cz) <= radius && Math.abs(y(p) - cy) <= Math.max(radius, 8)) out.add(r);
        }
        return out;
    }

    // BlockPos.asLong packing: x 26 bits, z 26 bits, y 12 bits
    public static int x(long p) { return (int) (p >> 38); }
    public static int y(long p) { return (int) (p << 52 >> 52); }
    public static int z(long p) { return (int) (p << 26 >> 38); }

    public Tree save() {
        List<Tree> rs = new ArrayList<>();
        for (StorageRecord r : byKey.values()) rs.add(r.save());
        return new Tree().put("next", nextGeneration).putList("records", rs);
    }

    public static StorageRegistry load(Tree t, int cap) {
        StorageRegistry g = new StorageRegistry(cap);
        g.nextGeneration = Math.max(1, t.l("next", 1));
        for (Tree rt : t.list("records")) {
            StorageRecord r = StorageRecord.load(rt);
            g.byKey.put(r.id().key(), r);
            g.nextGeneration = Math.max(g.nextGeneration, r.id().generation() + 1);
            if (r.access != Access.MISSING) {
                g.current.put(spot(r.id().dimension(), r.id().pos()), r);
                for (String item : r.contents.keySet()) g.holding.computeIfAbsent(item, k -> new HashSet<>()).add(r.id().key());
            }
        }
        return g;
    }
}
