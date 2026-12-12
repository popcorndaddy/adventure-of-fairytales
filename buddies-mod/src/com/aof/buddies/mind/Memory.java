package com.aof.buddies.mind;

import java.util.*;

/**
 * A creature's memories, in four bounded stores. Nothing grows without limit: each store has a capacity, and
 * consolidation lets unimportant, old memories fade while meaningful ones last.
 */
public final class Memory {
    public final Episodes episodes = new Episodes();
    public final Relationships relationships = new Relationships();
    public final Places places = new Places();
    public final Preferences preferences = new Preferences();

    /** Runs every few hundred ticks: fades, merges and drops what no longer matters. */
    public void consolidate(long now) {
        episodes.fade(now);
        relationships.fade(now);
        places.fade(now);
    }

    public Tree save() {
        return new Tree().putList("episodes", episodes.save()).putList("relations", relationships.save())
                .putList("places", places.save()).putList("prefs", preferences.save());
    }

    public void load(Tree t) {
        episodes.load(t.list("episodes"));
        relationships.load(t.list("relations"));
        places.load(t.list("places"));
        preferences.load(t.list("prefs"));
    }

    // ================================================================== episodic
    /** Meaningful events. Repeats of the same thing with the same subject merge (with a count) instead of piling up. */
    public static final class Episodes {
        public static final int CAPACITY = 32;
        public static final long MERGE_WINDOW = 6000;    // 5 minutes
        public static final class Episode {
            public final String kind; public final UUID subject; public final long place;
            public double importance, valence; public long time; public int count;
            Episode(String kind, UUID subject, long place, double importance, double valence, long time, int count) {
                this.kind = kind; this.subject = subject; this.place = place; this.importance = importance;
                this.valence = valence; this.time = time; this.count = count;
            }
            /** How strongly it is still remembered: important things fade far more slowly. */
            public double strength(long now) {
                double life = 24000.0 * (1 + 6 * importance) * (1 + Math.log(count));
                return importance * Math.exp(-(now - time) / life);
            }
        }
        private final List<Episode> list = new ArrayList<>();

        public void record(String kind, UUID subject, long place, double importance, double valence, long now) {
            for (Episode e : list)
                if (e.kind.equals(kind) && Objects.equals(e.subject, subject) && now - e.time < MERGE_WINDOW) {
                    e.count++; e.time = now;
                    e.importance = Math.min(1, Math.max(e.importance, importance) + 0.02);
                    e.valence = (e.valence * (e.count - 1) + valence) / e.count;
                    return;
                }
            list.add(new Episode(kind, subject, place, SpeciesProfile.clamp(importance), Math.max(-1, Math.min(1, valence)), now, 1));
            if (list.size() > CAPACITY) list.remove(weakest(now));
        }

        private int weakest(long now) {
            int w = 0;
            for (int i = 1; i < list.size(); i++) if (list.get(i).strength(now) < list.get(w).strength(now)) w = i;
            return w;
        }

        void fade(long now) { list.removeIf(e -> e.strength(now) < 0.02); }
        public List<Episode> all() { return Collections.unmodifiableList(list); }
        public int size() { return list.size(); }

        /** The most important things it remembers, strongest first. */
        public List<Episode> notable(long now, int n) {
            List<Episode> l = new ArrayList<>(list);
            l.sort(Comparator.comparingDouble((Episode e) -> -e.strength(now)));
            return l.subList(0, Math.min(n, l.size()));
        }

        /** Sum of how good or bad things with this subject have been, weighted by strength. */
        public double feelingAbout(UUID subject, long now) {
            double s = 0;
            for (Episode e : list) if (subject.equals(e.subject)) s += e.valence * e.strength(now) * Math.min(4, e.count);
            return s;
        }

        List<Tree> save() {
            List<Tree> out = new ArrayList<>();
            for (Episode e : list) {
                Tree t = new Tree().put("k", e.kind).put("i", e.importance).put("v", e.valence).put("t", e.time).put("n", e.count).put("p", e.place);
                if (e.subject != null) t.put("s", e.subject.toString());
                out.add(t);
            }
            return out;
        }

        void load(List<Tree> ts) {
            list.clear();
            for (Tree t : ts) {
                String s = t.s("s", null);
                list.add(new Episode(t.s("k", "?"), s == null ? null : UUID.fromString(s), t.l("p", 0), t.d("i", 0.1), t.d("v", 0), t.l("t", 0), Math.max(1, t.i("n", 1))));
                if (list.size() >= CAPACITY) break;
            }
        }
    }

