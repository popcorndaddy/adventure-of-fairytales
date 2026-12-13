package com.aof.buddies.mind;

import java.util.EnumMap;

/** Drives that build up at species rates (0 satisfied .. 1 desperate). Only needs the species lists ever rise. */
public final class Needs {
    private final EnumMap<Need, Double> v = new EnumMap<>(Need.class);
    private final SpeciesProfile sp;

    public Needs(SpeciesProfile sp) {
        this.sp = sp;
        for (Need n : Need.values()) v.put(n, 0.0);
    }

    public double get(Need n) { return v.get(n); }
    public boolean has(Need n) { return sp.needs.containsKey(n); }

    public void grow(int ticks) {
        for (var e : sp.needs.entrySet()) v.put(e.getKey(), SpeciesProfile.clamp(v.get(e.getKey()) + e.getValue() * ticks / 1200.0));
    }

    /** Sets a need directly (commands and tests). Needs the species doesn't have stay at 0. */
    public void set(Need n, double value) { if (has(n)) v.put(n, SpeciesProfile.clamp(value)); }
    public void satisfy(Need n, double amount) { v.put(n, SpeciesProfile.clamp(v.get(n) - amount)); }
    public void raise(Need n, double amount) { if (has(n)) v.put(n, SpeciesProfile.clamp(v.get(n) + amount)); }

    public Tree save() {
        Tree t = new Tree();
        for (Need n : Need.values()) if (v.get(n) > 0.001) t.put(n.id, Math.round(v.get(n) * 1000) / 1000.0);
        return t;
    }

    public void load(Tree t) { for (Need n : Need.values()) if (t.has(n.id)) v.put(n, SpeciesProfile.clamp(t.d(n.id, 0))); }
}
