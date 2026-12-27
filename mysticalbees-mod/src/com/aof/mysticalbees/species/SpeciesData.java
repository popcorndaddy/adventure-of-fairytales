package com.aof.mysticalbees.species;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * One species of our bees, read from data/<ns>/mb_species/<name>.json. No Minecraft classes here, so the format is
 * tested in plain Java (tools/bench/javatest/run_species.sh).
 *
 * <pre>
 * { "climate": "mild",                 // cold, mild, hot or any
 *   "flower": "minecraft:flowers",     // a block tag: the bee's home flowers
 *   "primary_color": "#f2d677", "secondary_color": "#7c5d9e",
 *   "genes": { "productivity": 0 },    // optional starting values for Productive Bees' genes
 *   "tends_crops": true, "tend_radius": 6,
 *   "job": "tend_crops",               // optional: the bee's job in the world (see JOBS)
 *   "flower_blocks": ["minecraft:ice"], // optional: existing blocks that also count as its flower
 *   "comb": "mysticalbees:meadow_comb" } // optional: the comb its hive makes
 * </pre>
 */
public record SpeciesData(String id, Climate climate, String flowerTag, int primaryColor, int secondaryColor,
                          Map<String, Integer> startingGenes, boolean tendsCrops, int tendRadius,
                          String job, List<String> flowerBlocks, String comb) {

    /** The jobs a species can have; each is a small goal or handler in species/jobs. "none" means no job. */
    public static final Set<String> JOBS = Set.of("none", "tend_crops", "spread_bloom", "ripen_vines", "powder_snow", "melt_snow", "ember_guard", "ripen_wart", "quiet_sculk",
            "storm_hive", "storm_guard", "frost_guard", "moon_calm", "relics", "thorn_guard", "soul_guard");

    /** ANY: never uneasy anywhere (the undead Grave Bee; owner, 22 Dec: "Never uneasy"). */
    public enum Climate { COLD, MILD, HOT, ANY }

    /** Productive Bees' five genes (its BeeAttributes). */
    public static final Set<String> GENES = Set.of("productivity", "endurance", "temper", "behavior", "weather_tolerance");
    /** The highest value Productive Bees gives each gene (its BeeAttributes key maps); the lowest is 0. */
    public static final Map<String, Integer> GENE_MAX = Map.of("productivity", 3, "endurance", 3, "temper", 3, "behavior", 2, "weather_tolerance", 2);
    /** The furthest a hive's crop list reaches, so a rescan never cuts a species' radius short. */
    public static final int MAX_TEND_RADIUS = 32;

    /** Reads one species file. Throws IllegalArgumentException naming the field that is wrong. */
    public static SpeciesData parse(String id, String json) {
        Object root = new Reader(json).value();
        if (!(root instanceof Map<?, ?> m)) throw new IllegalArgumentException(id + ": the file must be one JSON object");
        String climate = str(m, "climate", id, null);
        Climate c;
        try { c = Climate.valueOf(climate.toUpperCase(java.util.Locale.ROOT)); }
        catch (IllegalArgumentException e) { throw new IllegalArgumentException(id + ": climate must be cold, mild, hot or any, not " + climate); }
        String flower = str(m, "flower", id, null);
        if (!flower.matches("[a-z0-9_.-]+:[a-z0-9_./-]+"))
            throw new IllegalArgumentException(id + ": flower must be a block tag id like minecraft:flowers (no #), not " + flower);
        Map<String, Integer> genes = new LinkedHashMap<>();
        Object g = m.get("genes");
        if (g != null) {
            if (!(g instanceof Map<?, ?> gm)) throw new IllegalArgumentException(id + ": genes must be an object");
            for (Map.Entry<?, ?> e : gm.entrySet()) {
                String name = String.valueOf(e.getKey());
                if (!GENES.contains(name)) throw new IllegalArgumentException(id + ": unknown gene " + name + " (use " + GENES + ")");
                if (!(e.getValue() instanceof Number n)) throw new IllegalArgumentException(id + ": gene " + name + " must be a number");
                if (n.intValue() < 0 || n.intValue() > GENE_MAX.get(name))
                    throw new IllegalArgumentException(id + ": gene " + name + " must be 0 to " + GENE_MAX.get(name) + ", not " + n.intValue());
                genes.put(name, n.intValue());
            }
        }
        if (m.containsKey("job") && !(m.get("job") instanceof String))
            throw new IllegalArgumentException(id + ": job must be a name like \"tend_crops\", not " + m.get("job"));
        String job = m.get("job") instanceof String j ? j : (Boolean.TRUE.equals(m.get("tends_crops")) ? "tend_crops" : "none");
        if (!JOBS.contains(job)) throw new IllegalArgumentException(id + ": unknown job " + job + " (use " + JOBS + ")");
        List<String> blocks = new ArrayList<>();
        if (m.get("flower_blocks") != null) {
            if (!(m.get("flower_blocks") instanceof List<?> l)) throw new IllegalArgumentException(id + ": flower_blocks must be a list");
            for (Object o : l) {
                if (!(o instanceof String b) || !b.matches("[a-z0-9_.-]+:[a-z0-9_./-]+"))
                    throw new IllegalArgumentException(id + ": flower_blocks entries must be block ids like minecraft:ice, not " + o);
                blocks.add(b);
            }
        }
        String comb = m.get("comb") instanceof String cb ? cb : "";
        boolean tends = job.equals("tend_crops");
        int radius = m.get("tend_radius") instanceof Number n ? n.intValue() : (tends ? 6 : 0);
        if (radius < 0 || radius > MAX_TEND_RADIUS)
            throw new IllegalArgumentException(id + ": tend_radius must be 0 to " + MAX_TEND_RADIUS + ", not " + radius);
        return new SpeciesData(id, c, flower, color(m, "primary_color", id), color(m, "secondary_color", id),
                Map.copyOf(genes), tends, radius, job, List.copyOf(blocks), comb);
    }

    private static String str(Map<?, ?> m, String key, String id, String fallback) {
        Object v = m.get(key);
        if (v instanceof String s && !s.isEmpty()) return s;
        if (fallback != null) return fallback;
        throw new IllegalArgumentException(id + ": " + key + " is missing");
    }

    private static int color(Map<?, ?> m, String key, String id) {
        Object v = m.get(key);
        if (v == null) return 0xFFFFFF;
        if (v instanceof String s && s.matches("#[0-9a-fA-F]{6}")) return Integer.parseInt(s.substring(1), 16);
        throw new IllegalArgumentException(id + ": " + key + " must look like #rrggbb");
    }

    /** A small JSON reader: objects, arrays, strings, numbers, true, false, null. */
    private static final class Reader {
        private final String s; private int i;
        Reader(String s) { this.s = s; }
        Object value() {
            skip();
            if (i >= s.length()) throw bad("unexpected end");
            char c = s.charAt(i);
            if (c == '{') return object();
            if (c == '[') return array();
            if (c == '"') return string();
            if (s.startsWith("true", i)) { i += 4; return Boolean.TRUE; }
            if (s.startsWith("false", i)) { i += 5; return Boolean.FALSE; }
            if (s.startsWith("null", i)) { i += 4; return null; }
            return number();
        }
        private Map<String, Object> object() {
            Map<String, Object> m = new LinkedHashMap<>(); i++; skip();
            if (peek() == '}') { i++; return m; }
            while (true) {
                skip(); String k = string(); skip(); expect(':'); m.put(k, value()); skip();
                if (peek() == ',') { i++; continue; }
                expect('}'); return m;
            }
        }
        private List<Object> array() {
            List<Object> l = new ArrayList<>(); i++; skip();
            if (peek() == ']') { i++; return l; }
            while (true) {
                l.add(value()); skip();
                if (peek() == ',') { i++; continue; }
                expect(']'); return l;
            }
        }
        private String string() {
            expect('"'); StringBuilder b = new StringBuilder();
            while (i < s.length() && s.charAt(i) != '"') {
                char c = s.charAt(i++);
                if (c == '\\' && i < s.length()) {
                    char e = s.charAt(i++);
                    switch (e) {
                        case 'n' -> b.append('\n'); case 't' -> b.append('\t');
                        case 'u' -> { b.append((char) Integer.parseInt(s.substring(i, i + 4), 16)); i += 4; }
                        default -> b.append(e);
                    }
                } else b.append(c);
            }
            expect('"'); return b.toString();
        }
        private Number number() {
            int st = i;
            while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) i++;
            if (st == i) throw bad("unexpected character");
            String t = s.substring(st, i);
            return t.contains(".") || t.contains("e") || t.contains("E") ? (Number) Double.parseDouble(t) : (Number) Long.parseLong(t);
        }
        private void skip() { while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++; }
        private char peek() { return i < s.length() ? s.charAt(i) : '\0'; }
        private void expect(char c) { if (peek() != c) throw bad("expected " + c); i++; }
        private IllegalArgumentException bad(String why) { return new IllegalArgumentException("bad JSON at " + i + ": " + why); }
    }
}
