package com.aof.mysticalbees.nests;

import com.aof.mysticalbees.MBConfig;
import com.aof.mysticalbees.MysticalBees;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Every wild nest: one block, item, feature and point of interest per kind, and one shared block entity type. Each is a
 * Productive Bees nest (its bee cages, Honey Treats and JEI nest pages work on it).
 */
public final class WildNest {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, MysticalBees.MODID);
    public static final DeferredRegister<PoiType> POI_TYPES = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, MysticalBees.MODID);

    /** One registered nest kind. */
    public record Entry(NestKind kind, RegistryObject<Block> block, RegistryObject<Item> item,
                        RegistryObject<Feature<NoneFeatureConfiguration>> feature, RegistryObject<PoiType> poi) {}

    public static final Map<String, Entry> ALL = new LinkedHashMap<>();

    public static final Entry MEADOW = register(new NestKind("meadow_nest", "meadow_bee", "Meadow Bee",
            NestKind.Placement.HANG_UNDER, s -> s.is(Blocks.OAK_LEAVES) || s.is(Blocks.BIRCH_LEAVES), 2, 3, 3,
            () -> MBConfig.MEADOW_NEST_CHUNKS.get(), 0));
    public static final Entry BLOOM = register(new NestKind("bloom_nest", "bloom_bee", "Bloom Bee",
            NestKind.Placement.ON_GROUND, s -> s.is(Blocks.GRASS_BLOCK), 2, 3, 3,
            () -> MBConfig.BLOOM_NEST_CHUNKS.get(), 0));
    /** Gives off a soft light like the glow berries woven into it (offered with the nest preview, approved 20 Dec). */
    public static final Entry GLOW = register(new NestKind("glow_nest", "glow_bee", "Glow Bee",
            NestKind.Placement.CAVE_CEILING, s -> s.is(Blocks.MOSS_BLOCK) || s.is(Blocks.STONE) || s.is(Blocks.DEEPSLATE)
                    || s.is(Blocks.TUFF) || s.is(Blocks.ROOTED_DIRT) || s.is(Blocks.CLAY), 2, 3, 3,
            () -> MBConfig.GLOW_NEST_CHUNKS.get(), 6));
    public static final Entry RIME = register(new NestKind("rime_nest", "rime_bee", "Rime Bee",
            NestKind.Placement.ON_GROUND, s -> s.is(Blocks.SNOW_BLOCK) || s.is(Blocks.PACKED_ICE) || s.is(Blocks.ICE)
                    || s.is(Blocks.BLUE_ICE) || s.is(Blocks.POWDER_SNOW), 2, 3, 3,
            () -> MBConfig.RIME_NEST_CHUNKS.get(), 0));
    public static final Entry GALE = register(new NestKind("gale_nest", "gale_bee", "Gale Bee",
            NestKind.Placement.ON_GROUND, s -> s.is(Blocks.STONE) || s.is(Blocks.ANDESITE) || s.is(Blocks.DIORITE)
                    || s.is(Blocks.GRANITE) || s.is(Blocks.CALCITE) || s.is(Blocks.TUFF), 2, 3, 3,
            () -> MBConfig.GALE_NEST_CHUNKS.get(), 0));

    // batch 2 (owner, 22 Dec): each its own design; the Ember Bee has no nest (it only comes from Cinder Bees near lava)
    /** Glows faintly from its ember-lit holes. */
    public static final Entry CINDER = register(new NestKind("cinder_nest", "cinder_bee", "Cinder Bee",
            NestKind.Placement.NETHER_FLOOR, s -> s.is(Blocks.NETHERRACK) || s.is(Blocks.BASALT) || s.is(Blocks.BLACKSTONE),
            2, 3, 3, () -> MBConfig.CINDER_NEST_CHUNKS.get(), 5));
    public static final Entry GRAVE = register(new NestKind("grave_nest", "grave_bee", "Grave Bee",
            NestKind.Placement.NETHER_FLOOR, s -> s.is(Blocks.SOUL_SOIL) || s.is(Blocks.SOUL_SAND), 2, 3, 3,
            () -> MBConfig.GRAVE_NEST_CHUNKS.get(), 3));
    public static final Entry ECHO = register(new NestKind("echo_nest", "echo_bee", "Echo Bee",
            NestKind.Placement.DEEP_FLOOR, s -> s.is(Blocks.SCULK) || s.is(Blocks.DEEPSLATE) || otherside(s), 2, 3, 3,
            () -> MBConfig.ECHO_NEST_CHUNKS.get(), 4));

    // batch 3 (owner, 22 Dec): the Moon Bee's geode nest, only high on mountains (y 120 and up); a faint glow
    public static final Entry MOON = register(new NestKind("moon_nest", "moon_bee", "Moon Bee",
            NestKind.Placement.HIGH_GROUND, s -> s.is(Blocks.STONE) || s.is(Blocks.CALCITE) || s.is(Blocks.SNOW_BLOCK)
                    || s.is(Blocks.PACKED_ICE) || s.is(Blocks.GRAVEL) || s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.POWDER_SNOW), 2, 3, 3,
            () -> MBConfig.MOON_NEST_CHUNKS.get(), 3));

    // phase 6 (approved 13 Dec, built 23 Dec): a storm-cloud nest on top of the Aether's aerclouds, only with the Aether
    public static final Entry THUNDER = register(new NestKind("thunder_nest", "thunder_bee", "Thunder Bee",
            NestKind.Placement.ON_GROUND, WildNest::aercloud, 2, 3, 3,
            () -> MBConfig.THUNDER_NEST_CHUNKS.get(), 0));

    // rework batch 3 (owner, 27 Dec: "the nests look good"): a rare nest of its own for each set bee made in the shrine
    public static final Entry EMBER = register(new NestKind("ember_nest", "ember_bee", "Ember Bee",
            NestKind.Placement.NETHER_FLOOR, s -> s.is(Blocks.BASALT) || s.is(Blocks.POLISHED_BASALT) || s.is(Blocks.BLACKSTONE), 1, 2, 3,
            () -> MBConfig.EMBER_NEST_CHUNKS.get(), 8));
    public static final Entry FROST = register(new NestKind("frost_nest", "frost_bee", "Frost Bee",
            NestKind.Placement.ON_GROUND, s -> s.is(Blocks.SNOW_BLOCK) || s.is(Blocks.PACKED_ICE) || s.is(Blocks.ICE)
                    || s.is(Blocks.BLUE_ICE) || s.is(Blocks.POWDER_SNOW), 1, 2, 3,
            () -> MBConfig.FROST_NEST_CHUNKS.get(), 0));
    public static final Entry GROVE = register(new NestKind("grove_nest", "grove_bee", "Grove Bee",
            NestKind.Placement.CAVE_CEILING, s -> s.is(Blocks.MOSS_BLOCK) || s.is(Blocks.ROOTED_DIRT) || s.is(Blocks.CLAY)
                    || s.is(Blocks.STONE) || s.is(Blocks.DEEPSLATE), 1, 2, 3,
            () -> MBConfig.GROVE_NEST_CHUNKS.get(), 0));
    public static final Entry WRAITH = register(new NestKind("wraith_nest", "wraith_bee", "Wraith Bee",
            NestKind.Placement.NETHER_FLOOR, s -> s.is(Blocks.SOUL_SOIL) || s.is(Blocks.SOUL_SAND), 1, 2, 3,
            () -> MBConfig.WRAITH_NEST_CHUNKS.get(), 5));

    // rework batch 6 (owner, 28 Dec): a Dragon Bee Nest for each dragon, only beside a sleeping stage 5 dragon in its cave or
    // dropped by one when slain (dragon/DragonNests); one or two bees, and it never refills
    public static final Entry FIRE_DRAGON = dragon("fire"), ICE_DRAGON = dragon("ice"), LIGHTNING_DRAGON = dragon("lightning"),
            DUNE_DRAGON = dragon("dune"), ASTRAL_DRAGON = dragon("astral"), THORN_DRAGON = dragon("thorn"), UMBRAL_DRAGON = dragon("umbral");

    private static Entry dragon(String kind) {
        String name = Character.toUpperCase(kind.charAt(0)) + kind.substring(1) + " Dragon Bee";
        return register(new NestKind(kind + "_dragon_nest", kind + "_dragon_bee", name, NestKind.Placement.DRAGON_HOARD,
                s -> false, 1, 2, 3, () -> 0, kind.equals("astral") ? 4 : 0));
    }

    /** The Aether's aerclouds (cold, blue and golden), when that mod is installed (ids checked in its 1.20.1 source). */
    public static boolean aercloud(net.minecraft.world.level.block.state.BlockState s) {
        var id = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(s.getBlock());
        return id != null && id.getNamespace().equals("aether") && id.getPath().endsWith("_aercloud");
    }

    /** Deeper and Darker's Otherside floor blocks, when that mod is installed (the Echo Bee lives there too). */
    public static boolean otherside(net.minecraft.world.level.block.state.BlockState s) {
        var id = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(s.getBlock());
        return id != null && id.getNamespace().equals("deeperdarker")
                && (id.getPath().equals("sculk_stone") || id.getPath().equals("gloomslate"));
    }

    /** The Moonpetal's wild patches, only high on mountains (batch 3). */
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> MOONPETAL_PATCH = FEATURES.register("moonpetal_patch",
            com.aof.mysticalbees.flowers.MoonpetalFeature::new);

    /** Shared by every wild nest block. */
    public static final RegistryObject<BlockEntityType<WildNestBlockEntity>> BLOCK_ENTITY = MysticalBees.BLOCK_ENTITIES.register("wild_nest",
            () -> BlockEntityType.Builder.of(WildNestBlockEntity::new,
                    ALL.values().stream().map(e -> e.block().get()).toArray(Block[]::new)).build(null));

    public static Entry register(NestKind kind) {
        RegistryObject<Block> block = MysticalBees.BLOCKS.register(kind.path(), () -> new WildNestBlock(kind));
        RegistryObject<Item> item = MysticalBees.ITEMS.register(kind.path(),
                () -> new MysticalBees.TipBlockItem(block.get(), new Item.Properties(), "tooltip.mysticalbees." + kind.path()));
        RegistryObject<Feature<NoneFeatureConfiguration>> feature = FEATURES.register(kind.path(), () -> new WildNestFeature(kind));
        // lets a homeless bee of ours find a nest, as Productive Bees registers its own; kept out of minecraft:bee_home,
        // so vanilla and other Productive Bees bees don't try to move in
        RegistryObject<PoiType> poi = POI_TYPES.register(kind.path(),
                () -> new PoiType(Set.copyOf(block.get().getStateDefinition().getPossibleStates()), 1, 1));
        Entry e = new Entry(kind, block, item, feature, poi);
        ALL.put(kind.path(), e);
        return e;
    }

    /** Whether a point of interest is one of our wild nests. */
    public static boolean isWildNest(Holder<PoiType> poi) {
        for (Entry e : ALL.values()) if (poi.is(e.poi().getKey())) return true;
        return false;
    }

    /** The entry for a nest block, or null. */
    public static Entry of(BlockState state) {
        return state.getBlock() instanceof WildNestBlock b ? ALL.get(b.kind.path()) : null;
    }

    /** Call before the shared registers are added to the bus, so the entries above are listed in time. */
    public static void register(IEventBus bus) {
        FEATURES.register(bus);
        POI_TYPES.register(bus);
    }

    private WildNest() {}
}
