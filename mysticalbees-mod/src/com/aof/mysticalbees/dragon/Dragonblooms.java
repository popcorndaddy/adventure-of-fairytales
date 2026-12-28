package com.aof.mysticalbees.dragon;

import com.aof.mysticalbees.MysticalBees;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

/** The seven Dragonblooms and their seeds (rework batch 6). */
public final class Dragonblooms {
    public record Entry(RegistryObject<Block> block, RegistryObject<Item> seeds) {}

    public static final Map<String, Entry> ALL = new LinkedHashMap<>();

    static {
        for (String k : new String[] { "fire", "ice", "lightning", "dune", "astral", "thorn", "umbral" }) {
            String name = k + "_dragonbloom";
            final RegistryObject<Item>[] seeds = new RegistryObject[1];
            RegistryObject<Block> block = MysticalBees.BLOCKS.register(name, () -> new DragonbloomBlock(
                    BlockBehaviour.Properties.copy(Blocks.TORCHFLOWER_CROP).lightLevel(s -> k.equals("astral") || k.equals("fire") ? 3 : 0),
                    () -> seeds[0].get()));
            seeds[0] = MysticalBees.ITEMS.register(name + "_seeds", () -> new ItemNameBlockItem(block.get(), new Item.Properties()) {
                @Override public void appendHoverText(net.minecraft.world.item.ItemStack st, net.minecraft.world.level.Level l,
                                                      java.util.List<net.minecraft.network.chat.Component> t, net.minecraft.world.item.TooltipFlag f) {
                    t.add(net.minecraft.network.chat.Component.translatable("tooltip.mysticalbees." + name + "_seeds")
                            .withStyle(net.minecraft.ChatFormatting.GRAY));
                }
            });
            ALL.put(k, new Entry(block, seeds[0]));
        }
    }

    /** Loads this class so its entries are listed before the shared registers go on the bus. */
    public static void init() {}

    private Dragonblooms() {}
}
