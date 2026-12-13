package com.aof.buddies.mind;

import java.util.*;

/**
 * One creature's mind: shared machinery, filled with its species, its own personality, its feelings, needs,
 * memories and relationships. The adapter feeds it perceptions and events and carries out the {@link Intent} it returns.
 *
 * Work is spread out so many creatures stay cheap: perception every 10 ticks near players (40 otherwise), feelings
 * and needs every 10, a decision every 20 (or at once after a fright or a hit), memory consolidation every 600.
 * Each creature's schedule is offset by its UUID so a band of Leafys never all think on the same tick.
 */
public final class Mind {
    public static final int VERSION = 1;
    public static final int STATE_EVERY = 10, DECIDE_EVERY = 20, CONSOLIDATE_EVERY = 600, PERCEIVE_NEAR = 10, PERCEIVE_FAR = 40;

    public final SpeciesProfile species;
    public final UUID id;
    public final Personality personality;
    public final Emotions emotions;
    public final Needs needs;
    public final Memory memory = new Memory();
    private final Arbiter arbiter;

    private UUID owner;
    private String assignment;                     // "follow", "stay", "organize"... set by the owner's commands
    private final Set<String> granted = new HashSet<>();
    private Perception seen = Perception.NONE;
    private long lastState = Long.MIN_VALUE, nextDecide, nextConsolidate, nextPerceive, born;
    private final int offset;
    private boolean urgent;
    private double threat;                         // how threatened it feels, after personality and company
    private double alarm;
    private double discomfort;                     // how far the surroundings are from what the species likes (0..1)
    private long reunitedAt = Long.MIN_VALUE;      // when its owner last came back after being away
    private final java.util.LinkedHashSet<Long> noticed = new java.util.LinkedHashSet<>();   // places already looked at                          // a warning from a frightened companion, fading
    private Percept threatSource;
    private Intent intent = Intent.IDLE;
    private final Map<String, Long> cooldowns = new HashMap<>();
    private long now;

    private Mind(SpeciesProfile sp, UUID id, Personality p) {
        this.species = sp; this.id = id; this.personality = p;
        this.emotions = new Emotions(sp, p);
        this.needs = new Needs(sp);
        this.arbiter = new Arbiter(Modules.behaviorsFor(sp));
        this.offset = (int) Math.floorMod(id.getLeastSignificantBits() ^ id.getMostSignificantBits(), (long) DECIDE_EVERY);
        granted.addAll(sp.capabilities);
    }

    public static Mind create(SpeciesProfile sp, UUID id) {
        return new Mind(sp, id, Personality.generate(sp, id.getMostSignificantBits() * 31 + id.getLeastSignificantBits()));
    }

    /** A mind with a given personality (tests, named characters). */
    public static Mind withPersonality(SpeciesProfile sp, UUID id, Personality p) { return new Mind(sp, id, p); }

    // ------------------------------------------------------------------ the adapter's side
    public UUID owner() { return owner; }
    public void setOwner(UUID o) { owner = o; memory.relationships.keep(o); }
    public String assignment() { return assignment; }
    public void assign(String a) { assignment = a; urgent = true; }
    /** Capabilities the body has right now (a backpack worn, a charm...). Species capabilities are always there. */
    public void grant(String cap, boolean on) { if (on) granted.add(cap); else if (!species.can(cap)) granted.remove(cap); }
    public boolean can(String cap) { return granted.contains(cap); }

    public boolean wantsPerception(long now) { return now >= nextPerceive; }

    /** New perception. Appraises it at once; a sudden threat makes the next tick decide immediately. */
    public void perceive(Perception p, long now) {
        seen = p;
        nextPerceive = now + (p.fact("players_near", 1) > 0 ? PERCEIVE_NEAR : PERCEIVE_FAR);
        double before = threat;
        appraise(p, now);
        if (threat > 0.25 && threat > before + 0.1) urgent = true;
    }

