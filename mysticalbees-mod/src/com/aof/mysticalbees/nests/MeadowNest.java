package com.aof.mysticalbees.nests;

import com.aof.mysticalbees.MysticalBees;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.Set;

/** The Meadow Nest: its block, item, block entity and world-generation feature. */
public final class MeadowNest {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, MysticalBees.MODID);
    public static final DeferredRegister<PoiType> POI_TYPES = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, MysticalBees.MODID);

    public static final RegistryObject<Block> BLOCK = MysticalBees.BLOCKS.register("meadow_nest", MeadowNestBlock::new);
    public static final RegistryObject<Item> ITEM = MysticalBees.ITEMS.register("meadow_nest",
            () -> new MysticalBees.TipBlockItem(BLOCK.get(), new Item.Properties(), "tooltip.mysticalbees.meadow_nest"));
    public static final RegistryObject<BlockEntityType<MeadowNestBlockEntity>> BLOCK_ENTITY = MysticalBees.BLOCK_ENTITIES.register("meadow_nest",
            () -> BlockEntityType.Builder.of(MeadowNestBlockEntity::new, BLOCK.get()).build(null));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> FEATURE = FEATURES.register("meadow_nest",
            () -> new MeadowNestFeature(NoneFeatureConfiguration.CODEC));
    /** Lets a homeless Meadow Bee find a nest (as Productive Bees registers its own nests); not in minecraft:bee_home,
     *  so vanilla and other Productive Bees bees don't try to move in. */
    public static final RegistryObject<PoiType> POI = POI_TYPES.register("meadow_nest",
            () -> new PoiType(Set.copyOf(BLOCK.get().getStateDefinition().getPossibleStates()), 1, 1));

    /** Call before the shared registers are added to the bus, so the entries above are listed in time. */
    public static void register(IEventBus bus) {
        FEATURES.register(bus);
        POI_TYPES.register(bus);
    }

    private MeadowNest() {}
}
