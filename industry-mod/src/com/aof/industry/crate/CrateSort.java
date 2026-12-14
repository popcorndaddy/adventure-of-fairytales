package com.aof.industry.crate;

import java.util.*;

/**
 * The crate screen's Sort button, without Minecraft: merges stacks of the same item (and the same data), orders them by
 * the chosen mode and packs them to the front of the inbox. Full stacks of an item come before its last partial stack.
 * The unsure row is never passed in, so it is never sorted.
 */
public final class CrateSort {
    private CrateSort() {}

    /** Name, Mod, Count, Tags: the order the mode button cycles through. */
    public enum Mode {
        NAME, MOD, COUNT, TAGS;
        public Mode next() { return values()[(ordinal() + 1) % values().length]; }
    }

    /**
     * One stack: its item id ("mod:name"), mod, first tag ("" if none), count, max stack size, and a key that is equal
     * only for stacks that may merge (same item and same data).
     */
    public record Entry(String id, String mod, String tag, int count, int max, Object key) {
        String name() { int i = id.indexOf(':'); return i < 0 ? id : id.substring(i + 1); }
        Entry withCount(int n) { return new Entry(id, mod, tag, n, max, key); }
    }

    /** The sorted inbox: same length as {@code inbox}, empty slots (null) at the end. */
    public static List<Entry> sort(List<Entry> inbox, Mode mode) {
        Map<Object, int[]> totals = new LinkedHashMap<>();
        Map<Object, Entry> first = new LinkedHashMap<>();
        List<Entry> loose = new ArrayList<>();                     // unstackables keep one entry each
        for (Entry e : inbox) {
            if (e == null || e.count() <= 0) continue;
            if (e.max() <= 1) { loose.add(e); continue; }
            totals.computeIfAbsent(e.key(), k -> new int[1])[0] += e.count();
            first.putIfAbsent(e.key(), e);
        }
        Map<String, Integer> perItem = new HashMap<>();             // for Count: how much of each item in total
        for (Map.Entry<Object, int[]> t : totals.entrySet()) perItem.merge(first.get(t.getKey()).id(), t.getValue()[0], Integer::sum);
        for (Entry e : loose) perItem.merge(e.id(), e.count(), Integer::sum);

        List<Entry> groups = new ArrayList<>();
        for (Map.Entry<Object, int[]> t : totals.entrySet()) groups.add(first.get(t.getKey()).withCount(t.getValue()[0]));
        groups.addAll(loose);
        Comparator<Entry> byName = Comparator.comparing(Entry::name).thenComparing(Entry::id);
        Comparator<Entry> order = switch (mode) {
            case NAME -> byName;
            case MOD -> Comparator.comparing(Entry::mod).thenComparing(byName);
            case COUNT -> Comparator.<Entry>comparingInt(e -> -perItem.get(e.id())).thenComparing(byName);
            case TAGS -> Comparator.<Entry, Boolean>comparing(e -> e.tag().isEmpty()).thenComparing(Entry::tag).thenComparing(byName);
        };
        groups.sort(order);                                        // stable: equal items keep their first-seen order

        List<Entry> out = new ArrayList<>(inbox.size());
        for (Entry g : groups) {
            int left = g.count();
            while (left > 0) { int n = Math.min(left, Math.max(1, g.max())); out.add(g.withCount(n)); left -= n; }
        }
        while (out.size() < inbox.size()) out.add(null);
        return out;
    }
}
