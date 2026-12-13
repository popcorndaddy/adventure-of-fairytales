package com.aof.buddies.mind.storage;

import java.util.*;

/**
 * Every item transfer, checked after the fact: what left the source must equal what arrived at the destination.
 * The real inventories are the truth; this only records what happened, so a mismatch (a modded inventory that
 * swallowed or doubled items, an inventory changed mid-move) is visible in /storage tx instead of silent. Bounded:
 * recent transfers in one ring, failures in their own so routine traffic can't push them out.
 */
public final class TransferLog {
    public record Entry(long time, String who, long from, long to, String item, int planned, int left, int arrived, boolean ok, String why) {}

    private final int cap;
    private final ArrayDeque<Entry> recent = new ArrayDeque<>(), failures = new ArrayDeque<>();

    public TransferLog(int cap) { this.cap = Math.max(1, cap); }

    /** One transfer: how many were meant to move, how many left the source, how many arrived. */
    public Entry record(long time, String who, long from, long to, String item, int planned, int left, int arrived) {
        boolean ok = left == arrived;
        String why = ok ? "ok" : left > arrived ? (left - arrived) + " left but never arrived" : (arrived - left) + " more arrived than left";
        Entry e = new Entry(time, who, from, to, item, planned, left, arrived, ok, why);
        push(recent, e);
        if (!ok) push(failures, e);
        return e;
    }

    private void push(ArrayDeque<Entry> q, Entry e) { q.addFirst(e); while (q.size() > cap) q.removeLast(); }

    /** Newest first. */
    public List<Entry> recent() { return List.copyOf(recent); }
    public List<Entry> failures() { return List.copyOf(failures); }
}