    /** Something happened (hurt, fed, tamed...). Changes feelings, relationships and memory at once. */
    public void event(Event e, long now) {
        double fear = personality.get(Trait.FEARFULNESS), agg = personality.get(Trait.AGGRESSION);
        UUID src = e.source();
        String kind = src == null ? "creature" : src.equals(owner) ? "player" : guessKind(src);
        switch (e.kind()) {
            case HURT -> {
                emotions.add(Emotion.FEAR, 0.2 + 0.5 * fear);
                emotions.add(Emotion.ANGER, 0.5 * agg);
                emotions.add(Emotion.STRESS, 0.3);
                if (src != null) memory.relationships.adjust(src, guessKind(src), now, -0.3, -0.1, 0.35, 0.15 * agg);
                memory.episodes.record("hurt", src, seen.here, 0.7, -0.8, now);
                if (seen.here != Perception.NOWHERE) memory.places.note(seen.here, "danger", -0.8, now);
                urgent = true;
            }
            case FED -> {
                boolean treat = species.diet.treats().contains(e.detail()) || species.diet.favorites().contains(e.detail());
                needs.satisfy(Need.HUNGER, treat ? 0.5 : 0.35);
                emotions.add(Emotion.CONTENTMENT, 0.15);
                emotions.add(Emotion.EXCITEMENT, treat ? 0.25 : 0.1);
                if (src != null) memory.relationships.adjust(src, kind, now, 0.05, treat ? 0.12 : 0.07, -0.05, 0);
                memory.episodes.record(treat ? "treat" : "fed", src, seen.here, treat ? 0.45 : 0.25, 0.7, now);
                if (e.detail() != null) {
                    var p = memory.preferences.get("food:" + e.detail());
                    int n = p == null ? 1 : parseInt(p.value()) + 1;
                    memory.preferences.set("food:" + e.detail(), String.valueOf(n), Provenance.OBSERVED, Math.min(1, 0.2 + n * 0.1), now);
                }
            }
            case PETTED, GIFTED -> {
                emotions.add(Emotion.AFFECTION, 0.08);
                emotions.add(Emotion.CONTENTMENT, 0.1);
                if (src != null) memory.relationships.adjust(src, kind, now, 0.03, 0.05, -0.03, 0);
                memory.episodes.record("petted", src, seen.here, 0.2, 0.6, now);
            }
            case TAMED -> {
                setOwner(src);
                memory.relationships.adjust(src, "player", now, 0.5, 0.4, -0.5, 0);
                emotions.add(Emotion.AFFECTION, 0.4);
                emotions.add(Emotion.EXCITEMENT, 0.4);
                memory.episodes.record("tamed", src, seen.here, 1.0, 1.0, now);
                urgent = true;
            }
            case STARTLED -> {
                emotions.add(Emotion.FEAR, 0.1 + 0.35 * fear); emotions.add(Emotion.ALERTNESS, 0.3);
                // a frightened companion is a warning: how much it counts depends on this creature's own nerve
                alarm = Math.max(alarm, 0.45 * fear - 0.1 * personality.get(Trait.CONFIDENCE));
                threat = Math.max(threat, alarm);
                urgent = true;
            }
            case TASK_DONE -> {
                emotions.add(Emotion.SATISFACTION, 0.2);
                emotions.add(Emotion.CONFIDENCE, 0.05);
                emotions.add(Emotion.FRUSTRATION, -0.2);
                memory.episodes.record("work:" + e.detail(), null, seen.here, 0.15, 0.4, now);
                var p = memory.preferences.get("skill:" + e.detail());
                int n = p == null ? 1 : parseInt(p.value()) + 1;
                memory.preferences.set("skill:" + e.detail(), String.valueOf(n), Provenance.OBSERVED, Math.min(1, n / 50.0), now);
            }
            case TASK_FAILED -> { emotions.add(Emotion.FRUSTRATION, 0.2); memory.episodes.record("failed:" + e.detail(), null, seen.here, 0.2, -0.3, now); }
            case CORRECTED -> {
                emotions.add(Emotion.ALERTNESS, 0.1);
                if (src != null) memory.relationships.meet(src, "player", now);
                memory.episodes.record("corrected", src, seen.here, 0.3, 0.0, now);
            }
            case KIN_HELPED -> {
                if (src != null) memory.relationships.adjust(src, "kin", now, 0.05, 0.06, 0, -0.05);
                memory.episodes.record("kin_helped", src, seen.here, 0.2, 0.5, now);
            }
            case OWNER_LEFT -> emotions.add(Emotion.LONELINESS, 0.1 * personality.get(Trait.SOCIABILITY));
        }
    }

