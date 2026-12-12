package com.aof.buddies.mind;

/**
 * One thing a creature might choose to do. Modules supply behaviours; the {@link Arbiter} scores them every decision
 * and picks one. Scores are utilities (0 = not a candidate, ~1 = strongly wanted) built from personality, feelings,
 * needs, memories and what is perceived; the tier decides urgency.
 */
public interface Behavior {
    String id();
    Tier tier();
    /** How much the creature wants this right now; 0 or less means "not a candidate". */
    double score(Mind m);
    /** What to do, if chosen. */
    Intent intent(Mind m);
    /** Once started, other behaviours of the same tier can't take over for this long (stops dithering). */
    default int minTicks() { return 40; }
    /** The body finished or failed this behaviour: learn from it. */
    default void onResult(Mind m, boolean success, long now) {}
}
