package com.aof.buddies.mind;

import java.util.*;

/**
 * Everything a species is, read from {@code data/<ns>/aof_species/<name>.json}: temperament ranges, how it reads its
 * own traits, instincts, feelings, needs, habitat, diet, social life, the modules that give it behaviours, the
 * capabilities its body has, and its field-guide entry. Immutable once built.
 */
public final class SpeciesProfile {
    public final String id, entity, family, name;
    public final Map<Trait, double[]> traits;            // [min, max]
    public final Map<Trait, String> interpret;           // trait -> species verb ("peek", "stalk", "circle")
    public final Set<Instinct> instincts;
    public final Set<Emotion> emotions;
    public final Map<Need, Double> needs;                // rise per minute (1200 ticks), 0..1
    public final Habitat habitat;
    public final Diet diet;
    public final Social social;
    public final List<String> modules;
    public final Set<String> capabilities;
    public final Map<String, Map<String, Double>> weights; // behaviour -> input -> weight (overrides)
    public final Guide guide;

    public record Habitat(List<String> biomes, String time, int lightMin, int lightMax, int yMin, int yMax,
                          List<String> terrain, String rest, String nest, List<String> discomfort, List<String> enrichment) {}
    public record Diet(String type, List<String> primary, List<String> secondary, List<String> treats,
                       List<String> favorites, List<String> harmful, List<String> taming) {}
    public record Social(String structure, int groupMin, int groupMax, boolean hierarchy, Set<String> shares) {}
    public record Guide(String description, String danger, String role, String activity, String tame, String bonding,
                        List<String> abilities, List<String> strengths, List<String> weaknesses, List<String> facts) {}

    private SpeciesProfile(Builder b) {
        id = b.id; entity = b.entity; family = b.family; name = b.name;
        traits = Collections.unmodifiableMap(new EnumMap<>(b.traits));
        interpret = Collections.unmodifiableMap(new EnumMap<>(b.interpret));
        instincts = Collections.unmodifiableSet(b.instincts.isEmpty() ? EnumSet.noneOf(Instinct.class) : EnumSet.copyOf(b.instincts));
        emotions = Collections.unmodifiableSet(b.emotions.isEmpty() ? EnumSet.noneOf(Emotion.class) : EnumSet.copyOf(b.emotions));
        needs = Collections.unmodifiableMap(new EnumMap<>(b.needs));
        habitat = b.habitat; diet = b.diet; social = b.social; guide = b.guide;
        modules = List.copyOf(b.modules);
        capabilities = Set.copyOf(b.capabilities);
        weights = Collections.unmodifiableMap(b.weights);
    }

    /** The middle of a trait's range (0.5 when the species doesn't name it). */
    public double mid(Trait t) { double[] r = traits.get(t); return r == null ? 0.5 : (r[0] + r[1]) / 2; }
    public double[] range(Trait t) { return traits.getOrDefault(t, new double[]{0.3, 0.7}); }
    public boolean has(Instinct i) { return instincts.contains(i); }
    public boolean feels(Emotion e) { return emotions.contains(e); }
    public boolean can(String capability) { return capabilities.contains(capability); }
    /** How this species expresses a trait; {@code def} when it doesn't say. */
    public String verb(Trait t, String def) { return interpret.getOrDefault(t, def); }
    public double weight(String behaviour, String input, double def) {
        Map<String, Double> w = weights.get(behaviour);
        return w == null ? def : w.getOrDefault(input, def);
    }

