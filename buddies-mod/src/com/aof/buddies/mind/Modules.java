package com.aof.buddies.mind;

import java.util.*;
import java.util.function.*;

/**
 * Behaviour modules. A species lists the modules it has; nothing is inherited by default, so a wild rabbit never
 * gets a guard dog's habits. Each module turns the shared mind (traits read through the species' own verbs,
 * feelings, needs, memories, perception) into scored behaviours. Custom Java modules register here by id.
 */
public final class Modules {
    private Modules() {}

    private static final Map<String, Function<SpeciesProfile, List<Behavior>>> REGISTRY = new LinkedHashMap<>();

    public static void register(String id, Function<SpeciesProfile, List<Behavior>> factory) { REGISTRY.put(id, factory); }
    public static boolean known(String id) { return REGISTRY.containsKey(id); }
    public static Set<String> ids() { return Collections.unmodifiableSet(REGISTRY.keySet()); }

    public static List<Behavior> behaviorsFor(SpeciesProfile sp) {
        List<Behavior> out = new ArrayList<>(core(sp));
        for (String m : sp.modules) {
            var f = REGISTRY.get(m);
            if (f != null) out.addAll(f.apply(sp));
        }
        return out;
    }

    /** A behaviour from three small functions. */
    public record Simple(String id, Tier tier, ToDoubleFunction<Mind> scorer, Function<Mind, Intent> act, int minTicks,
                         Result result) implements Behavior {
        public interface Result { void apply(Mind m, boolean ok, long now); }
        public Simple(String id, Tier tier, ToDoubleFunction<Mind> scorer, Function<Mind, Intent> act) { this(id, tier, scorer, act, 40, null); }
        public Simple ticks(int t) { return new Simple(id, tier, scorer, act, t, result); }
        public Simple onResult(Result r) { return new Simple(id, tier, scorer, act, minTicks, r); }
        @Override public double score(Mind m) { return scorer.applyAsDouble(m); }
        @Override public Intent intent(Mind m) { return act.apply(m); }
        @Override public int minTicks() { return minTicks; }
        @Override public void onResult(Mind m, boolean ok, long now) { if (result != null) result.apply(m, ok, now); }
    }

    static Intent go(String action, UUID target, double speed, String by) { return new Intent(action, target, speed, by); }
    static UUID idOf(Percept p) { return p == null ? null : p.id(); }
    static double w(Mind m, String behaviour, String input, double def) { return m.species.weight(behaviour, input, def); }

