package com.aof.buddies.leafy;

import java.util.*;

/**
 * Decides when a player has taught Leafy where an item lives. Pure logic (no Minecraft types) so it can be tested alone.
 *
 * A lesson is a carry: the player takes an item out of one place and, within two minutes, puts it into a chest.
 * Only two kinds of carry teach anything:
 *  - out of the Sorting Crate's unsure row (Leafy asked; the player answered), or
 *  - out of a chest where Leafy himself put that item in the last 30 minutes (the player corrected him).
 * Taking from or adding to any other chest teaches nothing, so a player's existing mess is never read as intent.
 */
public final class CarryTracker {
    private static final Map<Object, CarryTracker> TRACKERS = new WeakHashMap<>();
    /** The tracker for one level (kept in memory only: a carry lasts two minutes). */
    public static CarryTracker of(Object level) { return TRACKERS.computeIfAbsent(level, l -> new CarryTracker()); }
    /** Where the carried item came from: the crate's unsure row, a chest where Leafy put it, or any other chest. */
    public enum Source { UNSURE, LEAFY_PLACED, PLAYER_CHEST }
    public static final long CARRY_TICKS = 2400;          // 2 minutes from taking it to putting it away
    public static final long LEAFY_LOG_TICKS = 36000;     // 30 minutes Leafy remembers his own put-aways

    private record Taken(String key, long from, Source source, long time) {}
    private record Placed(long pos, long time) {}

    private final Map<UUID, Deque<Taken>> carrying = new HashMap<>();
    private final Map<String, Deque<Placed>> leafyPlaced = new HashMap<>();
    private int logSize;

    /** Leafy put this item in this chest. */
    public void leafyPut(String key, long pos, long now) {
        leafyPlaced.computeIfAbsent(key, k -> new ArrayDeque<>()).addLast(new Placed(pos, now));
        if (++logSize > 4000) prune(now);
    }

    /** Whether Leafy put this item in this chest recently. */
    public boolean leafyPutHere(String key, long pos, long now) {
        Deque<Placed> d = leafyPlaced.get(key);
        if (d == null) return false;
        for (Placed p : d) if (p.pos == pos && now - p.time <= LEAFY_LOG_TICKS) return true;
        return false;
    }

    /** The player took an item from the crate's unsure row. */
    public void tookFromUnsure(UUID player, String key, long crate, long now) {
        push(player, new Taken(key, crate, Source.UNSURE, now));
    }

    /**
     * The player took an item from a chest. If they then put it in another chest, that's them saying where it goes
     * (owner, 13 Dec: before, only items Leafy had put there counted, so he carried everything else back).
     * Returns true if Leafy had put it there (a correction of Leafy).
     */
    public boolean tookFromChest(UUID player, String key, long chest, long now) {
        boolean his = leafyPutHere(key, chest, now);
        push(player, new Taken(key, chest, his ? Source.LEAFY_PLACED : Source.PLAYER_CHEST, now));
        return his;
    }

    /**
     * The player put an item into a chest. Returns the source of the lesson if this completes a carry (and the
     * carry is used up), or null if it teaches nothing. Putting it back where it came from teaches nothing.
     */
    public Source putIntoChest(UUID player, String key, long chest, long now) {
        Deque<Taken> d = carrying.get(player);
        if (d == null) return null;
        for (Iterator<Taken> it = d.descendingIterator(); it.hasNext(); ) {
            Taken t = it.next();
            if (now - t.time > CARRY_TICKS) { it.remove(); continue; }
            if (!t.key.equals(key)) continue;
            it.remove();
            return t.from == chest ? null : t.source;
        }
        return null;
    }

    private void push(UUID player, Taken t) {
        Deque<Taken> d = carrying.computeIfAbsent(player, k -> new ArrayDeque<>());
        d.addLast(t);
        while (d.size() > 64) d.removeFirst();
    }

    private void prune(long now) {
        logSize = 0;
        for (Iterator<Deque<Placed>> it = leafyPlaced.values().iterator(); it.hasNext(); ) {
            Deque<Placed> d = it.next();
            d.removeIf(p -> now - p.time > LEAFY_LOG_TICKS);
            while (d.size() > 16) d.removeFirst();
            if (d.isEmpty()) it.remove(); else logSize += d.size();
        }
    }
}