    /** Advance the mind. Cheap unless it's time for one of the scheduled updates. */
    public Intent tick(long now) {
        this.now = now;
        if (lastState == Long.MIN_VALUE) { lastState = now; born = now; nextDecide = now + offset; nextConsolidate = now + CONSOLIDATE_EVERY + offset * 7L; }
        if (now - lastState >= STATE_EVERY) {
            int dt = (int) Math.min(Integer.MAX_VALUE, now - lastState);
            emotions.settle(dt);
            needs.grow(dt);
            if (needs.has(Need.SOCIAL)) emotions.add(Emotion.LONELINESS, needs.get(Need.SOCIAL) * 0.01 * dt / STATE_EVERY * personality.get(Trait.SOCIABILITY));
            if (needs.has(Need.SAFETY)) needs.raise(Need.SAFETY, threat * 0.05);
            alarm = Math.max(0, alarm - 0.015 * dt / STATE_EVERY);         // a warning fades in about 15 s
            lastState = now;
        }
        if (now >= nextConsolidate) { consolidate(now); nextConsolidate = now + CONSOLIDATE_EVERY; }
        if (urgent || now >= nextDecide) {
            Behavior b = arbiter.decide(this, now);
            intent = b == null ? Intent.IDLE : b.intent(this);
            nextDecide = now + DECIDE_EVERY;
            urgent = false;
        }
        return intent;
    }

    /** The body says a free-time behaviour (greeting, playing, eating, resting) is over. Not counted as work. */
    public void finish(boolean success, long now) {
        Behavior b = arbiter.current();
        if (b != null) b.onResult(this, success, now);
        if (b != null && success && b.tier() == Tier.IDLE) enjoyed(b.id(), now);
        urgent = true;
    }

    /** The body reports how the current task went (a job: counted as work done or failed). */
    public void report(boolean success, String what, long now) {
        Behavior b = arbiter.current();
        if (b != null) b.onResult(this, success, now);
        event(Event.of(success ? Event.Kind.TASK_DONE : Event.Kind.TASK_FAILED, null, what), now);
        urgent = true;
    }

