package com.aof.buddies.mind.storage;

import com.aof.buddies.mind.Tree;

import java.util.*;

/**
 * Who is doing what with which storage, so several Leafies share a storeroom without colliding (spec 14-15).
 * <ul>
 * <li>tasks: one holder per task ("sort:<pos>"); renewed while working; expire if the holder stops (unloaded,
 *     killed, distracted), after which anyone may take it; can be handed over;</li>
 * <li>sources: items set aside in a container for one Leafy to fetch, so another doesn't plan on the same stack;</li>
 * <li>destinations: free slots promised to one Leafy's delivery, so another doesn't plan to fill them.</li>
 * </ul>
 * Everything expires, so a crash or an interrupted Leafy never strands a reservation for long. Saved with the
 * storage index so a reload keeps who was doing what. Pure Java.
 */
public final class Reservations {
    private record Task(UUID who, long until) {}
    private record Hold(UUID who, int amount, long until) {}

    private final Map<String, Task> tasks = new HashMap<>();
    private final Map<String, List<Hold>> sources = new HashMap<>(), slots = new HashMap<>();

    private static String src(long pos, String item) { return pos + "|" + item; }

    /** Takes (or renews) a task. False if someone else holds it. */
    public boolean task(String key, UUID who, long now, long ttl) {
        Task t = tasks.get(key);
        if (t != null && t.until > now && !t.who.equals(who)) return false;
        tasks.put(key, new Task(who, now + ttl));
        return true;
    }

    public UUID holder(String key, long now) { Task t = tasks.get(key); return t == null || t.until <= now ? null : t.who; }

    /** Gives a held task to another Leafy (keeps its expiry). */
    public boolean handOver(String key, UUID from, UUID to, long now) {
        Task t = tasks.get(key);
        if (t == null || t.until <= now || !t.who.equals(from)) return false;
        tasks.put(key, new Task(to, t.until));
        return true;
    }

    public void release(String key, UUID who) { Task t = tasks.get(key); if (t != null && t.who.equals(who)) tasks.remove(key); }

    /** Sets aside {@code amount} of an item in a container for one Leafy. */
    public void source(long pos, String item, UUID who, int amount, long now, long ttl) { hold(sources, src(pos, item), who, amount, now, ttl); }

    /** How much of an item in a container is free for this Leafy: what's there less what others have set aside. */
    public int available(long pos, String item, int actual, UUID who, long now) { return Math.max(0, actual - others(sources, src(pos, item), who, now)); }

    /** Promises free slots in a container to one Leafy's delivery. */
    public void slots(long pos, UUID who, int count, long now, long ttl) { hold(slots, Long.toString(pos), who, count, now, ttl); }

    /** Free slots in a container for this Leafy: what's free less what's promised to others. */
    public int free(long pos, int actualFree, UUID who, long now) { return Math.max(0, actualFree - others(slots, Long.toString(pos), who, now)); }

    public void releaseSource(long pos, String item, UUID who) { drop(sources, src(pos, item), who); }
    public void releaseSlots(long pos, UUID who) { drop(slots, Long.toString(pos), who); }

    /** Everything a Leafy held (it left, died or unloaded). */
    public void releaseAll(UUID who) {
        tasks.values().removeIf(t -> t.who.equals(who));
        for (var m : List.of(sources, slots)) { m.values().forEach(l -> l.removeIf(h -> h.who.equals(who))); m.values().removeIf(List::isEmpty); }
    }

    /** Forgets everything that has expired. */
    public void expire(long now) {
        tasks.values().removeIf(t -> t.until <= now);
        for (var m : List.of(sources, slots)) { m.values().forEach(l -> l.removeIf(h -> h.until <= now)); m.values().removeIf(List::isEmpty); }
    }

    public int size() { return tasks.size() + sources.values().stream().mapToInt(List::size).sum() + slots.values().stream().mapToInt(List::size).sum(); }

    /** For /storage reservations. */
    public List<String> describe(long now) {
        List<String> out = new ArrayList<>();
        tasks.forEach((k, t) -> { if (t.until > now) out.add("task " + k + " by " + t.who.toString().substring(0, 8) + " for " + (t.until - now) / 20 + "s"); });
        sources.forEach((k, l) -> l.forEach(h -> { if (h.until > now) out.add("set aside " + h.amount + " of " + k + " for " + h.who.toString().substring(0, 8)); }));
        slots.forEach((k, l) -> l.forEach(h -> { if (h.until > now) out.add(h.amount + " slots at " + k + " promised to " + h.who.toString().substring(0, 8)); }));
        return out;
    }

    private static void hold(Map<String, List<Hold>> m, String key, UUID who, int amount, long now, long ttl) {
        List<Hold> l = m.computeIfAbsent(key, k -> new ArrayList<>());
        l.removeIf(h -> h.who.equals(who) || h.until <= now);
        if (amount > 0) l.add(new Hold(who, amount, now + ttl));
    }

    private static int others(Map<String, List<Hold>> m, String key, UUID who, long now) {
        int n = 0;
        for (Hold h : m.getOrDefault(key, List.of())) if (!h.who.equals(who) && h.until > now) n += h.amount;
        return n;
    }

    private static void drop(Map<String, List<Hold>> m, String key, UUID who) {
        List<Hold> l = m.get(key);
        if (l != null) { l.removeIf(h -> h.who.equals(who)); if (l.isEmpty()) m.remove(key); }
    }

    public Tree save() {
        List<Tree> ts = new ArrayList<>(), hs = new ArrayList<>();
        tasks.forEach((k, t) -> ts.add(new Tree().put("key", k).put("who", t.who.toString()).put("until", t.until)));
        for (var e : List.of(Map.entry("src", sources), Map.entry("slots", slots)))
            e.getValue().forEach((k, l) -> l.forEach(h -> hs.add(new Tree().put("kind", e.getKey()).put("key", k).put("who", h.who.toString())
                    .put("amount", h.amount).put("until", h.until))));
        return new Tree().putList("tasks", ts).putList("holds", hs);
    }

    public static Reservations load(Tree t) {
        Reservations r = new Reservations();
        for (Tree x : t.list("tasks")) {
            try { r.tasks.put(x.s("key", "?"), new Task(UUID.fromString(x.s("who", "")), x.l("until", 0))); } catch (IllegalArgumentException ignored) {}
        }
        for (Tree x : t.list("holds")) {
            try {
                var m = "src".equals(x.s("kind", "")) ? r.sources : r.slots;
                m.computeIfAbsent(x.s("key", "?"), k -> new ArrayList<>()).add(new Hold(UUID.fromString(x.s("who", "")), x.i("amount", 0), x.l("until", 0)));
            } catch (IllegalArgumentException ignored) {}
        }
        return r;
    }
}
