import com.aof.buddies.mind.*;

import java.nio.file.*;
import java.util.*;

/**
 * Authoring tool for creature species files (no Minecraft needed).
 *
 *   check <file.json>...   validate species files the way the game does and print the Book of Creatures page each
 *                          one gives at every stage (glimpsed, studied, befriended), so an author sees the result
 *   sample <species dir>   JSON for the book mock-ups: Leafy befriended, Cave Dweller glimpsed, one tamed Leafy
 *
 * Run it through tools/creature_check.sh.
 */
public class CreatureBook {
    public static void main(String[] a) throws Exception {
        if (a.length == 0) { System.err.println("usage: check <file.json>... | sample <species dir>"); System.exit(2); }
        if (a[0].equals("sample")) { sample(Paths.get(a[1])); return; }
        if (a[0].equals("pages")) { pages(Paths.get(a[1])); return; }
        int bad = 0;
        for (int i = 1; i < a.length; i++) bad += check(Paths.get(a[i])) ? 0 : 1;
        System.out.println(bad == 0 ? "\nAll species files are fine." : "\n" + bad + " file(s) have errors: the game would refuse them.");
        System.exit(bad == 0 ? 0 : 1);
    }

    static String idFor(Path p) {
        // data/<ns>/aof_species/<name>.json -> <ns>:<name>; anything else -> custom:<name>
        String name = p.getFileName().toString().replaceFirst("\\.json$", "");
        Path parent = p.toAbsolutePath().getParent();
        if (parent != null && parent.getFileName().toString().equals("aof_species") && parent.getParent() != null)
            return parent.getParent().getFileName() + ":" + name;
        return "custom:" + name;
    }

    static boolean check(Path p) throws Exception {
        String id = idFor(p);
        System.out.println("== " + id + "  (" + p + ")");
        var reg = new SpeciesRegistry();
        int ok = reg.load(Map.of(id, Files.readString(p)));
        for (String l : reg.lastLog()) System.out.println("  " + l);
        if (ok == 0) return false;
        SpeciesProfile sp = reg.get(id).orElseThrow();
        for (var k : List.of(FieldGuideWriter.Knowledge.GLIMPSED, FieldGuideWriter.Knowledge.STUDIED, FieldGuideWriter.Knowledge.BEFRIENDED)) {
            var page = FieldGuideWriter.species(sp, k);
            System.out.println("\n  -- book page when " + k.name().toLowerCase() + ": " + page.title() + " (" + page.subtitle() + ")");
            for (String para : page.paragraphs()) System.out.println("     " + para);
            for (String[] f : page.facts()) System.out.println("     " + f[0] + ": " + f[1]);
        }
        System.out.println("\n  -- three wild ones, to show how much they differ:");
        for (long seed = 1; seed <= 3; seed++) {
            Mind m = Mind.create(sp, new UUID(77, seed));
            System.out.println("     " + FieldGuideWriter.individual(m, "No. " + seed, 0).paragraphs().get(0));
        }
        System.out.println();
        return true;
    }

    // ------------------------------------------------------------------ mock-up data
    /** Every species' page at every level, plus a tamed companion's page: JSON for tools/creature_book/layout_check.py. */
    static void pages(Path dir) throws Exception {
        var reg = new SpeciesRegistry();
        Map<String, String> src = new LinkedHashMap<>();
        try (var s = Files.list(dir)) {
            for (Path p : s.sorted().toList()) if (p.toString().endsWith(".json")) src.put(idFor(p), Files.readString(p));
        }
        reg.load(src);
        StringBuilder b = new StringBuilder("[");
        boolean first = true;
        for (String id : src.keySet()) {
            SpeciesProfile sp = reg.get(id).orElse(null);
            if (sp == null) continue;
            for (var k : new FieldGuideWriter.Knowledge[]{FieldGuideWriter.Knowledge.GLIMPSED, FieldGuideWriter.Knowledge.STUDIED, FieldGuideWriter.Knowledge.BEFRIENDED}) {
                b.append(first ? "\n" : ",\n").append("{\"id\": ").append(q(id)).append(", \"level\": ").append(q(k.name()))
                 .append(", \"page\": ").append(page(FieldGuideWriter.species(sp, k))).append("}");
                first = false;
            }
            Mind m = Mind.create(sp, new UUID(5, id.hashCode()));
            m.tick(0); m.event(Event.of(Event.Kind.TAMED, new UUID(1, 1)), 10);
            b.append(",\n{\"id\": ").append(q(id)).append(", \"level\": \"COMPANION\", \"page\": ").append(page(FieldGuideWriter.individual(m, "Bartholomew Thistlewood", 100))).append("}");
        }
        System.out.println(b.append("\n]"));
    }