    // ------------------------------------------------------------------ appraisal
    private void appraise(Perception p, long now) {
        double fearful = personality.get(Trait.FEARFULNESS), conf = personality.get(Trait.CONFIDENCE);
        double curious = personality.get(Trait.CURIOSITY), social = personality.get(Trait.SOCIABILITY);
        boolean tame = owner != null;
        Percept own = owner == null ? null : p.find(owner);
        // company: a trusted owner close by takes the edge off fear (but doesn't make the creature fearless)
        double comfort = 0;
        if (own != null) {
            var bond = memory.relationships.get(owner);
            double regard = bond == null ? 0 : bond.regard();
            comfort = Math.max(0, regard) * Math.max(0, 1 - own.distance() / 8.0) * 0.6;
        }
        double worst = 0; Percept worstP = null;
        for (Percept x : p.all()) {
            double prox = Math.max(0, 1 - x.distance() / 16.0);
            switch (x.kind()) {
                case OWNER -> {
                    var bond = memory.relationships.get(x.id());
                    long away = bond == null ? 0 : now - bond.lastSeen;
                    memory.relationships.meet(x.id(), "player", now);
                    if (away > 2400) {                              // back after a while: a real welcome
                        reunitedAt = now;
                        emotions.add(Emotion.EXCITEMENT, 0.3 * social);
                        emotions.add(Emotion.AFFECTION, 0.1);
                        emotions.add(Emotion.LONELINESS, -0.4);
                        memory.episodes.record("reunited", x.id(), p.here, 0.25, 0.6, now);
                    }
                    needs.satisfy(Need.SOCIAL, 0.02);
                    // simple company: loneliness eases while its person is close, and a liked person is a comfort
                    if (x.distance() < 12) {
                        emotions.add(Emotion.LONELINESS, -0.1);
                        if (bond != null && bond.regard() > 0.2) emotions.toward(Emotion.CONTENTMENT, 0.25 + 0.35 * bond.regard());
                    }
                }
                case KIN -> {
                    var bond = memory.relationships.meet(x.id(), "kin", now);
                    needs.satisfy(Need.SOCIAL, 0.03 * social);
                    emotions.add(Emotion.LONELINESS, -0.05);
                    if (bond.familiarity > 0.3) emotions.toward(Emotion.CONTENTMENT, 0.5);
                }
                case HOSTILE, BOSS -> {
                    double t = x.threat() * (0.35 + 0.65 * prox);
                    t *= (0.4 + 0.9 * fearful) * (1 - 0.4 * conf);
                    t *= (1 - comfort);
                    if (species.has(Instinct.PREDATOR) && x.kind() == Percept.Kind.HOSTILE) t *= 0.5;   // hunters aren't scared of the usual night things
                    if (t > worst) { worst = t; worstP = x; }
                    emotions.toward(Emotion.ALERTNESS, 0.3 + 0.5 * prox);
                }
                case PLAYER -> {
                    var bond = memory.relationships.meet(x.id(), "player", now);
                    double regard = bond.regard();
                    boolean prey = species.has(Instinct.PREY);
                    if (prey && !tame && !x.stealthy()) {
                        // a stranger striding up: alarming to a shy creature, less so if they've been kind before
                        double reach = 3 + 3 * fearful;
                        if (x.distance() < reach) {
                            double t = (0.35 + 0.5 * fearful) * (1 - Math.max(0, regard)) * (1 - x.distance() / (reach + 1));
                            if (t > worst) { worst = t; worstP = x; }
                        }
                    } else if (prey && x.stealthy()) emotions.toward(Emotion.CURIOSITY, 0.25 + 0.45 * curious * (0.5 + prox));
                    // someone who has hurt it before is frightening, tame or not, and sneaking doesn't help them
                    if (bond.fear > 0.3 && x.distance() < 8) {
                        double t = Math.min(1, bond.fear) * (0.4 + 0.6 * fearful) * (1 - x.distance() / 9) * (1 - comfort);
                        if (t > worst) { worst = t; worstP = x; }
                    }
                    if (species.has(Instinct.TERRITORIAL) || species.has(Instinct.PREDATOR)) {
                        emotions.toward(Emotion.ALERTNESS, 0.3 + 0.5 * prox);
                        emotions.toward(Emotion.ANGER, 0.9 * prox * personality.get(Trait.AGGRESSION) * (1 - Math.max(0, regard)));
                    }
                }
                case PREY -> {
                    if (species.has(Instinct.PREDATOR) || species.has(Instinct.HUNTING))
                        emotions.toward(Emotion.ANTICIPATION, 0.6 * prox * (0.5 + needs.get(Need.HUNGER)));
                }
                case FOOD, TREAT -> emotions.toward(Emotion.ANTICIPATION, 0.4 * prox * (0.4 + needs.get(Need.HUNGER)) * (x.kind() == Percept.Kind.TREAT ? 2 : 1));
                case INTERESTING -> emotions.toward(Emotion.CURIOSITY, 0.2 + 0.5 * curious * prox);
                default -> {}
            }
        }
        // habitat: light and time of day outside what the species likes make it uneasy
        discomfort = habitatDiscomfort(p);
        if (discomfort > 0.2) emotions.toward(Emotion.STRESS, 0.4 * discomfort);
        threat = Math.max(worst, alarm);
        threatSource = worst >= alarm ? worstP : null;
        if (worst > 0) emotions.toward(Emotion.FEAR, Math.min(1, worst * 1.5));
        if (worst > 0.5 && p.here != Perception.NOWHERE && cooldown("danger_place", now, 400))
            memory.places.note(p.here, "danger", -0.5, now);
    }

