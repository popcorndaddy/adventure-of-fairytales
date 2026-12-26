package com.aof.mysticalbees.sets;

/**
 * The numbers every elemental set shares (design bible section 13, approved 17 Dec) plus the owner's extras
 * (22 Dec: +1 heart and 10% magic resistance a piece). Pure: no Minecraft, so it is tested on its own.
 */
public final class SetRules {
    /** Armour points, head to feet. */
    public static final int[] DEFENCE = {7, 12, 10, 7};
    public static final float TOUGHNESS_PER_PIECE = 5f;
    public static final double KNOCKBACK_PER_PIECE = 0.10;
    public static final double HEALTH_PER_PIECE = 2.0;
    public static final double MAGIC_RESIST_PER_PIECE = 0.10;
    public static final double MANA_PER_PIECE = 125, ARS_MANA_PER_PIECE = 50;
    public static final double SCHOOL_POWER_PER_PIECE = 0.05, SCHOOL_POWER_FULL_SET = 0.25, SCHOOL_RESIST_FULL_SET = 0.15;

    /** Each set and the Iron's Spells school its magic belongs to. */
    public enum SetId {
        STORM("lightning"), SOUL("blood"), EMBER("fire"), FROST("ice"), VERDANT("nature");
        private final String school;
        SetId(String school) { this.school = school; }
        public String school() { return school; }
    }

    /** Share of magic damage stopped by this many set pieces of any set (never more than four pieces' worth). */
    public static double magicResist(int pieces) {
        return MAGIC_RESIST_PER_PIECE * Math.max(0, Math.min(4, pieces));
    }

    /** Set abilities need all four pieces of one set. */
    public static boolean fullSet(int piecesOfOneSet) { return piecesOfOneSet >= 4; }

    private SetRules() {}
}
