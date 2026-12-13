package com.aof.buddies.mind.sort;

import com.aof.buddies.mind.Provenance;

import java.util.*;

/**
 * Where one item should go. The player's wishes always come first, in this order:
 * <ol>
 *   <li>a rule the player set for this exact item;</li>
 *   <li>a correction (the player moved this item from where Leafy put it);</li>
 *   <li>a rule the player set for the item's category;</li>
 *   <li>something Leafy learned well (the player put an unknown item away, or corrected three items of one kind);</li>
 *   <li>the species' own habit (from the species file);</li>
 *   <li>the item's category: a chest labelled for it, then a chest already themed for it;</li>
 *   <li>the fallback: a related category, then the family.</li>
 * </ol>
 * If the chosen chest is full, the item overflows only to a chest that fits it just as well or nearly: another chest
 * with the same label or theme, then a neighbouring chest with no conflicting purpose, then its family. Never into a
 * chest for something else. If nothing fits, Leafy keeps it and says so.
 */
public final class DestinationResolver {

    public enum Step { ITEM_RULE, CORRECTION, CATEGORY_RULE, LEARNED, SPECIES, LABEL, THEME, RELATED, FAMILY, RESEMBLES, ALREADY_HOME, HOLD }

    /** A chest label for things of one shape (the ledger): "#" + an item tag, e.g. "#minecraft:logs". */
    public static final String SHAPE = "#";


    public record Decision(String dest, Step step, String why, boolean overflow) {
        public boolean move() { return dest != null && step != Step.ALREADY_HOME; }
    }

    public static final double NEIGHBOUR = 4.5;           // blocks: a chest this close to the full one counts as "beside it"
    public static final double STRONG = 0.6;              // confidence a learned home needs to win over the category

    private final SemanticClassifier classifier;
    private final Map<String, String> speciesHabits;       // category -> category the species prefers to put it with

    public DestinationResolver(SemanticClassifier classifier, Map<String, String> speciesHabits) {
        this.classifier = classifier;
        this.speciesHabits = Map.copyOf(speciesHabits);
    }

    public SemanticClassifier classifier() { return classifier; }

    /**
     * @param from    the storage the item is in now (null if Leafy is carrying it); an item already where it belongs stays
     * @param rules   the owner's rules (may be empty, never null)
     * @param storage every storage Leafy knows nearby
     */
    public Decision resolve(ItemFacts item, String from, SortRules rules, List<Storage> storage) {
        return resolve(item, from, rules, storage, id -> null);
    }

    /** {@code facts}: what the items held in chests are (by id; null if unknown), for "what does it most resemble". */
    public Decision resolve(ItemFacts item, String from, SortRules rules, List<Storage> storage, java.util.function.Function<String, ItemFacts> facts) {
        this.facts = facts; this.item = item;
        Map<String, Storage> byId = new HashMap<>();
        for (Storage s : storage) byId.put(s.id(), s);
        String cat = classifier.classify(item).category();

        // 1-4: the player's wishes and strong learning, in order
        SortRules.Rule itemRule = rules.item(item.id());
        SortRules.Rule catRule = rules.category(cat);
        List<Candidate> wishes = new ArrayList<>();
        if (itemRule != null && itemRule.source() == Provenance.PLAYER_RULE) wishes.add(new Candidate(itemRule.dest(), Step.ITEM_RULE, "you asked for " + item.id() + " to go here"));
        if (itemRule != null && itemRule.source() == Provenance.PLAYER_CORRECTION) wishes.add(new Candidate(itemRule.dest(), Step.CORRECTION, "you moved " + item.id() + " here before"));
        if (catRule != null && catRule.source() == Provenance.PLAYER_RULE) wishes.add(new Candidate(catRule.dest(), Step.CATEGORY_RULE, "you asked for " + cat + " to go here"));
        if (itemRule != null && itemRule.source() == Provenance.PLAYER_TRAINING) wishes.add(new Candidate(itemRule.dest(), Step.LEARNED, "you put " + item.id() + " here"));
        if (catRule != null && catRule.source() == Provenance.PLAYER_TRAINING) wishes.add(new Candidate(catRule.dest(), Step.LEARNED, "you keep putting " + cat + " here"));
        if (itemRule != null && !itemRule.source().isPlayer() && itemRule.confidence() >= STRONG) wishes.add(new Candidate(itemRule.dest(), Step.LEARNED, "it usually lives here"));

        for (Candidate c : wishes) {
            Storage s = byId.get(c.dest);
            if (s == null) continue;                                   // that chest isn't here (or is gone): next wish
            if (c.dest.equals(from)) return new Decision(from, Step.ALREADY_HOME, "already where " + c.why.replaceFirst("^you ", "you "), false);
            if (s.room()) return new Decision(s.id(), c.step, c.why, false);
            Decision o = overflow(s, cat, item, from, storage);
            if (o != null) return o;
            return hold(from, "its place is full and nothing beside it fits");
        }

        // 5: the species' habit (e.g. a cook keeps farming goods with the food)
        String habit = speciesHabits.get(cat);
        if (habit != null) {
            Decision d = byCategory(habit, item, from, storage, Step.SPECIES, "it likes " + cat + " kept with the " + habit);
            if (d != null) return d;
        }
        // 5b: a chest set for things of this shape (all logs, all ingots): more particular than the category
        Decision shaped = byShape(item, from, storage);
        if (shaped != null) return shaped;
        // 6: the item's own category
        Decision d = byCategory(cat, item, from, storage, null, null);
        if (d != null) return d;
        // 7: no chest for its kind: what it most resembles, the way a player would (owner, 13 Dec)
        d = resembles(item, cat, from, storage, facts);
        if (d != null) return d;
        // 8: the coarser fallbacks: a related category, then the family
        String near = Categories.near(cat);
        if (near != null) {
            d = byCategory(near, item, from, storage, Step.RELATED, "no " + cat + " chest, so with the " + near);
            if (d != null) return d;
        }
        d = family(cat, item, from, storage, null);
        if (d != null) return d;
        return hold(from, "no chest here is for " + cat);
    }