    // ================================================================== relationships
    /** What it feels toward particular players and creatures. The owner is never forgotten. */
    public static final class Relationships {
        public static final int CAPACITY = 24;
        public static final class Bond {
            public final UUID id; public String kind;       // "player", "kin", "creature"
            public double familiarity, trust, affection, fear, rivalry;
            public long lastSeen; public int meetings;
            Bond(UUID id, String kind) { this.id = id; this.kind = kind; }
            /** One number for "how glad am I to see them": -1 .. 1. */
            public double regard() { return Math.max(-1, Math.min(1, 0.45 * trust + 0.45 * affection + 0.1 * familiarity - 0.6 * fear - 0.4 * rivalry)); }
        }
        private final LinkedHashMap<UUID, Bond> map = new LinkedHashMap<>();
        private UUID keep;          // the owner

        public void keep(UUID owner) { keep = owner; }
        public Bond get(UUID id) { return id == null ? null : map.get(id); }

        public Bond meet(UUID id, String kind, long now) {
            Bond b = map.get(id);
            if (b == null) {
                b = new Bond(id, kind);
                map.put(id, b);
                if (map.size() > CAPACITY) evict();
            }
            if (now - b.lastSeen > 1200) b.meetings++;
            b.familiarity = Math.min(1, b.familiarity + (now - b.lastSeen > 1200 ? 0.04 : 0.002));
            b.lastSeen = now;
            return b;
        }

        public void adjust(UUID id, String kind, long now, double trust, double affection, double fear, double rivalry) {
            Bond b = meet(id, kind, now);
            b.trust = clamp1(b.trust + trust);
            b.affection = clamp1(b.affection + affection);
            b.fear = SpeciesProfile.clamp(b.fear + fear);
            b.rivalry = SpeciesProfile.clamp(b.rivalry + rivalry);
        }

        private void evict() {
            UUID worst = null; long oldest = Long.MAX_VALUE;
            for (Bond b : map.values()) {
                if (b.id.equals(keep)) continue;
                long score = b.lastSeen + (long) (b.familiarity * 48000);
                if (score < oldest) { oldest = score; worst = b.id; }
            }
            if (worst != null) map.remove(worst);
        }

        void fade(long now) {
            for (Bond b : map.values()) {
                double days = (now - b.lastSeen) / 24000.0;
                if (days <= 0) continue;
                b.fear *= Math.exp(-days / 2);          // fear of someone fades over a couple of days
                b.rivalry *= Math.exp(-days / 4);
                if (!b.id.equals(keep)) b.familiarity *= Math.exp(-days / 30);
            }
        }

        public Collection<Bond> all() { return Collections.unmodifiableCollection(map.values()); }
        public int size() { return map.size(); }

        List<Tree> save() {
            List<Tree> out = new ArrayList<>();
            for (Bond b : map.values())
                out.add(new Tree().put("id", b.id.toString()).put("k", b.kind).put("fa", b.familiarity).put("tr", b.trust)
                        .put("af", b.affection).put("fe", b.fear).put("ri", b.rivalry).put("t", b.lastSeen).put("m", b.meetings));
            return out;
        }

        void load(List<Tree> ts) {
            map.clear();
            for (Tree t : ts) {
                Bond b = new Bond(UUID.fromString(t.s("id", new UUID(0, 0).toString())), t.s("k", "creature"));
                b.familiarity = t.d("fa", 0); b.trust = t.d("tr", 0); b.affection = t.d("af", 0); b.fear = t.d("fe", 0);
                b.rivalry = t.d("ri", 0); b.lastSeen = t.l("t", 0); b.meetings = t.i("m", 0);
                map.put(b.id, b);
            }
        }
    }

    // ================================================================== places
    /** Places that matter: where it was hurt, where it likes to rest, its den, a useful chest. */
    public static final class Places {
        public static final int CAPACITY = 16;
        public static final class Place {
            public final long pos; public final String label; public double valence, confidence; public long time;
            Place(long pos, String label, double valence, double confidence, long time) {
                this.pos = pos; this.label = label; this.valence = valence; this.confidence = confidence; this.time = time;
            }
        }
        private final List<Place> list = new ArrayList<>();

