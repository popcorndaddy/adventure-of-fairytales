package com.aof.mysticalbees.decor;

import com.aof.mysticalbees.MysticalBees;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/**
 * Phase 4's first decorations (owner, 22 Dec): beeswax blocks made from Productive Bees' wax, the Glow Wax and Soul
 * Wax candles, and the Moonpetal Lantern. Listed before the registers go on the bus, like SpeciesItems.
 */
public final class Decor {
    private Decor() {}

    public static void init() {}

    private static BlockBehaviour.Properties wax() {
        return BlockBehaviour.Properties.copy(Blocks.HONEYCOMB_BLOCK);
    }

    public static final RegistryObject<Block> SMOOTH_BEESWAX = block("smooth_beeswax", () -> new Block(wax()));
    public static final RegistryObject<Block> SMOOTH_BEESWAX_STAIRS = block("smooth_beeswax_stairs",
            () -> new StairBlock(() -> SMOOTH_BEESWAX.get().defaultBlockState(), wax()));
    public static final RegistryObject<Block> SMOOTH_BEESWAX_SLAB = block("smooth_beeswax_slab", () -> new SlabBlock(wax()));
    public static final RegistryObject<Block> CARVED_BEESWAX = block("carved_beeswax", () -> new Block(wax()));
    public static final RegistryObject<Block> BEESWAX_TILES = block("beeswax_tiles", () -> new Block(wax()));
    public static final RegistryObject<Block> BEESWAX_TILE_STAIRS = block("beeswax_tile_stairs",
            () -> new StairBlock(() -> BEESWAX_TILES.get().defaultBlockState(), wax()));
    public static final RegistryObject<Block> BEESWAX_TILE_SLAB = block("beeswax_tile_slab", () -> new SlabBlock(wax()));

    /** Glow Wax candles light without fire: they come lit, a bare hand turns them on and off, and they work underwater. */
    public static final RegistryObject<Block> GLOW_WAX_CANDLE = tipped("glow_wax_candle",
            () -> new GlowWaxCandleBlock(BlockBehaviour.Properties.copy(Blocks.CANDLE)));
    /** Soul Wax candles burn with a soul-blue flame. */
    public static final RegistryObject<Block> SOUL_WAX_CANDLE = tipped("soul_wax_candle",
            () -> new SoulWaxCandleBlock(BlockBehaviour.Properties.copy(Blocks.CANDLE)));
    /** A lantern with a Moonpetal inside: a soft lavender light (12, a little under a lantern's 15). */
    public static final RegistryObject<Block> MOONPETAL_LANTERN = block("moonpetal_lantern",
            () -> new LanternBlock(BlockBehaviour.Properties.copy(Blocks.LANTERN).lightLevel(s -> 12)));

    /** A block whose item has a tooltip (tooltip.mysticalbees.NAME) saying what is special about it. */
    private static RegistryObject<Block> tipped(String name, Supplier<Block> make) {
        RegistryObject<Block> b = MysticalBees.BLOCKS.register(name, make);
        MysticalBees.ITEMS.register(name, () -> new MysticalBees.TipBlockItem(b.get(), new Item.Properties(), "tooltip.mysticalbees." + name));
        return b;
    }

    private static RegistryObject<Block> block(String name, Supplier<Block> make) {
        RegistryObject<Block> b = MysticalBees.BLOCKS.register(name, make);
        MysticalBees.ITEMS.register(name, () -> new BlockItem(b.get(), new Item.Properties()));
        return b;
    }
}
