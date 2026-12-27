package com.aof.mysticalbees.soul;

/** Soulforged numbers and checks. Pure, tested on its own. */
public final class SoulRules {
    /** Bone Ward: health back for each blocked hit. */
    public static final float BONE_WARD_HEAL = 1f;
    public static final float SCYTHE_HEAL_PER_HIT = 1.0f, SCYTHE_MAX_HEAL_PER_SWING = 3.0f;
    public static final int STAFF_COST_PER_BEE = 5, STAFF_MAX_BEES = 3;
    public static final int FULL_BURST_BEES = 3, BURST_TICKS = 300;        // 15 seconds
    public static final int WISP_RANGE = 12;
    public static final float WISP_DAMAGE = 4f, BEE_STING = 5f;
    public static final int LAST_BREATH_COOLDOWN = 6000;                  // 5 minutes
    public static final float LAST_BREATH_HEALTH = 8f;                    // 4 hearts
    public static final double SCYTHE_REACH = 3.5;

    /** Health back from one scythe swing that hit {@code mobs} mobs. */
    public static float swingHeal(int mobs) { return Math.min(SCYTHE_MAX_HEAL_PER_SWING, Math.max(0, mobs) * SCYTHE_HEAL_PER_HIT); }

    /** How many ghost bees the staff can raise from this many Souls: 5 a bee, at most 3. */
    public static int beesFor(int souls) { return Math.min(STAFF_MAX_BEES, Math.max(0, souls) / STAFF_COST_PER_BEE); }

    /** A lethal hit leaves a full-set wearer alive, once every 5 minutes, and only when no totem already saved them. */
    public static boolean lastBreath(boolean fullSet, long now, long lastUsed, boolean totemUsed) {
        return fullSet && !totemUsed && (lastUsed < 0 || now - lastUsed >= LAST_BREATH_COOLDOWN);
    }

    private SoulRules() {}

    /** Full AI ticks a ghost bee skips between looks for a target: the game asks every other tick, so this is every 10 ticks. */
    public static final int GHOST_RETARGET_WAIT = 4;
}
