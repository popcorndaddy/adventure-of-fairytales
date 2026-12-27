package com.aof.mysticalbees.sets;

/**
 * The numbers every elemental set shares (design bible section 13, approved 17 Dec) plus the owner's extras
 * (22 Dec: +1 heart and 10% magic resistance a piece). Pure: no Minecraft, so it is tested on its own.
 */
public final class SetRules {
    /** Armour points, head to feet: 40 a set (owner, 27 Dec: "keep the base at 40 armor, 28 toughness, and 60% knockback
     *  resistance with its own stats still attached ... nothing should come close"). */
    public static final int[] DEFENCE = {8, 13, 11, 8};
    public static final float TOUGHNESS_PER_PIECE = 7f;
    public static final double KNOCKBACK_PER_PIECE = 0.15;
    /** Enchanting stays the player's choice (no built-in enchantments). */
    public static final int ENCHANTABILITY = 20;

    /** Each set's own lean, on top of the shared base, a quarter per piece (full-set amounts here). */
    public static final double STORM_SPEED = 0.15, EMBER_ATTACK = 0.10, FROST_ARMOUR = 2, FROST_TOUGHNESS = 2, VERDANT_HEALTH = 4, SOUL_SPELL_POWER = 0.10;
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

    // ---- Dragon upgrade (Ice and Fire) ----
    /** The dragon whose scales make each set: Storm lightning, Ember fire, Frost ice, Verdant Thorn, Soul Umbral (the pack's own dragons). */
    public static String dragonOf(SetId set) {
        return switch (set) { case STORM -> "lightning"; case EMBER -> "fire"; case FROST -> "ice"; case VERDANT -> "thorn"; case SOUL -> "umbral"; };
    }
    /** Each upgraded piece takes this much less damage from its own dragon's breath (four pieces: all of it). */
    public static final double DRAGON_BREATH_CUT_PER_PIECE = 0.25;
    public static float dragonBreathTaken(float damage, int upgradedPieces) {
        return (float) (damage * Math.max(0, 1 - DRAGON_BREATH_CUT_PER_PIECE * Math.max(0, Math.min(4, upgradedPieces))));
    }

    private SetRules() {}
}
