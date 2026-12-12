package com.aof.buddies.mind;

import java.util.*;

/**
 * What the creature currently perceives, refreshed by the adapter at a bounded rate (see {@link Mind#wantsPerception}),
 * plus plain facts about its own body and situation ({@code health}, {@code tamed}, {@code light}, {@code in_habitat},
 * {@code sort_work}...). Immutable once built.
 */
public final class Perception {
    public static final long NOWHERE = Long.MIN_VALUE;
    public static final Perception NONE = new Perception(List.of(), Map.of(), Set.of(), NOWHERE);
    private final List<Percept> seen;
    /** Where the creature stands, as a packed block position (BlockPos.asLong), or NOWHERE. */
    public final long here;
    private final Map<String, Double> facts;
    private final Set<String> flags;

    public Perception(List<Percept> seen, Map<String, Double> facts, Set<String> flags, long here) {
        this.seen = List.copyOf(seen); this.facts = Map.copyOf(facts); this.flags = Set.copyOf(flags); this.here = here;
    }

    public List<Percept> all() { return seen; }
    public double fact(String k, double def) { return facts.getOrDefault(k, def); }
    public boolean flag(String f) { return flags.contains(f); }

    public Percept nearest(Percept.Kind k) {
        Percept best = null;
        for (Percept p : seen) if (p.kind() == k && (best == null || p.distance() < best.distance())) best = p;
        return best;
    }

    public Percept nearest(Percept.Kind k, double within) {
        Percept p = nearest(k);
        return p != null && p.distance() <= within ? p : null;
    }

    public Percept find(UUID id) {
        for (Percept p : seen) if (id.equals(p.id())) return p;
        return null;
    }

    public List<Percept> of(Percept.Kind k) {
        List<Percept> out = new ArrayList<>();
        for (Percept p : seen) if (p.kind() == k) out.add(p);
        return out;
    }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private final List<Percept> seen = new ArrayList<>();
        private final Map<String, Double> facts = new HashMap<>();
        private final Set<String> flags = new HashSet<>();
        private long here = NOWHERE;
        public Builder at(long pos) { here = pos; return this; }
        public Builder see(Percept p) { seen.add(p); return this; }
        public Builder fact(String k, double v) { facts.put(k, v); return this; }
        public Builder flag(String f) { flags.add(f); return this; }
        public Perception build() { return new Perception(seen, facts, flags, here); }
    }
}