    // ================================================================== every creature
    static List<Behavior> core(SpeciesProfile sp) {
        List<Behavior> l = new ArrayList<>();
        l.add(new Simple("wander", Tier.IDLE,
                // an aimless stroll: it gives way when something new is in sight (looking at it *is* the exploring)
                m -> 0.12 + 0.12 * m.trait(Trait.CURIOSITY) + 0.05 * m.trait(Trait.INDEPENDENCE) - 0.1 * m.need(Need.ENERGY)
                        - (fresh(m, 14) != null ? 0.15 : 0),
                m -> go(m.species.verb(Trait.CURIOSITY, "wander").equals("stalk") ? "prowl" : "wander", null, 0.7, "wander")).ticks(100));
        l.add(new Simple("look_around", Tier.IDLE, m -> 0.08 + 0.1 * m.feel(Emotion.ALERTNESS), m -> go("look_around", null, 0, "look_around")).ticks(60));
        if (sp.needs.containsKey(Need.ENERGY))
            // tiredness, plus being out at the wrong time or light (a day creature at night wants to settle down)
            l.add(new Simple("rest", Tier.NEED, m -> {
                double want = m.need(Need.ENERGY) + 0.6 * m.discomfort();
                return want > 0.6 && m.threat() < 0.1 ? want * (0.6 + 0.4 * m.trait(Trait.PATIENCE)) : 0;
            }, m -> {
                var spot = m.memory.places.find("rest");                  // the resting place it remembers, if any
                return new Intent(sp.habitat.rest() != null ? "rest_at:" + sp.habitat.rest() : "rest", null, 0.6, "rest",
                        spot == null ? Perception.NOWHERE : spot.pos);
            }).ticks(400)
                    .onResult((m, ok, now) -> {
                        if (!ok) return;
                        m.needs.satisfy(Need.ENERGY, 0.8);
                        // rested well somewhere comfortable: remember it as a good place to rest
                        if (m.discomfort() < 0.2 && m.seen().here != Perception.NOWHERE) m.memory.places.note(m.seen().here, "rest", 0.6, now);
                    }));
        // somewhere it doesn't like (too bright, too dark): move off to somewhere better
        l.add(new Simple("seek_comfort", Tier.NEED, m -> m.discomfort() > 0.5 && m.threat() < 0.2 ? 0.25 + 0.4 * m.discomfort() * (1 - m.trait(Trait.ADAPTABILITY)) : 0,
                m -> go("seek_comfort", null, 0.8, "seek_comfort")).ticks(100));
        if (sp.needs.containsKey(Need.HUNGER))
            l.add(new Simple("eat", Tier.NEED, m -> {
                Percept f = m.seen().nearest(Percept.Kind.TREAT, 12);
                if (f == null) f = m.seen().nearest(Percept.Kind.FOOD, 12);
                return f == null || m.threat() > 0.3 ? 0 : m.need(Need.HUNGER) * 0.9 + (f.kind() == Percept.Kind.TREAT ? 0.15 : 0);
            }, m -> {
                Percept f = m.seen().nearest(Percept.Kind.TREAT, 12);
                return go("eat", idOf(f != null ? f : m.seen().nearest(Percept.Kind.FOOD, 12)), 0.9, "eat");
            }));
        if (sp.has(Instinct.CURIOSITY) || sp.has(Instinct.EXPLORATION))
            l.add(new Simple("investigate", Tier.IDLE, m -> {
                Percept p = fresh(m, 14);
                return p == null || m.threat() > 0.15 ? 0 : 0.25 + 0.5 * m.feel(Emotion.CURIOSITY) + 0.2 * m.trait(Trait.CURIOSITY) - 0.2 * m.trait(Trait.FEARFULNESS);
            }, m -> {
                Percept p = fresh(m, 14);
                return new Intent(m.species.verb(Trait.CURIOSITY, "investigate"), idOf(p), 0.75, "investigate", p == null ? Perception.NOWHERE : p.place());
            }).ticks(80).onResult((m, ok, now) -> {
                m.notice(m.intent().place());                                // seen it now: no longer new
                if (ok) m.emotions.add(Emotion.SATISFACTION, 0.05);
            }));
        return l;
    }

