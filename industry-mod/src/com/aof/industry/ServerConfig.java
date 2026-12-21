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
    public static final ForgeConfigSpec.DoubleValue ROTATION_SPEED, ENGINE_SPEED;
    public static final ForgeConfigSpec.DoubleValue CREATE_STRESS;
    public static final ForgeConfigSpec.DoubleValue CREATE_MIN_SPEED;

    public static final ForgeConfigSpec.IntValue SIFT_NUGGETS, SIFT_BED, SIFT_STROKES;
    public static final ForgeConfigSpec.DoubleValue SIFT_FINDS;

    public static final ForgeConfigSpec.IntValue BELT_LENGTH;
    public static final ForgeConfigSpec.IntValue BELTS_PER_WHEEL;
    public static final ForgeConfigSpec.IntValue PIPE_ITEMS;
    public static final ForgeConfigSpec.IntValue PIPE_DELAY;
    public static final ForgeConfigSpec.IntValue PIPE_PACE;
    public static final ForgeConfigSpec.IntValue PIPE_LENGTH;
    public static final ForgeConfigSpec.BooleanValue CONVEYOR_RIDERS;
    public static final ForgeConfigSpec.DoubleValue STILL_WATER;
    public static final ForgeConfigSpec.IntValue ASSEMBLER_RANGE, ASSEMBLER_SAVED;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("crateFeeding");
        CRATE_FEEDING = b.comment("Machines touching a Sorting Crate take their ingredients and fuel from it and put their results back.")
                .define("enabled", true);
        CRATE_FEED_LIMITS = b.comment("How many touching machines each crate tier feeds: Wooden, Iron-bound, Emberbrass, Moonsilver.")
                .defineList("machinesPerTier", List.of(1, 2, 4, 6), o -> o instanceof Integer i && i >= 0 && i <= 6);
        b.pop();
        b.push("assembler");
        ASSEMBLER_RANGE = b.comment("How far (in blocks, each way) the Assembler's storage can reach through touching storage and Storage Bridges.")
                .defineInRange("storageRange", 16, 1, 64);
        ASSEMBLER_SAVED = b.comment("How many recipes each Assembler can save.")
                .defineInRange("savedRecipes", 20, 0, 64);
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
        ROTATION = b.comment("Machines can be turned by a Hand Crank, a Water Wheel, an Ember Engine or a Create shaft. The Mechanical Press only works this way, so switching this off stops it.")
                .define("enabled", true);
        ROTATION_SPEED = b.comment("How fast a machine works when a Hand Crank, Water Wheel or Create shaft turns it (1 = the same as burning fuel). A machine with both uses whichever is faster.")
                .defineInRange("speed", 0.75, 0.05, 4.0);
        ENGINE_SPEED = b.comment("The same for an Ember Engine.")
                .defineInRange("engineSpeed", 1.5, 0.05, 4.0);
        CREATE_STRESS = b.comment("Create only: the stress each machine puts on the shaft that turns it, in SU per RPM.")
                .defineInRange("createStress", 4.0, 0.0, 1024.0);
        CREATE_MIN_SPEED = b.comment("Create only: the slowest shaft that can turn a machine, in RPM. 4 lets every Create power source work, large water wheels included.")
                .defineInRange("createMinimumSpeed", 4.0, 1.0, 256.0);
        STILL_WATER = b.comment("How fast still water (a pond or lake) turns a Water Wheel, compared with running water.")
                .defineInRange("stillWater", 0.6, 0.0, 1.0);
        BELT_LENGTH = b.comment("The longest a Drive Belt can stretch, in blocks. A longer run needs a Belt Post.")
                .defineInRange("beltLength", 5, 1, 32);
        BELTS_PER_WHEEL = b.comment("How many machines one Water Wheel can turn. They share its power: two turn at half speed each.")
                .defineInRange("machinesPerWheel", 4, 1, 16);
        b.pop();
        b.push("conveyor");
        CONVEYOR_RIDERS = b.comment("Conveyor Belts carry mobs and players along where they're level or sloped (sneak to stand still).")
                .define("carriesRiders", true);
        b.pop();
        b.push("itemPipes");
        PIPE_ITEMS = b.comment("How many items an Output end takes at a time.")
                .defineInRange("itemsAtATime", 4, 1, 64);
        PIPE_DELAY = b.comment("Ticks between one lot and the next (20 = one second).")
                .defineInRange("ticksBetween", 10, 1, 200);
        PIPE_PACE = b.comment("Ticks items take to cross one pipe.")
                .defineInRange("ticksPerPipe", 5, 1, 40);
        PIPE_LENGTH = b.comment("The most pipes an Output end looks through for somewhere to put its items.")
                .defineInRange("maxPipes", 256, 8, 4096);
        b.pop();
        b.push("sifting");
        SIFT_NUGGETS = b.comment("Nuggets from each crushed ore, by hand or in a Sifter. The ore itself still smelts into 1 ingot (6 nuggets = about 1.7 ingots per ore).")
                .defineInRange("nuggetsPerOre", 6, 0, 64);
        SIFT_BED = b.comment("The most crushed ore a Sifting Table holds at once.")
                .defineInRange("tableHolds", 8, 1, 64);
        SIFT_STROKES = b.comment("Brush strokes to clear the table. A vanilla brush makes 2 a second; better brushes are faster.")
                .defineInRange("strokes", 8, 1, 100);
        SIFT_FINDS = b.comment("Chance for each ore brushed by hand to turn up something old (0.01 = 1%).")
                .defineInRange("findChance", 0.01, 0.0, 1.0);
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
