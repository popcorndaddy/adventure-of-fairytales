package com.aof.mysticalbees.dragon;

/** Dragon Upgrade Template numbers and checks (rework batch 5, plan section I). Pure, tested on its own. */
public final class DragonRules {
    public static final String[] KINDS = { "fire", "ice", "lightning" };

    /** A template turns up in this share of a dragon cave's hoard chests, of that cave's own dragon. */
    public static final float TEMPLATE_CHANCE = 0.5F;

    /** The dragon of an Ice and Fire cave chest, e.g. iceandfire:chest/fire_dragon_female_cave gives "fire"; null for any other table. */
    public static String caveDragon(String namespace, String path) {
        if (!"iceandfire".equals(namespace) || !path.startsWith("chest/") || !path.endsWith("_cave")) return null;
        for (String k : KINDS)
            if (path.equals("chest/" + k + "_dragon_female_cave") || path.equals("chest/" + k + "_dragon_male_cave")) return k;
        return null;
    }

    /** The dragon whose breath a damage type is: iceandfire:dragon_fire gives "fire"; null for anything else. */
    public static String breathDragon(String namespace, String path) {
        if (!"iceandfire".equals(namespace)) return null;
        for (String k : KINDS) if (path.equals("dragon_" + k)) return k;
        return null;
    }

    private DragonRules() {}
}