    /** A chest whose label is one of the item's tags: the one already holding it, else the stable first. */
    private Decision byShape(ItemFacts item, String from, List<Storage> storage) {
        Storage fromS = find(storage, from);
        if (fromS != null && fromS.label() != null && fromS.label().startsWith(SHAPE) && item.tagged(fromS.label().substring(1)))
            return new Decision(from, Step.ALREADY_HOME, "already in the chest for " + fromS.label().substring(1), false);
        Storage best = null;
        for (Storage s : storage) {
            if (s.label() == null || !s.label().startsWith(SHAPE) || !item.tagged(s.label().substring(1)) || !s.room()) continue;
            if (best == null || (s.holds().contains(item.id()) && !best.holds().contains(item.id()))
                    || (s.holds().contains(item.id()) == best.holds().contains(item.id()) && s.id().compareTo(best.id()) < 0)) best = s;
        }
        return best == null ? null : new Decision(best.id(), Step.LABEL, "the chest for " + best.label().substring(1), false);
    }

    private record Candidate(String dest, Step step, String why) {}

    /** Label first (a chest the player marked), then theme (what a chest already holds). Prefers the one holding the same item. */
    private Decision byCategory(String cat, ItemFacts item, String from, List<Storage> storage, Step as, String why) {
        Storage fromS = find(storage, from);
        if (fromS != null && (cat.equals(fromS.label()) || (!fromS.labelled() && cat.equals(fromS.theme()))))
            return new Decision(from, Step.ALREADY_HOME, "already with the " + cat, false);
        Storage best = null; Step step = null; boolean sawFull = false; Storage full = null;
        for (Storage s : storage) {
            Step st = cat.equals(s.label()) ? Step.LABEL : (!s.labelled() && cat.equals(s.theme())) ? Step.THEME : null;
            if (st != null && !s.room()) { sawFull = true; if (full == null || st == Step.LABEL) full = s; }
        }
        // among chests of equal standing, the one nearest the full chest of this kind (keeps a kind's chests together),
        // else nearest where the item is now
        Storage anchor = full != null ? full : fromS;
        for (Storage s : storage) {
            Step st = cat.equals(s.label()) ? Step.LABEL : (!s.labelled() && cat.equals(s.theme())) ? Step.THEME : null;
            if (st == null || !s.room()) continue;
            if (best == null || better(s, st, best, step, item, anchor)) { best = s; step = st; }
        }
        if (best != null) {
            Step out = as != null ? as : step;
            String text = why != null ? why : step == Step.LABEL ? "the chest marked " + cat : "the chest that already holds " + cat;
            return new Decision(best.id(), out, text, false);
        }
        if (sawFull) return overflow(full, cat, item, from, storage);
        return null;
    }

    private boolean better(Storage s, Step st, Storage best, Step bestStep, ItemFacts item, Storage anchor) {
        if (st != bestStep) return st == Step.LABEL;
        boolean a = s.holds().contains(item.id()), b = best.holds().contains(item.id());
        if (a != b) return a;
        // wood with wood, stone with stone: the chest whose contents are most like it
        int la = like(s), lb = like(best);
        if (la != lb) return la > lb;
        if (anchor != null) { double da = s.dist2(anchor), db = best.dist2(anchor); if (da != db) return da < db; }
        return s.id().compareTo(best.id()) < 0;              // stable, so two Leafies agree
    }