    // ================================================================== built-in modules
    static {
        // ---------------- prey: notices danger early and gets away from it
        register("prey", sp -> List.of(
                new Simple("hide", Tier.REFLEX, m -> {
                    if (!m.can("hide")) return 0;
                    double t = m.threat();
                    return t < 0.22 ? 0 : t * (0.7 + 0.6 * m.trait(Trait.FEARFULNESS));
                }, m -> go(m.species.verb(Trait.FEARFULNESS, "hide"), idOf(m.threatSource()), 0, "hide")).ticks(60),
                new Simple("flee", Tier.REFLEX, m -> {
                    double t = m.threat();
                    if (t < 0.22) return 0;
                    return m.can("hide") ? t * 0.5 : t * (0.8 + 0.4 * m.trait(Trait.FEARFULNESS));
                }, m -> go("flee", idOf(m.threatSource()), 1.25, "flee")).ticks(40),
                // a shy creature that notices someone approaching carefully watches them instead of bolting
                new Simple("watch", Tier.IDLE, m -> {
                    Percept p = m.seen().nearest(Percept.Kind.PLAYER, 10);
                    if (p == null || m.owner() != null || m.threat() > 0.2) return 0;
                    return (p.stealthy() ? 0.35 : 0.15) + 0.35 * m.feel(Emotion.CURIOSITY) + 0.15 * m.trait(Trait.CURIOSITY);
                }, m -> go(m.species.verb(Trait.CURIOSITY, "watch"), idOf(m.seen().nearest(Percept.Kind.PLAYER, 10)), 0.4, "watch")).ticks(60)));

        // ---------------- predator: hunts what it can beat, backs off when hurt
        register("predator", sp -> List.of(
                new Simple("stalk", Tier.NEED, m -> {
                    Percept p = target(m);
                    if (p == null) return 0;
                    double s = 0.25 + 0.45 * m.trait(Trait.AGGRESSION) + 0.4 * m.need(Need.HUNGER) + 0.3 * m.feel(Emotion.ANTICIPATION)
                            - 0.5 * m.feel(Emotion.FEAR) + 0.15 * m.trait(Trait.PATIENCE);
                    return p.distance() > 4 ? s : 0;
                }, m -> go(m.species.verb(Trait.PATIENCE, "stalk"), idOf(target(m)), 0.55 + 0.3 * m.trait(Trait.EAGERNESS), "stalk")).ticks(60),
                new Simple("attack", Tier.URGENT, m -> {
                    Percept p = target(m);
                    if (p == null || p.distance() > 4.5) return 0;
                    double drive = m.feel(Emotion.ANGER) + 0.6 * m.trait(Trait.AGGRESSION) * (0.5 + m.trait(Trait.CONFIDENCE));
                    return drive > m.feel(Emotion.FEAR) + 0.2 ? 0.5 + 0.5 * drive : 0;
                }, m -> go("attack", idOf(target(m)), 1.2, "attack")).ticks(30),
                new Simple("retreat", Tier.REFLEX, m -> {
                    double hp = m.seen().fact("health", 1);
                    return hp < 0.35 && m.feel(Emotion.FEAR) > 0.25 + 0.4 * m.trait(Trait.CONFIDENCE) ? (1 - hp) * (0.5 + m.trait(Trait.FEARFULNESS)) : 0;
                }, m -> go("retreat", idOf(target(m)), 1.3, "retreat")).ticks(80)));

        // ---------------- territorial: warns first, then drives intruders out; keeps to its ground
        register("territorial", sp -> List.of(
                new Simple("warn", Tier.URGENT, m -> {
                    Percept p = intruder(m);
                    if (p == null || warned(m, p)) return 0;
                    return 0.4 + 0.5 * m.trait(Trait.TERRITORIALITY) * (1 - p.distance() / radius(m));
                }, m -> go(m.species.verb(Trait.TERRITORIALITY, "warn"), idOf(intruder(m)), 0, "warn")).ticks(40)
                        .onResult((m, ok, now) -> { Percept p = intruder(m); if (p != null) m.memory.episodes.record("warned", p.id(), m.seen().here, 0.3, -0.2, now); }),
                new Simple("drive_out", Tier.URGENT, m -> {
                    Percept p = intruder(m);
                    if (p == null || !warned(m, p)) return 0;
                    return 0.55 + 0.4 * m.trait(Trait.TERRITORIALITY) + 0.2 * m.feel(Emotion.ANGER) - 0.4 * m.feel(Emotion.FEAR);
                }, m -> go("attack", idOf(intruder(m)), 1.15, "drive_out")).ticks(40),
                new Simple("patrol", Tier.NEED, m -> m.need(Need.TERRITORY) > 0.3 ? 0.2 + 0.6 * m.need(Need.TERRITORY) * m.trait(Trait.TERRITORIALITY) : 0,
                        m -> go(m.memory.places.find("home") == null ? "patrol" : "patrol_home", null, 0.6, "patrol")).ticks(200)
                        .onResult((m, ok, now) -> { if (ok) m.needs.satisfy(Need.TERRITORY, 0.7); })));

        // ---------------- social: seeks its own kind, greets friends, plays
        register("social", sp -> List.of(
                // hierarchy: in a species with leaders, a lower-ranked one keeps near the highest-ranked one about
                new Simple("follow_leader", Tier.NEED, m -> {
                    if (!m.species.social.hierarchy() || m.threat() > 0.2) return 0;
                    Percept l = leader(m);
                    if (l == null || l.distance() < 6) return 0;
                    return 0.3 + 0.3 * (1 - m.trait(Trait.INDEPENDENCE)) + 0.1 * Math.min(1, l.distance() / 16);
                }, m -> go("approach", idOf(leader(m)), 0.8, "follow_leader")).ticks(60),
                new Simple("seek_kin", Tier.NEED, m -> {
                    Percept k = m.seen().nearest(Percept.Kind.KIN, 32);
                    if (k == null || k.distance() < 5) return 0;
                    if (m.species.social.hierarchy() && leader(m) != null) return 0;   // it goes to its leader instead
                    // its kind's group size: with enough company close by, it doesn't go looking for more
                    long close = m.seen().of(Percept.Kind.KIN).stream().filter(p -> p.distance() < 8).count();
                    if (close + 1 >= m.species.social.groupMax()) return 0;
                    return 0.6 * m.need(Need.SOCIAL) + 0.4 * m.feel(Emotion.LONELINESS);
                }, m -> go("approach", idOf(m.seen().nearest(Percept.Kind.KIN, 32)), 0.75, "seek_kin")).ticks(80),
                new Simple("greet_kin", Tier.IDLE, m -> {
                    Percept k = friend(m);
                    if (k == null || m.threat() > 0.15 || !m.ready("greet:" + k.id())) return 0;
                    return 0.2 + 0.4 * m.trait(Trait.SOCIABILITY) * m.memory.relationships.get(k.id()).familiarity;
                }, m -> go("greet", idOf(friend(m)), 0.6, "greet_kin")).ticks(50)
                        .onResult((m, ok, now) -> { Percept k = friend(m); if (k != null) { m.cooldown("greet:" + k.id(), now, 2400); m.memory.relationships.adjust(k.id(), "kin", now, 0.02, 0.04, 0, 0); } }),
                new Simple("play", Tier.IDLE, m -> {
                    Percept k = m.seen().nearest(Percept.Kind.KIN, 8);
                    if (k == null || m.threat() > 0.1) return 0;
                    return 0.1 + 0.5 * m.trait(Trait.PLAYFULNESS) * (0.4 + m.feel(Emotion.CONTENTMENT)) + 0.3 * m.feel(Emotion.PLAYFULNESS);
                }, m -> go("play", idOf(m.seen().nearest(Percept.Kind.KIN, 8)), 0.8, "play")).ticks(120)
                        .onResult((m, ok, now) -> { if (ok) { m.needs.satisfy(Need.PLAY, 0.6); m.memory.episodes.record("play", null, m.seen().here, 0.15, 0.5, now); } })));

        // ---------------- companion: an owner it follows, stays for, welcomes, and runs to when scared
        register("companion", sp -> List.of(
                new Simple("follow_owner", Tier.TASK, m -> {
                    if (m.owner() == null || !"follow".equals(m.assignment())) return 0;
                    Percept o = m.seen().find(m.owner());
                    double d = o == null ? 24 : o.distance();
                    return d < 3 ? 0 : Math.min(1.3, 0.35 + 0.05 * d + 0.25 * m.trait(Trait.LOYALTY));
                }, m -> go("follow", m.owner(), 1.15, "follow_owner")).ticks(20),
                // a player it has come to like (not only its owner) gets a greeting now and then
                new Simple("greet_friend", Tier.IDLE, m -> {
                    Percept f = likedPlayer(m);
                    if (f == null || m.threat() > 0.15 || !m.ready("greet:" + f.id())) return 0;
                    return 0.2 + 0.4 * m.trait(Trait.SOCIABILITY) * m.regard(f.id()) + 0.15 * m.feel(Emotion.AFFECTION);
                }, m -> go("greet", idOf(likedPlayer(m)), 0.7, "greet_friend")).ticks(50)
                        .onResult((m, ok, now) -> { Percept f = likedPlayer(m); if (f != null) m.cooldown("greet:" + f.id(), now, 4800); }),
                new Simple("stay", Tier.TASK, m -> "stay".equals(m.assignment()) && m.owner() != null ? 0.9 : 0, m -> go("stay", null, 0, "stay")),
                new Simple("greet_owner", Tier.IDLE, m -> {
                    if (m.owner() == null) return 0;
                    Percept o = m.seen().find(m.owner());
                    if (o == null || o.distance() > 6 || !m.ready("greet_owner")) return 0;
                    return 0.2 + 0.8 * m.feel(Emotion.EXCITEMENT) + 0.2 * m.feel(Emotion.AFFECTION);
                }, m -> go("greet", m.owner(), 0.8, "greet_owner")).ticks(50)
                        .onResult((m, ok, now) -> m.cooldown("greet_owner", now, 3600)),
                // frightened, but someone it trusts is near: run to them instead of hiding alone
                new Simple("shelter_with_owner", Tier.REFLEX, m -> {
                    if (m.owner() == null || m.threat() < 0.22) return 0;
                    Percept o = m.seen().find(m.owner());
                    Percept t = m.threatSource();
                    if (o == null || o.distance() > 10 || (t != null && t.distance() < 2)) return 0;
                    double regard = Math.max(0, m.regard(m.owner()));
                    return m.threat() * regard * (0.7 + 0.6 * m.trait(Trait.CONFIDENCE)) * (1.2 - 0.4 * m.trait(Trait.FEARFULNESS));
                }, m -> go("shelter_with", m.owner(), 1.2, "shelter_with_owner")).ticks(40)));

        // ---------------- inventory companion: carries and puts things away (the sorting engine decides where)
        register("inventory_companion", sp -> List.of(
                new Simple("sort", Tier.TASK, m -> {
                    if (!m.can("sort") || m.owner() == null || !m.seen().flag("sort_work")) return 0;
                    String a = m.assignment();
                    if ("organize".equals(a)) return 0.8 + 0.2 * m.trait(Trait.EAGERNESS) + 0.1 * m.feel(Emotion.SATISFACTION);
                    if ("follow".equals(a)) {
                        Percept o = m.seen().find(m.owner());
                        return o != null && o.distance() < 12 ? 0.75 + 0.2 * m.trait(Trait.EAGERNESS) : 0;
                    }
                    return 0;
                }, m -> go("sort", null, 1.0, "sort")).ticks(200)));
    }