    private void consolidate(long now) {
        memory.consolidate(now);
        // slow, bounded change from repeated experience
        int hurts = 0, works = 0, plays = 0;
        for (var e : memory.episodes.all()) {
            if (now - e.time > CONSOLIDATE_EVERY) continue;
            if (e.kind.equals("hurt")) hurts += e.count;
            else if (e.kind.startsWith("work:")) works += e.count;
            else if (e.kind.equals("play")) plays += e.count;
        }
        if (hurts > 0) personality.drift(Trait.FEARFULNESS, 0.003 * Math.min(hurts, 5));
        if (works > 0) personality.drift(Trait.CONFIDENCE, 0.001 * Math.min(works, 10));
        if (plays > 0) personality.drift(Trait.PLAYFULNESS, 0.002 * Math.min(plays, 5));
        var bond = owner == null ? null : memory.relationships.get(owner);
        if (bond != null && bond.trust > 0.6) personality.drift(Trait.LOYALTY, 0.001);
        emotions.rebase(personality);
    }

    private double habitatDiscomfort(Perception p) {
        var h = species.habitat;
        double out = 0;
        double light = p.fact("light", -1);
        if (light >= 0) {
            if (light < h.lightMin()) out = Math.max(out, (h.lightMin() - light) / 8.0);
            if (light > h.lightMax()) out = Math.max(out, (light - h.lightMax()) / 8.0);
        }
        double day = p.fact("day", -1);
        if (day >= 0 && ("day".equals(h.time()) && day < 0.5 || "night".equals(h.time()) && day >= 0.5)) out = Math.max(out, 0.6);
        return Math.min(1, out);
    }

    // ------------------------------------------------------------------ what behaviours read
    /** 0 = just where it likes to be; 1 = very much not (too bright for a cave creature, dark night for a day one). */
    public double discomfort() { return discomfort; }
    public long reunitedAt() { return reunitedAt; }
    public boolean noticed(long place) { return noticed.contains(place); }
    /** It has had a look at this place; it isn't new any more (the 48 most recent are kept). */
    public void notice(long place) {
        if (place == Perception.NOWHERE) return;
        noticed.remove(place); noticed.add(place);
        if (noticed.size() > 48) noticed.remove(noticed.iterator().next());
    }
    public Perception seen() { return seen; }
    /** How threatened it feels right now (0..1), after personality and company. */
    public double threat() { return threat; }

    // ------------------------------------------------------------------ experience and habits
    private int count(String key) { var p = memory.preferences.get(key); return p == null ? 0 : parseInt(p.value()); }

    /** How practised it is at a job (0 new .. towards 1): every finished job counts, with diminishing returns. */
    public double skill(String task) { return 1 - Math.exp(-count("skill:" + task) / 25.0); }

    /** A free-time activity went well: it counts towards a favourite. */
    public void enjoyed(String activity, long now) {
        int n = count("habit:" + activity) + 1;
        memory.preferences.set("habit:" + activity, String.valueOf(n), Provenance.OBSERVED, Math.min(1, n / 30.0), now);
    }

    /** The activity it has enjoyed most, once it has done it often enough to call it a favourite (null before). */
    public String favouriteActivity() {
        String best = null; int bestN = 5;
        for (var p : memory.preferences.all()) {
            if (!p.key().startsWith("habit:")) continue;
            int n = parseInt(p.value());
            if (n > bestN) { bestN = n; best = p.key().substring(6); }
        }
        return best;
    }

