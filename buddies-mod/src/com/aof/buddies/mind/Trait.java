package com.aof.buddies.mind;

/** Stable temperament traits, 0..1. A species gives each a range; an individual is drawn inside it. */
public enum Trait {
    AGGRESSION, PASSIVITY, CURIOSITY, EAGERNESS, SOCIABILITY, INDEPENDENCE, CONFIDENCE, FEARFULNESS,
    PLAYFULNESS, INTELLIGENCE, TERRITORIALITY, PATIENCE, ADAPTABILITY, TRAINABILITY, PROTECTIVENESS, LOYALTY;

    public final String id = name().toLowerCase(java.util.Locale.ROOT);

    public static Trait byId(String id) {
        for (Trait t : values()) if (t.id.equals(id)) return t;
        return null;
    }
}
