package com.aof.buddies.mind;

import java.util.UUID;

/**
 * One thing a creature noticed. The adapter decides what it is (kind) from the world; the mind decides what it means.
 * {@code threat} is the adapter's raw danger estimate (0 harmless .. 1 lethal: a boss is ~1, a zombie ~0.5);
 * {@code stealthy} means it is approaching carefully (a sneaking player).
 */
public record Percept(Kind kind, UUID id, String type, double distance, double threat, boolean stealthy, long place) {
    public enum Kind { OWNER, PLAYER, KIN, CREATURE, HOSTILE, BOSS, PREY, FOOD, TREAT, INTERESTING, STORAGE, HOME }

    public Percept(Kind kind, UUID id, String type, double distance, double threat, boolean stealthy) {
        this(kind, id, type, distance, threat, stealthy, Perception.NOWHERE);
    }
    public static Percept of(Kind k, UUID id, String type, double dist) { return new Percept(k, id, type, dist, 0, false); }
    /** Something at a place rather than an entity (a flower, a chest, a berry bush). */
    public static Percept at(Kind k, String type, double dist, long place) { return new Percept(k, null, type, dist, 0, false, place); }
    public Percept withThreat(double t) { return new Percept(kind, id, type, distance, t, stealthy, place); }
    public Percept sneaking() { return new Percept(kind, id, type, distance, threat, true, place); }
}
