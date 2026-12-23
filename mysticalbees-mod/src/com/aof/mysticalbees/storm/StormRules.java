package com.aof.mysticalbees.storm;

/** Stormforged weapon numbers and checks. Pure, tested on its own. */
public final class StormRules {
    public static final int HAMMER_CHAIN = 3;     // a hammer hit jumps to this many more mobs
    public static final int SLAM_RADIUS = 5, SLAM_COST = 100;
    public static final int STAFF_COST = 50, STAFF_RANGE = 12;
    public static final int DASH_COST = 30, DASH_COOLDOWN_TICKS = 60;
    public static final double CLAP_RADIUS = 4;

    /** Crouch and attack on the ground with a full meter. */
    public static boolean slamReady(int charge, boolean crouching, boolean onGround) {
        return charge >= SLAM_COST && crouching && onGround;
    }
    public static boolean spearCallsLightning(int charge) { return charge >= 100; }
    public static float spearSpeed(boolean raining) { return raining ? 3.0f : 2.5f; }
    /** The Bulwark's thunderclap goes off when a hit is blocked at full Charge. */
    public static boolean bulwarkClap(int charge) { return charge >= 100; }

    /** Storm Dash (full set): in the air, 30 Charge, once every 60 ticks. */
    public static boolean dashAllowed(int charge, long now, long lastDash, boolean onGround) {
        return !onGround && charge >= DASH_COST && now - lastDash >= DASH_COOLDOWN_TICKS;
    }
    public static final double DASH_SPEED = 1.6;
    public static final int GUARD_RANGE = 16;

    private StormRules() {}
}
