package com.aof.buddies.mind;

import java.util.*;

/**
 * How creatures coordinate without a hive mind. Each world keeps one board. A creature can:
 * <ul>
 *   <li>claim a job or a spot (a chest, a target, a nest) for a while, so two Leafies don't fight over one chest;</li>
 *   <li>call out what it noticed (danger, food, a good chest). Only kin close enough to hear it, and only for the
 *       kinds of news its species shares, learn it, and they learn it as second-hand knowledge that is weaker than
 *       seeing it themselves.</li>
 * </ul>
 * Nothing is known by every creature at once; news spreads one call at a time.
 */
public final class SocialBoard {
    public record Claim(UUID who, long until) {}
    public record Call(UUID from, String species, String kind, String about, long place, double x, double y, double z, double range, long time) {}

    private final Map<String, Claim> claims = new HashMap<>();
    private final ArrayDeque<Call> calls = new ArrayDeque<>();
    public static final int MAX_CALLS = 64;
    public static final long CALL_LIFE = 200;

    /** Claims {@code key} for {@code ticks}. False if another creature holds it. Re-claiming your own extends it. */
    public boolean claim(String key, UUID who, long now, long ticks) {
        Claim c = claims.get(key);
        if (c != null && c.until > now && !c.who.equals(who)) return false;
        claims.put(key, new Claim(who, now + ticks));
        if (claims.size() > 512) claims.values().removeIf(x -> x.until <= now);
        return true;
    }
    public void release(String key, UUID who) { Claim c = claims.get(key); if (c != null && c.who.equals(who)) claims.remove(key); }
    public boolean claimedByOther(String key, UUID who, long now) { Claim c = claims.get(key); return c != null && c.until > now && !c.who.equals(who); }
    public void releaseAll(UUID who) { claims.values().removeIf(c -> c.who.equals(who)); }

    /** A creature calls out. {@code kind} is the news type ("danger", "food", "storage", "home"). */
    public void call(Mind from, String kind, String about, long place, double x, double y, double z, double range, long now) {
        if (!from.species.social.shares().contains(kind)) return;
        calls.addLast(new Call(from.id, from.species.id, kind, about, place, x, y, z, range, now));
        while (calls.size() > MAX_CALLS) calls.removeFirst();
    }

    /**
     * What {@code listener}, standing at x/y/z, hears since {@code since}: calls from its own species, within range,
     * of a kind its species shares, from someone other than itself.
     */
    public List<Call> hear(Mind listener, double x, double y, double z, long since, long now) {
        while (!calls.isEmpty() && calls.peekFirst().time < now - CALL_LIFE) calls.removeFirst();
        List<Call> out = new ArrayList<>();
        for (Call c : calls) {
            if (c.time <= since || c.from.equals(listener.id) || !c.species.equals(listener.species.id)) continue;
            if (!listener.species.social.shares().contains(c.kind)) continue;
            double dx = c.x - x, dy = c.y - y, dz = c.z - z;
            if (dx * dx + dy * dy + dz * dz > c.range * c.range) continue;
            out.add(c);
        }
        return out;
    }

    /** Applies what was heard to the listener's own memory, as weaker, second-hand knowledge. */
    public static void learn(Mind listener, List<Call> heard, long now) {
        for (Call c : heard) {
            switch (c.kind) {
                case "danger" -> {
                    listener.memory.places.heard(c.place, "danger", -0.8, now);
                    listener.emotions.add(Emotion.ALERTNESS, 0.25 * (0.5 + listener.trait(Trait.FEARFULNESS)));
                    listener.emotions.add(Emotion.FEAR, 0.1 * listener.trait(Trait.FEARFULNESS));
                }
                case "food" -> { listener.memory.places.heard(c.place, "food", 0.5, now); listener.emotions.add(Emotion.ANTICIPATION, 0.1); }
                case "storage", "home" -> listener.memory.places.heard(c.place, c.kind, 0.3, now);
                default -> listener.memory.episodes.record("heard:" + c.kind, c.from, c.place, 0.1, 0, now);
            }
            listener.memory.relationships.meet(c.from, "kin", now);
        }
    }

    public int claimCount(long now) { int n = 0; for (Claim c : claims.values()) if (c.until > now) n++; return n; }
}
