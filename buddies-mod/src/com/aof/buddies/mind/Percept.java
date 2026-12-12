package com.aof.buddies.mind;

import java.util.UUID;

/**
 * One thing a creature noticed. The adapter decides what it is (kind) from the world; the mind decides what it means.
 * {@code threat} is the adapter's raw danger estimate (0 harmless .. 1 lethal: a boss is ~1, a zombie ~0.5);
 * {@code stealthy} means it is approaching carefully (a sneaking player).
 */
public record Percept(Kind kind, UUID id, String type, double distance, double threat, boolean stealthy) {
    public enum Kind { OWNER, PLAYER, KIN, CREATURE, HOSTILE, BOSS, PREY, FOOD, TREAT, INTERESTING, STORAGE, HOME }

    public static Percept of(Kind k, UUID id, String type, double dist) { return new Percept(k, id, type, dist, 0, false); }
    public Percept withThreat(double t) { return new Percept(kind, id, type, distance, t, stealthy); }
    public Percept sneaking() { return new Percept(kind, id, type, distance, threat, true); }
}
