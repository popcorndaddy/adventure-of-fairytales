package com.aof.buddies.mind;

import java.util.*;

/**
 * Writes the Book of Creatures pages. Species pages come from the species file; individual pages compare one
 * creature's own temperament with its kind, in plain sentences. What a page shows depends on how well the reader
 * knows the creature, so the book fills in as you meet, watch and befriend things.
 */
public final class FieldGuideWriter {
    private FieldGuideWriter() {}

    /** How well the reader knows a species. */
    public enum Knowledge { UNKNOWN, GLIMPSED, STUDIED, BEFRIENDED }

    public record Page(String title, String subtitle, List<String> paragraphs, List<String[]> facts) {}

    private static final Map<Trait, String[]> WORDS = new EnumMap<>(Trait.class);
    static {
        w(Trait.AGGRESSION, "gentle", "quick to fight");
        w(Trait.CURIOSITY, "incurious", "curious");
        w(Trait.SOCIABILITY, "solitary", "sociable");
        w(Trait.CONFIDENCE, "timid", "bold");
        w(Trait.FEARFULNESS, "steady", "skittish");
        w(Trait.PLAYFULNESS, "serious", "playful");
        w(Trait.INTELLIGENCE, "simple", "clever");
        w(Trait.TERRITORIALITY, "happy to share their ground", "territorial");
        w(Trait.PATIENCE, "restless", "patient");
        w(Trait.EAGERNESS, "unhurried", "eager to help");
        w(Trait.LOYALTY, "aloof", "loyal");
        w(Trait.INDEPENDENCE, "clingy", "independent");
        w(Trait.PROTECTIVENESS, "self-minded", "protective");
        w(Trait.TRAINABILITY, "set in its ways", "quick to learn");
        w(Trait.ADAPTABILITY, "particular", "adaptable");
        w(Trait.PASSIVITY, "lively", "placid");
    }
    private static void w(Trait t, String low, String high) { WORDS.put(t, new String[]{low, high}); }

    /** The book's words for the low and high ends of a trait ("steady", "skittish"), for trait scales on a page. */
    public static String[] words(Trait t) { return WORDS.get(t).clone(); }

    public static Page species(SpeciesProfile sp, Knowledge k) {
        if (k == Knowledge.UNKNOWN) return new Page("???", "Not yet seen", List.of("You haven't met this creature yet."), List.of());
        var g = sp.guide;
        List<String> paras = new ArrayList<>();
        paras.add(g.description());
        List<String[]> facts = new ArrayList<>();
        facts.add(new String[]{"Danger", cap(g.danger())});
        if (!g.role().isBlank()) facts.add(new String[]{"Role", g.role()});
        if (k.ordinal() >= Knowledge.STUDIED.ordinal()) {
            paras.add(temperament(sp));
            if (!g.activity().isBlank()) facts.add(new String[]{"Active", g.activity()});
            String found = foundIn(sp);
            if (found != null) facts.add(new String[]{"Found in", found});
            if (!"none".equals(sp.diet.type())) facts.add(new String[]{"Diet", cap(sp.diet.type())});
            facts.add(new String[]{"Lives", socialLine(sp)});
            if (!g.abilities().isEmpty()) facts.add(new String[]{"Abilities", String.join(", ", g.abilities())});
            if (!g.weaknesses().isEmpty()) facts.add(new String[]{"Weak to", String.join(", ", g.weaknesses())});
        } else {
            paras.add("Watch it a while longer to learn its habits.");
        }
        if (k == Knowledge.BEFRIENDED) {
            if (g.tame() != null) facts.add(new String[]{"Taming", g.tame()});
            if (g.bonding() != null) paras.add(g.bonding());
            if (!sp.diet.favorites().isEmpty()) facts.add(new String[]{"Favourite", String.join(", ", pretty(sp.diet.favorites()))});
            paras.addAll(g.facts());
        }
        return new Page(sp.name, k == Knowledge.GLIMPSED ? "Glimpsed" : cap(sp.family), paras, facts);
    }