    /** The chosen chest is full: try a neighbour that fits, then the family. */
    private Decision overflow(Storage fullOne, String cat, ItemFacts item, String from, List<Storage> storage) {
        // another chest with the same purpose: the nearest to the full one
        Storage same = null;
        for (Storage s : storage)
            if (s != fullOne && s.room() && !s.id().equals(from) && ((fullOne.label() != null && fullOne.label().equals(s.label()))
                    || (fullOne.label() == null && cat.equals(s.theme()) && !s.labelled()))
                    && (same == null || like(s) > like(same) || (like(s) == like(same) && s.dist2(fullOne) < same.dist2(fullOne)))) same = s;
        if (same != null) return new Decision(same.id(), Step.LABEL, "its chest is full, so the nearest other " + cat + " chest", true);
        // a chest beside the full one with no other purpose (empty, or already holding this kind)
        Storage best = null; double bd = Double.MAX_VALUE;
        for (Storage s : storage) {
            if (s == fullOne || !s.room() || s.id().equals(from)) continue;
            double d2 = s.dist2(fullOne);
            if (d2 > NEIGHBOUR * NEIGHBOUR) continue;
            boolean compatible = !s.labelled() && (s.theme() == null || s.theme().equals(cat) || Categories.sameFamily(s.theme(), cat));
            if (compatible && (best == null || like(s) > like(best) || (like(s) == like(best) && d2 < bd))) { bd = d2; best = s; }
        }
        if (best != null) return new Decision(best.id(), Step.RELATED, "its chest is full, so the free one beside it", true);
        Decision f = family(cat, item, from, storage, fullOne);
        return f == null ? null : new Decision(f.dest(), f.step(), "its chest is full, so " + f.why(), true);
    }

    /** A chest marked for the family beats a chest already holding something of the family, which beats a sibling's labelled chest. */
    private Decision family(String cat, ItemFacts item, String from, List<Storage> storage, Storage skip) {
        String fam = Categories.family(cat);
        Storage best = null; int bestRank = 0;
        for (Storage s : storage) {
            if (s == skip) continue;
            int rank = fam.equals(s.label()) ? 3
                    : !s.labelled() && s.theme() != null && Categories.sameFamily(s.theme(), cat) ? 2
                    : s.labelled() && Categories.sameFamily(s.label(), cat) ? 1 : 0;
            if (rank == 0) continue;
            if (s.id().equals(from)) return new Decision(from, Step.ALREADY_HOME, "already with the " + fam, false);
            if (!s.room()) continue;
            if (rank > bestRank || (rank == bestRank && s.id().compareTo(best.id()) < 0)) { best = s; bestRank = rank; }
        }
        return best == null ? null : new Decision(best.id(), Step.FAMILY, "the " + fam + " chest", false);
    }

    /** A chest scores the best likeness among what it holds; only chests that aren't labelled for something else. */
    private Decision resembles(ItemFacts item, String cat, String from, List<Storage> storage, java.util.function.Function<String, ItemFacts> facts) {
        Storage best = null; int bestScore = 0; String bestLike = null;
        Storage fromS = find(storage, from);
        int fromScore = fromS == null ? 0 : chestLikeness(item, cat, fromS, facts)[0];
        for (Storage s : storage) {
            if (s.labelled() && !Categories.sameFamily(s.label(), cat)) continue;
            if (s.id().equals(from) || !s.room() || s.holds().isEmpty()) continue;
            int[] sc = chestLikeness(item, cat, s, facts);
            if (sc[0] > bestScore || (sc[0] == bestScore && best != null && s.id().compareTo(best.id()) < 0)) { best = s; bestScore = sc[0]; bestLike = lastLike; }
        }
        if (best == null || bestScore < Likeness.ENOUGH) return null;
        if (fromS != null && fromScore >= bestScore) return new Decision(from, Step.ALREADY_HOME, "already with things like it", false);
        return new Decision(best.id(), Step.RESEMBLES, "no chest is for " + cat + ", so with the " + bestLike.substring(bestLike.indexOf(':') + 1).replace('_', ' ') + ", the most like it", false);
    }

    private String lastLike;
    private java.util.function.Function<String, ItemFacts> facts = id -> null;
    private ItemFacts item;
    private final Map<String, String> catOf = new HashMap<>();

    /** How alike this chest's contents are to the item being placed (0 for an empty chest). */
    private int like(Storage s) { return s.holds().isEmpty() ? 0 : chestLikeness(item, classifier.classify(item).category(), s, facts)[0]; }

    private int[] chestLikeness(ItemFacts item, String cat, Storage s, java.util.function.Function<String, ItemFacts> facts) {
        int best = 0;
        for (String id : s.holds()) {
            if (id.equals(item.id())) continue;
            ItemFacts o = facts.apply(id);
            if (o == null) o = ItemFacts.of(id).build();
            final ItemFacts of = o;
            int sc = Likeness.score(item, cat, o, catOf.computeIfAbsent(id, k -> classifier.classify(of).category()));
            if (sc > best) { best = sc; lastLike = id; }
        }
        return new int[]{best};
    }

    private static Decision hold(String from, String why) {
        return from != null ? new Decision(from, Step.ALREADY_HOME, "leaving it: " + why, false) : new Decision(null, Step.HOLD, "keeping it: " + why, false);
    }

    private static Storage find(List<Storage> l, String id) {
        if (id == null) return null;
        for (Storage s : l) if (s.id().equals(id)) return s;
        return null;
    }
}
