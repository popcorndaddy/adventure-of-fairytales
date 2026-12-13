package com.aof.buddies.mind.sort;

import com.aof.buddies.mind.Provenance;
import com.aof.buddies.mind.Tree;

import java.util.*;

/**
 * One player's sorting wishes, shared by every Leafy they own. Keys are "item:<id>" or "cat:<category>"; values
 * are a storage id. A rule only replaces another of the same or weaker source, so something Leafy noticed never
 * overrides what the player said.
 */
public final class SortRules {
    public static final int CAPACITY = 512;
    public record Rule(String key, String dest, Provenance source, double confidence, long time, int count) {}

    private final Map<String, Rule> rules = new LinkedHashMap<>();
    /** category|dest -> item ids the player corrected there; three different items make a category rule. */
    private final Map<String, Set<String>> corrections = new HashMap<>();
    public static final int CATEGORY_AFTER = 3;

    public Rule get(String key) { return rules.get(key); }
    public Rule item(String id) { return rules.get("item:" + id); }
    public Rule category(String c) { return rules.get("cat:" + c); }
    public Collection<Rule> all() { return Collections.unmodifiableCollection(rules.values()); }
    public int size() { return rules.size(); }

    public boolean set(String key, String dest, Provenance src, double confidence, long now) {
        Rule old = rules.get(key);
        if (old != null && !src.mayReplace(old.source)) return false;
        int count = old != null && old.dest.equals(dest) && old.source == src ? old.count + 1 : 1;
        double conf = old != null && old.dest.equals(dest) && old.source == src ? Math.min(1, Math.max(old.confidence, confidence) + 0.1) : confidence;
        rules.remove(key);
        rules.put(key, new Rule(key, dest, src, conf, now, count));
        if (rules.size() > CAPACITY) evict();
        return true;
    }

    /**
     * The rules that apply in one place, narrowest scope first (the room, then wider ones): for each key the narrowest
     * scope that has a rule wins, however firm a wider one is. A new store; the inputs are left as they are.
     */
    public static SortRules layered(List<SortRules> narrowestFirst) {
        SortRules out = new SortRules();
        for (SortRules r : narrowestFirst)
            for (Rule rule : r.rules.values()) out.rules.putIfAbsent(rule.key, rule);
        return out;
    }

    /** Copies one rule in as it is (moving a lesson between scopes); replaces any rule with the same key. */
    public void put(Rule rule) { rules.put(rule.key, rule); if (rules.size() > CAPACITY) evict(); }

    public boolean forget(String key) { return rules.remove(key) != null; }

    /** Forget everything: every rule and every correction being counted. Returns how many rules went. */
    public int clear() { int n = rules.size(); rules.clear(); corrections.clear(); return n; }

    /** Forget what was learned about one item (its own rule, and it in any correction count). */
    public int forgetItem(String itemId) {
        int n = forget("item:" + itemId) ? 1 : 0;
        for (var c : corrections.values()) c.remove(itemId);
        return n;
    }

    /** Forget every rule that points at a storage that is gone. */
    public int forgetDest(String dest) {
        int n = rules.size();
        rules.values().removeIf(r -> r.dest.equals(dest));
        corrections.keySet().removeIf(k -> k.endsWith("|" + dest));
        return n - rules.size();
    }

    /** How Leafy learns from what the player does with the items. */
    public enum Seen {
        /** The player put away an item Leafy didn't know where to put. */
        PLAYER_PUT_UNKNOWN,
        /** The player moved an item Leafy had put away somewhere else. */
        PLAYER_MOVED_LEAFYS,
        /** The player put an item away themselves, nothing to do with Leafy. */
        PLAYER_PUT
    }

    /** Learn from one observed move. Returns a short note of what was learned, or null. */
    public String learn(String itemId, String category, String dest, Seen how, long now) {
        Provenance src = switch (how) {
            case PLAYER_MOVED_LEAFYS -> Provenance.PLAYER_CORRECTION;
            case PLAYER_PUT_UNKNOWN -> Provenance.PLAYER_TRAINING;
            case PLAYER_PUT -> Provenance.OBSERVED;
        };
        boolean changed = set("item:" + itemId, dest, src, how == Seen.PLAYER_PUT ? 0.3 : 0.8, now);
        if (!changed) return null;
        String note = "learned " + itemId + " goes to " + dest;
        if (how != Seen.PLAYER_PUT && category != null && !"misc".equals(category)) {
            // corrections of the same category to the same place add up to a category rule
            for (var e : corrections.entrySet()) if (e.getKey().startsWith(category + "|") && !e.getKey().endsWith("|" + dest)) e.getValue().remove(itemId);
            Set<String> items = corrections.computeIfAbsent(category + "|" + dest, k -> new LinkedHashSet<>());
            items.add(itemId);
            if (items.size() >= CATEGORY_AFTER && set("cat:" + category, dest, Provenance.PLAYER_TRAINING, 0.7, now))
                note += "; " + category + " now goes there too";
        }
        return note;
    }

    private void evict() {
        Rule worst = null;
        for (Rule r : rules.values())
            if (worst == null || r.source.ordinal() > worst.source.ordinal()
                    || (r.source == worst.source && r.confidence * (1 + r.count) < worst.confidence * (1 + worst.count))) worst = r;
        if (worst != null) rules.remove(worst.key);
    }

    // ------------------------------------------------------------------ save
    public Tree save() {
        List<Tree> list = new ArrayList<>();
        for (Rule r : rules.values()) {
            if (r.source == Provenance.TEMPORARY) continue;
            list.add(new Tree().put("k", r.key).put("d", r.dest).put("s", r.source.name()).put("c", r.confidence).put("t", r.time).put("n", r.count));
        }
        List<Tree> cor = new ArrayList<>();
        for (var e : corrections.entrySet()) cor.add(new Tree().put("k", e.getKey()).put("items", String.join(",", e.getValue())));
        return new Tree().put("v", 1).putList("rules", list).putList("corrections", cor);
    }

    public static SortRules load(Tree t) {
        SortRules s = new SortRules();
        for (Tree r : t.list("rules")) {
            Provenance p = Provenance.byName(r.s("s", "OBSERVED"));
            s.rules.put(r.s("k", ""), new Rule(r.s("k", ""), r.s("d", ""), p, r.d("c", 0.5), r.l("t", 0), r.i("n", 1)));
        }
        for (Tree c : t.list("corrections")) {
            String items = c.s("items", "");
            if (!items.isEmpty()) s.corrections.put(c.s("k", ""), new LinkedHashSet<>(List.of(items.split(","))));
        }
        return s;
    }
}