    /** A paragraph on what this species is usually like, from its trait ranges. */
    public static String temperament(SpeciesProfile sp) {
        List<String> strong = new ArrayList<>();
        List<Map.Entry<Trait, double[]>> es = new ArrayList<>(sp.traits.entrySet());
        es.sort(Comparator.comparingDouble(e -> -Math.abs((e.getValue()[0] + e.getValue()[1]) / 2 - 0.5)));
        for (var e : es) {
            double mid = (e.getValue()[0] + e.getValue()[1]) / 2;
            if (Math.abs(mid - 0.5) < 0.15 || strong.size() >= 3) continue;
            strong.add(WORDS.get(e.getKey())[mid > 0.5 ? 1 : 0]);
        }
        if (strong.isEmpty()) return "Its temper varies a great deal from one to the next.";
        String spread = widest(sp);
        return "Most are " + list(strong) + "." + (spread == null ? "" : " How " + spread + " one is varies more than anything else about them.");
    }

    /** An individual's page: its own name, bond and how it differs from its kind. */
    public static Page individual(Mind m, String name, long now) {
        List<String> paras = new ArrayList<>();
        List<String> more = new ArrayList<>(), less = new ArrayList<>();
        for (Trait t : Trait.values()) {
            if (!m.species.traits.containsKey(t)) continue;
            double d = m.trait(t) - m.species.mid(t);
            double[] r = m.species.range(t);
            double half = Math.max(0.05, (r[1] - r[0]) / 2), mid = m.species.mid(t);
            // say it from the species' side: a gentle kind's odd one out is "less gentle", not "more quick to fight"
            if (d > half * 0.55) { if (mid < 0.35) less.add(WORDS.get(t)[0]); else more.add(WORDS.get(t)[1]); }
            else if (d < -half * 0.55) { if (mid > 0.65) less.add(WORDS.get(t)[1]); else more.add(WORDS.get(t)[0]); }
        }
        String kinds = plural(m.species.name);
        if (more.isEmpty() && less.isEmpty()) {
            // no strong difference: name the clearest small one, so no two pages read the same
            Trait best = null; double bestZ = 0.2;
            for (Trait t : Trait.values()) {
                if (!m.species.traits.containsKey(t)) continue;
                double[] r = m.species.range(t);
                double z = (m.trait(t) - m.species.mid(t)) / Math.max(0.05, (r[1] - r[0]) / 2);
                if (Math.abs(z) > Math.abs(bestZ)) { bestZ = z; best = t; }
            }
            paras.add(best == null ? name + " is much like any other " + m.species.name + "."
                    : name + " is much like any other " + m.species.name + ", if a little more " + WORDS.get(best)[bestZ > 0 ? 1 : 0] + ".");
        }
        else {
            StringBuilder b = new StringBuilder(name).append(" is ");
            if (!more.isEmpty()) b.append("more ").append(list(more.subList(0, Math.min(3, more.size())))).append(" than most ").append(kinds);
            else b.append("less ").append(list(less.subList(0, Math.min(3, less.size())))).append(" than most ").append(kinds);
            if (!more.isEmpty() && !less.isEmpty()) b.append(", and less ").append(list(less.subList(0, Math.min(3, less.size()))));
            paras.add(b.append(".").toString());
        }
        double drift = 0;
        for (Trait t : Trait.values()) drift += Math.abs(m.personality.get(t) - m.personality.birth(t));
        if (drift > 0.12) paras.add("It has changed since you met: what has happened to it is shaping its temper.");
        if (m.owner() != null) {
            double regard = m.regard(m.owner());
            paras.add(regard > 0.6 ? "It trusts you completely." : regard > 0.3 ? "It is fond of you." : regard > 0 ? "It is getting used to you." : "It is still wary of you.");
        }
        List<String[]> facts = new ArrayList<>();
        facts.add(new String[]{"Mood", mood(m.expression())});
        String fav = null; int favN = 2, skills = 0;              // a favourite needs at least three meals
        for (var p : m.memory.preferences.all()) {
            if (p.key().startsWith("skill:")) skills++;
            if (p.key().startsWith("food:")) {
                int n; try { n = Integer.parseInt(p.value()); } catch (NumberFormatException e) { n = 0; }
                if (n > favN) { favN = n; fav = p.key().substring(5); }
            }
        }
        if (fav != null) facts.add(new String[]{"Favourite food", cap(pretty(List.of(fav)).get(0))});
        if (skills > 0) facts.add(new String[]{"Has learned", skills + (skills == 1 ? " trick" : " tricks")});
        var notable = m.memory.episodes.notable(now, 1);
        if (!notable.isEmpty()) facts.add(new String[]{"Remembers", describe(notable.get(0).kind)});
        return new Page(name, m.species.name, paras, facts);
    }