    // ------------------------------------------------------------------ reading
    /** Builds a profile from parsed JSON. Problems are added to {@code problems}; a usable profile is still returned. */
    @SuppressWarnings("unchecked")
    public static SpeciesProfile fromJson(String id, Map<String, Object> j, List<String> problems) {
        Builder b = new Builder(id);
        b.entity = str(j, "entity", id);
        b.family = str(j, "family", "unknown");
        b.name = str(j, "name", id.substring(id.indexOf(':') + 1));
        for (var e : map(j, "traits").entrySet()) {
            Trait t = Trait.byId(e.getKey());
            if (t == null) { problems.add(id + ": unknown trait \"" + e.getKey() + "\""); continue; }
            if (!(e.getValue() instanceof List<?> l) || l.size() != 2 || !(l.get(0) instanceof Number) || !(l.get(1) instanceof Number)) {
                problems.add(id + ": trait " + t.id + " must be [min, max]"); continue;
            }
            double lo = ((Number) l.get(0)).doubleValue(), hi = ((Number) l.get(1)).doubleValue();
            if (lo < 0 || hi > 1 || lo > hi) problems.add(id + ": trait " + t.id + " range must be inside 0..1 with min <= max");
            b.traits.put(t, new double[]{clamp(lo), clamp(Math.max(lo, hi))});
        }
        for (var e : map(j, "interpret").entrySet()) {
            Trait t = Trait.byId(e.getKey());
            if (t == null) problems.add(id + ": interpret names unknown trait \"" + e.getKey() + "\"");
            else b.interpret.put(t, String.valueOf(e.getValue()));
        }
        for (String s : strs(j, "instincts")) {
            Instinct i = Instinct.byId(s);
            if (i == null) problems.add(id + ": unknown instinct \"" + s + "\""); else b.instincts.add(i);
        }
        for (String s : strs(j, "emotions")) {
            Emotion e = Emotion.byId(s);
            if (e == null) problems.add(id + ": unknown emotion \"" + s + "\""); else b.emotions.add(e);
        }
        for (var e : map(j, "needs").entrySet()) {
            Need n = Need.byId(e.getKey());
            if (n == null) { problems.add(id + ": unknown need \"" + e.getKey() + "\""); continue; }
            b.needs.put(n, e.getValue() instanceof Number x ? x.doubleValue() : 0.0);
        }
        Map<String, Object> h = map(j, "habitat");
        List<?> light = h.get("light") instanceof List<?> l ? l : List.of(0.0, 15.0);
        List<?> ys = h.get("elevation") instanceof List<?> l ? l : List.of(-64.0, 320.0);
        b.habitat = new Habitat(strs(h, "biomes"), str(h, "time", "any"), num(light, 0, 0), num(light, 1, 15), num(ys, 0, -64), num(ys, 1, 320),
                strs(h, "terrain"), str(h, "rest", null), str(h, "nest", null), strs(h, "discomfort"), strs(h, "enrichment"));
        Map<String, Object> d = map(j, "diet");
        b.diet = new Diet(str(d, "type", "none"), strs(d, "primary"), strs(d, "secondary"), strs(d, "treats"), strs(d, "favorites"),
                strs(d, "harmful"), strs(d, "taming"));
        Map<String, Object> s = map(j, "social");
        List<?> g = s.get("group") instanceof List<?> l ? l : List.of(1.0, 1.0);
        b.social = new Social(str(s, "structure", "solitary"), num(g, 0, 1), num(g, 1, 1), Boolean.TRUE.equals(s.get("hierarchy")), Set.copyOf(strs(s, "shares")));
        b.modules.addAll(strs(j, "modules"));
        b.capabilities.addAll(strs(j, "capabilities"));
        for (var e : map(j, "weights").entrySet()) {
            Map<String, Double> w = new LinkedHashMap<>();
            if (e.getValue() instanceof Map<?, ?> m)
                for (var x : m.entrySet()) if (x.getValue() instanceof Number n) w.put(String.valueOf(x.getKey()), n.doubleValue());
            b.weights.put(e.getKey(), w);
        }
        Map<String, Object> gd = map(j, "guide");
        b.guide = new Guide(str(gd, "description", ""), str(gd, "danger", "unknown"), str(gd, "role", ""), str(gd, "activity", ""),
                str(gd, "tame", null), str(gd, "bonding", null), strs(gd, "abilities"), strs(gd, "strengths"), strs(gd, "weaknesses"), strs(gd, "facts"));
        return new SpeciesProfile(b);
    }

    /** A builder for tests and for species defined in Java. */
    public static final class Builder {
        final String id;
        String entity, family = "unknown", name;
        final Map<Trait, double[]> traits = new EnumMap<>(Trait.class);
        final Map<Trait, String> interpret = new EnumMap<>(Trait.class);
        final Set<Instinct> instincts = new HashSet<>();
        final Set<Emotion> emotions = new HashSet<>();
        final Map<Need, Double> needs = new EnumMap<>(Need.class);
        Habitat habitat = new Habitat(List.of(), "any", 0, 15, -64, 320, List.of(), null, null, List.of(), List.of());
        Diet diet = new Diet("none", List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
        Social social = new Social("solitary", 1, 1, false, Set.of());
        Guide guide = new Guide("", "unknown", "", "", null, null, List.of(), List.of(), List.of(), List.of());
        final List<String> modules = new ArrayList<>();
        final Set<String> capabilities = new HashSet<>();
        final Map<String, Map<String, Double>> weights = new HashMap<>();
        public Builder(String id) { this.id = id; this.entity = id; this.name = id; }
        public Builder trait(Trait t, double lo, double hi) { traits.put(t, new double[]{lo, hi}); return this; }
        public Builder verb(Trait t, String v) { interpret.put(t, v); return this; }
        public Builder instincts(Instinct... i) { instincts.addAll(List.of(i)); return this; }
        public Builder emotions(Emotion... e) { emotions.addAll(List.of(e)); return this; }
        public Builder need(Need n, double perMinute) { needs.put(n, perMinute); return this; }
        public Builder modules(String... m) { modules.addAll(List.of(m)); return this; }
        public Builder can(String... c) { capabilities.addAll(List.of(c)); return this; }
        public Builder social(String structure, int min, int max, String... shares) { social = new Social(structure, min, max, false, Set.of(shares)); return this; }
        public SpeciesProfile build() { return new SpeciesProfile(this); }
    }

    // ------------------------------------------------------------------ helpers
    static double clamp(double v) { return v < 0 ? 0 : v > 1 ? 1 : v; }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> map(Map<String, Object> j, String k) {
        return j.get(k) instanceof Map<?, ?> m ? (Map<String, Object>) m : Map.of();
    }

    private static String str(Map<String, Object> j, String k, String def) { return j.get(k) instanceof String s && !s.isBlank() ? s : def; }   // blank = not given

    private static List<String> strs(Map<String, Object> j, String k) {
        if (!(j.get(k) instanceof List<?> l)) return List.of();
        List<String> out = new ArrayList<>();
        for (Object o : l) if (o != null) out.add(String.valueOf(o));
        return List.copyOf(out);
    }

    private static int num(List<?> l, int i, int def) { return l.size() > i && l.get(i) instanceof Number n ? n.intValue() : def; }
}
