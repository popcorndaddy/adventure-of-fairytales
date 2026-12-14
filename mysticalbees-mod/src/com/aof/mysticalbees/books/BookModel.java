// Copied from books-lib/src/com/aof/books by tools/book_style/sync_lib.py: edit it there, not here.
package com.aof.mysticalbees.books;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * A Patchouli book read straight from its JSON files: book.json, categories, entries and templates. The files stay
 * Patchouli's own format, so Patchouli can still open the same book (the "classic book" setting) and nothing about
 * how the books are written changes. Only English (en_us) is read, as the books are only written in English.
 */
public final class BookModel {
    static final Logger LOG = LoggerFactory.getLogger("AOF Books");

    public record Category(String id, String name, String description, String icon, int sort) {}

    /** One entry. pages are Patchouli page objects; anchors map an anchor name to the index of its page. */
    public record Entry(String id, String name, String icon, String category, int sort, String advancement,
                        List<JsonObject> pages, Map<String, Integer> anchors) {}

    public final String id, namespace, name, landing;
    public final int linkColor;
    public final List<Category> categories = new ArrayList<>();
    public final Map<String, Entry> entries = new LinkedHashMap<>();
    public final Map<String, JsonObject> templates = new HashMap<>();

    private BookModel(String id, JsonObject book) {
        this.id = id;
        this.namespace = id.substring(0, id.indexOf(':'));
        this.name = str(book, "name", "Book");
        this.landing = str(book, "landing_text", "");
        this.linkColor = 0xFF000000 | parseColor(str(book, "link_color", "0000EE"), 0x0000EE);
    }

    /** Turns "bees/bumblezone" or "patchouli:bees/bumblezone" into a full id in this book's namespace. */
    public String full(String ref) {
        if (ref == null || ref.isEmpty()) return ref;
        return ref.indexOf(':') >= 0 ? ref : namespace + ":" + ref;
    }

    public List<Entry> entriesIn(String category) {
        List<Entry> out = new ArrayList<>();
        for (Entry e : entries.values()) if (e.category().equals(category)) out.add(e);
        out.sort(Comparator.comparingInt(Entry::sort).thenComparing(Entry::name));
        return out;
    }

    // ================================================================ loading

    /** A book whose files sit in a folder: the game folder's patchouli_books/<book> (the Adventure Book). */
    public static BookModel fromFolder(String id, Path root) throws IOException {
        JsonObject book = parse(Files.readString(root.resolve("book.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        BookModel m = new BookModel(id, book);
        Path lang = root.resolve("en_us");
        try (Stream<Path> files = Files.walk(lang)) {
            for (Path p : (Iterable<Path>) files::iterator) {
                if (!Files.isRegularFile(p) || !p.toString().endsWith(".json")) continue;
                String rel = lang.relativize(p).toString().replace('\\', '/');
                m.add(rel, Files.readString(p, StandardCharsets.UTF_8));
            }
        }
        m.finish();
        return m;
    }

    /**
     * A book shipped inside a mod: book.json from the mod's own jar (it sits under data/, which the client can't
     * read through resources) and the pages from assets/<ns>/patchouli_books/<book>/en_us (so a resource pack can
     * still change them, as with Patchouli).
     */
    public static BookModel fromResources(String id, ResourceManager rm, InputStream bookJson) throws IOException {
        String ns = id.substring(0, id.indexOf(':')), book = id.substring(id.indexOf(':') + 1);
        JsonObject b;
        try (InputStream in = bookJson) {
            b = parse(new String(in.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
        }
        BookModel m = new BookModel(id, b);
        String base = "patchouli_books/" + book + "/en_us/";
        Map<ResourceLocation, Resource> found = rm.listResources("patchouli_books/" + book + "/en_us", rl -> rl.getPath().endsWith(".json"));
        for (Map.Entry<ResourceLocation, Resource> f : found.entrySet()) {
            if (!f.getKey().getNamespace().equals(ns)) continue;
            String rel = f.getKey().getPath().substring(base.length());
            try (Reader r = f.getValue().openAsReader()) {
                StringBuilder sb = new StringBuilder();
                char[] buf = new char[4096];
                for (int n; (n = r.read(buf)) > 0; ) sb.append(buf, 0, n);
                m.add(rel, sb.toString());
            }
        }
        m.finish();
        return m;
    }

    private final List<String> broken = new ArrayList<>();

    private void add(String rel, String text) {
        JsonObject o;
        try {
            JsonElement el = parse(text);
            if (!el.isJsonObject()) return;
            o = el.getAsJsonObject();
        } catch (RuntimeException e) {
            broken.add(rel);
            return;
        }
        int slash = rel.indexOf('/');
        if (slash < 0) return;
        String kind = rel.substring(0, slash), path = rel.substring(slash + 1, rel.length() - ".json".length());
        String full = namespace + ":" + path;
        switch (kind) {
            case "categories" -> categories.add(new Category(full, str(o, "name", path), str(o, "description", ""),
                    str(o, "icon", "minecraft:book"), o.has("sortnum") ? o.get("sortnum").getAsInt() : 0));
            case "entries" -> {
                List<JsonObject> pages = new ArrayList<>();
                Map<String, Integer> anchors = new HashMap<>();
                if (o.has("pages")) for (JsonElement p : o.getAsJsonArray("pages")) {
                    if (!p.isJsonObject()) continue;
                    JsonObject po = p.getAsJsonObject();
                    if (po.has("anchor")) anchors.put(po.get("anchor").getAsString(), pages.size());
                    pages.add(po);
                }
                entries.put(full, new Entry(full, str(o, "name", path), str(o, "icon", "minecraft:book"),
                        full(str(o, "category", "")), o.has("sortnum") ? o.get("sortnum").getAsInt() : 0,
                        o.has("advancement") ? o.get("advancement").getAsString() : null, pages, anchors));
            }
            case "templates" -> templates.put(full, o);
            default -> { }
        }
    }

    private void finish() {
        categories.sort(Comparator.comparingInt(Category::sort).thenComparing(Category::name));
        if (!broken.isEmpty()) LOG.warn("{}: skipped files that aren't valid JSON: {}", id, broken);
    }

    // ================================================================ small helpers

    static JsonElement parse(String text) {
        JsonReader r = new JsonReader(new StringReader(text));
        r.setLenient(true);                                  // the books carry // comments in a few places
        return JsonParser.parseReader(r);
    }

    static String str(JsonObject o, String key, String fallback) {
        return o != null && o.has(key) && o.get(key).isJsonPrimitive() ? o.get(key).getAsString() : fallback;
    }

    static int parseColor(String hex, int fallback) {
        try {
            String h = hex.startsWith("#") ? hex.substring(1) : hex;
            if (h.length() == 3) h = "" + h.charAt(0) + h.charAt(0) + h.charAt(1) + h.charAt(1) + h.charAt(2) + h.charAt(2);
            return Integer.parseInt(h, 16) & 0xFFFFFF;
        } catch (RuntimeException e) {
            return fallback;
        }
    }
}