    // ================================================================== more kinds of creature
    static {
        // ---------------- pack: hunts and fights together. Joins a packmate already hunting; regroups; defends.
        register("pack", sp -> List.of(
                new Simple("hunt_with_pack", Tier.NEED, m -> {
                    Percept prey = m.seen().nearest(Percept.Kind.PREY, 20);
                    if (prey == null) return 0;
                    long mates = m.seen().of(Percept.Kind.KIN).stream().filter(k -> k.distance() < 14).count();
                    boolean joining = m.seen().of(Percept.Kind.KIN).stream().anyMatch(k -> k.distance() < 20 && (k.doing("attack") || k.doing("hunt")));
                    double hunger = m.need(Need.HUNGER);
                    if (mates == 0 || (!joining && hunger < 0.35)) return 0;   // never alone; only hungry, or when the pack is on
                    return 0.35 + 0.5 * hunger + (joining ? 0.45 : 0) + 0.05 * Math.min(4, mates);
                }, m -> go("attack", idOf(m.seen().nearest(Percept.Kind.PREY, 20)), 1.1, "hunt_with_pack")).ticks(60),
                new Simple("defend_pack", Tier.URGENT, m -> {
                    Percept t = m.threatSource();
                    long mates = m.seen().of(Percept.Kind.KIN).stream().filter(k -> k.distance() < 12).count();
                    if (t == null || mates == 0 || t.distance() > 12) return 0;
                    return m.threat() * (0.3 + 0.5 * m.trait(Trait.AGGRESSION) + 0.1 * Math.min(3, mates)) * (1.1 - m.trait(Trait.FEARFULNESS));
                }, m -> go("attack", idOf(m.threatSource()), 1.15, "defend_pack")).ticks(40),
                new Simple("regroup", Tier.IDLE, m -> {
                    Percept k = m.seen().nearest(Percept.Kind.KIN, 40);
                    if (k == null || k.distance() < 10) return 0;
                    return 0.35 + 0.3 * m.trait(Trait.SOCIABILITY);
                }, m -> go("approach", idOf(m.seen().nearest(Percept.Kind.KIN, 40)), 0.9, "regroup")).ticks(80)));

        // ---------------- scavenger: lives off leftovers; shadows hunters and waits for what they leave
        register("scavenger", sp -> List.of(
                new Simple("scavenge", Tier.NEED, m -> {
                    Percept f = m.seen().nearest(Percept.Kind.FOOD, 16);
                    return f == null ? 0 : 0.3 + 0.6 * m.need(Need.HUNGER);
                }, m -> go("eat", idOf(m.seen().nearest(Percept.Kind.FOOD, 16)), 0.9, "scavenge")).ticks(60),
                new Simple("shadow_hunter", Tier.NEED, m -> {
                    if (m.need(Need.HUNGER) < 0.4) return 0;
                    return hunter(m) == null ? 0 : 0.25 + 0.5 * m.need(Need.HUNGER);
                }, m -> go("shadow", idOf(hunter(m)), 0.7, "shadow_hunter")).ticks(80)));

        // ---------------- mount: carries a rider it trusts, throws one it doesn't, keeps near its owner otherwise.
        // The body sets the flags "ridden" and "rider_trusted" and does the riding itself.
        register("mount", sp -> List.of(
                new Simple("carry", Tier.TASK, m -> m.seen().flag("ridden") && m.seen().flag("rider_trusted") ? 1.2 : 0,
                        m -> go("carry", null, 1.0, "carry")).ticks(20),
                new Simple("buck", Tier.REFLEX, m -> m.seen().flag("ridden") && !m.seen().flag("rider_trusted") ? 0.6 + 0.4 * (1 - m.trait(Trait.TRAINABILITY)) : 0,
                        m -> go("buck", null, 0, "buck")).ticks(30),
                new Simple("graze_near_owner", Tier.IDLE, m -> {
                    if (m.owner() == null || m.seen().flag("ridden")) return 0;
                    Percept o = m.seen().find(m.owner());
                    return o == null || o.distance() < 8 ? 0 : 0.3 + 0.3 * m.trait(Trait.LOYALTY);
                }, m -> go("approach", m.owner(), 0.6, "graze_near_owner")).ticks(80)));

        // ---------------- magical: answers a threat with its magic (the body decides the spell), and recharges at a
        // source of magic it notices (habitat enrichment "magic": amethyst, enchanting tables, its own shrine...)
        register("magical", sp -> List.of(
                new Simple("cast", Tier.URGENT, m -> {
                    Percept t = m.threatSource();
                    if (t == null || t.distance() > 14 || !m.ready("cast")) return 0;
                    return m.threat() * (0.4 + 0.6 * m.trait(Trait.CONFIDENCE)) * (1.1 - m.trait(Trait.FEARFULNESS)) + 0.2;
                }, m -> go("cast", idOf(m.threatSource()), 0, "cast")).ticks(30)
                        .onResult((m, ok, now) -> m.cooldown("cast", now, 100)),
                new Simple("recharge", Tier.NEED, m -> {
                    Percept src = magicSource(m);
                    return src == null ? 0 : 0.2 + 0.7 * m.need(Need.ENERGY);
                }, m -> { Percept src = magicSource(m); return new Intent("recharge", null, 0.7, "recharge", src == null ? Perception.NOWHERE : src.place()); }).ticks(120)
                        .onResult((m, ok, now) -> { if (ok) m.needs.satisfy(Need.ENERGY, 0.6); })));
    }

