package com.aof.buddies.mind;

import java.util.*;

/**
 * Saved state as a plain tree (keys to numbers, strings, booleans, lists and sub-trees), so the core never touches
 * Minecraft. The adapter turns it into NBT and back; unknown keys survive a round trip untouched.
 */
public final class Tree {
    private final Map<String, Object> m = new LinkedHashMap<>();

    public Map<String, Object> raw() { return m; }
    public Set<String> keys() { return m.keySet(); }
    public boolean has(String k) { return m.containsKey(k); }

    public Tree put(String k, double v) { m.put(k, v); return this; }
    public Tree put(String k, long v) { m.put(k, v); return this; }
    public Tree put(String k, int v) { m.put(k, (long) v); return this; }
    public Tree put(String k, boolean v) { m.put(k, v); return this; }
    public Tree put(String k, String v) { if (v != null) m.put(k, v); return this; }
    public Tree put(String k, Tree v) { if (v != null) m.put(k, v); return this; }
    public Tree putList(String k, List<Tree> v) { m.put(k, new ArrayList<>(v)); return this; }

    public double d(String k, double def) { return m.get(k) instanceof Number n ? n.doubleValue() : def; }
    public long l(String k, long def) { return m.get(k) instanceof Number n ? n.longValue() : def; }
    public int i(String k, int def) { return m.get(k) instanceof Number n ? n.intValue() : def; }
    public boolean b(String k, boolean def) { return m.get(k) instanceof Boolean x ? x : def; }
    public String s(String k, String def) { return m.get(k) instanceof String x ? x : def; }
    public Tree t(String k) { return m.get(k) instanceof Tree x ? x : new Tree(); }

    @SuppressWarnings("unchecked")
    public List<Tree> list(String k) {
        if (!(m.get(k) instanceof List<?> l)) return List.of();
        List<Tree> out = new ArrayList<>();
        for (Object o : l) if (o instanceof Tree t) out.add(t);
        return out;
    }

    @Override public boolean equals(Object o) { return o instanceof Tree t && t.m.equals(m); }
    @Override public int hashCode() { return m.hashCode(); }
    @Override public String toString() { return m.toString(); }
}
