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
    public static final ForgeConfigSpec.IntValue KINDLING_PER_TICK, KINDLING_REACH, RITUAL_TANK_REACH, GATHER_RANGE, PLENTY_COST;
    public static final ForgeConfigSpec.DoubleValue PLENTY_CHANCE;
    public static final ForgeConfigSpec.IntValue CORE_MOST_CONTAINERS, CORE_EXTRA_PYLONS, CORE_HANDFUL, CORE_DRAIN_EVERY, CORE_MOST_CHUNKS;
    public static final ForgeConfigSpec.IntValue HARVESTER_AREA, FELLER_AREA, FELLER_LOGS, RANCHER_AREA, RANCHER_MILK, SPRINKLER_AREA, SPRINKLER_WATER, WARD_COST;
    public static final ForgeConfigSpec.DoubleValue HARVESTER_SECONDS, FELLER_SECONDS, RANCHER_SECONDS, SPRINKLER_BOOST;
    public static final ForgeConfigSpec.BooleanValue FARM_SEASONS, WARD_ENABLED;
    public static final ForgeConfigSpec.IntValue WAND_MOST, WAND_BINS, GUN_REACH, ROPE_REACH, CHAIN_REACH, GRAPPLE_SHOTS, VOID_GRAPPLE_SHOTS;
    public static final ForgeConfigSpec.BooleanValue VOID_LINK_LOADS, CORE_EMPTIES_CONTAINERS, CORE_POWERS_MACHINES, QUARRY_SEALS, DEEP_DARK_POCKETS, OTHERSIDE_POCKETS, CAVES_POCKETS;
    /** How far the Core reaches with a Rough, Cut, Polished or Radiant Gem as its best. */
    public static final ForgeConfigSpec.IntValue[] GEM_REACH = new ForgeConfigSpec.IntValue[4];
    /** Steel, Moonsilver, Cinderite, Voidstone pillars. */
    public static final ForgeConfigSpec.IntValue[] PILLAR_AREA = new ForgeConfigSpec.IntValue[4], PILLAR_PICKAXES = new ForgeConfigSpec.IntValue[4];
    public static final ForgeConfigSpec.DoubleValue[] PILLAR_RESONANCE = new ForgeConfigSpec.DoubleValue[4], PILLAR_SPEED = new ForgeConfigSpec.DoubleValue[4];
    public static final ForgeConfigSpec.LongValue GEM_ROUGH, GEM_CUT, GEM_POLISHED, GEM_RADIANT;
    public static final ForgeConfigSpec.IntValue EXTRACTOR_REACH, EXTRACTOR_MOST, SLIVER_MB, BLOOM_MB, CLUSTER_MB, ATTUNE_RATE, RESONANCE_PER_MB, STREAM_REACH;
    public static final ForgeConfigSpec.BooleanValue ANVIL_BEAT;
    public static final ForgeConfigSpec.IntValue QUARRY_MOST_TUNNEL, QUARRY_TANK_REACH, QUARRY_MOST_OFFSET, QUARRY_WEAR_EVERY, TANK_COPPER, TANK_EMBERBRASS, TANK_MOONSILVER, TANK_CINDERITE, TANK_VOID, WISDOM_RANGE;

    // ---- the full pass (29 Dec) ----
    public static final ForgeConfigSpec.IntValue HEAT_REACH, HEAT_REACH_BLAZING, FORGE_MACHINES, SHAFT_WOOD, SHAFT_IRON;
    public static final ForgeConfigSpec.IntValue PUMP_REACH, PUMP_LAVA_BUCKETS, SAW_DUST;
    public static final ForgeConfigSpec.DoubleValue PUMP_WATER_SECONDS, PUMP_LAVA_SECONDS, SAW_PLANKS;
    public static final ForgeConfigSpec.BooleanValue PUMP_ENDLESS;

    public static final ForgeConfigSpec.BooleanValue ROTATION;
    public static final ForgeConfigSpec.DoubleValue ROTATION_SPEED, ENGINE_SPEED;
    public static final ForgeConfigSpec.DoubleValue CREATE_STRESS;
    public static final ForgeConfigSpec.DoubleValue CREATE_MIN_SPEED;

    public static final ForgeConfigSpec.IntValue SIFT_NUGGETS, SIFTER_NUGGETS, SIFT_BED, SIFT_STROKES;
    public static final ForgeConfigSpec.DoubleValue SIFT_FINDS, CRUSH_BONUS;

    public static final ForgeConfigSpec.IntValue BELT_LENGTH;
    public static final ForgeConfigSpec.IntValue BELTS_PER_WHEEL, MACHINES_PER_FLYWHEEL;
    /** By metal: copper, Emberbrass, Moonsilver, Cinderite, Voidstone. */
    public static final List<ForgeConfigSpec.IntValue> ITEM_PIPE_RATE, FLUID_PIPE_RATE;
    public static final ForgeConfigSpec.IntValue PIPE_DELAY;
    public static final ForgeConfigSpec.IntValue PIPE_PACE;
    public static final ForgeConfigSpec.IntValue PIPE_LENGTH;
    public static final ForgeConfigSpec.BooleanValue CONVEYOR_RIDERS;
    public static final ForgeConfigSpec.DoubleValue STILL_WATER;
    public static final ForgeConfigSpec.IntValue ASSEMBLER_RANGE, ASSEMBLER_SAVED, ASSEMBLER_MACHINES;
    public static final List<ForgeConfigSpec.IntValue> BIN_STACKS, BIN_TIMES;
    public static final ForgeConfigSpec.IntValue BIN_PACE, BIN_LOT;
    public static final ForgeConfigSpec.DoubleValue RECLAIM_SHARE, RECLAIM_XP, RECLAIM_WORN;
    public static final ForgeConfigSpec.BooleanValue VAT_MIXING, VAT_COOKING, VAT_BREWING, VAT_DYEING, VAT_DROP_IN;
    public static final ForgeConfigSpec.IntValue VAT_TANK, VAT_BREW_TICKS, VAT_DYE_TICKS;
    public static final ForgeConfigSpec.IntValue BLUEPRINT_LARGEST, BLUEPRINT_STORAGE_RANGE, BLUEPRINT_BUILDS_PER_SECOND;
    public static final ForgeConfigSpec.DoubleValue BLUEPRINT_FOUND_CHANCE;
    public static final ForgeConfigSpec.BooleanValue WORKSHOPS;
    public static final ForgeConfigSpec.IntValue RAIN_BARREL, RAIN_BARREL_TAP, KETTLE_SECONDS, POST_SECONDS;
    public static final ForgeConfigSpec.DoubleValue CYLINDER_CHANCE, BRUSH_CHANCE;
    /** How far apart the workshops are, in chunks: Overworld, Nether, End. */
    public static final List<ForgeConfigSpec.IntValue> WORKSHOP_SPACING;
    public static final ForgeConfigSpec.BooleanValue BLUEPRINT_KEEP_STORAGE, BLUEPRINT_CORE_BUILDS;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("assembler");
        ASSEMBLER_RANGE = b.comment("How far (in blocks, each way) the Assembler's storage can reach through touching storage. Item Pipes reach any distance.")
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
        ECHO_BLOOM_CHANCE = b.comment("Chance that a pocket has a Heart Crystal (it makes a Resonant Heart). Bonus pockets have one more often.")
                .defineInRange("echoBloomChance", 0.2, 0.0, 1.0);
        DEEP_DARK_POCKETS = b.comment("Larger pockets in the Deep Dark.").define("deepDarkBonus", true);
        OTHERSIDE_POCKETS = b.comment("The richest pockets, in Deeper and Darker's Otherside (when that mod is there).").define("othersideBonus", true);
        CAVES_POCKETS = b.comment("More pockets in the cave biomes of Alex's Caves (when that mod is there).").define("alexsCavesBonus", true);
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
        STREAM_REACH = b.comment("How many blocks the Attuner's stream of light reaches to find a tank for its Resonance.").defineInRange("streamReach", 12, 2, 32);
        b.pop();
        b.push("sigils");
        KINDLING_PER_TICK = b.comment("Resonance a Kindling sigil takes from tanks of Resonance nearby for each tick of fire (20 ticks = 1 second).",
                "At 2, a full Copper Tank (8,000) keeps one smelter burning about 3 minutes.").defineInRange("kindlingPerTick", 2, 0, 1000);
        KINDLING_REACH = b.comment("How many blocks away a Kindling sigil draws from tanks of Resonance.").defineInRange("kindlingReach", 8, 2, 32);
        GATHER_RANGE = b.comment("How many blocks away a Gathering Sigil pulls loose items into its storage.").defineInRange("gatheringRange", 8, 1, 32);
        PLENTY_CHANCE = b.comment("Chance a Plenty Sigil gives one more of what a Crusher, Sifter, Mixing Vat or Quarry makes.").defineInRange("plentyChance", 0.1, 0.0, 1.0);
        PLENTY_COST = b.comment("Resonance each extra item from a Plenty Sigil costs, taken from tanks of Resonance nearby.").defineInRange("plentyCost", 250, 0, 1000000);
        RITUAL_TANK_REACH = b.comment("How many blocks away the Rune Table draws Resonance for a ritual.").defineInRange("ritualTankReach", 6, 2, 32);
        b.pop();
        b.push("rune_core");
        b.push("gemReach");
        int[] far = {16, 24, 32, 48}; String[] gems = {"rough", "cut", "polished", "radiant"};
        for (int i = 0; i < 4; i++) GEM_REACH[i] = b.comment("How many blocks the Rune Core reaches when its best gem is a " + gems[i] + " one.").defineInRange(gems[i], far[i], 4, 128);
        b.pop();
        CORE_POWERS_MACHINES = b.comment("The Rune Core runs our machines in its range on Resonance (at the Kindling Sigil's cost) when no heat or turning reaches them.").define("powersMachines", true);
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
        b.push("bins");
        BIN_STACKS = List.of(b.comment("Stacks each drawer of a 1-drawer Bin holds.").defineInRange("stacksOneDrawer", 32, 1, 65536),
                b.comment("The same for a 2-drawer Bin.").defineInRange("stacksTwoDrawers", 16, 1, 65536), b.comment("The same for a 4-drawer Bin.").defineInRange("stacksFourDrawers", 8, 1, 65536));
        List<ForgeConfigSpec.IntValue> times = new java.util.ArrayList<>(); String[] metals = {"iron", "emberbrass", "moonsilver", "cinderite", "voidstone"};
        for (int i = 0; i < 5; i++) times.add(b.comment("How many times as much a Bin holds with the " + metals[i] + " Capacity Upgrade.").defineInRange(metals[i] + "Times", 2 << i, 1, 1024));
        BIN_TIMES = List.copyOf(times);
        BIN_PACE = b.comment("Ticks between each lot a Bin Controller puts away (20 ticks = 1 second).").defineInRange("controllerPace", 10, 1, 200);
        BIN_LOT = b.comment("How many items a Bin Controller takes from a backpack at a time.").defineInRange("controllerLot", 16, 1, 64);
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
        ROTATION = b.comment("Machines can be turned by a Hand Crank, a Water Wheel, an Emberforge with a Flywheel, or a Create shaft. Turning machines only work this way, so switching this off stops it.")
                .define("enabled", true);
        ROTATION_SPEED = b.comment("How fast a machine works when a Hand Crank, Water Wheel or Create shaft turns it (1 = the same as burning fuel). A machine with both uses whichever is faster.")
                .defineInRange("speed", 0.75, 0.05, 4.0);
        ENGINE_SPEED = b.comment("The same for an Emberforge with a Flywheel.")
                .defineInRange("flywheelSpeed", 1.0, 0.05, 4.0);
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
        MACHINES_PER_FLYWHEEL = b.comment("How many machines one Emberforge's Flywheel can turn, each at full speed.")
                .defineInRange("machinesPerFlywheel", 8, 1, 64);
        b.pop();
        b.push("power");
        HEAT_REACH = b.comment("How many Heat Pipes away an Emberforge heats a fire machine.").defineInRange("heatPipeReach", 16, 1, 256);
        HEAT_REACH_BLAZING = b.comment("The same while it burns a Blazing Charge.").defineInRange("heatPipeReachBlazing", 24, 1, 256);
        FORGE_MACHINES = b.comment("How many fire machines one Emberforge can heat.").defineInRange("forgeMachines", 6, 1, 64);
        SHAFT_WOOD = b.comment("How many Wooden Shafts a turning line can run through.").defineInRange("shaftLengthWood", 16, 1, 256);
        SHAFT_IRON = b.comment("How many Iron Shafts a turning line can run through.").defineInRange("shaftLengthIron", 32, 1, 256);
        b.pop();
        b.push("sawmill");
        SAW_PLANKS = b.comment("Planks a Sawmill makes from a log, compared with crafting (1.5 = 6 planks instead of 4).").defineInRange("planks", 1.5, 1.0, 16.0);
        SAW_DUST = b.comment("Sawdust from each log.").defineInRange("sawdust", 1, 0, 16);
        b.pop();
        b.push("pump");
        PUMP_REACH = b.comment("How many blocks away the Pump reaches a liquid.").defineInRange("reach", 8, 1, 32);
        PUMP_LAVA_BUCKETS = b.comment("Buckets a lava source gives before it's used up.").defineInRange("lavaPerSource", 2, 1, 64);
        PUMP_WATER_SECONDS = b.comment("Seconds each bucket of water (or any liquid but lava) takes.").defineInRange("waterSeconds", 1.0, 0.05, 60.0);
        PUMP_LAVA_SECONDS = b.comment("Seconds each bucket of lava takes.").defineInRange("lavaSeconds", 4.0, 0.05, 60.0);
        PUMP_ENDLESS = b.comment("Water from a 2x2 pool or larger never runs out.").define("endlessWaterPool", true);
        b.pop();
        b.push("conveyor");
        CONVEYOR_RIDERS = b.comment("Conveyor Belts carry mobs and players along where they're level or sloped (sneak to stand still).")
                .define("carriesRiders", true);
        b.pop();
        b.push("itemPipes");
        ITEM_PIPE_RATE = rates(b, "Items a second through %s Item Pipes. A run is as fast as its slowest pipe.", "itemsPerSecond", new int[]{16, 32, 64, 128, 256}, 4096);
        FLUID_PIPE_RATE = rates(b, "Buckets a second through %s Fluid Pipes.", "bucketsPerSecond", new int[]{1, 2, 4, 8, 16}, 1024);
        PIPE_DELAY = b.comment("Ticks between one lot and the next (20 = one second).")
                .defineInRange("ticksBetween", 10, 1, 200);
        PIPE_PACE = b.comment("Ticks items take to cross one pipe.")
                .defineInRange("ticksPerPipe", 5, 1, 40);
        PIPE_LENGTH = b.comment("The most pipes an Output end looks through for somewhere to put its items.")
                .defineInRange("maxPipes", 256, 8, 4096);
        b.pop();
        b.push("farming");
        HARVESTER_AREA = b.comment("How many blocks across the area in front of a Harvester is.").defineInRange("harvesterArea", 9, 1, 33);
        HARVESTER_SECONDS = b.comment("Seconds a Harvester takes over each crop, at the plain turning speed.").defineInRange("harvesterSeconds", 0.5, 0.05, 600);
        FELLER_AREA = b.comment("How many blocks across the area in front of a Tree Feller is.").defineInRange("treeFellerArea", 10, 1, 33);
        FELLER_SECONDS = b.comment("Seconds a Tree Feller takes over each tree, at the plain turning speed.").defineInRange("treeFellerSeconds", 30.0, 0.5, 3600);
        FELLER_LOGS = b.comment("The most logs a tree may have for a Tree Feller to cut it.").defineInRange("treeFellerMostLogs", 512, 8, 8192);
        RANCHER_AREA = b.comment("How many blocks across the area around a Rancher is.").defineInRange("rancherArea", 15, 1, 65);
        RANCHER_SECONDS = b.comment("Seconds a Rancher takes over each job, at the plain turning speed.").defineInRange("rancherSeconds", 5.0, 0.1, 600);
        RANCHER_MILK = b.comment("Seconds before a Rancher milks the same animal again.").defineInRange("milkEverySeconds", 300, 1, 86400);
        SPRINKLER_AREA = b.comment("How many blocks across the area around a Sprinkler is.").defineInRange("sprinklerArea", 9, 1, 33);
        SPRINKLER_BOOST = b.comment("Chance each second that a Sprinkler gives each plant in its area one more chance to grow (without one it gets about 0.015).").defineInRange("sprinklerBoost", 0.03, 0, 1);
        SPRINKLER_WATER = b.comment("Water a Sprinkler uses a second, in mB.").defineInRange("sprinklerWater", 10, 0, 1000);
        FARM_SEASONS = b.comment("With Serene Seasons, a Sprinkler only helps crops that are in season.").define("followSereneSeasons", true);
        b.pop();
        b.push("weather_ward");
        WARD_ENABLED = b.comment("Weather Wards work (they need AOF Weather).").define("enabled", true);
        WARD_COST = b.comment("Resonance a Weather Ward takes a minute (two and three times as much for the larger ones).").defineInRange("resonancePerMinute", 100, 0, 1000000);
        b.pop();
        b.push("gear");
        WAND_MOST = b.comment("The Builder's Wand's biggest square, in blocks across.").defineInRange("wandMostSize", 9, 3, 15);
        WAND_BINS = b.comment("How many blocks away the Builder's Wand takes blocks from Bins.").defineInRange("wandBinReach", 16, 0, 64);
        GUN_REACH = b.comment("How many blocks a Grapple Gun shoots. Reach adds 8 a level, never past the end of the rope.").defineInRange("gunReach", 24, 4, 128);
        ROPE_REACH = b.comment("How long a Grapple Rope is, in blocks.").defineInRange("ropeReach", 32, 4, 128);
        CHAIN_REACH = b.comment("How long a Chain Line is, in blocks.").defineInRange("chainLineReach", 48, 4, 128);
        GRAPPLE_SHOTS = b.comment("Shots a Grapple Gun lasts.").defineInRange("grappleDurability", 750, 1, 100000);
        VOID_GRAPPLE_SHOTS = b.comment("Shots a Voidstone Grapple Gun lasts.").defineInRange("voidGrappleDurability", 2000, 1, 100000);
        b.pop();
        b.push("void_link");
        VOID_LINK_LOADS = b.comment("Each Void Link keeps its own chunk loaded while both links of its pair are placed.").define("keepsChunkLoaded", true);
        b.pop();
        b.push("quarry");
        QUARRY_MOST_TUNNEL = b.comment("The deepest it may be set to dig; also how far a Quarry on a wall tunnels when set to Bedrock.").defineInRange("mostDepth", 128, 1, 512);
        String[] pillars = {"steel", "moonsilver", "cinderite", "voidstone"}; int[] area = {16, 32, 48, 96}, most = {3, 6, 9, 12}; double[] cost = {2, 1.5, 1, 0.5}, fast = {1, 1.25, 1.5, 2};
        for (int i = 0; i < 4; i++) {
            b.comment("With " + pillars[i] + " pillars. The weakest of the four pillars sets the tier.").push(pillars[i] + "Pillars");
            PILLAR_AREA[i] = b.comment("The widest and longest the area may be, in blocks.").defineInRange("area", area[i], 1, 256);
            PILLAR_PICKAXES[i] = b.comment("Pickaxes working at once.").defineInRange("pickaxes", most[i], 1, 64);
            PILLAR_RESONANCE[i] = b.comment("Resonance each block takes (Efficiency Upgrades take 15% off each).").defineInRange("resonancePerBlock", cost[i], 0, 10000);
            PILLAR_SPEED[i] = b.comment("How fast each pickaxe works.").defineInRange("speed", fast[i], 0.1, 20);
            b.pop();
        }
        QUARRY_SEALS = b.comment("Water and lava in the area turn to cobblestone as it digs down, and the walls are sealed where liquid touches them.").define("sealLiquids", true);
        QUARRY_TANK_REACH = b.comment("How many blocks from the Quarry Controller it looks for tanks of Resonance.").defineInRange("tankReach", 8, 2, 32);
        QUARRY_MOST_OFFSET = b.comment("The farthest the area may start from the Quarry Controller, in blocks.").defineInRange("mostOffset", 10, 1, 32);
        QUARRY_WEAR_EVERY = b.comment("The pickaxe loses 1 durability for every this many blocks (Unbreaking stretches it; it stops at 1 durability left, never breaking).")
                .defineInRange("blocksPerDurability", 6, 1, 1000);
        b.pop();
        b.push("tanks");
        TANK_COPPER = b.comment("Buckets a Copper Tank holds.").defineInRange("copperBuckets", 8, 1, 10000);
        TANK_EMBERBRASS = b.comment("Buckets an Emberbrass Tank holds.").defineInRange("emberbrassBuckets", 32, 1, 10000);
        TANK_MOONSILVER = b.comment("Buckets a Moonsilver Tank holds.").defineInRange("moonsilverBuckets", 128, 1, 10000);
        TANK_CINDERITE = b.comment("Buckets a Cinderite Tank holds.").defineInRange("cinderiteBuckets", 512, 1, 100000);
        TANK_VOID = b.comment("Buckets a Void-bound Tank holds.").defineInRange("voidBuckets", 2048, 1, 1000000);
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
        b.push("decor");
        RAIN_BARREL_TAP = b.comment("Water a Rain Barrel's open tap pours into a tank each second, in mB. (A cauldron gains one level a second.)").defineInRange("rainBarrelTap", 400, 4, 4000);
        RAIN_BARREL = b.comment("Water a Rain Barrel gathers each time rain is counted on it, in mB (about every three and a half minutes of rain; it holds 4000).").defineInRange("rainBarrelFill", 1000, 1, 4000);
        KETTLE_SECONDS = b.comment("Seconds a Kettle takes to brew over heat.").defineInRange("kettleSeconds", 20, 1, 3600);
        POST_SECONDS = b.comment("Seconds a letter takes to arrive once it's in a Mailbox.").defineInRange("postSeconds", 60, 0, 86400);
        CYLINDER_CHANCE = b.comment("Chance for each chest that can hold a Music Cylinder to have one (0.08 = 8%). Which chests: loot_modifiers/music_cylinders.json.").defineInRange("cylinderChance", 0.08, 0.0, 1.0);
        BRUSH_CHANCE = b.comment("Chance for a block brushed in a ruin to give an old artificer's things (Gear Fragments, Old Cylinders, Lost Blueprints) in place of what was in it (0.12 = 12%). Which ruins: loot_modifiers/brushing_finds.json.").defineInRange("brushChance", 0.12, 0.0, 1.0);
        b.pop();
        b.push("workshops");
        WORKSHOPS = b.comment("Abandoned workshops are built in new chunks. Which biomes they stand in and what's in their chests are data files: tags/worldgen/biome/has_workshop_* and loot_tables/chests/workshop_*.").define("enabled", true);
        WORKSHOP_SPACING = List.of(b.comment("How far apart the Overworld's workshops are, in chunks (on average; only spots that suit one get it).").defineInRange("overworldSpacing", 32, 4, 1024),
                b.comment("The same for the Nether's.").defineInRange("netherSpacing", 10, 4, 1024), b.comment("The same for the End's.").defineInRange("endSpacing", 24, 4, 1024));
        b.pop();
        b.push("blueprints");
        BLUEPRINT_LARGEST = b.comment("The longest side of a box the Blueprint Quill can draw, in blocks.").defineInRange("largestBox", 100, 4, 100);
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

    private static List<ForgeConfigSpec.IntValue> rates(ForgeConfigSpec.Builder b, String text, String key, int[] def, int most) {
        String[] metals = {"Copper", "Emberbrass", "Moonsilver", "Cinderite", "Voidstone"}; List<ForgeConfigSpec.IntValue> out = new java.util.ArrayList<>();
        b.push(key);
        for (int i = 0; i < metals.length; i++) out.add(b.comment(String.format(text, metals[i])).defineInRange(metals[i].toLowerCase(java.util.Locale.ROOT), def[i], 1, most));
        b.pop();
        return List.copyOf(out);
    }

    /** The seasoning step for a machine that has made {@code made} items (0 to the number of steps). */
    public static int seasoning(long made) {
        int s = 0;
        for (int need : SEASONING_STEPS.get()) if (made >= need) s++;
        return s;
    }

}