    /** The highest-ranked of its kind close by that outranks it. */
    static Percept leader(Mind m) {
        double mine = m.rank();
        Percept best = null;
        for (Percept k : m.seen().of(Percept.Kind.KIN))
            if (k.distance() < 32 && k.rank() > mine + 0.05 && (best == null || k.rank() > best.rank())) best = k;
        return best;
    }

    /** Something nearby that is hunting or fighting (its leftovers are coming). */
    static Percept hunter(Mind m) {
        Percept best = null;
        for (Percept p : m.seen().all())
            if ((p.doing("attack") || p.doing("hunt")) && p.distance() < 32 && (best == null || p.distance() < best.distance())) best = p;
        return best;
    }

    static Percept magicSource(Mind m) {
        Percept best = null;
        for (Percept p : m.seen().of(Percept.Kind.INTERESTING))
            if ("magic".equals(p.type()) && (best == null || p.distance() < best.distance())) best = p;
        return best;
    }

    // ================================================================== bosses and guardians
    static {
        // ---------------- boss: the boss's own Java keeps every attack and its timing. The mind only chooses whom to
        // fight, recognises challengers it has met before, and says when to reposition. The body decides how.
        register("boss", sp -> List.of(
                new Simple("focus", Tier.URGENT, m -> {
                    Percept p = mostDangerous(m);
                    return p == null ? 0 : 0.5 + 0.3 * Math.min(2, menace(m, p.id()));
                }, m -> go("focus", idOf(mostDangerous(m)), 1, "focus")).ticks(40),
                new Simple("challenge", Tier.URGENT, m -> {
                    Percept p = returningChallenger(m);
                    return p == null ? 0 : 0.95;
                }, m -> go(m.species.verb(Trait.TERRITORIALITY, "challenge"), idOf(returningChallenger(m)), 0, "challenge")).ticks(40)
                        .onResult((m, ok, now) -> { Percept p = returningChallenger(m); if (p != null) m.cooldown("challenge:" + p.id(), now, 24000); }),
                new Simple("reposition", Tier.REFLEX, m -> {
                    double hp = m.seen().fact("health", 1);
                    long close = m.seen().of(Percept.Kind.PLAYER).stream().filter(p -> p.distance() < 6).count();
                    return hp < 0.35 && close >= 3 ? 0.6 + (0.35 - hp) : 0;
                }, m -> go("reposition", idOf(m.seen().nearest(Percept.Kind.PLAYER, 6)), 1.2, "reposition")).ticks(40)));

        // ---------------- guardian: protects its lord; steps back from a fight it's losing, sooner against someone
        // who has beaten it before. Its weapons and attack timing are its own.
        register("guardian", sp -> List.of(
                new Simple("protect", Tier.URGENT, m -> {
                    if (m.owner() == null) return 0;
                    Percept lord = m.seen().find(m.owner());
                    Percept foe = m.seen().nearest(Percept.Kind.HOSTILE, 10);
                    if (lord == null || lord.distance() > 12 || foe == null) return 0;
                    return 0.6 + 0.4 * m.trait(Trait.PROTECTIVENESS) - 0.3 * m.feel(Emotion.FEAR);
                }, m -> go("attack", idOf(m.seen().nearest(Percept.Kind.HOSTILE, 10)), 1.1, "protect")).ticks(30),
                new Simple("retreat", Tier.REFLEX, m -> {
                    Percept foe = nearestFoe(m, 8);
                    if (foe == null) return 0;
                    double hp = m.seen().fact("health", 1);
                    var bond = foe.id() == null ? null : m.memory.relationships.get(foe.id());
                    double wary = bond == null ? 0 : bond.fear;                 // someone who has beaten it before
                    double line = 0.3 + 0.35 * wary;
                    return hp < line ? 0.5 + (line - hp) + 0.3 * m.trait(Trait.FEARFULNESS) : 0;
                }, m -> go("retreat", idOf(nearestFoe(m, 8)), 1.25, "retreat")).ticks(60)));
    }

