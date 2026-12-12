package com.aof.buddies.mind;

/** Simulated emotional states, 0..1. A species lists the ones it can feel; the rest stay at zero. */
public enum Emotion {
    CURIOSITY, EXCITEMENT, CONTENTMENT, FEAR, FRUSTRATION, CONFIDENCE, AFFECTION, ALERTNESS, STRESS,
    PLAYFULNESS, PROTECTIVENESS, LONELINESS, SATISFACTION, ANTICIPATION, ANGER;

    public final String id = name().toLowerCase(java.util.Locale.ROOT);

    public static Emotion byId(String id) {
        for (Emotion e : values()) if (e.id.equals(id)) return e;
        return null;
    }
}
