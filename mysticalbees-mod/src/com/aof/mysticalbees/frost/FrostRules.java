package com.aof.mysticalbees.frost;

/** Frostforged numbers and checks: Chill on mobs, how Frost fills and melts, Frost Shell and the weapons' costs. Pure, tested on its own. */
public final class FrostRules {
    public static final int FROST_MAX = 100;

    /** Frost from one fight event. */
    public enum FrostSource { CHILL_HIT, FREEZE, BLOCK, HIT_TAKEN }

    public static int frostGain(FrostSource s) {
        return switch (s) { case CHILL_HIT -> 5; case FREEZE -> 10; case BLOCK -> 8; case HIT_TAKEN -> 6; };
    }

    public static int add(int now, int gain) { return Math.max(0, Math.min(FROST_MAX, now + gain)); }

    /** Ticks after the last hit given or taken before Frost starts to melt. */
    public static final int COMBAT_TICKS = 100;       // 5 seconds
    public static final int MELT_PER_SECOND = 1, MELT_NEAR_FIRE = 3;

    public static boolean inCombat(long now, long lastFight) { return lastFight >= 0 && now - lastFight < COMBAT_TICKS; }

    /** Frost after one second: beside fire it melts by 3 even in a fight; otherwise it melts by 1 out of a fight. */
    public static int secondTick(int frost, boolean inCombat, boolean nearFire) {
        if (nearFire) return add(frost, -MELT_NEAR_FIRE);
        return inCombat ? frost : add(frost, -MELT_PER_SECOND);
    }

    // ---- Chill (on mobs) ----
    public static final int CHILL_TO_FREEZE = 3;
    /** Stacks are lost after this long without a new one. */
    public static final int CHILL_FADE_TICKS = 80;    // 4 seconds
    /** A freeze lasts 1.5 seconds; bosses are only slowed for the same time. */
    public static final int FREEZE_TICKS = 30;
    /** After a freeze ends, no Chill builds for 2 seconds, so one fast weapon can't keep a mob frozen for good. */
    public static final int THAW_GRACE_TICKS = 40;
    public static final int BOSS_SLOW_LEVEL = 1;      // Slowness II

    /** The mob's Chill after a hit that adds {@code add} stacks, and whether that hit freezes it (the stacks then reset). */
    public record Chill(int stacks, boolean freezes) {}

    /** {@code last} is when the mob last gained Chill (-1 never); {@code frozenUntil} when its last freeze ended or ends (-1 never). */
    public static Chill chill(int stacks, long last, long now, long frozenUntil, int add) {
        if (frozenUntil >= 0 && now < frozenUntil + THAW_GRACE_TICKS) return new Chill(0, false);
        int s = last >= 0 && now - last <= CHILL_FADE_TICKS ? stacks : 0;
        s += Math.max(0, add);
        return s >= CHILL_TO_FREEZE ? new Chill(0, true) : new Chill(s, false);
    }

    // ---- Frost Shell (full set) ----
    public static final float SHELL_THRESHOLD = 8f;   // more than 4 hearts
    public static final int SHELL_COOLDOWN_TICKS = 400;   // 20 seconds
    public static boolean shell(float amount, long now, long lastShell) {
        return amount > SHELL_THRESHOLD && (lastShell < 0 || now - lastShell >= SHELL_COOLDOWN_TICKS);
    }
    public static float shellCut(float amount) { return amount * 0.5f; }

    // ---- Frost Chakram ----
    public static final double THROW_RANGE = 12;
    public static final float THROW_DAMAGE = 10f;
    public static final int THROW_CHILL = 1;
    /** Crouch-throw: bounces between up to 4 mobs, each no more than 8 blocks from the last. */
    public static final int RICOCHET_COST = 40, RICOCHET_TARGETS = 4, RICOCHET_CHILL = 2;
    public static final double RICOCHET_HOP = 8;
    public static boolean ricochetAllowed(int frost) { return frost >= RICOCHET_COST; }
    /** The first ricochet target: a mob within 12 blocks, inside a 20 degree cone around where the player looks. */
    public static final double RICOCHET_CONE_COS = Math.cos(Math.toRadians(20));
    public static boolean inCone(double lookX, double lookY, double lookZ, double toX, double toY, double toZ) {
        double lt = Math.sqrt(lookX * lookX + lookY * lookY + lookZ * lookZ), tt = Math.sqrt(toX * toX + toY * toY + toZ * toZ);
        if (lt == 0 || tt == 0 || tt > THROW_RANGE) return false;
        return (lookX * toX + lookY * toY + lookZ * toZ) / (lt * tt) >= RICOCHET_CONE_COS;
    }

    // ---- Glacier Staff ----
    public static final int WALL_COST = 30, WALL_TICKS = 120, STAFF_COOLDOWN_TICKS = 40;
    public static final double WALL_REACH = 8;
    public static boolean wallAllowed(int frost) { return frost >= WALL_COST; }
    /** The wall's look as it ages: 0 while it rises and stands, then cracks 1 to 3 over its last 2 seconds. */
    public static int wallCracks(int age) {
        int left = WALL_TICKS - age;
        if (left >= 40) return 0;
        return Math.min(3, 1 + (39 - left) / 13);
    }
    /** How far the wall has pushed up out of the ground, 0 to 1, over its first 5 ticks (fast, then easing to a stop). */
    public static final int WALL_RISE_TICKS = 5;
    public static double wallRise(double age) {
        double u = Math.max(0, Math.min(1, age / WALL_RISE_TICKS));
        return 1 - (1 - u) * (1 - u) * (1 - u);
    }

    // ---- Rimeshot Longbow and Glacier Ward ----
    public static final int ARROW_CHILL = 2, WARD_CHILL = 1;
    /** The longbow draws slowly (vanilla's bow is 1) and adds damage to each arrow (the Wailing Bow has 2.4 and 6). */
    public static final float LONGBOW_DRAW = 0.75f, LONGBOW_DAMAGE = 8f;
    public static final double WARD_RADIUS = 3;
    public static boolean wardBurst(int frost) { return frost >= FROST_MAX; }

    /** Tinkers' Frostbite: each melee hit adds this many Chill. */
    public static final int FROSTBITE_CHILL = 1;

    private FrostRules() {}
}