    /** How dangerous someone has proven: what they did to it (fear) and how much of a rival they are. */
    static double menace(Mind m, UUID who) {
        var b = who == null ? null : m.memory.relationships.get(who);
        return b == null ? 0 : b.fear + b.rivalry;
    }

    static Percept mostDangerous(Mind m) {
        Percept best = null; double bestV = 0.3;
        for (Percept p : m.seen().all()) {
            if (p.kind() != Percept.Kind.PLAYER || p.distance() > 24) continue;
            double v = menace(m, p.id());
            if (v > bestV) { bestV = v; best = p; }
        }
        return best;
    }

    /** A player it remembers beating it, seen again and not yet challenged this encounter. */
    static Percept returningChallenger(Mind m) {
        for (Percept p : m.seen().of(Percept.Kind.PLAYER)) {
            if (p.distance() > 24 || !m.ready("challenge:" + p.id())) continue;
            for (var e : m.memory.episodes.all()) if (e.kind.equals("defeated_by") && p.id().equals(e.subject)) return p;
        }
        return null;
    }

    /** The nearest hostile, or a player it has learned to fear or resent. */
    static Percept nearestFoe(Mind m, double within) {
        Percept best = null;
        for (Percept p : m.seen().all()) {
            boolean foe = p.kind() == Percept.Kind.HOSTILE || p.kind() == Percept.Kind.BOSS
                    || (p.kind() == Percept.Kind.PLAYER && p.id() != null && !p.id().equals(m.owner()) && m.regard(p.id()) < -0.1);
            if (foe && p.distance() <= within && (best == null || p.distance() < best.distance())) best = p;
        }
        return best;
    }

