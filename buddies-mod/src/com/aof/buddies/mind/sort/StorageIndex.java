package com.aof.buddies.mind.sort;

import java.util.*;

/**
 * A cached picture of the storage around a home. Leafy used to rescan every chest within 32 blocks every few
 * seconds; now one scan is shared by every Leafy working there and is only redone when a chest changes (the game
 * marks it dirty), one is placed or broken, or the picture is older than {@link #MAX_AGE}.
 */
public final class StorageIndex {
    public static final long MAX_AGE = 1200;            // a full rescan at most once a minute without changes

    private final Map<String, Storage> byId = new LinkedHashMap<>();
    private final Set<String> dirty = new HashSet<>();
    private long scannedAt = Long.MIN_VALUE;
    private int scans, refreshes;

    public boolean needsFullScan(long now) { return scannedAt == Long.MIN_VALUE || now - scannedAt >= MAX_AGE; }
    public Set<String> dirty() { return Collections.unmodifiableSet(dirty); }
    public void markDirty(String id) { if (byId.containsKey(id)) dirty.add(id); }
    public void removed(String id) { byId.remove(id); dirty.remove(id); }

    /** Replace the whole picture. */
    public void fullScan(Collection<Storage> found, long now) {
        byId.clear();
        for (Storage s : found) byId.put(s.id(), s);
        dirty.clear();
        scannedAt = now;
        scans++;
    }

    /** Refresh only the chests that changed. */
    public void refresh(Storage s) { byId.put(s.id(), s); dirty.remove(s.id()); refreshes++; }

    public List<Storage> all() { return List.copyOf(byId.values()); }
    public Storage get(String id) { return byId.get(id); }
    public int size() { return byId.size(); }
    public int scans() { return scans; }
    public int refreshes() { return refreshes; }
}
