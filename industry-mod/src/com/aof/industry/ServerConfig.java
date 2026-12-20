package com.aof.industry;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

/**
 * Balance settings for each world (serverconfig/aof_industry-server.toml), so pack makers can tune or switch off the
 * signature mechanics (redesign §9.3). Every number the design names lives here.
 */
public final class ServerConfig {
    private ServerConfig() {}

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue CRATE_FEEDING;
    public static final ForgeConfigSpec.ConfigValue<List<? extends Integer>> CRATE_FEED_LIMITS;
    public static final ForgeConfigSpec.BooleanValue SEASONING;
    public static final ForgeConfigSpec.ConfigValue<List<? extends Integer>> SEASONING_STEPS;
    public static final ForgeConfigSpec.DoubleValue SEASONING_BONUS;
    public static final ForgeConfigSpec.IntValue ANVIL_POINTS;
    public static final ForgeConfigSpec.BooleanValue ANVIL_BEAT;

    public static final ForgeConfigSpec.BooleanValue ROTATION;
    public static final ForgeConfigSpec.DoubleValue ROTATION_SPEED;
    public static final ForgeConfigSpec.DoubleValue CREATE_STRESS;
    public static final ForgeConfigSpec.DoubleValue CREATE_MIN_SPEED;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("crateFeeding");
        CRATE_FEEDING = b.comment("Machines touching a Sorting Crate take their ingredients and fuel from it and put their results back.")
                .define("enabled", true);
        CRATE_FEED_LIMITS = b.comment("How many touching machines each crate tier feeds: Wooden, Iron-bound, Emberbrass, Moonsilver.")
                .defineList("machinesPerTier", List.of(1, 2, 4, 6), o -> o instanceof Integer i && i >= 0 && i <= 6);
        b.pop();
        b.push("seasoning");
        SEASONING = b.comment("Machines wear in: they count what they make and get a little faster at set milestones.")
                .define("enabled", true);
        SEASONING_STEPS = b.comment("Items made to reach each seasoning step.")
                .defineList("steps", List.of(500, 5000, 25000), o -> o instanceof Integer i && i > 0);
        SEASONING_BONUS = b.comment("Extra speed per step (0.05 = 5%).")
                .defineInRange("bonusPerStep", 0.05, 0.0, 0.5);
        b.pop();
        b.push("artificersAnvil");
        ANVIL_POINTS = b.comment("Points that turn an ingot into a plate. A strike is worth 1 point (Moonsilver Hammer: 2).")
                .defineInRange("pointsPerPlate", 6, 1, 64);
        ANVIL_BEAT = b.comment("A strike while the coals glow (every 0.8 seconds) counts double.")
                .define("beatBonus", true);
        b.pop();
        b.push("rotation");
        ROTATION = b.comment("Machines such as the Mechanical Press can be turned instead of burning fuel: by a Hand Crank, a Water Wheel or a Create shaft.")
                .define("enabled", true);
        ROTATION_SPEED = b.comment("How fast a turned machine works, compared with burning fuel (0.75 = 75%). A machine with both uses whichever is faster.")
                .defineInRange("speed", 0.75, 0.05, 4.0);
        CREATE_STRESS = b.comment("Create only: the stress each machine puts on the shaft that turns it, in SU per RPM.")
                .defineInRange("createStress", 4.0, 0.0, 1024.0);
        CREATE_MIN_SPEED = b.comment("Create only: the slowest shaft that can turn a machine, in RPM. 4 lets every Create power source work, large water wheels included.")
                .defineInRange("createMinimumSpeed", 4.0, 1.0, 256.0);
        b.pop();
        SPEC = b.build();
    }

    /** The seasoning step for a machine that has made {@code made} items (0 to the number of steps). */
    public static int seasoning(long made) {
        int s = 0;
        for (int need : SEASONING_STEPS.get()) if (made >= need) s++;
        return s;
    }

    /** How many machines a crate of this tier feeds. */
    public static int feedLimit(com.aof.industry.crate.CrateTier tier) {
        List<? extends Integer> l = CRATE_FEED_LIMITS.get();
        int i = tier.ordinal();
        return i < l.size() ? l.get(i) : 0;
    }
}