        public void note(long pos, String label, double valence, long now) { note(pos, label, valence, now, 0.3); }

        /** Second-hand news (heard from kin) starts weaker than something seen first-hand. */
        public void heard(long pos, String label, double valence, long now) { note(pos, label, valence, now, 0.12); }

        private void note(long pos, String label, double valence, long now, double startConfidence) {
            for (Place p : list)
                if (p.pos == pos && p.label.equals(label)) {
                    p.valence = (p.valence * p.confidence + valence) / (p.confidence + 1);
                    p.confidence = Math.min(1, p.confidence + 0.2); p.time = now;
                    return;
                }
            list.add(new Place(pos, label, Math.max(-1, Math.min(1, valence)), startConfidence, now));
            if (list.size() > CAPACITY) {
                Place w = Collections.min(list, Comparator.comparingDouble(p -> p.confidence * Math.abs(p.valence) + (p.label.equals("home") ? 9 : 0)));
                list.remove(w);
            }
        }

        public Place find(String label) {
            Place best = null;
            for (Place p : list) if (p.label.equals(label) && (best == null || p.confidence > best.confidence)) best = p;
            return best;
        }

        public List<Place> all() { return Collections.unmodifiableList(list); }

        void fade(long now) {
            for (Place p : list) {
                double days = (now - p.time) / 24000.0;
                if (days > 0 && !p.label.equals("home")) p.confidence *= Math.exp(-days / 10);
            }
            list.removeIf(p -> p.confidence < 0.05);
        }

        List<Tree> save() {
            List<Tree> out = new ArrayList<>();
            for (Place p : list) out.add(new Tree().put("p", p.pos).put("l", p.label).put("v", p.valence).put("c", p.confidence).put("t", p.time));
            return out;
        }

        void load(List<Tree> ts) {
            list.clear();
            for (Tree t : ts) list.add(new Place(t.l("p", 0), t.s("l", "?"), t.d("v", 0), t.d("c", 0.3), t.l("t", 0)));
        }
    }

    // ================================================================== preferences
    /**
     * Likes, dislikes and learned choices, each tagged with where it came from. A weaker source never overwrites a
     * stronger one, so something the player taught is never replaced by a guess.
     */
    public static final class Preferences {
        public static final int CAPACITY = 64;
        public record Pref(String key, String value, Provenance source, double confidence, long time) {}
        private final LinkedHashMap<String, Pref> map = new LinkedHashMap<>();

        /** Returns true if the value was stored (or reinforced). */
        public boolean set(String key, String value, Provenance src, double confidence, long now) {
            Pref old = map.get(key);
            if (old != null && !src.mayReplace(old.source)) return false;
            double conf = SpeciesProfile.clamp(confidence);
            if (old != null && old.value.equals(value) && old.source == src) conf = Math.min(1, Math.max(old.confidence, conf) + 0.1);
            map.put(key, new Pref(key, value, src, conf, now));
            if (map.size() > CAPACITY) evict();
            return true;
        }

        public Pref get(String key) { return map.get(key); }
        public String value(String key) { Pref p = map.get(key); return p == null ? null : p.value; }
        public boolean forget(String key) { return map.remove(key) != null; }
        public Collection<Pref> all() { return Collections.unmodifiableCollection(map.values()); }

        private void evict() {
            Pref worst = null;
            for (Pref p : map.values())
                if (worst == null || p.source.ordinal() > worst.source.ordinal()
                        || (p.source == worst.source && p.confidence < worst.confidence)) worst = p;
            if (worst != null) map.remove(worst.key);
        }

        List<Tree> save() {
            List<Tree> out = new ArrayList<>();
            for (Pref p : map.values())
                if (p.source != Provenance.TEMPORARY)
                    out.add(new Tree().put("k", p.key).put("v", p.value).put("s", p.source.name()).put("c", p.confidence).put("t", p.time));
            return out;
        }

        void load(List<Tree> ts) {
            map.clear();
            for (Tree t : ts) map.put(t.s("k", "?"), new Pref(t.s("k", "?"), t.s("v", ""), Provenance.byName(t.s("s", "INFERRED")), t.d("c", 0.5), t.l("t", 0)));
        }
    }

    static double clamp1(double v) { return v < -1 ? -1 : v > 1 ? 1 : v; }
}