    // ------------------------------------------------------------------ words
    static String widest(SpeciesProfile sp) {
        Trait best = null; double span = 0.35;
        for (var e : sp.traits.entrySet()) { double s = e.getValue()[1] - e.getValue()[0]; if (s > span) { span = s; best = e.getKey(); } }
        return best == null ? null : WORDS.get(best)[1];
    }

    /** Where to look for it, from its habitat: named biomes, plus "dark caves" for things that live deep and unlit. */
    static String foundIn(SpeciesProfile sp) {
        var h = sp.habitat;
        List<String> out = new ArrayList<>();
        if (h.yMax() <= 40 && h.lightMax() <= 4) out.add("dark caves");
        for (String b : pretty(h.biomes())) if (!b.equals("overworld") && !b.equals("nether") && !b.equals("end")) out.add(b);
        if (out.isEmpty()) return h.biomes().isEmpty() ? null : "Anywhere";
        return cap(String.join(", ", out));
    }

    static String socialLine(SpeciesProfile sp) {
        var s = sp.social;
        String size = s.groupMax() <= 1 ? "" : s.groupMin() == s.groupMax() ? " of " + s.groupMin() : " of " + s.groupMin() + " to " + s.groupMax();
        return switch (s.structure()) {
            case "solitary" -> "Alone";
            case "pair" -> "In pairs";
            default -> "In a " + s.structure() + size;
        };
    }

    static String mood(Emotion e) {
        return switch (e) {
            case CURIOSITY -> "Curious"; case EXCITEMENT -> "Excited"; case CONTENTMENT -> "Content"; case FEAR -> "Frightened";
            case FRUSTRATION -> "Frustrated"; case CONFIDENCE -> "Confident"; case AFFECTION -> "Affectionate";
            case ALERTNESS -> "Watchful"; case STRESS -> "Uneasy"; case PLAYFULNESS -> "Playful"; case PROTECTIVENESS -> "Protective";
            case LONELINESS -> "Lonely"; case SATISFACTION -> "Pleased with itself"; case ANTICIPATION -> "Expectant"; case ANGER -> "Angry";
        };
    }

    static String describe(String episodeKind) {
        return switch (episodeKind) {
            case "hurt" -> "Being hurt";
            case "fed", "treat" -> "A good meal";
            case "petted" -> "Being petted";
            case "tamed" -> "The day it was tamed";
            case "play" -> "Playing";
            case "startled" -> "A fright";
            case "task_done" -> "Work well done";
            default -> cap(episodeKind.replace('_', ' ').replace(':', ' '));
        };
    }

    static List<String> pretty(List<String> ids) {
        List<String> out = new ArrayList<>();
        for (String s : ids) {
            String p = s.startsWith("#") ? s.substring(1) : s;
            p = p.substring(p.indexOf(':') + 1);
            p = p.substring(p.lastIndexOf('/') + 1);
            if (s.startsWith("#") && p.startsWith("is_")) p = p.substring(3);   // biome tags: #minecraft:is_forest
            p = p.replace('_', ' ');
            out.add(p);
        }
        return out;
    }

    static String list(List<String> xs) {
        if (xs.size() == 1) return xs.get(0);
        return String.join(", ", xs.subList(0, xs.size() - 1)) + " and " + xs.get(xs.size() - 1);
    }

    static String plural(String n) {
        if (n.endsWith("s") || n.endsWith("x") || n.endsWith("ch") || n.endsWith("sh")) return n + "es";
        if (n.endsWith("y") && n.length() > 1 && "aeiou".indexOf(n.charAt(n.length() - 2)) < 0) return n.substring(0, n.length() - 1) + "ies";
        return n + "s";
    }

    static String cap(String s) { return s == null || s.isEmpty() ? "" : Character.toUpperCase(s.charAt(0)) + s.substring(1); }
}
