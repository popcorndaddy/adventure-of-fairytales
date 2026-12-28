package com.aof.mysticalbees.shrine;

import com.aof.mysticalbees.MysticalBees;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.RegistryObject;

/**
 * The bee shrine (rework batch 3; owner, 27 Dec: "Looks right"): a 7 by 7 dais of Shrine Flagstone with the Shrine Core in
 * the middle, a Shrine Pillar on each corner topped with the set's own block and a Shrine Crystal, and a Honey Bowl on each
 * side. A caged base bee, Nursery Wax and four ingredients make it into a set bee in about five seconds.
 */
public final class Shrine {
    private static BlockBehaviour.Properties stone() {
        return BlockBehaviour.Properties.copy(Blocks.POLISHED_DEEPSLATE).requiresCorrectToolForDrops();
    }

    public static final RegistryObject<Block> FLAGSTONE = MysticalBees.BLOCKS.register("shrine_flagstone", () -> new Block(stone()));
    public static final RegistryObject<Block> FLAGSTONE_SLAB = MysticalBees.BLOCKS.register("shrine_flagstone_slab", () -> new SlabBlock(stone()));
    public static final RegistryObject<Block> CORE = MysticalBees.BLOCKS.register("shrine_core", ShrineCoreBlock::new);
    public static final RegistryObject<Block> PILLAR = MysticalBees.BLOCKS.register("shrine_pillar", ShrinePillarBlock::new);
    public static final RegistryObject<Block> CRYSTAL = MysticalBees.BLOCKS.register("shrine_crystal", ShrineCrystalBlock::new);
    public static final RegistryObject<Block> BOWL = MysticalBees.BLOCKS.register("honey_bowl", HoneyBowlBlock::new);

    public static final RegistryObject<Item> FLAGSTONE_ITEM = MysticalBees.ITEMS.register("shrine_flagstone",
            () -> new MysticalBees.TipBlockItem(FLAGSTONE.get(), new Item.Properties(), "tooltip.mysticalbees.shrine_flagstone"));
    public static final RegistryObject<Item> FLAGSTONE_SLAB_ITEM = MysticalBees.ITEMS.register("shrine_flagstone_slab",
            () -> new net.minecraft.world.item.BlockItem(FLAGSTONE_SLAB.get(), new Item.Properties()));
    public static final RegistryObject<Item> CORE_ITEM = MysticalBees.ITEMS.register("shrine_core", ShrineCoreItem::new);
    public static final RegistryObject<Item> PILLAR_ITEM = MysticalBees.ITEMS.register("shrine_pillar",
            () -> new DoubleHighBlockItem(PILLAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRYSTAL_ITEM = MysticalBees.ITEMS.register("shrine_crystal",
            () -> new MysticalBees.TipBlockItem(CRYSTAL.get(), new Item.Properties(), "tooltip.mysticalbees.shrine_crystal"));
    public static final RegistryObject<Item> BOWL_ITEM = MysticalBees.ITEMS.register("honey_bowl",
            () -> new MysticalBees.TipBlockItem(BOWL.get(), new Item.Properties(), "tooltip.mysticalbees.honey_bowl"));

    public static final RegistryObject<BlockEntityType<ShrineCoreBlockEntity>> CORE_BE = MysticalBees.BLOCK_ENTITIES.register("shrine_core",
            () -> BlockEntityType.Builder.of(ShrineCoreBlockEntity::new, CORE.get()).build(null));
    public static final RegistryObject<BlockEntityType<ShrineCrystalBlockEntity>> CRYSTAL_BE = MysticalBees.BLOCK_ENTITIES.register("shrine_crystal",
            () -> BlockEntityType.Builder.of(ShrineCrystalBlockEntity::new, CRYSTAL.get()).build(null));
    public static final RegistryObject<BlockEntityType<HoneyBowlBlockEntity>> BOWL_BE = MysticalBees.BLOCK_ENTITIES.register("honey_bowl",
            () -> BlockEntityType.Builder.of(HoneyBowlBlockEntity::new, BOWL.get()).build(null));

    public static TagKey<Block> blockTag(String id) { return TagKey.create(Registries.BLOCK, new ResourceLocation(id)); }
    public static TagKey<Item> itemTag(String id) { return TagKey.create(Registries.ITEM, new ResourceLocation(id)); }

    public static void init() {}

    private Shrine() {}
}
