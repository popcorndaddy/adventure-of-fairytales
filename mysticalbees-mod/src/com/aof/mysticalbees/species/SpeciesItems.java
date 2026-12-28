package com.aof.mysticalbees.species;

import com.aof.mysticalbees.MysticalBees;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Phase 3 batch 1 (board #206): the Bloom, Glow, Rime (then called Frost), Gale and Thunder Bees, their combs and items, and the Frost
 * Bloom; and the Moonsilver Bee (with Storage and Industry). The data for each species (genes, flower, job, comb outputs) is written by tools/mb_species.py.
 */
public final class SpeciesItems {
    public static final RegistryObject<EntityType<MysticalBee>> BLOOM_BEE = MBEntities.bee("bloom_bee");
    public static final RegistryObject<EntityType<MysticalBee>> GLOW_BEE = MBEntities.bee("glow_bee");
    /** Batch 1's wild snowy bee, renamed in batch 3 (owner, 22 Dec: "swap the Rime bee with the frost bee"). */
    public static final RegistryObject<EntityType<MysticalBee>> RIME_BEE = MBEntities.bee("rime_bee");
    public static final RegistryObject<EntityType<MysticalBee>> GALE_BEE = MBEntities.bee("gale_bee");
    public static final RegistryObject<EntityType<MysticalBee>> THUNDER_BEE = MBEntities.bee("thunder_bee");
    // batch 2 (owner, 22 Dec): Nether and dark bees
    public static final RegistryObject<EntityType<MysticalBee>> CINDER_BEE = MBEntities.bee("cinder_bee", true);
    /** Made from a Cinder Bee in the shrine (rework batch 3); rarely found in a nest of its own in basalt deltas. */
    public static final RegistryObject<EntityType<MysticalBee>> EMBER_BEE = MBEntities.bee("ember_bee", true);
    public static final RegistryObject<EntityType<MysticalBee>> GRAVE_BEE = MBEntities.bee("grave_bee", true);
    public static final RegistryObject<EntityType<MysticalBee>> ECHO_BEE = MBEntities.bee("echo_bee");
    // batch 3 (owner, 22 Dec)
    /** Made from a Rime Bee in the shrine (rework batch 3); gives the Frost set's Frost Essence. */
    public static final RegistryObject<EntityType<MysticalBee>> FROST_BEE = MBEntities.bee("frost_bee");
    /** Wild high on mountains, out only at night (its starting behavior gene is nocturnal, as Productive Bees' are). */
    public static final RegistryObject<EntityType<MysticalBee>> MOON_BEE = MBEntities.bee("moon_bee");
    /** Bred from a Gale Bee and Productive Bees' Iron Bee; only with Storage and Industry (Main's request, owner 21 Dec). */
    public static final RegistryObject<EntityType<MysticalBee>> MOONSILVER_BEE = MBEntities.bee("moonsilver_bee");
    /** Phase 6 (owner, 23 Dec): only revived from Ancient Amber on the Infusion Altar; slow unless a Moon hive is near. */
    public static final RegistryObject<EntityType<MysticalBee>> ANCIENT_BEE = MBEntities.bee("ancient_bee");
    /** Rework batch 3 (owner, 27 Dec: "they look good"): the Verdant and Soulforged sets' bees, made in the shrine from a
     *  Bloom Bee and a Grave Bee; Verdant Essence and Soul Essence go into their set ingots. */
    public static final RegistryObject<EntityType<MysticalBee>> GROVE_BEE = MBEntities.bee("grove_bee");
    public static final RegistryObject<EntityType<MysticalBee>> WRAITH_BEE = MBEntities.bee("wraith_bee", true);
    /** Rework batch 6 (owner, 28 Dec): the seven Dragon Bees, one for each dragon, made in the shrine from a set bee or
     *  hatched from a Dragon Bee Nest that a stage 5 dragon guards; they give that dragon's essence. */
    public static final RegistryObject<EntityType<MysticalBee>> FIRE_DRAGON_BEE = MBEntities.bee("fire_dragon_bee", true);
    public static final RegistryObject<EntityType<MysticalBee>> ICE_DRAGON_BEE = MBEntities.bee("ice_dragon_bee");
    public static final RegistryObject<EntityType<MysticalBee>> LIGHTNING_DRAGON_BEE = MBEntities.bee("lightning_dragon_bee");
    public static final RegistryObject<EntityType<MysticalBee>> DUNE_DRAGON_BEE = MBEntities.bee("dune_dragon_bee");
    public static final RegistryObject<EntityType<MysticalBee>> ASTRAL_DRAGON_BEE = MBEntities.bee("astral_dragon_bee");
    public static final RegistryObject<EntityType<MysticalBee>> THORN_DRAGON_BEE = MBEntities.bee("thorn_dragon_bee");
    public static final RegistryObject<EntityType<MysticalBee>> UMBRAL_DRAGON_BEE = MBEntities.bee("umbral_dragon_bee");
    /** The mod the Moonsilver Bee needs: its flower is that mod's Moonsilver Ore and its comb gives that mod's nuggets. */
    public static final String INDUSTRY = "aof_industry";

    /** Items that only make sense with Storage and Industry; hidden from the creative tab and JEI without it. */
    public static final java.util.List<RegistryObject<Item>> INDUSTRY_ONLY = new java.util.ArrayList<>();

    /** True when this item should be shown: everything, except Storage and Industry items when that mod is missing. */
    public static boolean shown(Item item) {
        if (net.minecraftforge.fml.ModList.get().isLoaded(INDUSTRY)) return true;
        for (RegistryObject<Item> o : INDUSTRY_ONLY) if (o.get() == item) return false;
        return true;
    }

    /** Comb item -> its tint (base layer, fleck layer) on Productive Bees' comb textures. */
    public static final Map<RegistryObject<Item>, int[]> COMB_TINTS = new LinkedHashMap<>();

    public static final RegistryObject<Item> BLOOM_COMB = comb("bloom_comb", 0xf7b8cc, 0x7cc261);
    public static final RegistryObject<Item> GLOW_COMB = comb("glow_comb", 0x8fe8d6, 0xfff0a0);
    public static final RegistryObject<Item> RIME_COMB = comb("rime_comb", 0xe2f3ff, 0x4b80c5);
    public static final RegistryObject<Item> FROST_COMB = comb("frost_comb", 0x74ccf4, 0xffffff);
    public static final RegistryObject<Item> MOON_COMB = comb("moon_comb", 0xe1d9f1, 0x7b4cbf);
    public static final RegistryObject<Item> GALE_COMB = comb("gale_comb", 0xd9dee5, 0xffffff);
    public static final RegistryObject<Item> THUNDER_COMB = comb("thunder_comb", 0x6a7286, 0xffd93f);
    public static final RegistryObject<Item> CINDER_COMB = comb("cinder_comb", 0xa89a91, 0xf47c2c);
    public static final RegistryObject<Item> EMBER_COMB = comb("ember_comb", 0xffb53d, 0x9e1a16);
    public static final RegistryObject<Item> GRAVE_COMB = comb("grave_comb", 0x8a6f5c, 0x6fe9f2);
    public static final RegistryObject<Item> ECHO_COMB = comb("echo_comb", 0x1f3b48, 0x4fe3d6);
    public static final RegistryObject<Item> MOONSILVER_COMB = comb("moonsilver_comb", 0xc8d2f0, 0x5a62a8);
    public static final RegistryObject<Item> ANCIENT_COMB = comb("ancient_comb", 0xe0a83a, 0x7a4a1c);
    public static final RegistryObject<Item> GROVE_COMB = comb("grove_comb", 0x839a46, 0x5c3f25);
    public static final RegistryObject<Item> WRAITH_COMB = comb("wraith_comb", 0xb2a8ca, 0x6b42a6);
    public static final RegistryObject<Item> FIRE_DRAGON_COMB = comb("fire_dragon_comb", 0xb83a31, 0xd9a256);
    public static final RegistryObject<Item> ICE_DRAGON_COMB = comb("ice_dragon_comb", 0x4f80c8, 0xf4f8ff);
    public static final RegistryObject<Item> LIGHTNING_DRAGON_COMB = comb("lightning_dragon_comb", 0x7d52b6, 0xe0965a);
    public static final RegistryObject<Item> DUNE_DRAGON_COMB = comb("dune_dragon_comb", 0xd8b878, 0xc0603a);
    public static final RegistryObject<Item> ASTRAL_DRAGON_COMB = comb("astral_dragon_comb", 0x22316e, 0x8a68d8);
    public static final RegistryObject<Item> THORN_DRAGON_COMB = comb("thorn_dragon_comb", 0x46752a, 0xc9cf6a);
    public static final RegistryObject<Item> UMBRAL_DRAGON_COMB = comb("umbral_dragon_comb", 0x2b2a36, 0x8c84a8);
    public static final RegistryObject<Item> FIRE_DRAGON_ESSENCE = tip("fire_dragon_essence");
    public static final RegistryObject<Item> ICE_DRAGON_ESSENCE = tip("ice_dragon_essence");
    public static final RegistryObject<Item> LIGHTNING_DRAGON_ESSENCE = tip("lightning_dragon_essence");
    public static final RegistryObject<Item> DUNE_DRAGON_ESSENCE = tip("dune_dragon_essence");
    public static final RegistryObject<Item> ASTRAL_DRAGON_ESSENCE = tip("astral_dragon_essence");
    public static final RegistryObject<Item> THORN_DRAGON_ESSENCE = tip("thorn_dragon_essence");
    public static final RegistryObject<Item> UMBRAL_DRAGON_ESSENCE = tip("umbral_dragon_essence");

    public static final RegistryObject<Item> VERDANT_POLLEN = MysticalBees.ITEMS.register("verdant_pollen",
            () -> new VerdantPollenItem(new Item.Properties()));
    public static final RegistryObject<Item> GLOW_WAX = tip("glow_wax");
    public static final RegistryObject<Item> RIME_POLLEN = tip("rime_pollen");
    public static final RegistryObject<Item> FROST_ESSENCE = tip("frost_essence");
    public static final RegistryObject<Item> VERDANT_ESSENCE = tip("verdant_essence");
    public static final RegistryObject<Item> SOUL_ESSENCE = tip("soul_essence");
    public static final RegistryObject<Item> MOON_POLLEN = tip("moon_pollen");
    // batch 3's rare combinations (combos/ComboRules)
    public static final RegistryObject<Item> MIST_POLLEN = tip("mist_pollen");
    public static final RegistryObject<Item> HUSH_POLLEN = tip("hush_pollen");
    public static final RegistryObject<Item> GHOST_COMB = comb("ghost_comb", 0xd6cdb4, 0x6fe9f2);
    public static final RegistryObject<Item> HUSH_COMB = comb("hush_comb", 0x2a2833, 0xd7dbe6);
    public static final RegistryObject<Item> ECTOPLASM = MysticalBees.ITEMS.register("ectoplasm",
            () -> new com.aof.mysticalbees.combos.EctoplasmItem(new Item.Properties()));
    public static final RegistryObject<Item> MUFFLING_CHARM = MysticalBees.ITEMS.register("muffling_charm",
            () -> new MysticalBees.TipItem(new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON), "tooltip.mysticalbees.muffling_charm"));
    /** The Mister (steam garden): keeps a 5 by 5 patch of crops Thriving while it has Mist Pollen. */
    /** The Spider Bee's web (rework batch 1, owner 27 Dec): holds only hostile mobs, never kept, never in a tab. */
    public static final RegistryObject<Block> BEE_SILK = MysticalBees.BLOCKS.register("bee_silk", com.aof.mysticalbees.species.jobs.BeeSilkBlock::new);
    public static final RegistryObject<Block> MISTER = MysticalBees.BLOCKS.register("mister", com.aof.mysticalbees.combos.MisterBlock::new);
    public static final RegistryObject<Item> MISTER_ITEM = MysticalBees.ITEMS.register("mister",
            () -> new MysticalBees.TipBlockItem(MISTER.get(), new Item.Properties(), "tooltip.mysticalbees.mister"));
    public static final RegistryObject<net.minecraft.world.level.block.entity.BlockEntityType<com.aof.mysticalbees.combos.MisterBlockEntity>> MISTER_BE =
            MysticalBees.BLOCK_ENTITIES.register("mister", () -> net.minecraft.world.level.block.entity.BlockEntityType.Builder
                    .of(com.aof.mysticalbees.combos.MisterBlockEntity::new, MISTER.get()).build(null));

    /**
     * The Calm Hive upgrade (batch 3, steam garden): a Productive Bees hive upgrade; bees in a hive with one are never
     * uneasy or Unhappy (HiveSurvey.calmUpgrade). It is Productive Bees' own upgrade item class, made by name, so the
     * hive's upgrade slots take it and this mod needs no compile-time link to Productive Bees' library.
     */
    public static final RegistryObject<Item> CALM_HIVE_UPGRADE = MysticalBees.ITEMS.register("calm_hive_upgrade", () -> {
        try {
            return (Item) Class.forName("cy.jdkdigital.productivebees.common.item.UpgradeItem")
                    .getConstructor(Item.Properties.class).newInstance(new Item.Properties());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Productive Bees' UpgradeItem is missing", e);
        }
    });
    public static final RegistryObject<Item> STORM_POLLEN = tip("storm_pollen");
    public static final RegistryObject<Item> STORM_ESSENCE = tip("storm_essence");

    public static final RegistryObject<Item> EMBER_POLLEN = tip("ember_pollen");
    public static final RegistryObject<Item> EMBER_ESSENCE = tip("ember_essence");
    public static final RegistryObject<Item> SOUL_WAX = tip("soul_wax");
    public static final RegistryObject<Item> ECHO_POLLEN = tip("echo_pollen");
    /** A warming food: a short Fire Resistance and it thaws a freezing player; the bottle comes back like honey's. */
    public static final RegistryObject<Item> EMBER_HONEY = MysticalBees.ITEMS.register("ember_honey", () -> new EmberHoneyItem(
            new Item.Properties().craftRemainder(net.minecraft.world.item.Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(6).saturationMod(0.4F)
                            .effect(() -> new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE, 600), 1.0F)
                            .alwaysEat().build())));

    /** Wild only in nether wastes and basalt deltas; in the Overworld it takes root beside fire or lava. Faint light. */
    public static final RegistryObject<Block> EMBERBELL = MysticalBees.BLOCKS.register("emberbell", () -> new GlowFlowerBlock(
            () -> net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE, 4, 5, (below, at) -> netherGround(below) || nearHeat(at)));
    /** Wild only in the deep dark; takes root on sculk and deepslate. Faint light; sways when a sculk sensor near it fires. */
    public static final RegistryObject<Block> ECHO_BLOOM = MysticalBees.BLOCKS.register("echo_bloom", () -> new com.aof.mysticalbees.flowers.EchoBloomBlock(
            () -> net.minecraft.world.effect.MobEffects.DARKNESS, 4, 4, (below, at) -> below.is(Blocks.SCULK)
                    || below.is(Blocks.SCULK_CATALYST) || below.is(Blocks.DEEPSLATE) || below.is(Blocks.COBBLED_DEEPSLATE)
                    || below.is(Blocks.MOSS_BLOCK) || com.aof.mysticalbees.nests.WildNest.otherside(below)));
    public static final RegistryObject<Block> POTTED_EMBERBELL = potted("potted_emberbell", EMBERBELL);
    public static final RegistryObject<Block> POTTED_ECHO_BLOOM = potted("potted_echo_bloom", ECHO_BLOOM);
    public static final RegistryObject<Item> EMBERBELL_ITEM = MysticalBees.ITEMS.register("emberbell",
            () -> new MysticalBees.TipBlockItem(EMBERBELL.get(), new Item.Properties(), "tooltip.mysticalbees.emberbell"));
    public static final RegistryObject<Item> ECHO_BLOOM_ITEM = MysticalBees.ITEMS.register("echo_bloom",
            () -> new MysticalBees.TipBlockItem(ECHO_BLOOM.get(), new Item.Properties(), "tooltip.mysticalbees.echo_bloom"));

    /** The Nether's own ground: netherrack, nylium, basalt, blackstone, soul soil, magma. */
    static boolean netherGround(BlockState s) {
        return s.is(Blocks.NETHERRACK) || s.is(net.minecraft.tags.BlockTags.NYLIUM) || s.is(Blocks.BASALT)
                || s.is(Blocks.SMOOTH_BASALT) || s.is(Blocks.BLACKSTONE) || s.is(Blocks.SOUL_SOIL) || s.is(Blocks.MAGMA_BLOCK);
    }

    /** Fire, a lit campfire, lava or magma within 2 blocks of the flower (owner, bible: "beside fire or lava"). */
    static boolean nearHeat(GlowFlowerBlock.PlaceCheck at) {
        for (net.minecraft.core.BlockPos p : net.minecraft.core.BlockPos.betweenClosed(at.pos().offset(-2, -1, -2), at.pos().offset(2, 1, 2))) {
            BlockState s = at.level().getBlockState(p);
            if (s.is(net.minecraft.tags.BlockTags.FIRE) || s.is(Blocks.MAGMA_BLOCK) || s.getFluidState().is(net.minecraft.tags.FluidTags.LAVA)
                    || (s.is(net.minecraft.tags.BlockTags.CAMPFIRES) && s.getOptionalValue(net.minecraft.world.level.block.CampfireBlock.LIT).orElse(false)))
                return true;
        }
        return false;
    }

    private static RegistryObject<Block> potted(String name, RegistryObject<Block> plant) {
        return MysticalBees.BLOCKS.register(name, () -> new net.minecraft.world.level.block.FlowerPotBlock(
                () -> (net.minecraft.world.level.block.FlowerPotBlock) Blocks.FLOWER_POT, plant,
                BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY).lightLevel(st -> plant.get().defaultBlockState().getLightEmission())));
    }

    /** Grows wild only in frozen biomes; the Rime and Frost Bees' home flower (owner, 20 and 22 Dec). */
    public static final RegistryObject<Block> FROST_BLOOM = MysticalBees.BLOCKS.register("frost_bloom", FrostBloomBlock::new);
    public static final RegistryObject<Block> POTTED_FROST_BLOOM = MysticalBees.BLOCKS.register("potted_frost_bloom",
            () -> new net.minecraft.world.level.block.FlowerPotBlock(() -> (net.minecraft.world.level.block.FlowerPotBlock) Blocks.FLOWER_POT,
                    FROST_BLOOM, BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY)));
    public static final RegistryObject<Item> FROST_BLOOM_ITEM = MysticalBees.ITEMS.register("frost_bloom",
            () -> new MysticalBees.TipBlockItem(FROST_BLOOM.get(), new Item.Properties(), "tooltip.mysticalbees.frost_bloom"));

    /** The Moon Bee's flower (batch 3): wild only high on mountains; opens at night and glows faintly. */
    public static final RegistryObject<Block> MOONPETAL = MysticalBees.BLOCKS.register("moonpetal", com.aof.mysticalbees.flowers.MoonpetalBlock::new);
    public static final RegistryObject<Block> POTTED_MOONPETAL = MysticalBees.BLOCKS.register("potted_moonpetal",
            () -> new net.minecraft.world.level.block.FlowerPotBlock(() -> (net.minecraft.world.level.block.FlowerPotBlock) Blocks.FLOWER_POT,
                    MOONPETAL, BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY)));
    public static final RegistryObject<Item> MOONPETAL_ITEM = MysticalBees.ITEMS.register("moonpetal",
            () -> new MysticalBees.TipBlockItem(MOONPETAL.get(), new Item.Properties(), "tooltip.mysticalbees.moonpetal"));

    static {
        egg("bloom_bee", BLOOM_BEE, 0xf7b0c4, 0x569649);
        egg("glow_bee", GLOW_BEE, 0x2f766b, 0xe2fff8);   // spots deepened (owner, 22 Dec)
        egg("rime_bee", RIME_BEE, 0xd1eafb, 0x3461a0);
        egg("frost_bee", FROST_BEE, 0x74ccf4, 0x1c5889);
        egg("gale_bee", GALE_BEE, 0xdfe3e8, 0x5c6470);   // spots deepened (owner, 22 Dec)
        egg("thunder_bee", THUNDER_BEE, 0x565e70, 0xffd93f);
        egg("cinder_bee", CINDER_BEE, 0x8e7f77, 0xf47c2c);
        egg("ember_bee", EMBER_BEE, 0xffb53d, 0x9e1a16);
        egg("grave_bee", GRAVE_BEE, 0x6e5646, 0x6fe9f2);
        egg("echo_bee", ECHO_BEE, 0x1f3b48, 0x4fe3d6);
        egg("moon_bee", MOON_BEE, 0xe1d9f1, 0x7b4cbf);
        egg("ancient_bee", ANCIENT_BEE, 0xd9a441, 0x6b3f1d);
        egg("grove_bee", GROVE_BEE, 0x839a46, 0x5c3f25);
        egg("wraith_bee", WRAITH_BEE, 0xb2a8ca, 0x6b42a6);
        egg("fire_dragon_bee", FIRE_DRAGON_BEE, 0xb83a31, 0xd9a256);
        egg("ice_dragon_bee", ICE_DRAGON_BEE, 0x4f80c8, 0xf4f8ff);
        egg("lightning_dragon_bee", LIGHTNING_DRAGON_BEE, 0x7d52b6, 0xe0965a);
        egg("dune_dragon_bee", DUNE_DRAGON_BEE, 0xd8b878, 0xc0603a);
        egg("astral_dragon_bee", ASTRAL_DRAGON_BEE, 0x22316e, 0x8a68d8);
        egg("thorn_dragon_bee", THORN_DRAGON_BEE, 0x46752a, 0xc9cf6a);
        egg("umbral_dragon_bee", UMBRAL_DRAGON_BEE, 0x2b2a36, 0x8c84a8);
        INDUSTRY_ONLY.add(egg("moonsilver_bee", MOONSILVER_BEE, 0x464d8c, 0xd8e0f5));
        INDUSTRY_ONLY.add(MOONSILVER_COMB);
    }

    private static RegistryObject<Item> comb(String name, int base, int flecks) {
        RegistryObject<Item> o = tip(name);
        COMB_TINTS.put(o, new int[]{base, flecks});
        return o;
    }

    private static RegistryObject<Item> tip(String name) {
        return MysticalBees.ITEMS.register(name, () -> new MysticalBees.TipItem(new Item.Properties(), "tooltip.mysticalbees." + name));
    }

    private static RegistryObject<Item> egg(String bee, RegistryObject<EntityType<MysticalBee>> type, int a, int b) {
        return MysticalBees.ITEMS.register(bee + "_spawn_egg", () -> new ForgeSpawnEggItem(type, a, b, new Item.Properties()));
    }

    /** Lets a flower pot take the Frost Bloom; called once in common setup. */
    public static void addPottedPlants() {
        ((net.minecraft.world.level.block.FlowerPotBlock) Blocks.FLOWER_POT).addPlant(FROST_BLOOM.getId(), POTTED_FROST_BLOOM);
        ((net.minecraft.world.level.block.FlowerPotBlock) Blocks.FLOWER_POT).addPlant(EMBERBELL.getId(), POTTED_EMBERBELL);
        ((net.minecraft.world.level.block.FlowerPotBlock) Blocks.FLOWER_POT).addPlant(ECHO_BLOOM.getId(), POTTED_ECHO_BLOOM);
        ((net.minecraft.world.level.block.FlowerPotBlock) Blocks.FLOWER_POT).addPlant(MOONPETAL.getId(), POTTED_MOONPETAL);
    }

    /** Loads this class so its entries are listed before the shared registers go on the mod bus. */
    public static void init() {}

    private SpeciesItems() {}
}
