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

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("crateFeeding");
        CRATE_FEEDING = b.comment("Machines touching a Sorting Crate take their ingredients and fuel from it and put their results back.")
                .define("enabled", true);
        CRATE_FEED_LIMITS = b.comment("How many touching machines each crate tier feeds: Wooden, Iron-bound, Emberbrass, Moonsilver.")
                .defineList("machinesPerTier", List.of(1, 2, 4, 6), o -> o instanceof Integer i && i >= 0 && i <= 6);
        b.pop();
        SPEC = b.build();
    }

    /** How many machines a crate of this tier feeds. */
    public static int feedLimit(com.aof.industry.crate.CrateTier tier) {
        List<? extends Integer> l = CRATE_FEED_LIMITS.get();
        int i = tier.ordinal();
        return i < l.size() ? l.get(i) : 0;
    }
}
