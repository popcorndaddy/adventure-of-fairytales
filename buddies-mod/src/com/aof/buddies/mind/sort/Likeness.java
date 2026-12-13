package com.aof.buddies.mind.sort;

import java.util.Set;

/**
 * How much two items resemble each other in use or design, for an item with no home (owner, 13 Dec: "which blocks or
 * items closest resemble that item's use or design"). Points for: the same kind of thing (category) or family, shared
 * tags, shared words in their names (bamboo and bamboo planks), the same use (both food, both light, both tools or
 * weapons, both blocks of the same shape), and the same mod. ENOUGH is the least that counts as alike, so a
 * coincidence (two random blocks) never decides it.
 */
public final class Likeness {
    private Likeness() {}

    public static final int ENOUGH = 4;
    private static final Set<String> FILLER = Set.of("block", "blocks", "item", "items", "of", "the", "small", "large", "big", "raw", "cooked",
            "white", "orange", "magenta", "light", "yellow", "lime", "pink", "gray", "grey", "cyan", "purple", "blue", "brown", "green", "red", "black");

    public static int score(ItemFacts a, String catA, ItemFacts b, String catB) {
        int s = 0;
        if (catA.equals(catB) && !catA.equals("misc")) s += 3;              // two unknown things aren't alike for it
        else if (Categories.sameFamily(catA, catB)) s += 1;
        int tags = 0;
        for (String t : a.tags()) if (b.tags().contains(t)) tags++;
        s += Math.min(3, tags) * 2;
        int words = 0;
        for (String w : a.words()) if (w.length() > 2 && !FILLER.contains(w) && b.words().contains(w)) words++;
        s += Math.min(2, words) * 3;
        if (a.edible() && b.edible()) s += 2;
        if (a.light() > 0 && b.light() > 0) s += 1;
        if (a.damageable() && b.damageable()) s += 2;
        if (a.block() == b.block() && a.fullCube() == b.fullCube() && a.collides() == b.collides()) s += 1;
        for (ItemFacts.Kind k : a.kinds()) if (b.kinds().contains(k)) { s += 2; break; }
        if (!a.vanilla() && a.namespace().equals(b.namespace())) s += 1;
        return s;
    }
}
