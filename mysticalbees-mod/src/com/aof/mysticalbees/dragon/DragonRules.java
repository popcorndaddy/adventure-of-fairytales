package com.aof.mysticalbees.dragon;

/** Dragon Upgrade Template numbers and checks (rework batch 5, plan section I). Pure, tested on its own. */
public final class DragonRules {
    /** Ice and Fire's three, then the pack's own Thorn and Umbral dragons (Buddies), one for each set. */
    public static final String[] KINDS = { "fire", "ice", "lightning", "thorn", "umbral" };

    /** A template turns up in this share of a dragon's hoard chests, of that dragon's own kind. */
    public static final float TEMPLATE_CHANCE = 0.5F;

    /**
     * The dragon of a hoard chest: a dragon cave's (iceandfire:chest/fire_dragon_female_cave gives "fire"), or the Thorn
     * dragon's roost, since it has no cave. Null for any other table.
     */
    public static String hoardDragon(String namespace, String path) {
        if (!"iceandfire".equals(namespace) || !path.startsWith("chest/")) return null;
        for (String k : KINDS)
            if (path.equals("chest/" + k + "_dragon_female_cave") || path.equals("chest/" + k + "_dragon_male_cave")) return k;
        return path.equals("chest/thorn_dragon_roost") ? "thorn" : null;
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
            default -> null;
        };
    }

    private DragonRules() {}
}
