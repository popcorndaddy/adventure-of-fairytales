package com.aof.mysticalbees.species;

import com.aof.mysticalbees.MysticalBees;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Phase 3 batch 1 (board #206): the Bloom, Glow, Frost, Gale and Thunder Bees, their combs and items, and the Frost
 * Bloom; and the Moonsilver Bee (with Storage and Industry). The data for each species (genes, flower, job, comb outputs) is written by tools/mb_species.py.
 */
public final class SpeciesItems {
    public static final RegistryObject<EntityType<MysticalBee>> BLOOM_BEE = MBEntities.bee("bloom_bee");
    public static final RegistryObject<EntityType<MysticalBee>> GLOW_BEE = MBEntities.bee("glow_bee");
    public static final RegistryObject<EntityType<MysticalBee>> FROST_BEE = MBEntities.bee("frost_bee");
    public static final RegistryObject<EntityType<MysticalBee>> GALE_BEE = MBEntities.bee("gale_bee");
    public static final RegistryObject<EntityType<MysticalBee>> THUNDER_BEE = MBEntities.bee("thunder_bee");
    /** Bred from a Gale Bee and Productive Bees' Iron Bee; only with Storage and Industry (Main's request, owner 21 Dec). */
    public static final RegistryObject<EntityType<MysticalBee>> MOONSILVER_BEE = MBEntities.bee("moonsilver_bee");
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
    public static final RegistryObject<Item> FROST_COMB = comb("frost_comb", 0xe2f3ff, 0x4b80c5);
    public static final RegistryObject<Item> GALE_COMB = comb("gale_comb", 0xd9dee5, 0xffffff);
    public static final RegistryObject<Item> THUNDER_COMB = comb("thunder_comb", 0x6a7286, 0xffd93f);
    public static final RegistryObject<Item> MOONSILVER_COMB = comb("moonsilver_comb", 0xc8d2f0, 0x5a62a8);

    public static final RegistryObject<Item> VERDANT_POLLEN = MysticalBees.ITEMS.register("verdant_pollen",
            () -> new VerdantPollenItem(new Item.Properties()));
    public static final RegistryObject<Item> GLOW_WAX = tip("glow_wax");
    public static final RegistryObject<Item> FROST_POLLEN = tip("frost_pollen");
    public static final RegistryObject<Item> STORM_POLLEN = tip("storm_pollen");
    public static final RegistryObject<Item> STORM_ESSENCE = tip("storm_essence");

    /** Grows wild only in frozen biomes; the Frost Bee's home flower (owner, 20 Dec). */
    public static final RegistryObject<Block> FROST_BLOOM = MysticalBees.BLOCKS.register("frost_bloom", FrostBloomBlock::new);
    public static final RegistryObject<Block> POTTED_FROST_BLOOM = MysticalBees.BLOCKS.register("potted_frost_bloom",
            () -> new net.minecraft.world.level.block.FlowerPotBlock(() -> (net.minecraft.world.level.block.FlowerPotBlock) Blocks.FLOWER_POT,
                    FROST_BLOOM, BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY)));
    public static final RegistryObject<Item> FROST_BLOOM_ITEM = MysticalBees.ITEMS.register("frost_bloom",
            () -> new MysticalBees.TipBlockItem(FROST_BLOOM.get(), new Item.Properties(), "tooltip.mysticalbees.frost_bloom"));

    static {
        egg("bloom_bee", BLOOM_BEE, 0xf7b0c4, 0x569649);
        egg("glow_bee", GLOW_BEE, 0x2f766b, 0xe2fff8);   // spots deepened (owner, 22 Dec)
        egg("frost_bee", FROST_BEE, 0xd1eafb, 0x3461a0);
        egg("gale_bee", GALE_BEE, 0xdfe3e8, 0x5c6470);   // spots deepened (owner, 22 Dec)
        egg("thunder_bee", THUNDER_BEE, 0x565e70, 0xffd93f);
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
    }

    /** Loads this class so its entries are listed before the shared registers go on the mod bus. */
    public static void init() {}

    private SpeciesItems() {}
}
