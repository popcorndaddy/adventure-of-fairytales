package com.aof.buddies.mind;

import java.util.EnumMap;

/**
 * Fast-moving feelings. Each settles back toward a resting level set by the individual's personality (a fearful
 * creature rests a little afraid), at its own pace: fear and excitement fade in seconds, affection over minutes.
 * Only the emotions the species can feel ever rise above zero.
 */
public final class Emotions {
    private final EnumMap<Emotion, Double> v = new EnumMap<>(Emotion.class), base = new EnumMap<>(Emotion.class);
    private final SpeciesProfile sp;

    public Emotions(SpeciesProfile sp, Personality p) {
        this.sp = sp;
        for (Emotion e : Emotion.values()) v.put(e, 0.0);
        rebase(p);
        for (Emotion e : Emotion.values()) v.put(e, base.get(e));
    }

    /** Resting levels from personality. Called again when traits drift. */
    public void rebase(Personality p) {
        for (Emotion e : Emotion.values()) base.put(e, 0.0);
        set(base, Emotion.FEAR, 0.12 * p.get(Trait.FEARFULNESS));
        set(base, Emotion.CONTENTMENT, 0.25 + 0.2 * (1 - p.get(Trait.FEARFULNESS)) * p.get(Trait.PATIENCE));
        set(base, Emotion.CURIOSITY, 0.15 * p.get(Trait.CURIOSITY));
        set(base, Emotion.ALERTNESS, 0.08 + 0.2 * p.get(Trait.TERRITORIALITY));
        set(base, Emotion.CONFIDENCE, 0.3 * p.get(Trait.CONFIDENCE));
        set(base, Emotion.PLAYFULNESS, 0.1 * p.get(Trait.PLAYFULNESS));
    }

    private void set(EnumMap<Emotion, Double> m, Emotion e, double x) { if (sp.feels(e)) m.put(e, SpeciesProfile.clamp(x)); }

    public double get(Emotion e) { return v.get(e); }
    public double baseline(Emotion e) { return base.get(e); }

    /** Raises (or lowers) a feeling; ignored for feelings the species doesn't have. */
    public void add(Emotion e, double amount) {
        if (!sp.feels(e) || amount == 0) return;
        v.put(e, SpeciesProfile.clamp(v.get(e) + amount));
    }

    /**
     * For something that keeps happening (a zombie in view, a treat on the ground): moves the feeling halfway up to
     * {@code level} instead of adding to it, so a steady sight holds a steady feeling rather than piling up to the maximum.
     */
    public void toward(Emotion e, double level) {
        if (!sp.feels(e)) return;
        double cur = v.get(e), lv = SpeciesProfile.clamp(level);
        if (cur < lv) v.put(e, cur + (lv - cur) * 0.5);
    }

    /** Lets every feeling settle toward its resting level over {@code ticks}. */
    public void settle(int ticks) {
        for (Emotion e : Emotion.values()) {
            double cur = v.get(e), b = base.get(e);
            double k = 1 - Math.exp(-ticks / (double) halfLife(e));
            v.put(e, cur + (b - cur) * k);
        }
    }

    static int halfLife(Emotion e) {
        return switch (e) {
            case FEAR, EXCITEMENT, ANTICIPATION, ALERTNESS, ANGER -> 160;
            case CURIOSITY, PLAYFULNESS, FRUSTRATION, STRESS, PROTECTIVENESS -> 300;
            case SATISFACTION, CONFIDENCE, CONTENTMENT -> 600;
            case AFFECTION, LONELINESS -> 2400;
        };
    }

    /** The strongest feeling above its resting level, or CONTENTMENT when calm. Drives animation and sound. */
    public Emotion dominant() {
        Emotion best = Emotion.CONTENTMENT; double bestD = 0.08;
        for (Emotion e : Emotion.values()) {
            double d = v.get(e) - base.get(e);
            if (d > bestD) { bestD = d; best = e; }
        }
        return best;
    }

    public Tree save() {
        Tree t = new Tree();
        for (Emotion e : Emotion.values()) if (v.get(e) > 0.001) t.put(e.id, Math.round(v.get(e) * 1000) / 1000.0);
        return t;
    }

    public void load(Tree t) {
        for (Emotion e : Emotion.values()) if (t.has(e.id) && sp.feels(e)) v.put(e, SpeciesProfile.clamp(t.d(e.id, 0)));
    }
}
