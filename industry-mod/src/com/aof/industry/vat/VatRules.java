package com.aof.industry.vat;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * The Mixing Vat's rules, with no Minecraft classes so they are unit-tested (owner, 21 Dec 20:46): it runs other machines'
 * recipes at exactly their own cost and yield, so it never makes another machine pointless.
 * <ul>
 *   <li>Brewing as a brewing stand does: one ingredient brews up to three bottles, one blaze powder lasts 20 brews; a bucket of
 *       water is three bottles, as in a cauldron.</li>
 *   <li>Heat only for recipes that need it; Create's superheated recipes are left to Create.</li>
 *   <li>Dyeing as vanilla crafts it: a crafting recipe of one dye and some of one thing, making as many of the dyed thing.</li>
 *   <li>When the contents fit several recipes, the one that uses the most ingredients wins, so a stew isn't stolen by a
 *       smaller recipe that shares two of its ingredients.</li>
 * </ul>
 */
public final class VatRules {
    private VatRules() {}

    public static final int BOTTLE = 333, BUCKET = 1000, BOTTLES_PER_BREW = 3, BREWS_PER_BLAZE = 20;

    /** Whole bottles in this much water (a bucket is three, as in a cauldron). */
    public static int bottles(int mb) { return Math.max(0, mb) / BOTTLE; }
    /** Ingredients (and brews of fuel) to brew this many bottles: as a brewing stand, three bottles a brew. */
    public static int brews(int bottles) { return (bottles + BOTTLES_PER_BREW - 1) / BOTTLES_PER_BREW; }

    public enum Heat { NONE, NEEDED, TOO_HOT }
    /** Create's heat names; anything unknown counts as needing none. */
    public static Heat createHeat(String name) {
        if (name == null) return Heat.NONE;
        return switch (name.toUpperCase(java.util.Locale.ROOT)) { case "HEATED" -> Heat.NEEDED; case "SUPERHEATED" -> Heat.TOO_HOT; default -> Heat.NONE; };
    }

    /** One ingredient of a recipe: what fits it and how many it takes. */
    public record Slot<K>(Predicate<K> fits, int count) {}
    /** One kind of thing in the vat and how many. */
    public record Have<K>(K key, int count) {}

    /**
     * How many of each thing in the vat one run of the recipe takes, or null when the contents can't make it. Each slot is
     * filled from one kind only (as a crafting grid slot is), and no kind is used for more than the vat holds.
     */
    public static <K> int[] take(List<Have<K>> have, List<Slot<K>> slots) {
        int[] used = new int[have.size()];
        return fill(have, slots, 0, used) ? used : null;
    }
    private static <K> boolean fill(List<Have<K>> have, List<Slot<K>> slots, int i, int[] used) {
        if (i == slots.size()) return true;
        Slot<K> s = slots.get(i);
        for (int h = 0; h < have.size(); h++) {
            if (have.get(h).count() - used[h] < s.count() || !s.fits().test(have.get(h).key())) continue;
            used[h] += s.count();
            if (fill(have, slots, i + 1, used)) return true;
            used[h] -= s.count();
        }
        return false;
    }

    /** A recipe the vat could run, with whatever the caller needs to carry along. */
    public record Option<K, R>(List<Slot<K>> slots, R recipe) {
        public int size() { int n = 0; for (Slot<K> s : slots) n += s.count(); return n; }
    }
    public record Pick<R>(R recipe, int[] take) {}

    /** The recipe to run next: of those the contents can make, the one using the most ingredients (ties: the first listed). */
    public static <K, R> Pick<R> choose(List<Have<K>> have, List<Option<K, R>> options) {
        Pick<R> best = null; int bestSize = -1;
        for (Option<K, R> o : options) {
            if (o.slots().isEmpty() || o.size() <= bestSize) continue;
            int[] t = take(have, o.slots());
            if (t != null) { best = new Pick<>(o.recipe(), t); bestSize = o.size(); }
        }
        return best;
    }

    /**
     * Whether a crafting recipe is plain dyeing: exactly one dye, the rest all the same thing (one to eight of it), and it makes
     * that many of something that is neither a dye nor one of the things it started from (pink wool isn't dyed pink again).
     * {@code inputs} lists, for each filled grid slot, the items that fit it; {@code dyes} says which items are dyes.
     */
    public static <I> boolean isDyeing(List<Set<I>> inputs, Predicate<I> dyes, I result, int count) {
        List<Set<I>> rest = new ArrayList<>(); int dyeSlots = 0;
        for (Set<I> in : inputs) {
            if (in.isEmpty()) return false;
            if (in.stream().allMatch(dyes)) dyeSlots++; else rest.add(in);
        }
        if (dyeSlots != 1 || rest.isEmpty() || rest.size() > 8 || count != rest.size()) return false;
        for (Set<I> r : rest) if (!r.equals(rest.get(0))) return false;
        return !dyes.test(result) && !rest.get(0).contains(result);
    }
}
