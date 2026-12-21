package com.aof.industry.assembler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Works out how to make an amount of something from what storage holds (owner, 20 Dec 19:44): the result count comes from the
 * recipe itself (a log makes 4 planks), crafts round up and the extras go back to storage, and missing parts are crafted first
 * when they can be (chains). No Minecraft classes here, so it can be unit tested; {@code K} is the item.
 *
 * A recipe's {@code slots} are its grid cells in order, each the items that fit there ({@code null} for an empty cell).
 */
public final class Planner<K> {
    public record Recipe<K>(List<List<K>> slots, K result, int makes, Object handle) {}
    public interface Book<K> { List<Recipe<K>> making(K item); }
    /** One recipe run {@code times} times with {@code picks[i]} in grid cell i (null where empty). */
    public record Step<K>(Recipe<K> recipe, List<K> picks, long times) {}
    /** The steps in the order they run, what comes out of storage, what's missing, and the extras that go back. */
    public record Plan<K>(List<Step<K>> steps, Map<K, Long> uses, Map<K, Long> missing, Map<K, Long> extra) {
        public boolean ok() { return missing.isEmpty(); }
        public long crafts() { long n = 0; for (Step<K> s : steps) n += s.times; return n; }
    }

    /** Deepest chain followed, so a strange recipe loop can't run away. */
    public static final int DEEPEST = 12;
    private final Book<K> book;
    public Planner(Book<K> book) { this.book = book; }

    public Plan<K> plan(Map<K, Long> stock, K target, long amount) {
        State<K> s = new State<>(stock);
        make(s, target, amount, new HashSet<>(), 0);
        long done = Math.min(amount, s.made.getOrDefault(target, 0L));
        if (done > 0) s.made.merge(target, -done, Long::sum);              // what was asked for isn't an extra
        Map<K, Long> extra = new LinkedHashMap<>();
        s.made.forEach((k, v) -> { if (v > 0) extra.put(k, v); });
        return new Plan<>(s.steps, s.uses, s.missing, extra);
    }

    /** Makes {@code n} of {@code item} itself (never takes the target from storage: the player asked for new ones). */
    private void make(State<K> s, K item, long n, Set<K> path, int depth) {
        List<Recipe<K>> recipes = depth >= DEEPEST || path.contains(item) ? List.of() : book.making(item);
        if (recipes.isEmpty()) { s.miss(item, n); return; }
        State<K> first = null;
        for (Recipe<K> r : recipes) {
            State<K> trial = s.copy();
            run(trial, r, n, path, depth, item);
            if (trial.missing.equals(s.missing)) { s.set(trial); return; }
            if (first == null) first = trial;
        }
        s.set(first);                                   // nothing works: show what the first recipe would need
    }

    private void run(State<K> s, Recipe<K> r, long n, Set<K> path, int depth, K item) {
        long times = (n + r.makes - 1) / r.makes;
        Set<K> deeper = new HashSet<>(path); deeper.add(item);
        // the same choice of items for cells that take the same things (so 4 planks pick one wood, not a mix)
        Map<List<K>, Long> per = new LinkedHashMap<>();
        for (List<K> cell : r.slots) if (cell != null && !cell.isEmpty()) per.merge(cell, 1L, Long::sum);
        Map<List<K>, K> pick = new HashMap<>();
        for (Map.Entry<List<K>, Long> e : per.entrySet()) {
            long need = e.getValue() * times;
            K best = null; long most = -1;
            for (K o : e.getKey()) { long a = s.have(o); if (a > most) { most = a; best = o; } }
            if (most < need) {                          // not enough of any: prefer one we can make
                for (K o : e.getKey()) if (s.have(o) == most || !book.making(o).isEmpty()) {
                    if (!book.making(o).isEmpty() && !deeper.contains(o)) { best = o; break; }
                }
            }
            pick.put(e.getKey(), best);
            long got = s.take(best, need);
            if (got < need) make(s, best, need - got, deeper, depth + 1);
            if (got < need) s.take(best, need - got);  // what the chain just made
        }
        List<K> picks = new ArrayList<>();
        for (List<K> cell : r.slots) picks.add(cell == null || cell.isEmpty() ? null : pick.get(cell));
        s.steps.add(new Step<>(r, picks, times));
        s.made.merge(r.result, times * r.makes, Long::sum);                // whoever asked takes their share from here
    }

    /** Stock left in storage, extras made along the way, and what has been used and found missing. */
    private static final class State<K> {
        Map<K, Long> left, made = new LinkedHashMap<>(), uses = new LinkedHashMap<>(), missing = new LinkedHashMap<>();
        List<Step<K>> steps = new ArrayList<>();
        State(Map<K, Long> stock) { left = new HashMap<>(stock); }
        State<K> copy() {
            State<K> c = new State<>(left);
            c.made = new LinkedHashMap<>(made); c.uses = new LinkedHashMap<>(uses);
            c.missing = new LinkedHashMap<>(missing); c.steps = new ArrayList<>(steps); return c;
        }
        void set(State<K> o) { left = o.left; made = o.made; uses = o.uses; missing = o.missing; steps = o.steps; }
        long have(K k) { return left.getOrDefault(k, 0L) + made.getOrDefault(k, 0L); }
        /** Extras made earlier first, then storage. */
        long take(K k, long n) {
            long fromMade = Math.min(n, made.getOrDefault(k, 0L));
            if (fromMade > 0) made.merge(k, -fromMade, Long::sum);
            long fromStock = Math.min(n - fromMade, left.getOrDefault(k, 0L));
            if (fromStock > 0) { left.merge(k, -fromStock, Long::sum); uses.merge(k, fromStock, Long::sum); }
            return fromMade + fromStock;
        }
        void miss(K k, long n) { if (n > 0) missing.merge(k, n, Long::sum); }
    }
}
