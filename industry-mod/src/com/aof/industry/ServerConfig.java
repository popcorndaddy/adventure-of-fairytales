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
    public static final ForgeConfigSpec.BooleanValue SEASONING;
    public static final ForgeConfigSpec.ConfigValue<List<? extends Integer>> SEASONING_STEPS;
    public static final ForgeConfigSpec.DoubleValue SEASONING_BONUS;
    public static final ForgeConfigSpec.IntValue ANVIL_POINTS;
    public static final ForgeConfigSpec.BooleanValue POCKETS;
    public static final ForgeConfigSpec.IntValue POCKET_RARITY, COMPASS_REACH, SPECTACLES_RANGE, SPECTACLES_CRYSTALS;
    public static final ForgeConfigSpec.DoubleValue ECHO_BLOOM_CHANCE, RESONANCE_GROWTH;
    public static final ForgeConfigSpec.DoubleValue EXTRACTOR_DRAW;
    public static final ForgeConfigSpec.IntValue KINDLING_PER_TICK, KINDLING_REACH, RITUAL_CELL_REACH, GATHER_RANGE, PLENTY_COST;
    public static final ForgeConfigSpec.DoubleValue PLENTY_CHANCE;
    public static final ForgeConfigSpec.IntValue CORE_RANGE, LANTERN_RANGE, CORE_MOST_CONTAINERS, CORE_EXTRA_PYLONS, CORE_HANDFUL, CORE_DRAIN_EVERY, CORE_MOST_CHUNKS;
    public static final ForgeConfigSpec.BooleanValue CORE_EMPTIES_CONTAINERS;
    public static final ForgeConfigSpec.LongValue GEM_ROUGH, GEM_CUT, GEM_POLISHED, GEM_RADIANT;
    public static final ForgeConfigSpec.IntValue EXTRACTOR_REACH, EXTRACTOR_MOST, SLIVER_MB, BLOOM_MB, CLUSTER_MB, ATTUNE_RATE, RESONANCE_PER_MB, CELL_CAPACITY, STREAM_REACH;
    public static final ForgeConfigSpec.BooleanValue ANVIL_BEAT;
    public static final ForgeConfigSpec.IntValue QUARRY_MOST_SIZE, QUARRY_MOST_TUNNEL, QUARRY_RESONANCE, QUARRY_CELL_REACH, QUARRY_MOST_OFFSET, QUARRY_WEAR_EVERY, TANK_COPPER, TANK_EMBERBRASS, TANK_MOONSILVER, WISDOM_RANGE;

    public static final ForgeConfigSpec.BooleanValue ROTATION;
    public static final ForgeConfigSpec.DoubleValue ROTATION_SPEED, ENGINE_SPEED;
    public static final ForgeConfigSpec.DoubleValue CREATE_STRESS;
    public static final ForgeConfigSpec.DoubleValue CREATE_MIN_SPEED;

    public static final ForgeConfigSpec.IntValue SIFT_NUGGETS, SIFTER_NUGGETS, SIFT_BED, SIFT_STROKES;
    public static final ForgeConfigSpec.DoubleValue SIFT_FINDS, CRUSH_BONUS;

    public static final ForgeConfigSpec.IntValue BELT_LENGTH;
    public static final ForgeConfigSpec.IntValue BELTS_PER_WHEEL;
    public static final ForgeConfigSpec.IntValue PIPE_ITEMS;
    public static final ForgeConfigSpec.IntValue PIPE_DELAY;
    public static final ForgeConfigSpec.IntValue PIPE_PACE;
    public static final ForgeConfigSpec.IntValue PIPE_LENGTH;
    public static final ForgeConfigSpec.BooleanValue CONVEYOR_RIDERS;
    public static final ForgeConfigSpec.DoubleValue STILL_WATER;
    public static final ForgeConfigSpec.IntValue ASSEMBLER_RANGE, ASSEMBLER_SAVED, ASSEMBLER_MACHINES;
    public static final ForgeConfigSpec.IntValue SORTER_PACE, SORTER_LOT, SORTER_REACH;
    public static final ForgeConfigSpec.DoubleValue RECLAIM_SHARE, RECLAIM_XP, RECLAIM_WORN;
    public static final ForgeConfigSpec.BooleanValue VAT_MIXING, VAT_COOKING, VAT_BREWING, VAT_DYEING, VAT_DROP_IN;
    public static final ForgeConfigSpec.IntValue VAT_TANK, VAT_BREW_TICKS, VAT_DYE_TICKS;
    public static final ForgeConfigSpec.IntValue BLUEPRINT_LARGEST, BLUEPRINT_STORAGE_RANGE, BLUEPRINT_BUILDS_PER_SECOND;
    public static final ForgeConfigSpec.DoubleValue BLUEPRINT_FOUND_CHANCE;
    public static final ForgeConfigSpec.BooleanValue BLUEPRINT_KEEP_STORAGE, BLUEPRINT_CORE_BUILDS;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("assembler");
        ASSEMBLER_RANGE = b.comment("How far (in blocks, each way) the Assembler's storage can reach through touching storage and Storage Bridges.")
                .defineInRange("storageRange", 16, 1, 64);
        ASSEMBLER_MACHINES = b.comment("How far (in blocks, each way) the Assembler finds machines to use by itself, ours and other mods'. It only uses a machine while it's idle.")
                .defineInRange("machineRange", 24, 1, 64);
        ASSEMBLER_SAVED = b.comment("How many recipes each Assembler can save.")
                .defineInRange("savedRecipes", 20, 0, 64);
        b.pop();
        b.push("reclaimer");
        RECLAIM_SHARE = b.comment("Share of an item's crafting materials the Reclaimer gives back at full health (less as it wears).")
                .defineInRange("materials", 0.75, 0.0, 1.0);
        RECLAIM_XP = b.comment("Share of what its enchantments cost that comes back as experience.")
                .defineInRange("experience", 0.5, 0.0, 2.0);
        RECLAIM_WORN = b.comment("Below this much durability an item is badly worn: socketed gems come back one rarity lower (with a warning first).")
                .defineInRange("wornBelow", 0.25, 0.0, 1.0);
        b.pop();
        b.push("mixing_vat");
        VAT_MIXING = b.comment("The Mixing Vat runs Create's mixing recipes (when Create is installed), at Create's own cost and yield.")
                .define("createMixing", true);
        VAT_COOKING = b.comment("The Mixing Vat runs Farmer's Delight's cooking pot recipes (when it is installed), at the pot's own cost and yield.")
                .define("cookingPot", true);
        VAT_BREWING = b.comment("The Mixing Vat brews potions, at a brewing stand's cost: one ingredient for up to three bottles, one blaze powder for 20 brews.")
                .define("brewing", true);
        VAT_DYEING = b.comment("The Mixing Vat dyes things in water, at vanilla's cost (one dye for what one crafting recipe dyes).")
                .define("dyeing", true);
        VAT_DROP_IN = b.comment("Items dropped into the Mixing Vat go in, as well as items put in by hand or by pipe.")
                .define("dropItemsIn", true);
        VAT_TANK = b.comment("How much liquid the Mixing Vat holds, in millibuckets (1000 = one bucket = three potions).")
                .defineInRange("capacity", 4000, 1000, 64000);
        VAT_BREW_TICKS = b.comment("Ticks one brew takes (a brewing stand takes 400).")
                .defineInRange("brewTicks", 400, 20, 2400);
        VAT_DYE_TICKS = b.comment("Ticks one lot of dyeing takes (all it can dye at once).")
                .defineInRange("dyeTicks", 60, 10, 1200);
        b.pop();
        b.push("resonance");
        POCKETS = b.comment("Resonance pockets generate in new Overworld chunks (y -50 to 20; the height is in the data pack's placed feature).")
                .define("pockets", true);
        POCKET_RARITY = b.comment("About one pocket in this many chunks (amethyst geodes are one in 24).")
                .defineInRange("pocketRarity", 25, 1, 1000);
        ECHO_BLOOM_CHANCE = b.comment("Chance that a pocket has an Echo Bloom (it drops a Resonant Heart).")
                .defineInRange("echoBloomChance", 0.2, 0.0, 1.0);
        RESONANCE_GROWTH = b.comment("Chance that a Budding Resonance grows a crystal stage when it gets a random tick (budding amethyst: 0.2).")
                .defineInRange("growthChance", 0.2, 0.0, 1.0);
        COMPASS_REACH = b.comment("How many chunks away the Resonance Compass finds a pocket.")
                .defineInRange("compassReach", 6, 1, 16);
        SPECTACLES_RANGE = b.comment("How many blocks away the Inspector's Spectacles outline what an Assembler reaches.")
                .defineInRange("spectaclesRange", 16, 4, 64);
        SPECTACLES_CRYSTALS = b.comment("How many blocks away the Inspector's Spectacles show Resonance crystals through stone, with what each holds.")
                .defineInRange("spectaclesCrystalRange", 16, 4, 48);
        EXTRACTOR_REACH = b.comment("How many blocks away the Resonance Extractor draws from crystals.").defineInRange("extractorReach", 6, 2, 12);
        EXTRACTOR_DRAW = b.comment("mB of Raw Resonance the Extractor draws from each crystal every tick (20 ticks = 1 second).")
                .defineInRange("extractorDraw", 0.5, 0.01, 100.0);
        EXTRACTOR_MOST = b.comment("Most crystals the Extractor draws from at once (the nearest first).").defineInRange("extractorMostCrystals", 8, 1, 64);
        SLIVER_MB = b.comment("mB of Raw Resonance a Resonance Sliver holds.").defineInRange("sliverHolds", 250, 0, 100000);
        BLOOM_MB = b.comment("mB of Raw Resonance a Resonance Bloom holds.").defineInRange("bloomHolds", 600, 0, 100000);
        CLUSTER_MB = b.comment("mB of Raw Resonance a Resonance Cluster holds.").defineInRange("clusterHolds", 1500, 0, 100000);
        ATTUNE_RATE = b.comment("Resonance the Attuner makes each tick (20 ticks = 1 second).").defineInRange("attuneRate", 50, 1, 10000);
        RESONANCE_PER_MB = b.comment("Resonance made from each mB of Raw Resonance.").defineInRange("resonancePerMb", 25, 1, 1000);
        CELL_CAPACITY = b.comment("Resonance one Resonance Cell holds.").defineInRange("cellCapacity", 50000, 1000, 10_000_000);
        STREAM_REACH = b.comment("How many blocks the Attuner's stream of light reaches to find a Cell.").defineInRange("streamReach", 12, 2, 32);
        b.pop();
        b.push("sigils");
        KINDLING_PER_TICK = b.comment("Resonance a Kindling sigil takes from the Cells for each tick of fire (20 ticks = 1 second).",
                "At 2, a Cell of 50,000 keeps one smelter burning about 20 minutes.").defineInRange("kindlingPerTick", 2, 0, 1000);
        KINDLING_REACH = b.comment("How many blocks away a Kindling sigil draws from Resonance Cells.").defineInRange("kindlingReach", 8, 2, 32);
        GATHER_RANGE = b.comment("How many blocks away a Gathering Sigil pulls loose items into its storage.").defineInRange("gatheringRange", 8, 1, 32);
        PLENTY_CHANCE = b.comment("Chance a Plenty Sigil gives one more of what a Crusher, Sifter, Mixing Vat or Quarry makes.").defineInRange("plentyChance", 0.1, 0.0, 1.0);
        PLENTY_COST = b.comment("Resonance each extra item from a Plenty Sigil costs, taken from Cells nearby.").defineInRange("plentyCost", 250, 0, 1000000);
        RITUAL_CELL_REACH = b.comment("How many blocks away the Rune Table draws Resonance for a ritual.").defineInRange("ritualCellReach", 6, 2, 32);
        b.pop();
        b.push("rune_core");
        CORE_RANGE = b.comment("How many blocks around it the Rune Core reaches chests and other storage.").defineInRange("range", 24, 4, 64);
        LANTERN_RANGE = b.comment("How many blocks around it a Wisp Lantern reaches. A lantern works when it is in reach of the Core",
                "or of another working lantern, so a chain of them carries the Core's reach across a base.").defineInRange("lanternRange", 12, 2, 48);
        CORE_MOST_CONTAINERS = b.comment("The most chests and other storage one Rune Core joins (0 = no limit).").defineInRange("mostContainers", 256, 0, 4096);
        CORE_EXTRA_PYLONS = b.comment("Extra Core Pylons one Rune Core takes, placed anywhere in its range, besides the four of its floor; each one's gem adds room (0 = none).").defineInRange("extraPylons", 8, 0, 64);
        CORE_MOST_CHUNKS = b.comment("The most chunks an awake Rune Core keeps loaded, so it works while you're away: its own, then those holding its storage and machines, nearest first (0 = none).")
                .defineInRange("mostLoadedChunks", 25, 0, 256);
        CORE_EMPTIES_CONTAINERS = b.comment("Whether the Rune Core slowly moves items out of joined chests into its pylon gems, so that",
                "in time it becomes your storage. Chests you mark to keep with the Artificer's Wrench are never emptied.").define("emptiesContainers", true);
        CORE_HANDFUL = b.comment("How many items the Rune Core moves from a chest into its gems at a time.").defineInRange("handful", 16, 1, 64);
        CORE_DRAIN_EVERY = b.comment("Ticks between those moves (20 ticks = 1 second).").defineInRange("drainEvery", 10, 1, 200);
        GEM_ROUGH = b.comment("Items a Rough Gem holds (each gem holds up to 63 kinds of item).").defineInRange("roughGem", 8_000L, 64L, Long.MAX_VALUE / 8);
        GEM_CUT = b.comment("Items a Cut Gem holds.").defineInRange("cutGem", 32_000L, 64L, Long.MAX_VALUE / 8);
        GEM_POLISHED = b.comment("Items a Polished Gem holds.").defineInRange("polishedGem", 128_000L, 64L, Long.MAX_VALUE / 8);
        GEM_RADIANT = b.comment("Items a Radiant Gem holds.").defineInRange("radiantGem", 512_000L, 64L, Long.MAX_VALUE / 8);
        b.pop();
        b.push("sorting_station");
        SORTER_PACE = b.comment("Ticks between the Sorting Station sending one lot (20 ticks = 1 second).")
                .defineInRange("pace", 10, 2, 200);
        SORTER_LOT = b.comment("How many items the Sorting Station sends at a time.")
                .defineInRange("lot", 16, 1, 64);
        SORTER_REACH = b.comment("How many belt pieces the Sorting Station follows to find where a belt line ends.")
                .defineInRange("beltReach", 128, 8, 1024);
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
        STILL_WATER = b.comment("How fast still water (a pond or lake) turns a Water Wheel, compared with running water. 0.8 makes a still wheel run machines at 60% speed.")
                .defineInRange("stillWater", 0.8, 0.0, 1.0);
        BELT_LENGTH = b.comment("The longest a Drive Belt can stretch, in blocks. A longer run needs a Belt Post.")
                .defineInRange("beltLength", 5, 1, 32);
        BELTS_PER_WHEEL = b.comment("How many machines one Water Wheel can turn, each at full speed.")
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
        b.push("quarry");
        QUARRY_MOST_SIZE = b.comment("The widest and longest the Arcane Quarry's area may be, in blocks.").defineInRange("mostSize", 64, 1, 256);
        QUARRY_MOST_TUNNEL = b.comment("The deepest it may be set to dig; also how far a Quarry on a wall tunnels when set to Bedrock.").defineInRange("mostDepth", 128, 1, 512);
        QUARRY_RESONANCE = b.comment("Resonance each block takes from the Cells (Efficiency Upgrades take 15% off each).",
                "At 2, a Cell of 50,000 digs about 25,000 blocks.").defineInRange("resonancePerBlock", 2, 0, 10000);
        QUARRY_CELL_REACH = b.comment("How many blocks from the Quarry Controller it looks for Cells.").defineInRange("cellReach", 8, 2, 32);
        QUARRY_MOST_OFFSET = b.comment("The farthest the area may start from the Quarry Controller, in blocks.").defineInRange("mostOffset", 10, 1, 32);
        QUARRY_WEAR_EVERY = b.comment("The pickaxe loses 1 durability for every this many blocks (Unbreaking stretches it; it stops at 1 durability left, never breaking).")
                .defineInRange("blocksPerDurability", 6, 1, 1000);
        b.pop();
        b.push("tanks");
        TANK_COPPER = b.comment("Buckets a Copper Tank holds.").defineInRange("copperBuckets", 8, 1, 10000);
        TANK_EMBERBRASS = b.comment("Buckets an Emberbrass Tank holds.").defineInRange("emberbrassBuckets", 32, 1, 10000);
        TANK_MOONSILVER = b.comment("Buckets a Moonsilver Tank holds.").defineInRange("moonsilverBuckets", 128, 1, 10000);
        WISDOM_RANGE = b.comment("How many blocks a tank with a Wisdom Sigil reaches for experience: machines' work, the Quarry and loose orbs.").defineInRange("wisdomRange", 8, 2, 32);
        b.pop();
        b.push("sifting");
        CRUSH_BONUS = b.comment("Chance for each raw ore in a Crusher to give a second Crushed Ore.")
                .defineInRange("crusherBonusChance", 0.35, 0.0, 1.0);
        SIFT_NUGGETS = b.comment("Nuggets from each crushed ore brushed on a Sifting Table. The sifted ore itself still smelts into 1 ingot.")
                .defineInRange("nuggetsByHand", 4, 0, 64);
        SIFTER_NUGGETS = b.comment("Nuggets from each crushed ore in a Sifter.")
                .defineInRange("nuggetsInSifter", 3, 0, 64);
        SIFT_BED = b.comment("The most crushed ore a Sifting Table holds at once.")
                .defineInRange("tableHolds", 8, 1, 64);
        SIFT_STROKES = b.comment("Brush strokes to clear the table. A vanilla brush makes 2 a second; better brushes are faster.")
                .defineInRange("strokes", 8, 1, 100);
        SIFT_FINDS = b.comment("Chance for each crushed ore brushed by hand to turn up a find (0.03 = 3%). A Sifter finds half as often, and never the very rare finds.")
                .defineInRange("findChance", 0.03, 0.0, 1.0);
        b.pop();
        b.push("blueprints");
        BLUEPRINT_LARGEST = b.comment("The longest side of a box the Blueprint Quill can draw, in blocks.").defineInRange("largestBox", 32, 4, 64);
        BLUEPRINT_STORAGE_RANGE = b.comment("How far (in blocks, each way) the Blueprint Table counts your storage for its materials list. In a Rune Core's range it counts the Core's whole storage instead.")
                .defineInRange("storageRange", 16, 1, 64);
        BLUEPRINT_BUILDS_PER_SECOND = b.comment("Blocks an awake Rune Core sends out to a Builder's Stake each second.").defineInRange("coreBuildsPerSecond", 4, 1, 20);
        BLUEPRINT_FOUND_CHANCE = b.comment("Chance for each chest that can hold one of the found-only Blueprints (Wizard's Tower, Great Hall, Castle Keep, Hilltop Chapel) to have one (0.04 = 4%).")
                .defineInRange("foundChance", 0.04, 0.0, 1.0);
        BLUEPRINT_KEEP_STORAGE = b.comment("Blueprints drawn with the Quill keep chests and barrels too (never what's in them).").define("keepStorageBlocks", false);
        BLUEPRINT_CORE_BUILDS = b.comment("An awake Rune Core builds the Builder's Stakes in its range from its storage.").define("coreBuilds", true);
        b.pop();
        SPEC = b.build();
    }

    /** The seasoning step for a machine that has made {@code made} items (0 to the number of steps). */
    public static int seasoning(long made) {
        int s = 0;
        for (int need : SEASONING_STEPS.get()) if (made >= need) s++;
        return s;
    }

}