    // ------------------------------------------------------------------ helpers shared by modules
    /** The nearest interesting thing it hasn't looked at yet. */
    static Percept fresh(Mind m, double within) {
        Percept best = null;
        for (Percept p : m.seen().of(Percept.Kind.INTERESTING)) {
            if (p.distance() > within || m.noticed(p.place())) continue;
            if (best == null || p.distance() < best.distance()) best = p;
        }
        return best;
    }

    static Percept target(Mind m) {
        Percept best = null; double bestS = 0;
        for (Percept p : m.seen().all()) {
            if (p.kind() != Percept.Kind.PREY && p.kind() != Percept.Kind.PLAYER) continue;
            if (p.id() != null && (p.id().equals(m.owner()) || m.regard(p.id()) > 0.4)) continue;
            double s = (p.kind() == Percept.Kind.PREY ? 1.0 : w(m, "stalk", "players", 0.8)) / (1 + p.distance());
            if (s > bestS) { bestS = s; best = p; }
        }
        return best;
    }

    static Percept likedPlayer(Mind m) {
        Percept best = null;
        for (Percept p : m.seen().of(Percept.Kind.PLAYER))
            if (p.distance() <= 6 && m.regard(p.id()) > 0.3 && (best == null || p.distance() < best.distance())) best = p;
        return best;
    }

    static double radius(Mind m) { return w(m, "territory", "radius", 12); }

    static Percept intruder(Mind m) {
        Percept best = null;
        for (Percept p : m.seen().all()) {
            if (p.kind() != Percept.Kind.PLAYER && p.kind() != Percept.Kind.CREATURE && p.kind() != Percept.Kind.HOSTILE) continue;
            if (p.distance() > radius(m) || (p.id() != null && (p.id().equals(m.owner()) || m.regard(p.id()) > 0.4))) continue;
            if (best == null || p.distance() < best.distance()) best = p;
        }
        return best;
    }

    static boolean warned(Mind m, Percept p) {
        for (var e : m.memory.episodes.all()) if (e.kind.equals("warned") && p.id() != null && p.id().equals(e.subject)) return true;
        return false;
    }

    static Percept friend(Mind m) {
        Percept best = null;
        for (Percept p : m.seen().of(Percept.Kind.KIN)) {
            var b = m.memory.relationships.get(p.id());
            if (b == null || b.familiarity < 0.2 || p.distance() > 6) continue;
            if (best == null || p.distance() < best.distance()) best = p;
        }
        return best;
    }
}
