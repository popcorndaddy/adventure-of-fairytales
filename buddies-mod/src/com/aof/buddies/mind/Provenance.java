package com.aof.buddies.mind;

/**
 * Where a learned preference came from, strongest first. A weaker source never overwrites a stronger one; an equal
 * or stronger source replaces it (a player changing their mind replaces their earlier correction).
 */
public enum Provenance {
    PLAYER_RULE, PLAYER_CORRECTION, PLAYER_TRAINING, OBSERVED, INFERRED, INDIVIDUAL_START, SPECIES_DEFAULT, TEMPORARY;

    /** True when a value from this source may replace one from {@code existing}. */
    public boolean mayReplace(Provenance existing) { return existing == null || ordinal() <= existing.ordinal(); }

    public boolean isPlayer() { return ordinal() <= PLAYER_TRAINING.ordinal(); }

    public static Provenance byName(String s) {
        try { return valueOf(s); } catch (RuntimeException e) { return TEMPORARY; }
    }
}
