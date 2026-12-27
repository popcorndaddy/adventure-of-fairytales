package com.aof.mysticalbees.altar;

import com.aof.mysticalbees.MysticalBees;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.RegistryObject;

/** The Hive Altar (owner, 23 Dec: "8 at once, every recipe"): Mystical Agriculture's Infusion Altar, upgraded with the Core. */
public final class HiveAltar {
    public static final RegistryObject<Block> ALTAR = MysticalBees.BLOCKS.register("hive_altar", () -> new HiveAltarBlock(false));
    public static final RegistryObject<Block> PEDESTAL = MysticalBees.BLOCKS.register("hive_pedestal", () -> new HivePedestalBlock(false));
    /** The second tier (rework batch 4, approved 27 Dec): up to 16 infusions at once in half the time. */
    public static final RegistryObject<Block> AWAKENED_ALTAR = MysticalBees.BLOCKS.register("awakened_hive_altar", () -> new HiveAltarBlock(true));
    public static final RegistryObject<Block> AWAKENED_PEDESTAL = MysticalBees.BLOCKS.register("awakened_hive_pedestal", () -> new HivePedestalBlock(true));
    public static final RegistryObject<Item> ALTAR_ITEM = MysticalBees.ITEMS.register("hive_altar", () -> new net.minecraft.world.item.BlockItem(ALTAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> PEDESTAL_ITEM = MysticalBees.ITEMS.register("hive_pedestal", () -> new net.minecraft.world.item.BlockItem(PEDESTAL.get(), new Item.Properties()));
    public static final RegistryObject<Item> AWAKENED_ALTAR_ITEM = MysticalBees.ITEMS.register("awakened_hive_altar", () -> new net.minecraft.world.item.BlockItem(AWAKENED_ALTAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> AWAKENED_PEDESTAL_ITEM = MysticalBees.ITEMS.register("awakened_hive_pedestal", () -> new net.minecraft.world.item.BlockItem(AWAKENED_PEDESTAL.get(), new Item.Properties()));
    public static final RegistryObject<Item> CORE = MysticalBees.ITEMS.register("hive_altar_core", HiveAltarCoreItem::new);
    public static final RegistryObject<BlockEntityType<HiveAltarBlockEntity>> ALTAR_BE = MysticalBees.BLOCK_ENTITIES.register("hive_altar",
            () -> BlockEntityType.Builder.of(HiveAltarBlockEntity::new, ALTAR.get(), AWAKENED_ALTAR.get()).build(null));
    public static final RegistryObject<BlockEntityType<HivePedestalBlockEntity>> PEDESTAL_BE = MysticalBees.BLOCK_ENTITIES.register("hive_pedestal",
            () -> BlockEntityType.Builder.of(HivePedestalBlockEntity::new, PEDESTAL.get(), AWAKENED_PEDESTAL.get()).build(null));

    /** Mystical Agriculture's own blocks, looked up by name so a renamed block fails softly. */
    public static Block maBlock(String path) {
        return net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation("mysticalagriculture", path));
    }

    public static void init() {}

    private HiveAltar() {}
}
