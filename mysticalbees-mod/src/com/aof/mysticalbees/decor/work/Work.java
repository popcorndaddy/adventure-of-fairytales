package com.aof.mysticalbees.decor.work;

import com.aof.mysticalbees.MysticalBees;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/**
 * Rework batch 7's working decor (owner, 27 Dec: pieces "that add to the mod and the environment that aren't
 * necessarily building blocks but add to the world around it and are fun", like Supplementaries' globe and faucet):
 * the Honey Tap, Bee Smoker, Observation Hive, Honey Pot, Candle Rack, Mead Keg, Hand Honey Spinner, Comb Wind Chime,
 * Bee Weathervane and Scarecrow, plus the Hanging Hive Lamp. Their renderers are in client/WorkRenderers.
 */
public final class Work {
    private Work() {}

    static BlockBehaviour.Properties wood() { return BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS).noOcclusion(); }

    public static final RegistryObject<Block> HONEY_TAP = block("honey_tap", () -> new HoneyTapBlock(wood().strength(1f)));
    public static final RegistryObject<Block> HONEY_POT = block("honey_pot", () -> new HoneyPotBlock(BlockBehaviour.Properties.copy(Blocks.TERRACOTTA).strength(0.8f).noOcclusion()));
    public static final RegistryObject<Block> OBSERVATION_HIVE = block("observation_hive", () -> new ObservationHiveBlock(wood()));
    public static final RegistryObject<Block> CANDLE_RACK = block("candle_rack", () -> new CandleRackBlock(wood().strength(1f)));
    public static final RegistryObject<Block> MEAD_KEG = block("mead_keg", () -> new MeadKegBlock(BlockBehaviour.Properties.copy(Blocks.BARREL).noOcclusion()));
    public static final RegistryObject<Block> HONEY_SPINNER = block("hand_honey_spinner", () -> new HoneySpinnerBlock(BlockBehaviour.Properties.copy(Blocks.BARREL).noOcclusion()));
    public static final RegistryObject<Block> WIND_CHIME = block("comb_wind_chime", () -> new WindChimeBlock(wood().strength(0.5f).noCollission()));
    public static final RegistryObject<Block> WEATHERVANE = block("bee_weathervane", () -> new WeathervaneBlock(BlockBehaviour.Properties.copy(Blocks.COPPER_BLOCK).strength(1.5f).noOcclusion()));
    public static final RegistryObject<Block> SCARECROW = MysticalBees.BLOCKS.register("scarecrow", () -> new ScarecrowBlock(BlockBehaviour.Properties.copy(Blocks.HAY_BLOCK).strength(0.8f).noOcclusion()));
    public static final RegistryObject<Item> SCARECROW_ITEM = MysticalBees.ITEMS.register("scarecrow",
            () -> new net.minecraft.world.item.DoubleHighBlockItem(SCARECROW.get(), new Item.Properties()) {
                @Override public void appendHoverText(net.minecraft.world.item.ItemStack s, net.minecraft.world.level.Level l, java.util.List<net.minecraft.network.chat.Component> t, net.minecraft.world.item.TooltipFlag f) { MysticalBees.tip(t, "tooltip.mysticalbees.scarecrow"); }
            });
    public static final RegistryObject<Block> HANGING_HIVE_LAMP = block("hanging_hive_lamp", () -> new LanternBlock(BlockBehaviour.Properties.copy(Blocks.LANTERN).lightLevel(s -> 14)));
    public static final RegistryObject<Item> BEE_SMOKER = MysticalBees.ITEMS.register("bee_smoker", () -> new BeeSmokerItem(new Item.Properties()) {
        @Override public void appendHoverText(net.minecraft.world.item.ItemStack s, net.minecraft.world.level.Level l, java.util.List<net.minecraft.network.chat.Component> t, net.minecraft.world.item.TooltipFlag f) { MysticalBees.tip(t, "tooltip.mysticalbees.bee_smoker"); }
    });

    /** Rework batch 8: dungeon loot only, no recipe. */
    public static final RegistryObject<Item> BEEKEEPERS_VEIL = MysticalBees.ITEMS.register("beekeepers_veil",
            () -> new MysticalBees.TipItem(new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON), "tooltip.mysticalbees.beekeepers_veil"));

    public static final RegistryObject<BlockEntityType<HoneyTapBlockEntity>> TAP_BE = be("honey_tap", HoneyTapBlockEntity::new, HONEY_TAP);
    public static final RegistryObject<BlockEntityType<HoneyPotBlockEntity>> POT_BE = be("honey_pot", HoneyPotBlockEntity::new, HONEY_POT);
    public static final RegistryObject<BlockEntityType<ObservationHiveBlockEntity>> OBSERVATION_BE = be("observation_hive", ObservationHiveBlockEntity::new, OBSERVATION_HIVE);
    public static final RegistryObject<BlockEntityType<CandleRackBlockEntity>> RACK_BE = be("candle_rack", CandleRackBlockEntity::new, CANDLE_RACK);
    public static final RegistryObject<BlockEntityType<MeadKegBlockEntity>> KEG_BE = be("mead_keg", MeadKegBlockEntity::new, MEAD_KEG);
    public static final RegistryObject<BlockEntityType<HoneySpinnerBlockEntity>> SPINNER_BE = be("hand_honey_spinner", HoneySpinnerBlockEntity::new, HONEY_SPINNER);
    public static final RegistryObject<BlockEntityType<WindChimeBlockEntity>> CHIME_BE = be("comb_wind_chime", WindChimeBlockEntity::new, WIND_CHIME);
    public static final RegistryObject<BlockEntityType<WeathervaneBlockEntity>> VANE_BE = be("bee_weathervane", WeathervaneBlockEntity::new, WEATHERVANE);
    public static final RegistryObject<BlockEntityType<ScarecrowBlockEntity>> SCARECROW_BE = be("scarecrow", ScarecrowBlockEntity::new, SCARECROW);

    /** List the entries (before the registers go on the bus) and put the event handlers on the Forge bus. */
    public static void init() {
        MinecraftForge.EVENT_BUS.register(Calm.class);
        MinecraftForge.EVENT_BUS.register(FleeScarecrowGoal.class);
        MinecraftForge.EVENT_BUS.register(SpinnerRecipes.class);
        MinecraftForge.EVENT_BUS.register(BeekeepersVeil.class);
        if (net.minecraftforge.fml.ModList.get().isLoaded("create"))
            MinecraftForge.EVENT_BUS.register(com.aof.mysticalbees.compat.create.BlazeBurnerHoney.class);   // batch 8
    }

    static RegistryObject<Block> block(String name, Supplier<Block> make) {
        RegistryObject<Block> b = MysticalBees.BLOCKS.register(name, make);
        MysticalBees.ITEMS.register(name, () -> new MysticalBees.TipBlockItem(b.get(), new Item.Properties(), "tooltip.mysticalbees." + name));
        return b;
    }

    @SuppressWarnings("ConstantConditions")
    static <T extends net.minecraft.world.level.block.entity.BlockEntity> RegistryObject<BlockEntityType<T>> be(String name,
            BlockEntityType.BlockEntitySupplier<T> make, RegistryObject<Block> block) {
        return MysticalBees.BLOCK_ENTITIES.register(name, () -> BlockEntityType.Builder.of(make, block.get()).build(null));
    }
}
