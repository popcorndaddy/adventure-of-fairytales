package com.aof.mysticalbees;

import net.minecraftforge.common.ForgeConfigSpec;

public final class MBConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue VISIT_RADIUS;
    public static final ForgeConfigSpec.IntValue VISIT_COOLDOWN;
    public static final ForgeConfigSpec.IntValue HOVER_TICKS;
    public static final ForgeConfigSpec.IntValue MARK_EXPIRY;
    public static final ForgeConfigSpec.DoubleValue BLOOM_CHANCE, BLOOM_CHANCE_HONEYBLOOM;
    public static final ForgeConfigSpec.DoubleValue CHAIN_DAMAGE, CHAIN_RADIUS, SLAM_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue TIER12, TIER3, TIER4, TIER5, TIER6;
    public static final ForgeConfigSpec.IntValue THRIVE_TICKS, VARIETY_RADIUS, VARIETY_KINDS, THRIVE_POINTS;
    public static final ForgeConfigSpec.DoubleValue VARIETY_MULTIPLIER, EXTRA_GROWTH_CHANCE, THRIVING_ESSENCE_CHANCE;
    public static final ForgeConfigSpec.BooleanValue VANILLA_CROPS;
    public static final ForgeConfigSpec.BooleanValue RITUAL_SCREEN_EFFECTS;
    public static final ForgeConfigSpec.DoubleValue WREATH_CHANCE, ESSENCE_PER_TIER, BLOOM_MULTIPLIER, GREATER_WREATH_CHANCE, GREATER_BLOOM_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue POLLEN_DROP;
    public static final ForgeConfigSpec.IntValue MEADOW_NEST_CHUNKS;
    public static final ForgeConfigSpec.IntValue BLOOM_NEST_CHUNKS;
    public static final ForgeConfigSpec.IntValue GLOW_NEST_CHUNKS;
    public static final ForgeConfigSpec.IntValue RIME_NEST_CHUNKS;
    public static final ForgeConfigSpec.IntValue GALE_NEST_CHUNKS;
    public static final ForgeConfigSpec.IntValue CINDER_NEST_CHUNKS, GRAVE_NEST_CHUNKS, ECHO_NEST_CHUNKS, MOON_NEST_CHUNKS, THUNDER_NEST_CHUNKS,
            EMBER_NEST_CHUNKS, FROST_NEST_CHUNKS, GROVE_NEST_CHUNKS, WRAITH_NEST_CHUNKS;
    public static final ForgeConfigSpec.IntValue THOR_ODDS;
    public static final ForgeConfigSpec.IntValue JACK_FROST_ODDS;
    public static final ForgeConfigSpec.IntValue MAY_QUEEN_ODDS;
    public static final ForgeConfigSpec.IntValue PROMETHEUS_ODDS;
    public static final ForgeConfigSpec.IntValue PHOENIX_ODDS;
    public static final ForgeConfigSpec.IntValue HORSEMAN_ODDS;
    public static final ForgeConfigSpec.IntValue HORSEMAN_OCTOBER_ODDS;
    public static final ForgeConfigSpec.IntValue LITTLE_WARDEN_ODDS;
    public static final ForgeConfigSpec.IntValue SNOW_QUEEN_ODDS, SLEEPYHEAD_ODDS, MUMMY_ODDS, GREEN_KNIGHT_ODDS, BANSHEE_ODDS, ELDER_WYRM_ODDS;
    public static final ForgeConfigSpec.DoubleValue SWARM_CHANCE;
    public static final ForgeConfigSpec.IntValue CLIMATE_BLOCK_RANGE;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("bees");
        VISIT_RADIUS = b.comment("How far (blocks) a bee looks for a Mystical Agriculture crop to visit").defineInRange("visitRadius", 6, 2, 12);
        VISIT_COOLDOWN = b.comment("Ticks a bee waits between crop visits (20 ticks = 1 second)").defineInRange("visitCooldownTicks", 600, 40, 12000);
        HOVER_TICKS = b.comment("Ticks a bee hovers over a crop to pollinate it").defineInRange("hoverTicks", 40, 10, 200);
        MARK_EXPIRY = b.comment("Ticks a pollination mark lasts before it fades (24000 = one Minecraft day)").defineInRange("markExpiryTicks", 72000, 1200, 1000000);
        b.pop();
        b.push("harvest");
        BLOOM_CHANCE = b.comment("Chance a vanilla bee's visit to an Inferium crop gives Bloom Pollen at harvest").defineInRange("bloomPollenChance", 0.25, 0, 1);
        BLOOM_CHANCE_HONEYBLOOM = b.comment("Chance a vanilla bee's visit to a Honeybloom crop gives Bloom Pollen").defineInRange("bloomPollenChanceHoneybloom", 0.40, 0, 1);
        TIER12 = b.comment("Chance of +1 essence when the matching bee pollinated a tier 1-2 crop").defineInRange("matchChanceTier1to2", 0.45, 0, 1);
        TIER3 = b.defineInRange("matchChanceTier3", 0.40, 0, 1);
        TIER4 = b.defineInRange("matchChanceTier4", 0.35, 0, 1);
        TIER5 = b.defineInRange("matchChanceTier5", 0.30, 0, 1);
        TIER6 = b.defineInRange("matchChanceTier6", 0.25, 0, 1);
        b.pop();
        b.push("stormforged");
        CHAIN_DAMAGE = b.comment("Lightning damage to each mob a chain jumps to (Thunderstrike Hammer, Stormcaller Staff x1.5, Stormcharged Arrows)").defineInRange("chainDamage", 10.0, 0, 1000);
        CHAIN_RADIUS = b.comment("How far a chain can jump from one mob to the next").defineInRange("chainRadius", 4.0, 1, 16);
        SLAM_DAMAGE = b.comment("Damage the hammer's full-Charge ground slam deals to each hostile within 5 blocks").defineInRange("slamDamage", 16.0, 0, 1000);
        b.pop();
        b.push("garden");
        THRIVE_TICKS = b.comment("Ticks a crop stays Thriving after the visit that made it Thriving (12000 = 10 minutes)").defineInRange("thrivingTicks", 12000, 200, 1000000);
        THRIVE_POINTS = b.comment("Visit points a crop needs to become Thriving. A bee matching the crop gives 2, any other bee 1").defineInRange("thrivingPoints", 2, 1, 10);
        VARIETY_RADIUS = b.comment("How far (blocks) to look for other crop kinds around a visited crop").defineInRange("varietyRadius", 4, 1, 8);
        VARIETY_KINDS = b.comment("Different crop kinds within that radius (the visited one included) that make Thriving last longer").defineInRange("varietyKinds", 3, 2, 16);
        VARIETY_MULTIPLIER = b.comment("How much longer Thriving lasts with enough crop kinds nearby").defineInRange("varietyMultiplier", 2.0, 1.0, 10.0);
        EXTRA_GROWTH_CHANCE = b.comment("Chance a Thriving crop grows one extra stage each time it grows").defineInRange("extraGrowthChance", 0.5, 0, 1);
        THRIVING_ESSENCE_CHANCE = b.comment("Chance a Thriving Mystical Agriculture crop drops 1 extra essence at harvest").defineInRange("thrivingEssenceChance", 0.10, 0, 1);
        VANILLA_CROPS = b.comment("Bees also pollinate the crops in the tag mysticalbees:bee_tended_crops (wheat, carrots and so on), making them grow faster for a while").define("vanillaCrops", true);
        b.pop();
        b.push("garden_post");
        WREATH_CHANCE = b.comment("Honeycomb Wreath: chance a crop within 7x7 of the post grows one extra stage each time it grows").defineInRange("wreathChance", 0.25, 0, 1);
        ESSENCE_PER_TIER = b.comment("Essence Charm: chance of 1 extra essence at harvest, per Mystical Agriculture tier of the charm (Inferium 1 to Insanium 6)").defineInRange("essencePerTier", 0.05, 0, 1);
        BLOOM_MULTIPLIER = b.comment("Bloom Bundle: how much longer Thriving lasts for crops within 7x7 of the post").defineInRange("bloomMultiplier", 1.5, 1.0, 10.0);
        GREATER_WREATH_CHANCE = b.comment("Greater Honeycomb Wreath: chance a crop within 7x7 of the post grows one extra stage each time it grows").defineInRange("greaterWreathChance", 0.4, 0, 1);
        GREATER_BLOOM_MULTIPLIER = b.comment("Greater Bloom Bundle: how much longer Thriving lasts for crops within 7x7 of the post").defineInRange("greaterBloomMultiplier", 2.0, 1.0, 10.0);
        POLLEN_DROP = b.comment("Chance a Thriving hybrid crop drops its pollen at harvest").defineInRange("pollenDrop", 0.15, 0, 1);
        b.pop();
        // Every species found in the wild gets its own line here (owner, 20 Dec: "all bees should have a rarity config").
        // Bees that are only bred never spawn in the world, so they have none.
        b.comment("How rare each wild bee's nest is. Each number is: one try in about every this many chunks of that bee's biomes.",
                "Lower numbers mean more nests. Changes apply to newly made chunks.").push("wild_bees");
        MEADOW_NEST_CHUNKS = b.comment("Meadow Bee nests (plains, sunflower plains, meadows, flower forests; a try needs oak or birch leaves)")
                .defineInRange("meadowBeeNestChunks", 12, 1, 1000);
        BLOOM_NEST_CHUNKS = b.comment("Bloom Bee nests (flower forests; a try needs a grass block with room above)")
                .defineInRange("bloomBeeNestChunks", 16, 1, 1000);
        GLOW_NEST_CHUNKS = b.comment("Glow Bee nests (lush caves; hang from the cave ceiling)")
                .defineInRange("glowBeeNestChunks", 8, 1, 1000);
        RIME_NEST_CHUNKS = b.comment("Rime Bee nests (snowy slopes, ice spikes, frozen peaks; sit on snow or ice)")
                .defineInRange("rimeBeeNestChunks", 12, 1, 1000);
        GALE_NEST_CHUNKS = b.comment("Gale Bee nests (windswept hills, stony peaks; sit on bare stone)")
                .defineInRange("galeBeeNestChunks", 12, 1, 1000);
        CINDER_NEST_CHUNKS = b.comment("Cinder Bee nests (nether wastes, basalt deltas; sit on netherrack, basalt or blackstone)")
                .defineInRange("cinderBeeNestChunks", 10, 1, 1000);
        GRAVE_NEST_CHUNKS = b.comment("Grave Bee nests (soul sand valleys; sit on soul soil or soul sand)")
                .defineInRange("graveBeeNestChunks", 10, 1, 1000);
        ECHO_NEST_CHUNKS = b.comment("Echo Bee nests (the deep dark; sit on sculk or deepslate)")
                .defineInRange("echoBeeNestChunks", 6, 1, 1000);
        MOON_NEST_CHUNKS = b.comment("Moon Bee nests (mountain peaks and slopes, only from y 120 up; sit on stone, calcite, snow or ice)")
                .defineInRange("moonBeeNestChunks", 6, 1, 1000);
        THUNDER_NEST_CHUNKS = b.comment("Thunder Bee nests (the Aether only, when it is installed; sit on top of its aerclouds)")
                .defineInRange("thunderBeeNestChunks", 8, 1, 1000);
        // rework batch 3: the set bees' rare nests (they are mostly made in the shrine)
        EMBER_NEST_CHUNKS = b.comment("Ember Bee nests (rare, on basalt in basalt deltas)")
                .defineInRange("emberBeeNestChunks", 40, 1, 1000);
        FROST_NEST_CHUNKS = b.comment("Frost Bee nests (rare; the Twilight Forest's snowy forest and glacier, Aquamirae's Ice Maze)")
                .defineInRange("frostBeeNestChunks", 40, 1, 1000);
        GROVE_NEST_CHUNKS = b.comment("Grove Bee nests (rare, hanging from lush cave ceilings)")
                .defineInRange("groveBeeNestChunks", 40, 1, 1000);
        WRAITH_NEST_CHUNKS = b.comment("Wraith Bee nests (rare, on soul soil in soul sand valleys)")
                .defineInRange("wraithBeeNestChunks", 40, 1, 1000);
        // the rare look-alikes (owner, 20 Dec): random only, never passed on to young
        THOR_ODDS = b.comment("Thor: one new Thunder Bee in about this many is Thor (0 turns him off)")
                .defineInRange("thorOdds", 1000, 0, 1000000);
        JACK_FROST_ODDS = b.comment("Jack Frost: one new Frost Bee (made in the shrine from a Rime Bee) in about this many is Jack Frost (0 turns him off).",
                        "A Snow Queen made into a Frost Bee always becomes Jack Frost.")
                .defineInRange("jackFrostOdds", 500, 0, 1000000);
        MAY_QUEEN_ODDS = b.comment("May Queen: one new Bloom Bee in about this many is the May Queen (0 turns her off)")
                .defineInRange("mayQueenOdds", 500, 0, 1000000);
        // batch 2's look-alikes (owner, 22 Dec)
        PROMETHEUS_ODDS = b.comment("Prometheus: one new Cinder Bee in about this many is Prometheus (0 turns him off)")
                .defineInRange("prometheusOdds", 1000, 0, 1000000);
        PHOENIX_ODDS = b.comment("Phoenix: one new Ember Bee in about this many is the Phoenix (0 turns it off).",
                        "A Prometheus made into an Ember Bee in the shrine always becomes the Phoenix.")
                .defineInRange("phoenixOdds", 1000, 0, 1000000);
        HORSEMAN_ODDS = b.comment("Headless Horseman: one new Grave Bee in about this many is the Headless Horseman (0 turns him off)")
                .defineInRange("headlessHorsemanOdds", 1000, 0, 1000000);
        HORSEMAN_OCTOBER_ODDS = b.comment("The same during October, when he turns up more often (0 turns him off in October)")
                .defineInRange("headlessHorsemanOctoberOdds", 100, 0, 1000000);
        LITTLE_WARDEN_ODDS = b.comment("Little Warden: one new Echo Bee in about this many is Little Warden (0 turns him off)")
                .defineInRange("littleWardenOdds", 1000, 0, 1000000);
        // batch 3's look-alikes (owner, 22 Dec)
        SNOW_QUEEN_ODDS = b.comment("Snow Queen: one new Rime Bee in about this many is the Snow Queen (0 turns her off)")
                .defineInRange("snowQueenOdds", 1000, 0, 1000000);
        SLEEPYHEAD_ODDS = b.comment("Sleepyhead: one new Moon Bee in about this many is Sleepyhead (0 turns it off)")
                .defineInRange("sleepyheadOdds", 1000, 0, 1000000);
        MUMMY_ODDS = b.comment("Mummy: one revived Ancient Bee in about this many is a Mummy (0 turns it off)")
                .defineInRange("mummyOdds", 25, 0, 1000000);
        // the rework's look-alikes (owner, 27 Dec): each four times as likely when its ritual is done its special way
        GREEN_KNIGHT_ODDS = b.comment("Green Knight: one new Grove Bee in about this many is the Green Knight (0 turns him off)")
                .defineInRange("greenKnightOdds", 500, 0, 1000000);
        BANSHEE_ODDS = b.comment("Banshee: one new Wraith Bee in about this many is the Banshee (0 turns her off)")
                .defineInRange("bansheeOdds", 500, 0, 1000000);
        ELDER_WYRM_ODDS = b.comment("Elder Wyrm: one new Dragon Bee of any kind in about this many wears the Elder Wyrm's crown (0 turns it off)")
                .defineInRange("elderWyrmOdds", 200, 0, 1000000);
        // wild swarms (batch 3; owner, 22 Dec: "Keep, deeper form")
        SWARM_CHANCE = b.comment("Wild swarms: the chance each minute that a swarm turns up near each player (0 turns swarms off).",
                        "A swarm still needs a good tree nearby, and each 64 by 64 block area gets one at most every 1 to 2 in-game days.")
                .defineInRange("swarmChance", 0.05, 0.0, 1.0);
        b.pop();
        b.push("comfort");
        CLIMATE_BLOCK_RANGE = b.comment("How far (blocks) from a hive an ice, snow, lit campfire, magma or moss block helps bees that are",
                        "out of their climate: they work at three quarters speed instead of half. 0 turns this off.")
                .defineInRange("climateBlockRange", 3, 0, 8);
        b.pop();
        RITUAL_SCREEN_EFFECTS = b.comment("Shake the camera and flash the screen for players standing near a shrine ritual (the set pieces are drawn either way)")
                .define("ritualScreenEffects", true);
        SPEC = b.build();
    }

    public static double tierChance(int tier) {
        if (tier <= 2) return TIER12.get();
        if (tier == 3) return TIER3.get();
        if (tier == 4) return TIER4.get();
        if (tier == 5) return TIER5.get();
        return TIER6.get();
    }

    private MBConfig() {}
}