    static void sample(Path dir) throws Exception {
        var reg = new SpeciesRegistry();
        Map<String, String> src = new LinkedHashMap<>();
        try (var s = Files.list(dir)) {
            for (Path p : s.sorted().toList()) if (p.toString().endsWith(".json")) src.put(idFor(p), Files.readString(p));
        }
        reg.load(src);
        SpeciesProfile leafy = reg.get("aof_buddies:leafy_traveler").orElseThrow();
        SpeciesProfile dweller = reg.get("aof_buddies:cave_dweller").orElseThrow();

        UUID owner = new UUID(1, 1);
        Map<Trait, Double> vals = new EnumMap<>(Trait.class);
        Personality base = Personality.generate(leafy, 4);
        for (Trait t : Trait.values()) vals.put(t, base.get(t));
        vals.put(Trait.FEARFULNESS, 0.86); vals.put(Trait.CONFIDENCE, 0.14); vals.put(Trait.PLAYFULNESS, 0.88);
        Mind fern = Mind.withPersonality(leafy, new UUID(9, 9), Personality.of(vals));
        fern.tick(0);
        fern.event(Event.of(Event.Kind.TAMED, owner), 100);
        for (int i = 0; i < 5; i++) fern.event(Event.of(Event.Kind.FED, owner, "minecraft:glow_berries"), 200 + i * 2400);
        fern.event(Event.of(Event.Kind.FED, owner, "minecraft:sweet_berries"), 9000);
        for (int i = 0; i < 3; i++) fern.event(Event.of(Event.Kind.TASK_DONE, null, i == 0 ? "sort" : i == 1 ? "fetch" : "stay"), 10000 + i * 300);
        for (int i = 0; i < 6; i++) fern.event(Event.of(Event.Kind.PETTED, owner), 12000 + i * 600);
        // an afternoon at home with its owner close by
        Perception home = Perception.builder().at(12345).fact("health", 1).fact("players_near", 1)
                .see(Percept.of(Percept.Kind.OWNER, owner, "player", 2.5)).build();
        for (long t = 14000; t <= 20000; t += 10) { if (fern.wantsPerception(t)) fern.perceive(home, t); fern.tick(t); }

        StringBuilder b = new StringBuilder("{\n");
        b.append("\"leafy\": ").append(page(FieldGuideWriter.species(leafy, FieldGuideWriter.Knowledge.BEFRIENDED))).append(",\n");
        b.append("\"dweller\": ").append(page(FieldGuideWriter.species(dweller, FieldGuideWriter.Knowledge.GLIMPSED))).append(",\n");
        b.append("\"fern\": ").append(page(FieldGuideWriter.individual(fern, "Fern", 20000))).append(",\n");
        b.append("\"fern_traits\": [");
        boolean first = true;
        for (Trait t : Trait.values()) {
            if (!leafy.traits.containsKey(t)) continue;
            double[] r = leafy.range(t);
            String[] w = FieldGuideWriter.words(t);
            b.append(first ? "\n" : ",\n").append(String.format(Locale.ROOT,
                    "  {\"trait\": %s, \"low\": %s, \"high\": %s, \"min\": %.3f, \"max\": %.3f, \"value\": %.3f}",
                    q(t.id), q(w[0]), q(w[1]), r[0], r[1], fern.trait(t)));
            first = false;
        }
        b.append("\n],\n\"species\": [");
        first = true;
        for (SpeciesProfile sp : reg.all()) {
            b.append(first ? "" : ", ").append("{\"id\": ").append(q(sp.id)).append(", \"name\": ").append(q(sp.name))
             .append(", \"family\": ").append(q(sp.family)).append("}");
            first = false;
        }
        b.append("]\n}");
        System.out.println(b);
    }

    static String page(FieldGuideWriter.Page p) {
        StringBuilder b = new StringBuilder("{\"title\": ").append(q(p.title())).append(", \"subtitle\": ").append(q(p.subtitle())).append(", \"paragraphs\": [");
        for (int i = 0; i < p.paragraphs().size(); i++) b.append(i > 0 ? ", " : "").append(q(p.paragraphs().get(i)));
        b.append("], \"facts\": [");
        for (int i = 0; i < p.facts().size(); i++) b.append(i > 0 ? ", " : "").append("[").append(q(p.facts().get(i)[0])).append(", ").append(q(p.facts().get(i)[1])).append("]");
        return b.append("]}").toString();
    }

    static String q(String s) {
        if (s == null) return "null";
        StringBuilder b = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            if (c == '"' || c == '\\') b.append('\\').append(c);
            else if (c == '\n') b.append("\\n");
            else if (c < 0x20) b.append(String.format("\\u%04x", (int) c));
            else b.append(c);
        }
        return b.append('"').toString();
    }
}
