package com.aof.mysticalbees.decor;

import com.aof.mysticalbees.MysticalBees;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GlassBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Rework batch 7's building blocks (owner, 27 Dec: "a good amount of decor blocks, not just honey and wax colored either"):
 * Beeswax Bricks; Soul, Glow, Ancient and Frost Wax as smooth blocks, bricks and tiles; Hive Stone, Deepslate and
 * Blackstone; three Comb Panels; Honey and Hex Glass with their panes; the Wax and Soul Wax Lanterns. Stairs and slabs for
 * each smooth, brick, tile and hive block, walls for the bricks. Names match tools/quality/rework_b7/decor_data.py.
 */
public final class DecorBlocks {
    private DecorBlocks() {}

    public static void init() {}

    /** Every block here by name, for the data checks and the creative tab. */
    public static final Map<String, RegistryObject<Block>> ALL = new LinkedHashMap<>();
    public static final String[] WAXES = {"soul", "glow", "ancient", "frost"};
    public static final String[] STONES = {"stone", "deepslate", "blackstone"};
    public static final String[] WOODS = {"oak", "spruce", "dark_oak"};
    /** Glow Wax gives off a soft light, as the Glow Wax candles do. */
    public static final int GLOW_WAX_LIGHT = 9;

    static BlockBehaviour.Properties wax(String colour) {
        var p = BlockBehaviour.Properties.copy(Blocks.HONEYCOMB_BLOCK);
        return colour.equals("glow") ? p.lightLevel(s -> GLOW_WAX_LIGHT) : p;
    }

    static {
        family("beeswax_bricks", "beeswax_brick", () -> wax("bees"), true);
        for (String c : WAXES) {
            family("smooth_" + c + "_wax", "smooth_" + c + "_wax", () -> wax(c), false);
            family(c + "_wax_bricks", c + "_wax_brick", () -> wax(c), true);
            family(c + "_wax_tiles", c + "_wax_tile", () -> wax(c), false);
        }
        for (String s : STONES) {
            Block base = s.equals("stone") ? Blocks.STONE_BRICKS : s.equals("deepslate") ? Blocks.DEEPSLATE_TILES : Blocks.POLISHED_BLACKSTONE_BRICKS;
            family("hive_" + s, "hive_" + s, () -> BlockBehaviour.Properties.copy(base), false);
        }
        for (String w : WOODS) {
            Block planks = w.equals("oak") ? Blocks.OAK_PLANKS : w.equals("spruce") ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS;
            add(w + "_comb_panel", () -> new Block(BlockBehaviour.Properties.copy(planks)));
        }
        for (String g : new String[]{"honey_glass", "hex_glass"}) {
            add(g, () -> new GlassBlock(BlockBehaviour.Properties.copy(Blocks.GLASS)));
            add(g + "_pane", () -> new IronBarsBlock(BlockBehaviour.Properties.copy(Blocks.GLASS_PANE)));
        }
        add("wax_lantern", () -> new LanternBlock(BlockBehaviour.Properties.copy(Blocks.LANTERN)));
        add("soul_wax_lantern", () -> new LanternBlock(BlockBehaviour.Properties.copy(Blocks.SOUL_LANTERN)));
    }

    /** A block with its stairs and slab (and wall, for bricks): {@code prefix}_stairs, _slab, _wall. */
    static void family(String name, String prefix, Supplier<BlockBehaviour.Properties> props, boolean wall) {
        RegistryObject<Block> base = add(name, () -> new Block(props.get()));
        add(prefix + "_stairs", () -> new StairBlock(() -> base.get().defaultBlockState(), props.get()));
        add(prefix + "_slab", () -> new SlabBlock(props.get()));
        if (wall) add(prefix + "_wall", () -> new WallBlock(props.get()));
    }

    static RegistryObject<Block> add(String name, Supplier<Block> make) {
        RegistryObject<Block> b = MysticalBees.BLOCKS.register(name, make);
        MysticalBees.ITEMS.register(name, () -> new BlockItem(b.get(), new Item.Properties()));
        ALL.put(name, b);
        return b;
    }
}
