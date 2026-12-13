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

    /** A transfer under way: items taken from a source, not yet delivered (spec 14: interrupted ones are recorded). */
    public record Open(long id, long time, String who, long from, String item, int amount) {}
    public static final long OPEN_FOR = 6000;                 // 5 minutes: a delivery that takes longer was interrupted
    private final Map<Long, Open> open = new LinkedHashMap<>();
    private long nextId = 1;

    /** Items left a source on their way somewhere. Returns the transfer's id, to close it on delivery. */
    public long open(long time, String who, long from, String item, int amount) {
        long id = nextId++;
        open.put(id, new Open(id, time, who, from, item, amount));
        while (open.size() > cap * 4) open.remove(open.keySet().iterator().next());
        return id;
    }

    /** The items arrived (all or some) at a destination. */
    public Entry close(long id, long to, int arrived, long time) {
        Open o = open.remove(id);
        if (o == null) return null;
        return record(time, o.who(), o.from(), to, o.item(), o.amount(), o.amount(), arrived);
    }

    /** Transfers open too long: logged as interrupted (the items are wherever the carrier left them, never deleted). */
    public List<Entry> expireOpen(long now) {
        List<Entry> out = new ArrayList<>();
        for (var it = open.values().iterator(); it.hasNext(); ) {
            Open o = it.next();
            if (now - o.time() <= OPEN_FOR) continue;
            it.remove();
            Entry e = new Entry(now, o.who(), o.from(), 0, o.item(), o.amount(), o.amount(), 0, false, "interrupted: never delivered (the carrier still has them, or dropped them)");
            push(recent, e); push(failures, e); out.add(e);
        }
        return out;
    }

    public List<Open> open() { return List.copyOf(open.values()); }
    /** A carrier's open transfers of one item, oldest first (to close them on delivery). */
    public List<Open> openFor(String who, String item) {
        List<Open> out = new ArrayList<>();
        for (Open o : open.values()) if (o.who().equals(who) && o.item().equals(item)) out.add(o);
        return out;
    }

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
