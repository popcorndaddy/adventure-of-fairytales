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
            () -> MBConfig.MEADOW_NEST_CHUNKS.get()));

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
