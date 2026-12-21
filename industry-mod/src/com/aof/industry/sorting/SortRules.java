package com.aof.industry.sorting;

import java.util.List;

/**
 * Where the Sorting Station sends an item (owner, 21 Dec 15:41-16:48). In order: (1) a chest whose filter takes it; (2) where
 * it is now, the chest holding most of it (moving things by hand moves its home); (3) its remembered home, kept when that
 * chest has run dry; (4) for an item that never had a home, the chest holding most of its family; (5) otherwise it waits.
 * No guessing what an item is "for". When the chosen chest is full, the overflow goes to the nearest chest touching it or one
 * block away that is empty or already holds the item; a filter keeps a chest out of that. If nowhere has room it waits and
 * the screen says the chest is full. No Minecraft classes: unit-tested by SortRulesTest.
 */
public final class SortRules {
    private SortRules() {}

    /** A container the station can reach, as seen for one item. */
    public static final class Spot {
        public final int x, y, z;
        /** It has a filter, and whether that filter takes this item. */
        public boolean filtered, takes;
        /** How many of this item it holds, how many of its family, how many more of it fit, and whether it's empty. */
        public int has, family, room;
        public boolean empty;
        public Spot(int x, int y, int z) { this.x = x; this.y = y; this.z = z; }
        public boolean at(long[] p) { return p != null && p[0] == x && p[1] == y && p[2] == z; }
        /** Touching, or one block between (owner: chests stacked with a gap still count together). */
        boolean near(Spot o) { return Math.max(Math.abs(x - o.x), Math.max(Math.abs(y - o.y), Math.abs(z - o.z))) <= 2 && o != this; }
        int dist(Spot o) { return Math.abs(x - o.x) + Math.abs(y - o.y) + Math.abs(z - o.z); }
    }

    /** NO_WAY: nothing touching the pillars reaches any container (the station's own notice, never chosen here). */
    public enum Why { FILTER, HERE, HOME, FAMILY, OVERFLOW, WAIT, FULL, NO_WAY }
    /** The spot to send to (-1 for none), why, and the spot that is full when it overflowed or is full. */
    public record Choice(int to, Why why, int full) {
        public boolean sends() { return to >= 0; }
    }

    /** {@code home}: the remembered home as {x, y, z}, or null. */
    public static Choice choose(List<Spot> spots, long[] home) {
        int pick = -1; Why why = Why.WAIT;
        for (int i = 0; i < spots.size(); i++) {                       // (1) a filter that takes it: most of it already, then the first
            Spot s = spots.get(i);
            if (s.filtered && s.takes && (pick < 0 || better(s, spots.get(pick)))) pick = i;
        }
        if (pick >= 0) why = Why.FILTER;
        if (pick < 0) {                                                // (2) where it is now; the remembered home wins a tie
            for (int i = 0; i < spots.size(); i++) {
                Spot s = spots.get(i);
                if (!open(s) || s.has <= 0) continue;
                if (pick < 0 || s.has > spots.get(pick).has || (s.has == spots.get(pick).has && s.at(home))) pick = i;
            }
            if (pick >= 0) why = Why.HERE;
        }
        if (pick < 0 && home != null)                                  // (3) its home, even run dry
            for (int i = 0; i < spots.size(); i++) if (open(spots.get(i)) && spots.get(i).at(home)) { pick = i; why = Why.HOME; break; }
        if (pick < 0 && home == null) {                                // (4) never had a home: the chest holding most of its family
            for (int i = 0; i < spots.size(); i++) {
                Spot s = spots.get(i);
                if (open(s) && s.family > 0 && (pick < 0 || s.family > spots.get(pick).family)) pick = i;
            }
            if (pick >= 0) why = Why.FAMILY;
        }
        if (pick < 0) return new Choice(-1, Why.WAIT, -1);             // (5) it waits
        if (spots.get(pick).room > 0) return new Choice(pick, why, -1);
        Spot full = spots.get(pick); int best = -1;                    // full: the nearest neighbour that's empty or holds it
        for (int i = 0; i < spots.size(); i++) {
            Spot s = spots.get(i);
            if (!full.near(s) || s.room <= 0 || !(s.empty || s.has > 0)) continue;
            if (s.filtered && !s.takes) continue;
            if (best < 0 || full.dist(s) < full.dist(spots.get(best))) best = i;
        }
        return best >= 0 ? new Choice(best, Why.OVERFLOW, pick) : new Choice(-1, Why.FULL, pick);
    }
    /** A chest this item may go to without a filter saying so: no filter, or one that takes it. */
    private static boolean open(Spot s) { return !s.filtered || s.takes; }
    private static boolean better(Spot a, Spot b) { return a.has > b.has || (a.has == b.has && a.room > 0 && b.room <= 0); }
}
