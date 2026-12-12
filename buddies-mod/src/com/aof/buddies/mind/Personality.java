package com.aof.buddies.mind;

import java.util.EnumMap;
import java.util.Map;
import java.util.SplittableRandom;

/**
 * An individual's temperament. Drawn once inside its species' ranges (seeded by its UUID, so the same creature keeps
 * the same nature even if its save data is lost), then allowed to drift slowly with experience: never more than
 * {@link #MAX_DRIFT} from where it started, so a timid creature can grow at ease with its owner without becoming fearless.
 */
public final class Personality {
    public static final double MAX_DRIFT = 0.15;
    private final EnumMap<Trait, Double> birth = new EnumMap<>(Trait.class), now = new EnumMap<>(Trait.class);

    private Personality() {}

    public static Personality generate(SpeciesProfile sp, long seed) {
        SplittableRandom r = new SplittableRandom(seed ^ 0x5DEECE66DL);
        Personality p = new Personality();
        for (Trait t : Trait.values()) {
            double[] range = sp.range(t);
            // bell-shaped: most individuals sit near the middle of the range, a few near its edges
            double u = (r.nextDouble() + r.nextDouble() + r.nextDouble()) / 3.0;
            double v = range[0] + (range[1] - range[0]) * u;
            p.birth.put(t, v);
            p.now.put(t, v);
        }
        return p;
    }

    /** A personality with fixed values, for tests and hand-authored characters. Unnamed traits are 0.5. */
    public static Personality of(Map<Trait, Double> values) {
        Personality p = new Personality();
        for (Trait t : Trait.values()) {
            double v = SpeciesProfile.clamp(values.getOrDefault(t, 0.5));
            p.birth.put(t, v); p.now.put(t, v);
        }
        return p;
    }

    public double get(Trait t) { return now.get(t); }
    public double birth(Trait t) { return birth.get(t); }

    /** Nudges a trait by experience. Returns the change actually applied (bounded by the drift limit). */
    public double drift(Trait t, double delta) {
        double b = birth.get(t), cur = now.get(t);
        double next = Math.max(b - MAX_DRIFT, Math.min(b + MAX_DRIFT, cur + delta));
        next = SpeciesProfile.clamp(next);
        now.put(t, next);
        return next - cur;
    }

    public Tree save() {
        Tree t = new Tree(), b = new Tree(), n = new Tree();
        for (Trait x : Trait.values()) { b.put(x.id, birth.get(x)); n.put(x.id, now.get(x)); }
        return t.put("birth", b).put("now", n);
    }

    /** Reads saved traits; any trait missing from the save is regenerated from the species. */
    public static Personality load(Tree t, SpeciesProfile sp, long seed) {
        Personality p = generate(sp, seed);
        Tree b = t.t("birth"), n = t.t("now");
        for (Trait x : Trait.values()) {
            if (b.has(x.id)) p.birth.put(x, SpeciesProfile.clamp(b.d(x.id, 0.5)));
            if (n.has(x.id)) p.now.put(x, SpeciesProfile.clamp(n.d(x.id, p.birth.get(x))));
            else p.now.put(x, p.birth.get(x));
        }
        return p;
    }
}
