package com.aof.buddies.mind.sort;

import java.util.*;

/** The categories Leafy sorts into, grouped into families. A family chest is the fallback for its categories. */
public final class Categories {
    private Categories() {}

    public static final List<String> ALL = List.of(
            "blocks", "workstations", "lighting", "decor", "redstone",
            "minerals", "gems", "modded_gems",
            "books", "enchanted_books", "spellbooks",
            "weapons", "armor", "tools", "trinkets",
            "potions", "food", "farming", "mob_drops", "misc");

    private static final Map<String, String> FAMILY = new HashMap<>();
    static {
        for (String c : List.of("blocks", "workstations", "lighting", "decor", "redstone")) FAMILY.put(c, "building");
        for (String c : List.of("minerals", "gems", "modded_gems")) FAMILY.put(c, "minerals");
        for (String c : List.of("books", "enchanted_books", "spellbooks")) FAMILY.put(c, "books");
        for (String c : List.of("weapons", "armor", "tools", "trinkets")) FAMILY.put(c, "gear");
        for (String c : List.of("food", "farming", "potions")) FAMILY.put(c, "provisions");
        FAMILY.put("mob_drops", "misc");
        FAMILY.put("misc", "misc");
    }

    /** Old category names from Leafy before 1.28, so existing labels keep working. */
    public static final Map<String, String> OLD_NAMES = Map.of("lighting_decor", "lighting");

    /**
     * The closest other category, used before falling back to the family: an enchanted book with no enchanted-book
     * chest goes with the books, a banner with no decor chest goes with the lighting (where Leafy put decor before 1.28).
     */
    private static final Map<String, String> NEAR = Map.of(
            "enchanted_books", "books", "spellbooks", "books", "decor", "lighting", "modded_gems", "gems",
            "mob_drops", "misc", "farming", "food", "workstations", "blocks");

    public static String near(String category) { return NEAR.get(category); }

    public static boolean known(String c) { return FAMILY.containsKey(c) || FAMILY.containsValue(c); }
    public static String family(String category) { return category == null ? null : FAMILY.getOrDefault(category, category); }
    public static boolean isFamily(String s) { return FAMILY.containsValue(s) && !FAMILY.containsKey(s) || "misc".equals(s); }
    public static boolean sameFamily(String a, String b) { return a != null && b != null && family(a).equals(family(b)); }
}