    /** The pull of habit on a free-time choice: its favourite gets a small, growing bonus; anything else none. */
    public double habitBonus(String activity) {
        if (!activity.equals(favouriteActivity())) return 0;
        return 0.06 + 0.08 * Math.min(1, count("habit:" + activity) / 30.0);
    }

    /** Its standing among its kind: bold, steady and assertive ones lead (0..1). */
    public double rank() {
        return 0.5 * personality.get(Trait.CONFIDENCE) + 0.3 * (1 - personality.get(Trait.FEARFULNESS)) + 0.2 * personality.get(Trait.AGGRESSION);
    }
    public Percept threatSource() { return threatSource; }
    public double trait(Trait t) { return personality.get(t); }
    public double feel(Emotion e) { return emotions.get(e); }
    public double need(Need n) { return needs.get(n); }
    public double regard(UUID who) { var b = memory.relationships.get(who); return b == null ? 0 : b.regard(); }
    public long age(long now) { return now - born; }
    /** Returns true at most once per {@code ticks} for the given key. */
    public boolean cooldown(String key, long now, long ticks) {
        Long until = cooldowns.get(key);
        if (until != null && until > now) return false;
        cooldowns.put(key, now + ticks);
        if (cooldowns.size() > 64) cooldowns.values().removeIf(t -> t < now);
        return true;
    }
    /** True when the key's cooldown has passed, without starting it (safe inside a score). */
    public boolean ready(String key) { Long until = cooldowns.get(key); return until == null || until <= now; }
    /** The time of the latest tick. */
    public long now() { return now; }
    public Arbiter arbiter() { return arbiter; }
    public Intent intent() { return intent; }

    /** The feeling the body should show (animation and sound pick from this). */
    public Emotion expression() { return emotions.dominant(); }

    /** One readable line for the debug command. */
    public String debugLine() {
        StringBuilder b = new StringBuilder();
        b.append(species.id).append(" ").append(intent.action()).append(" [").append(arbiter.trace().describe()).append("]");
        b.append(String.format(Locale.ROOT, " threat=%.2f feel=%s", threat, expression().id));
        for (Emotion e : species.emotions) if (emotions.get(e) > 0.05) b.append(String.format(Locale.ROOT, " %s=%.2f", e.id, emotions.get(e)));
        for (Need n : species.needs.keySet()) b.append(String.format(Locale.ROOT, " need.%s=%.2f", n.id, needs.get(n)));
        if (!arbiter.resumeStack().isEmpty()) b.append(" resume=").append(arbiter.resumeStack());
        return b.toString();
    }

    // ------------------------------------------------------------------ save
    public Tree save() {
        Tree t = new Tree().put("v", VERSION).put("species", species.id)
                .put("personality", personality.save()).put("emotions", emotions.save()).put("needs", needs.save())
                .put("memory", memory.save());
        if (owner != null) t.put("owner", owner.toString());
        if (assignment != null) t.put("assignment", assignment);
        return t;
    }

    public static Mind load(SpeciesProfile sp, UUID id, Tree t) {
        long seed = id.getMostSignificantBits() * 31 + id.getLeastSignificantBits();
        Mind m = new Mind(sp, id, t.has("personality") ? Personality.load(t.t("personality"), sp, seed) : Personality.generate(sp, seed));
        m.emotions.rebase(m.personality);
        m.emotions.load(t.t("emotions"));
        m.needs.load(t.t("needs"));
        m.memory.load(t.t("memory"));
        String o = t.s("owner", null);
        if (o != null) m.setOwner(UUID.fromString(o));
        m.assignment = t.s("assignment", null);
        return m;
    }

    private String guessKind(UUID who) {
        var b = memory.relationships.get(who);
        if (b != null) return b.kind;
        Percept p = seen.find(who);
        if (p == null) return "creature";
        return switch (p.kind()) { case OWNER, PLAYER -> "player"; case KIN -> "kin"; default -> "creature"; };
    }

    private static int parseInt(String s) { try { return Integer.parseInt(s); } catch (RuntimeException e) { return 0; } }
}
