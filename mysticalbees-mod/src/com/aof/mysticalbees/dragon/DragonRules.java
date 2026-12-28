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

    // ---- Dragon Bee Nests (rework batch 6, owner, 28 Dec)

    /** The dragon kind of an entity id, e.g. iceandfire:fire_dragon gives "fire"; null for anything else. */
    public static String dragonKind(String namespace, String path) {
        if (!"iceandfire".equals(namespace) || !path.endsWith("_dragon")) return null;
        String k = path.substring(0, path.length() - "_dragon".length());
        for (String kind : KINDS) if (kind.equals(k)) return k;
        return null;
    }

    /** Ice and Fire's stages from a dragon's age: a stage every 25 in-game days, stage 5 from day 100. */
    public static int stageFromAgeTicks(int ageTicks) {
        int days = ageTicks / 24000;
        return days < 25 ? 1 : days < 50 ? 2 : days < 75 ? 3 : days < 100 ? 4 : 5;
    }

    public static final int NEST_STAGE = 5;
    /** The nest beside a sleeping cave dragon sits this far from it, at most (owner: "closer to the center"). */
    public static final int NEST_MIN_REACH = 3, NEST_MAX_REACH = 7;
    /** Walk within this many blocks of that nest and its dragon wakes, sneaking or not (owner: "wakes up regardless"). */
    public static final double WAKE_RADIUS = 6;

    public static boolean wakes(double distanceToNest) { return distanceToNest <= WAKE_RADIUS; }

    private DragonRules() {}
}
