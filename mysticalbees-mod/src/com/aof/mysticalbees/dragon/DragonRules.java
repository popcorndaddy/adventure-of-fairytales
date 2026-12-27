package com.aof.mysticalbees.dragon;

/** Dragon Upgrade Template numbers and checks (rework batch 5, plan section I). Pure, tested on its own. */
public final class DragonRules {
    /** Ice and Fire's three, then the pack's own Thorn, Umbral, Dune and Astral dragons (Buddies). */
    public static final String[] KINDS = { "fire", "ice", "lightning", "thorn", "umbral", "dune", "astral" };

    /**
     * Owner, 27 Dec ("Give them more"): Dune and Astral have no set of their own, so their templates fit a piece of any set.
     * Instead of the 15% gauge bonus, a set wearing one counts a desert (Dune) or the night (Astral) as its own place.
     */
    public static boolean wild(String kind) { return "dune".equals(kind) || "astral".equals(kind); }

    /** A template turns up in this share of a dragon's hoard chests, of that dragon's own kind. */
    public static final float TEMPLATE_CHANCE = 0.5F;

    /**
     * The dragon of a hoard chest: a dragon cave's (iceandfire:chest/fire_dragon_female_cave gives "fire"), or, until the
     * pack's Thorn, Dune and Astral dragons have caves of their own, their roost chests. Null for any other table.
     */
    public static String hoardDragon(String namespace, String path) {
        if (!"iceandfire".equals(namespace) || !path.startsWith("chest/")) return null;
        for (String k : KINDS)
            if (path.equals("chest/" + k + "_dragon_female_cave") || path.equals("chest/" + k + "_dragon_male_cave")) return k;
        for (String k : new String[] { "thorn", "dune", "astral" })
            if (path.equals("chest/" + k + "_dragon_roost")) return k;
        return null;
    }

    /** The dragon whose breath a damage type is: iceandfire:dragon_fire gives "fire", dragon_shadow "umbral"; null for anything else. */
    public static String breathDragon(String namespace, String path) {
        if (!"iceandfire".equals(namespace)) return null;
        return switch (path) {
            case "dragon_fire" -> "fire";
            case "dragon_ice" -> "ice";
            case "dragon_lightning" -> "lightning";
            case "dragon_thorn" -> "thorn";
            case "dragon_shadow" -> "umbral";
            case "dragon_sand" -> "dune";
            case "dragon_starfire" -> "astral";
            default -> null;
        };
    }

    private DragonRules() {}
}
