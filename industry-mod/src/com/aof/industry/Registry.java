package com.aof.industry;

import com.aof.industry.machine.HearthSmelterBlockEntity;
import com.aof.industry.machine.MachineBlock;
import com.aof.industry.machine.MechanicalPressBlockEntity;
import com.aof.industry.press.PressingRecipe;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import com.aof.industry.press.PressingSerializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/** Everything the mod adds, in one place. */
public final class Registry {
    private Registry() {}

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Industry.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Industry.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Industry.MODID);
    public static final DeferredRegister<net.minecraft.world.entity.EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Industry.MODID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, Industry.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Industry.MODID);
    public static final DeferredRegister<net.minecraft.sounds.SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, Industry.MODID);
    /** Our own sounds (made from CC0 packs by tools/sound/design.py; credits in CREDITS-SOUNDS.md). */
    public static final RegistryObject<net.minecraft.sounds.SoundEvent> PRESS_STAMP = sound("machine.press.stamp"),
            PRESS_LIFT = sound("machine.press.lift"),
            ANVIL_STRIKE = sound("anvil.strike"), ANVIL_STRIKE_BEAT = sound("anvil.strike_beat"), ANVIL_BEAT = sound("anvil.beat"),
            ANVIL_DONE = sound("anvil.done"),
            QUARRY_START = sound("quarry.start"), QUARRY_STOP = sound("quarry.stop");
    private static RegistryObject<net.minecraft.sounds.SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> net.minecraft.sounds.SoundEvent.createVariableRangeEvent(new net.minecraft.resources.ResourceLocation(Industry.MODID, name)));
    }
    public static final DeferredRegister<net.minecraft.world.level.levelgen.feature.Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, Industry.MODID);
    public static final DeferredRegister<net.minecraft.world.entity.ai.village.poi.PoiType> POI_TYPES = DeferredRegister.create(ForgeRegistries.POI_TYPES, Industry.MODID);
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, Industry.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, Industry.MODID);

    // ---- ores ----
    private static BlockBehaviour.Properties stoneOre() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops().strength(3.0f, 3.0f);
    }
    public static final RegistryObject<Block> EMBERSTONE_ORE = block("emberstone_ore", () -> new Block(stoneOre().lightLevel(s -> 3)));
    public static final RegistryObject<Block> DEEPSLATE_EMBERSTONE_ORE = block("deepslate_emberstone_ore", () -> new Block(stoneOre()
            .mapColor(MapColor.DEEPSLATE).strength(4.5f, 3.0f).sound(SoundType.DEEPSLATE).lightLevel(s -> 3)));
    public static final RegistryObject<Block> MOONSILVER_ORE = block("moonsilver_ore", () -> new Block(stoneOre()));

    // ---- machines ----
    private static BlockBehaviour.Properties machine(int litLight) {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5f, 6.0f).sound(SoundType.METAL)
                .requiresCorrectToolForDrops().noOcclusion().lightLevel(s -> s.getValue(MachineBlock.LIT) ? litLight : 0);
    }
    public static final RegistryObject<Block> HEARTH_SMELTER = block("hearth_smelter", () -> new MachineBlock(machine(13), () -> Registry.HEARTH_SMELTER_BE.get()));
    public static final RegistryObject<Block> IRON_HEARTH_SMELTER = block("iron_hearth_smelter", () -> new MachineBlock(machine(13), () -> Registry.HEARTH_SMELTER_BE.get(), 1));
    public static final RegistryObject<Block> EMBERBRASS_HEARTH_SMELTER = block("emberbrass_hearth_smelter", () -> new MachineBlock(machine(14), () -> Registry.HEARTH_SMELTER_BE.get(), 2));
    public static final RegistryObject<Block> MOONSILVER_HEARTH_SMELTER = block("moonsilver_hearth_smelter", () -> new MachineBlock(machine(14), () -> Registry.HEARTH_SMELTER_BE.get(), 3));
    public static final RegistryObject<Block> CINDERITE_HEARTH_SMELTER = block("cinderite_hearth_smelter", () -> new MachineBlock(machine(14), () -> Registry.HEARTH_SMELTER_BE.get(), 4));
    public static final RegistryObject<Block> VOID_HEARTH_SMELTER = block("void_hearth_smelter", () -> new MachineBlock(machine(14), () -> Registry.HEARTH_SMELTER_BE.get(), 5));
    public static final RegistryObject<Block> MECHANICAL_PRESS = block("mechanical_press", () -> new com.aof.industry.press.PressBlock(machine(0), () -> Registry.MECHANICAL_PRESS_BE.get()));
    public static final RegistryObject<Block> IRON_MECHANICAL_PRESS = block("iron_mechanical_press", () -> new com.aof.industry.press.PressBlock(machine(0), () -> Registry.MECHANICAL_PRESS_BE.get(), 1));
    public static final RegistryObject<Block> EMBERBRASS_MECHANICAL_PRESS = block("emberbrass_mechanical_press", () -> new com.aof.industry.press.PressBlock(machine(0), () -> Registry.MECHANICAL_PRESS_BE.get(), 2));
    public static final RegistryObject<Block> MOONSILVER_MECHANICAL_PRESS = block("moonsilver_mechanical_press", () -> new com.aof.industry.press.PressBlock(machine(0), () -> Registry.MECHANICAL_PRESS_BE.get(), 3));
    public static final RegistryObject<Block> CINDERITE_MECHANICAL_PRESS = block("cinderite_mechanical_press", () -> new com.aof.industry.press.PressBlock(machine(0), () -> Registry.MECHANICAL_PRESS_BE.get(), 4));
    public static final RegistryObject<Block> VOID_MECHANICAL_PRESS = block("void_mechanical_press", () -> new com.aof.industry.press.PressBlock(machine(0), () -> Registry.MECHANICAL_PRESS_BE.get(), 5));
    @SuppressWarnings("ConstantConditions")
    public static final RegistryObject<BlockEntityType<HearthSmelterBlockEntity>> HEARTH_SMELTER_BE = BLOCK_ENTITIES.register("hearth_smelter",
            () -> BlockEntityType.Builder.of(HearthSmelterBlockEntity::new, HEARTH_SMELTER.get(), IRON_HEARTH_SMELTER.get(),
                    EMBERBRASS_HEARTH_SMELTER.get(), MOONSILVER_HEARTH_SMELTER.get(), CINDERITE_HEARTH_SMELTER.get(), VOID_HEARTH_SMELTER.get()).build(null));
    @SuppressWarnings("ConstantConditions")
    public static final RegistryObject<BlockEntityType<MechanicalPressBlockEntity>> MECHANICAL_PRESS_BE = BLOCK_ENTITIES.register("mechanical_press",
            () -> BlockEntityType.Builder.of(MechanicalPressBlockEntity::new, MECHANICAL_PRESS.get(), IRON_MECHANICAL_PRESS.get(),
                    EMBERBRASS_MECHANICAL_PRESS.get(), MOONSILVER_MECHANICAL_PRESS.get(), CINDERITE_MECHANICAL_PRESS.get(), VOID_MECHANICAL_PRESS.get()).build(null));

    // ---- Chapter 1: the Artificer's Anvil and its hammers ----
    // ---- Stage II, Ch 4: shared heat ----
    public static final RegistryObject<Block> EMBER_BOILER = block("ember_boiler", () -> new MachineBlock(machine(13), () -> Registry.EMBER_BOILER_BE.get()));
    public static final RegistryObject<BlockEntityType<com.aof.industry.heat.EmberBoilerBlockEntity>> EMBER_BOILER_BE = BLOCK_ENTITIES.register("ember_boiler",
            () -> BlockEntityType.Builder.of(com.aof.industry.heat.EmberBoilerBlockEntity::new, EMBER_BOILER.get()).build(null));
    public static final RegistryObject<Block> HEAT_PIPE = block("brass_heat_pipe", () -> new com.aof.industry.heat.HeatPipeBlock(
            BlockBehaviour.Properties.of().strength(2f, 6f).sound(net.minecraft.world.level.block.SoundType.COPPER).noOcclusion()
                    .lightLevel(s -> s.getValue(com.aof.industry.heat.HeatPipeBlock.HOT) ? 4 : 0)));
    // ---- Stage II, Ch 5: steel ----
    public static final RegistryObject<Block> ALLOY_CRUCIBLE = block("alloy_crucible", () -> new com.aof.industry.crucible.AlloyCrucibleBlock(machine(13), () -> Registry.ALLOY_CRUCIBLE_BE.get()));
    public static final RegistryObject<BlockEntityType<com.aof.industry.crucible.AlloyCrucibleBlockEntity>> ALLOY_CRUCIBLE_BE = BLOCK_ENTITIES.register("alloy_crucible",
            () -> BlockEntityType.Builder.of(com.aof.industry.crucible.AlloyCrucibleBlockEntity::new, ALLOY_CRUCIBLE.get()).build(null));
    // ---- Stage II, Ch 6: more from every ore ----
    public static final RegistryObject<Block> CRUSHER = block("crusher", () -> new com.aof.industry.ore.OreMachineBlock(machine(8), () -> Registry.CRUSHER_BE.get(), com.aof.industry.ore.OreMachineBlock.CRUSHER_SHAPE));
    public static final RegistryObject<BlockEntityType<com.aof.industry.ore.CrusherBlockEntity>> CRUSHER_BE = BLOCK_ENTITIES.register("crusher",
            () -> BlockEntityType.Builder.of(com.aof.industry.ore.CrusherBlockEntity::new, CRUSHER.get()).build(null));
    public static final RegistryObject<Block> SIFTING_TABLE = block("sifting_table", () -> new com.aof.industry.ore.SiftingTableBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5f).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistryObject<BlockEntityType<com.aof.industry.ore.SiftingTableBlockEntity>> SIFTING_TABLE_BE = BLOCK_ENTITIES.register("sifting_table",
            () -> BlockEntityType.Builder.of(com.aof.industry.ore.SiftingTableBlockEntity::new, SIFTING_TABLE.get()).build(null));
    public static final RegistryObject<Block> SIFTER = block("sifter", () -> new com.aof.industry.ore.OreMachineBlock(machine(8), () -> Registry.SIFTER_BE.get(), com.aof.industry.ore.OreMachineBlock.SIFTER_SHAPE));
    public static final RegistryObject<BlockEntityType<com.aof.industry.ore.SifterBlockEntity>> SIFTER_BE = BLOCK_ENTITIES.register("sifter",
            () -> BlockEntityType.Builder.of(com.aof.industry.ore.SifterBlockEntity::new, SIFTER.get()).build(null));
    public static final RegistryObject<Block> HAND_CRANK = block("hand_crank", () -> new com.aof.industry.crank.HandCrankBlock(
            BlockBehaviour.Properties.of().strength(1.5f).sound(net.minecraft.world.level.block.SoundType.WOOD).noOcclusion()));
    public static final RegistryObject<BlockEntityType<com.aof.industry.crank.HandCrankBlockEntity>> HAND_CRANK_BE = BLOCK_ENTITIES.register("hand_crank",
            () -> BlockEntityType.Builder.of(com.aof.industry.crank.HandCrankBlockEntity::new, HAND_CRANK.get()).build(null));
    public static final RegistryObject<Block> WATER_WHEEL = BLOCKS.register("water_wheel", () -> new com.aof.industry.wheel.WaterWheelBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f, 3.0f).sound(SoundType.WOOD).noOcclusion().forceSolidOn()));
    public static final RegistryObject<Item> WATER_WHEEL_ITEM = ITEMS.register("water_wheel", () -> new com.aof.industry.wheel.WaterWheelItem(WATER_WHEEL.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<com.aof.industry.wheel.WaterWheelBlockEntity>> WATER_WHEEL_BE = BLOCK_ENTITIES.register("water_wheel",
            () -> BlockEntityType.Builder.of(com.aof.industry.wheel.WaterWheelBlockEntity::new, WATER_WHEEL.get()).build(null));
    // ---- the turning network (owner, 29 Dec): shafts, a Gearbox and the Emberforge's Flywheel ----
    private static RegistryObject<Block> turning(String name, com.aof.industry.turning.ShaftBlock.Kind kind, MapColor color, SoundType sound, float hard) {
        return block(name, () -> new com.aof.industry.turning.ShaftBlock(kind, BlockBehaviour.Properties.of().mapColor(color).strength(hard, 4.0f).sound(sound).noOcclusion()));
    }
    public static final RegistryObject<Block> WOODEN_SHAFT = turning("wooden_shaft", com.aof.industry.turning.ShaftBlock.Kind.SHAFT, MapColor.WOOD, SoundType.WOOD, 1.0f);
    public static final RegistryObject<Block> IRON_SHAFT = turning("iron_shaft", com.aof.industry.turning.ShaftBlock.Kind.SHAFT, MapColor.METAL, SoundType.METAL, 1.5f);
    public static final RegistryObject<Block> GEARBOX = turning("gearbox", com.aof.industry.turning.ShaftBlock.Kind.GEARBOX, MapColor.WOOD, SoundType.WOOD, 2.0f);
    public static final RegistryObject<Block> FLYWHEEL = turning("flywheel", com.aof.industry.turning.ShaftBlock.Kind.FLYWHEEL, MapColor.METAL, SoundType.METAL, 2.5f);
    public static final RegistryObject<BlockEntityType<com.aof.industry.turning.ShaftBlockEntity>> SHAFT_BE = BLOCK_ENTITIES.register("shaft",
            () -> BlockEntityType.Builder.of(com.aof.industry.turning.ShaftBlockEntity::new, WOODEN_SHAFT.get(), IRON_SHAFT.get(), GEARBOX.get(), FLYWHEEL.get()).build(null));
    public static final RegistryObject<Item> DRIVE_BELT = ITEMS.register("drive_belt", () -> new com.aof.industry.belt.DriveBeltItem(new Item.Properties()));
    public static final RegistryObject<Block> BELT_POST = block("belt_post", () -> new com.aof.industry.belt.BeltPostBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f, 3.0f).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistryObject<BlockEntityType<com.aof.industry.belt.BeltPostBlockEntity>> BELT_POST_BE = BLOCK_ENTITIES.register("belt_post",
            () -> BlockEntityType.Builder.of(com.aof.industry.belt.BeltPostBlockEntity::new, BELT_POST.get()).build(null));
    /** Item and Fluid Pipes by metal: copper, Emberbrass, Moonsilver, Cinderite, Voidstone (owner, 29 Dec). The copper Item Pipe keeps its old id. */
    private static BlockBehaviour.Properties pipe() {
        return BlockBehaviour.Properties.of().strength(1.0f, 4.0f).sound(SoundType.COPPER).noOcclusion().isViewBlocking((s, l, p) -> false).isSuffocating((s, l, p) -> false);
    }
    public static final java.util.List<RegistryObject<Block>> ITEM_PIPES = java.util.Arrays.stream(com.aof.industry.pipe.PipeTier.values())
            .map(t -> block(t.ordinal() == 0 ? "item_pipe" : t.id() + "_item_pipe", () -> new com.aof.industry.pipe.ItemPipeBlock(pipe(), t))).toList();
    public static final RegistryObject<Block> ITEM_PIPE = ITEM_PIPES.get(0);
    public static final RegistryObject<BlockEntityType<com.aof.industry.pipe.ItemPipeBlockEntity>> ITEM_PIPE_BE = BLOCK_ENTITIES.register("item_pipe",
            () -> BlockEntityType.Builder.of(com.aof.industry.pipe.ItemPipeBlockEntity::new, all(ITEM_PIPES)).build(null));
    public static final java.util.List<RegistryObject<Block>> FLUID_PIPES = java.util.Arrays.stream(com.aof.industry.pipe.PipeTier.values())
            .map(t -> block(t.id() + "_fluid_pipe", () -> new com.aof.industry.pipe.FluidPipeBlock(pipe(), t))).toList();
    public static final RegistryObject<BlockEntityType<com.aof.industry.pipe.FluidPipeBlockEntity>> FLUID_PIPE_BE = BLOCK_ENTITIES.register("fluid_pipe",
            () -> BlockEntityType.Builder.of(com.aof.industry.pipe.FluidPipeBlockEntity::new, all(FLUID_PIPES)).build(null));
    static Block[] all(java.util.List<RegistryObject<Block>> l) { return l.stream().map(RegistryObject::get).toArray(Block[]::new); }
    /** Owner, 20 Dec: a clip-on plate for belts, pipe ends and the Transfer Arm; set by right-clicking, no screen. */
    /** An Item Filter clipped onto a chest or other storage (owner, 21 Dec). */
    public static final RegistryObject<net.minecraft.world.entity.EntityType<com.aof.industry.filter.ChestFilter>> CHEST_FILTER = ENTITIES.register("chest_filter",
            () -> net.minecraft.world.entity.EntityType.Builder.<com.aof.industry.filter.ChestFilter>of(com.aof.industry.filter.ChestFilter::new, net.minecraft.world.entity.MobCategory.MISC)
                    .sized(0.8f, 0.3f).fireImmune().clientTrackingRange(10).updateInterval(Integer.MAX_VALUE).build("chest_filter"));
    public static final RegistryObject<Item> ITEM_FILTER = ITEMS.register("item_filter", () -> new Item(new Item.Properties()));
    /** Owner, 20 Dec: takes from behind, gives in front, one item a swing, no power needed; look v4 approved. */
    /** Owner, 20 Dec: 3 long, 2 tall, 1 deep, placed whole; its storage joins by touching (the Sophisticated Storage route). */
    public static final RegistryObject<Block> ASSEMBLER = block("assembler", () -> new com.aof.industry.assembler.AssemblerBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3.5f, 8.0f).sound(SoundType.STONE).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistryObject<BlockEntityType<com.aof.industry.assembler.AssemblerBlockEntity>> ASSEMBLER_BE = BLOCK_ENTITIES.register("assembler",
            () -> BlockEntityType.Builder.of(com.aof.industry.assembler.AssemblerBlockEntity::new, ASSEMBLER.get()).build(null));
    public static final RegistryObject<MenuType<com.aof.industry.assembler.AssemblerMenu>> ASSEMBLER_MENU = MENUS.register("assembler",
            () -> IForgeMenuType.create(com.aof.industry.assembler.AssemblerMenu::client));
    // ---- Storage Bins (owner, 29 Dec) ----
    private static BlockBehaviour.Properties cabinet() { return BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5f, 3.0f).sound(SoundType.WOOD).noOcclusion().isRedstoneConductor((s, l, p) -> true); }
    private static RegistryObject<Block> bin(String name, int drawers, boolean packed) { return block(name, () -> new com.aof.industry.bin.BinBlock(drawers, packed, cabinet())); }
    public static final java.util.List<RegistryObject<Block>> BINS = java.util.stream.Stream.of("oak", "spruce", "dark_oak").flatMap(w -> java.util.stream.Stream.of(1, 2, 4).map(n -> bin(w + "_bin_" + n, n, false))).toList();
    public static final RegistryObject<Block> COMPACTOR = bin("compactor", 1, true);
    public static final RegistryObject<BlockEntityType<com.aof.industry.bin.BinBlockEntity>> BIN_BE = BLOCK_ENTITIES.register("bin", () -> BlockEntityType.Builder.of(com.aof.industry.bin.BinBlockEntity::new,
            java.util.stream.Stream.concat(BINS.stream(), java.util.stream.Stream.of(COMPACTOR)).map(RegistryObject::get).toArray(Block[]::new)).build(null));
    public static final java.util.List<RegistryObject<Item>> CAPACITY_UPGRADES = java.util.Arrays.stream(com.aof.industry.bin.Trim.values()).skip(1)
            .map(t -> ITEMS.register(t.getSerializedName() + "_capacity_upgrade", () -> (Item) new com.aof.industry.bin.BinUpgradeItem(t, new Item.Properties().stacksTo(16)))).toList();
    public static final RegistryObject<Item> VOID_UPGRADE = ITEMS.register("void_upgrade", () -> new com.aof.industry.bin.BinUpgradeItem(com.aof.industry.bin.Trim.NONE, new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Block> BIN_CONTROLLER = block("bin_controller", () -> new com.aof.industry.bin.BinControllerBlock(cabinet()));
    public static final RegistryObject<BlockEntityType<com.aof.industry.bin.BinControllerBlockEntity>> BIN_CONTROLLER_BE = BLOCK_ENTITIES.register("bin_controller",
            () -> BlockEntityType.Builder.of(com.aof.industry.bin.BinControllerBlockEntity::new, BIN_CONTROLLER.get()).build(null));
    public static final RegistryObject<Block> CONVEYOR = block("conveyor", () -> new com.aof.industry.conveyor.ConveyorBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.0f, 4.0f).sound(SoundType.LANTERN).noOcclusion().isViewBlocking((s, l, p) -> false).isSuffocating((s, l, p) -> false)));
    public static final RegistryObject<BlockEntityType<com.aof.industry.conveyor.ConveyorBlockEntity>> CONVEYOR_BE = BLOCK_ENTITIES.register("conveyor",
            () -> BlockEntityType.Builder.of(com.aof.industry.conveyor.ConveyorBlockEntity::new, CONVEYOR.get()).build(null));
    /** The Reclaimer (owner, 21 Dec): an anvil whose hammer takes gear apart by itself. */
    public static final RegistryObject<Block> RECLAIMER = block("reclaimer", () -> new com.aof.industry.reclaim.ReclaimerBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0f, 1200f).sound(SoundType.ANVIL).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistryObject<BlockEntityType<com.aof.industry.reclaim.ReclaimerBlockEntity>> RECLAIMER_BE = BLOCK_ENTITIES.register("reclaimer",
            () -> BlockEntityType.Builder.of(com.aof.industry.reclaim.ReclaimerBlockEntity::new, RECLAIMER.get()).build(null));
    /** The Mixing Vat (owner, 21 Dec): a witch's cauldron that runs other machines' mixing, cooking, brewing and dyeing. */
    public static final RegistryObject<Block> MIXING_VAT = block("mixing_vat", () -> new com.aof.industry.vat.MixingVatBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.0f, 6.0f).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistryObject<BlockEntityType<com.aof.industry.vat.MixingVatBlockEntity>> MIXING_VAT_BE = BLOCK_ENTITIES.register("mixing_vat",
            () -> BlockEntityType.Builder.of(com.aof.industry.vat.MixingVatBlockEntity::new, MIXING_VAT.get()).build(null));
    public static final RegistryObject<Block> ARTIFICERS_ANVIL = block("artificers_anvil", () -> new com.aof.industry.anvil.ArtificersAnvilBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0f, 1200f).sound(SoundType.ANVIL)
                    .requiresCorrectToolForDrops().noOcclusion().lightLevel(s -> 4)));
    @SuppressWarnings("ConstantConditions")
    public static final RegistryObject<BlockEntityType<com.aof.industry.anvil.ArtificersAnvilBlockEntity>> ARTIFICERS_ANVIL_BE = BLOCK_ENTITIES.register("artificers_anvil",
            () -> BlockEntityType.Builder.of(com.aof.industry.anvil.ArtificersAnvilBlockEntity::new, ARTIFICERS_ANVIL.get()).build(null));
    public static final RegistryObject<Item> ARTIFICERS_HAMMER = hammer("artificers_hammer", com.aof.industry.anim.AnvilWork.Hammer.IRON);
    public static final RegistryObject<Item> EMBERBRASS_HAMMER = hammer("emberbrass_hammer", com.aof.industry.anim.AnvilWork.Hammer.EMBERBRASS);
    public static final RegistryObject<Item> MOONSILVER_HAMMER = hammer("moonsilver_hammer", com.aof.industry.anim.AnvilWork.Hammer.MOONSILVER);
    public static final DeferredRegister<net.minecraft.core.particles.ParticleType<?>> PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, Industry.MODID);
    public static final RegistryObject<net.minecraft.core.particles.SimpleParticleType> ANVIL_SPARK = PARTICLES.register("anvil_spark",
            () -> new net.minecraft.core.particles.SimpleParticleType(false) {});
    /** The Assembler's stacks: a slow green-grey smoke (vanilla's own smoke sprites, tinted). */
    public static final RegistryObject<net.minecraft.core.particles.SimpleParticleType> RUNE_SMOKE = PARTICLES.register("rune_smoke",
            () -> new net.minecraft.core.particles.SimpleParticleType(false) {});
    /** The Mixing Vat's smoke: vanilla's smoke sprites, tinted on the client to what the vat is making. */
    public static final RegistryObject<net.minecraft.core.particles.SimpleParticleType> VAT_SMOKE = PARTICLES.register("vat_smoke",
            () -> new net.minecraft.core.particles.SimpleParticleType(false) {});


    // ---- Stage III, Ch 9: Resonance pockets (owner approved 22 Dec) ----
    private static BlockBehaviour.Properties crystal(int light, SoundType sound) {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).forceSolidOn().noOcclusion().sound(sound).strength(1.5f)
                .lightLevel(s -> com.aof.industry.resonance.ResonanceCrystalBlock.Drainable.light(s, light)).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY);
    }
    public static final RegistryObject<Block> RESONANT_SLATE = block("resonant_slate", () -> new net.minecraft.world.level.block.RotatedPillarBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.DEEPSLATE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0f, 6.0f).sound(SoundType.DEEPSLATE)));
    /** Quiet underfoot (calcite's sound, not amethyst's chime), so a pocket stays silent until a compass finds it. */
    public static final RegistryObject<Block> RESONANCE_BLOCK = block("resonance_block", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_LIGHT_BLUE).requiresCorrectToolForDrops().strength(1.5f).sound(SoundType.CALCITE)));
    public static final RegistryObject<Block> BUDDING_RESONANCE = block("budding_resonance", () -> new com.aof.industry.resonance.BuddingResonanceBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_LIGHT_BLUE).randomTicks().requiresCorrectToolForDrops().strength(1.5f).sound(SoundType.CALCITE)
            .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));
    public static final RegistryObject<Block> RESONANCE_SLIVER = block("resonance_sliver", () -> new com.aof.industry.resonance.ResonanceCrystalBlock.Drainable(com.aof.industry.resonance.ResonanceRules.Stage.SLIVER, 3, 4, 0, crystal(1, SoundType.SMALL_AMETHYST_BUD)));
    public static final RegistryObject<Block> RESONANCE_BLOOM = block("resonance_bloom", () -> new com.aof.industry.resonance.ResonanceCrystalBlock.Drainable(com.aof.industry.resonance.ResonanceRules.Stage.BLOOM, 5, 3, 24, crystal(2, SoundType.LARGE_AMETHYST_BUD)));
    public static final RegistryObject<Block> RESONANCE_CLUSTER = block("resonance_cluster", () -> new com.aof.industry.resonance.ResonanceCrystalBlock.Drainable(com.aof.industry.resonance.ResonanceRules.Stage.CLUSTER, 7, 3, 10, crystal(4, SoundType.AMETHYST_CLUSTER)));
    /** About one pocket in five has one on its floor. Named Heart Crystal (29 Dec); it makes the Resonant Heart every Rune Core needs. */
    public static final RegistryObject<Block> ECHO_BLOOM = block("echo_bloom", () -> new com.aof.industry.resonance.ResonanceCrystalBlock(16, 4, 4, crystal(10, SoundType.AMETHYST_CLUSTER).strength(3f)));
    public static final RegistryObject<net.minecraft.world.level.levelgen.feature.Feature<?>> RESONANCE_POCKET = FEATURES.register("resonance_pocket",
            () -> new com.aof.industry.resonance.ResonancePocketFeature(com.aof.industry.resonance.ResonancePocketFeature.Kind.OVERWORLD));
    static {
        for (var k : com.aof.industry.resonance.ResonancePocketFeature.Kind.values())
            if (k != com.aof.industry.resonance.ResonancePocketFeature.Kind.OVERWORLD) FEATURES.register(k.id, () -> new com.aof.industry.resonance.ResonancePocketFeature(k));
    }
    /** Budding Resonance as a point of interest (the way villages track beds), which is how the compass finds pockets cheaply. */
    public static final RegistryObject<net.minecraft.world.entity.ai.village.poi.PoiType> BUDDING_RESONANCE_POI = POI_TYPES.register("budding_resonance",
            () -> new net.minecraft.world.entity.ai.village.poi.PoiType(com.google.common.collect.ImmutableSet.copyOf(BUDDING_RESONANCE.get().getStateDefinition().getPossibleStates()), 0, 1));
    public static final RegistryObject<Item> RESONANCE_SHARD = item("resonance_shard");
    public static final RegistryObject<Item> RESONANT_HEART = ITEMS.register("resonant_heart", () -> new Item(new Item.Properties().rarity(net.minecraft.world.item.Rarity.UNCOMMON)));
    public static final RegistryObject<Item> RESONANCE_COMPASS = ITEMS.register("resonance_compass", () -> new com.aof.industry.resonance.ResonanceCompassItem(new Item.Properties()));
    public static final RegistryObject<Item> INSPECTORS_SPECTACLES = ITEMS.register("inspectors_spectacles", () -> new com.aof.industry.resonance.SpectaclesItem(new Item.Properties()));

    // ---- Stage III, Ch 10: holding the hum (owner approved 22 Dec; the liquid is in resonance/RawResonance) ----
    private static BlockBehaviour.Properties resonanceMachine(java.util.function.ToIntFunction<net.minecraft.world.level.block.state.BlockState> light) {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0f, 6.0f).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion().lightLevel(light);
    }
    public static final RegistryObject<Block> RESONANCE_EXTRACTOR = block("resonance_extractor", () -> new com.aof.industry.resonance.ExtractorBlock(
            resonanceMachine(s -> s.getValue(com.aof.industry.resonance.ExtractorBlock.DRAWING) ? 10 : 5)));
    public static final RegistryObject<Block> RESONANCE_ATTUNER = block("resonance_attuner", () -> new com.aof.industry.resonance.AttunerBlock(resonanceMachine(s -> 9)));
    public static final RegistryObject<BlockEntityType<com.aof.industry.resonance.ExtractorBlockEntity>> RESONANCE_EXTRACTOR_BE = BLOCK_ENTITIES.register("resonance_extractor",
            () -> BlockEntityType.Builder.of(com.aof.industry.resonance.ExtractorBlockEntity::new, RESONANCE_EXTRACTOR.get()).build(null));
    public static final RegistryObject<BlockEntityType<com.aof.industry.resonance.AttunerBlockEntity>> RESONANCE_ATTUNER_BE = BLOCK_ENTITIES.register("resonance_attuner",
            () -> BlockEntityType.Builder.of(com.aof.industry.resonance.AttunerBlockEntity::new, RESONANCE_ATTUNER.get()).build(null));

    // ---- Stage III, Ch 11: runes and sigils (owner approved 22 Dec; walkthrough 23 Dec: Reach cut; Gathering, Plenty and Mending added) ----
    private static BlockBehaviour.Properties runeStone() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(3.5f, 9.0f).sound(SoundType.DEEPSLATE_BRICKS).requiresCorrectToolForDrops().noOcclusion().lightLevel(s -> 4);
    }
    public static final RegistryObject<Block> RUNE_TABLE = block("rune_table", () -> new com.aof.industry.rune.RuneTableBlock(runeStone()));
    public static final RegistryObject<Block> RUNE_PEDESTAL = block("rune_pedestal", () -> new com.aof.industry.rune.RunePedestalBlock(runeStone()));
    public static final RegistryObject<BlockEntityType<com.aof.industry.rune.RuneTableBlockEntity>> RUNE_TABLE_BE = BLOCK_ENTITIES.register("rune_table",
            () -> BlockEntityType.Builder.of(com.aof.industry.rune.RuneTableBlockEntity::new, RUNE_TABLE.get()).build(null));
    public static final RegistryObject<BlockEntityType<com.aof.industry.rune.RunePedestalBlockEntity>> RUNE_PEDESTAL_BE = BLOCK_ENTITIES.register("rune_pedestal",
            () -> BlockEntityType.Builder.of(com.aof.industry.rune.RunePedestalBlockEntity::new, RUNE_PEDESTAL.get()).build(null));
    public static final RegistryObject<Item> RUNESTEEL_INGOT = item("runesteel_ingot");
    public static final RegistryObject<Item> BLANK_SIGIL = ITEMS.register("blank_sigil", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> KINDLING_SIGIL = ITEMS.register("kindling_sigil",
            () -> new com.aof.industry.rune.SigilItem(com.aof.industry.rune.SigilType.KINDLING, new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final RegistryObject<Item> WISDOM_SIGIL = ITEMS.register("wisdom_sigil",
            () -> new com.aof.industry.rune.SigilItem(com.aof.industry.rune.SigilType.WISDOM, new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final RegistryObject<Item> GATHERING_SIGIL = ITEMS.register("gathering_sigil",
            () -> new com.aof.industry.rune.SigilItem(com.aof.industry.rune.SigilType.GATHERING, new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final RegistryObject<Item> PLENTY_SIGIL = ITEMS.register("plenty_sigil",
            () -> new com.aof.industry.rune.SigilItem(com.aof.industry.rune.SigilType.PLENTY, new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final RegistryObject<Item> MENDING_SIGIL = ITEMS.register("mending_sigil",
            () -> new com.aof.industry.rune.SigilItem(com.aof.industry.rune.SigilType.MENDING, new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final RegistryObject<net.minecraft.world.entity.EntityType<com.aof.industry.rune.SigilMark>> SIGIL_MARK = ENTITIES.register("sigil_mark",
            () -> net.minecraft.world.entity.EntityType.Builder.<com.aof.industry.rune.SigilMark>of(com.aof.industry.rune.SigilMark::new, net.minecraft.world.entity.MobCategory.MISC)
                    .sized(0.6f, 0.6f).fireImmune().clientTrackingRange(10).updateInterval(Integer.MAX_VALUE).build("sigil_mark"));


    // ---- Stage III, Ch 12: the Rune Core (owner approved 22 Dec: the Armillary; pylon gems like AE2 cells) ----
        public static final RegistryObject<Block> CORE_FLAGSTONE = block("core_flagstone", () -> new Block(runeStone().lightLevel(s -> 0)));
    public static final RegistryObject<Block> RUNE_CORE = block("rune_core", () -> new com.aof.industry.runecore.RuneCoreBlock(runeStone().lightLevel(s -> s.getValue(com.aof.industry.runecore.RuneCoreBlock.AWAKE) ? 15 : 4)),
            b -> new com.aof.industry.runecore.RuneCoreItem(b, new Item.Properties()));
    public static final RegistryObject<Block> CORE_PYLON = block("core_pylon", () -> new com.aof.industry.runecore.CorePylonBlock(runeStone().lightLevel(s -> s.getValue(com.aof.industry.runecore.CorePylonBlock.LIT) ? 10 : 2)));
    public static final RegistryObject<BlockEntityType<com.aof.industry.runecore.RuneCoreBlockEntity>> RUNE_CORE_BE = BLOCK_ENTITIES.register("rune_core",
            () -> BlockEntityType.Builder.of(com.aof.industry.runecore.RuneCoreBlockEntity::new, RUNE_CORE.get()).build(null));
    public static final RegistryObject<BlockEntityType<com.aof.industry.runecore.CorePylonBlockEntity>> CORE_PYLON_BE = BLOCK_ENTITIES.register("core_pylon",
            () -> BlockEntityType.Builder.of(com.aof.industry.runecore.CorePylonBlockEntity::new, CORE_PYLON.get()).build(null));
    public static final RegistryObject<MenuType<com.aof.industry.runecore.CoreMenu>> CORE_MENU = MENUS.register("rune_core",
            () -> IForgeMenuType.create(com.aof.industry.runecore.CoreMenu::client));
    public static final RegistryObject<Item> ROUGH_GEM = gem(com.aof.industry.runecore.CoreRules.Grade.ROUGH, net.minecraft.world.item.Rarity.UNCOMMON);
    public static final RegistryObject<Item> CUT_GEM = gem(com.aof.industry.runecore.CoreRules.Grade.CUT, net.minecraft.world.item.Rarity.UNCOMMON);
    public static final RegistryObject<Item> POLISHED_GEM = gem(com.aof.industry.runecore.CoreRules.Grade.POLISHED, net.minecraft.world.item.Rarity.RARE);
    public static final RegistryObject<Item> RADIANT_GEM = gem(com.aof.industry.runecore.CoreRules.Grade.RADIANT, net.minecraft.world.item.Rarity.EPIC);
    private static RegistryObject<Item> gem(com.aof.industry.runecore.CoreRules.Grade g, net.minecraft.world.item.Rarity r) {
        return ITEMS.register(g.id(), () -> new com.aof.industry.runecore.GemItem(g, new Item.Properties().rarity(r).fireResistant()));
    }
    // ---- Stage III, Ch 14: the Arcane Quarry and tanks (owner approved 23 Dec) ----
    private static BlockBehaviour.Properties quarryMachine() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(3.5f, 8.0f).sound(SoundType.DEEPSLATE_BRICKS).requiresCorrectToolForDrops().noOcclusion();
    }
    public static final RegistryObject<Block> QUARRY_CONTROLLER = block("quarry_controller", () -> new com.aof.industry.quarry.QuarryControllerBlock(
            quarryMachine().lightLevel(s -> s.getValue(com.aof.industry.quarry.QuarryControllerBlock.LIT) ? 9 : 2)));
    public static final RegistryObject<Block> QUARRY_PILLAR = pillar("quarry_pillar", 0), MOONSILVER_QUARRY_PILLAR = pillar("moonsilver_quarry_pillar", 1),
            CINDERITE_QUARRY_PILLAR = pillar("cinderite_quarry_pillar", 2), VOIDSTONE_QUARRY_PILLAR = pillar("voidstone_quarry_pillar", 3);
    private static RegistryObject<Block> pillar(String name, int tier) { return block(name, () -> new com.aof.industry.quarry.QuarryPillarBlock(tier,
            quarryMachine().lightLevel(s -> s.getValue(com.aof.industry.quarry.QuarryPillarBlock.LIT) ? 10 : 2))); }
    public static final RegistryObject<BlockEntityType<com.aof.industry.quarry.QuarryControllerBlockEntity>> QUARRY_CONTROLLER_BE = BLOCK_ENTITIES.register("quarry_controller",
            () -> BlockEntityType.Builder.of(com.aof.industry.quarry.QuarryControllerBlockEntity::new, QUARRY_CONTROLLER.get()).build(null));
    public static final RegistryObject<MenuType<com.aof.industry.machine.MachineMenu>> MACHINE_MENU = MENUS.register("machine",
            () -> IForgeMenuType.create(com.aof.industry.machine.MachineMenu::client));
    public static final RegistryObject<MenuType<com.aof.industry.quarry.QuarryMenu>> QUARRY_MENU = MENUS.register("quarry_controller",
            () -> IForgeMenuType.create(com.aof.industry.quarry.QuarryMenu::client));
    private static BlockBehaviour.Properties tankProps() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5f, 6.0f).sound(SoundType.COPPER).noOcclusion()
                .isViewBlocking((s, l, p) -> false).isSuffocating((s, l, p) -> false).isRedstoneConductor((s, l, p) -> false);
    }
    public static final RegistryObject<Block> COPPER_TANK = tank("copper_tank", 0), EMBERBRASS_TANK = tank("emberbrass_tank", 1), MOONSILVER_TANK = tank("moonsilver_tank", 2), CINDERITE_TANK = tank("cinderite_tank", 3), VOID_TANK = tank("void_tank", 4);
    private static RegistryObject<Block> tank(String name, int tier) {
        RegistryObject<Block> b = BLOCKS.register(name, () -> new com.aof.industry.tank.TankBlock(tier, tankProps()));
        ITEMS.register(name, () -> new com.aof.industry.tank.TankItem(b.get(), new Item.Properties()));
        return b;
    }
    public static final RegistryObject<BlockEntityType<com.aof.industry.tank.TankBlockEntity>> TANK_BE = BLOCK_ENTITIES.register("tank",
            () -> BlockEntityType.Builder.of(com.aof.industry.tank.TankBlockEntity::new, COPPER_TANK.get(), EMBERBRASS_TANK.get(), MOONSILVER_TANK.get(), CINDERITE_TANK.get(), VOID_TANK.get()).build(null));

    // ---- Stage III, Ch 15: the Scrying Orb (owner approved 23 Dec) ----
    public static final RegistryObject<Item> SCRYING_ORB = ITEMS.register("scrying_orb", () -> new com.aof.industry.runecore.ScryingOrbItem(
            new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE)));

    // ---- Ch 8 and 13: Blueprints (spec docs/superpowers/specs/2026-12-24-industry-blueprints.md) ----
    public static final RegistryObject<Item> BLANK_BLUEPRINT = item("blank_blueprint");
    public static final RegistryObject<Item> BLUEPRINT = ITEMS.register("blueprint", () -> new com.aof.industry.blueprint.BlueprintItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> BLUEPRINT_QUILL = ITEMS.register("blueprint_quill", () -> new com.aof.industry.blueprint.BlueprintQuillItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Block> BLUEPRINT_TABLE = block("blueprint_table", () -> new com.aof.industry.blueprint.BlueprintTableBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(2.5f).sound(SoundType.WOOD).noOcclusion().ignitedByLava()));
    public static final RegistryObject<BlockEntityType<com.aof.industry.blueprint.BlueprintTableBlockEntity>> BLUEPRINT_TABLE_BE = BLOCK_ENTITIES.register("blueprint_table",
            () -> BlockEntityType.Builder.of(com.aof.industry.blueprint.BlueprintTableBlockEntity::new, BLUEPRINT_TABLE.get()).build(null));
    public static final RegistryObject<MenuType<com.aof.industry.blueprint.BlueprintTableMenu>> BLUEPRINT_TABLE_MENU = MENUS.register("blueprint_table",
            () -> IForgeMenuType.create(com.aof.industry.blueprint.BlueprintTableMenu::client));
    /** No item of its own: a Blueprint used on the ground sets it. */
    public static final RegistryObject<Block> BUILDERS_STAKE = BLOCKS.register("builders_stake", () -> new com.aof.industry.blueprint.BuildersStakeBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.5f).sound(SoundType.WOOD).noOcclusion()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));
    public static final RegistryObject<BlockEntityType<com.aof.industry.blueprint.BuildersStakeBlockEntity>> BUILDERS_STAKE_BE = BLOCK_ENTITIES.register("builders_stake",
            () -> BlockEntityType.Builder.of(com.aof.industry.blueprint.BuildersStakeBlockEntity::new, BUILDERS_STAKE.get()).build(null));
    public static final DeferredRegister<com.mojang.serialization.Codec<? extends net.minecraftforge.common.loot.IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, Industry.MODID);
    static { LOOT_MODIFIERS.register("chest_finds", com.aof.industry.music.ChestFinds.CODEC); LOOT_MODIFIERS.register("brushing_finds", com.aof.industry.discovery.BrushFinds.CODEC); }
    public static final RegistryObject<com.mojang.serialization.Codec<com.aof.industry.blueprint.FoundBlueprints>> FOUND_BLUEPRINTS =
            LOOT_MODIFIERS.register("found_blueprints", com.aof.industry.blueprint.FoundBlueprints.CODEC);

    // ---- materials ----
    public static final RegistryObject<Item> RAW_EMBERSTONE = item("raw_emberstone");
    public static final RegistryObject<Item> RAW_MOONSILVER = item("raw_moonsilver");
    public static final RegistryObject<Item> EMBER_DUST = item("ember_dust");
    public static final RegistryObject<Item> EMBER_CHARGE = ITEMS.register("ember_charge", () -> new EmberChargeItem(new Item.Properties()));
    public static final RegistryObject<Item> EMBERBRASS_INGOT = item("emberbrass_ingot");
    public static final RegistryObject<Item> STEEL_INGOT = item("steel_ingot");
    public static final RegistryObject<Item> STEEL_PLATE = item("steel_plate");
    public static final RegistryObject<Item> STEEL_GEAR = item("steel_gear");
    public static final RegistryObject<Item> MOONSILVER_INGOT = item("moonsilver_ingot");
    public static final RegistryObject<Item> MOONSILVER_NUGGET = item("moonsilver_nugget");
    public static final RegistryObject<Item> CRUSHED_IRON = item("crushed_iron"), CRUSHED_GOLD = item("crushed_gold"), CRUSHED_COPPER = item("crushed_copper"), CRUSHED_MOONSILVER = item("crushed_moonsilver");
    public static final RegistryObject<Item> SIFTED_IRON = item("sifted_iron"), SIFTED_GOLD = item("sifted_gold"), SIFTED_COPPER = item("sifted_copper"), SIFTED_MOONSILVER = item("sifted_moonsilver");
    public static final RegistryObject<Item> IRON_PLATE = item("iron_plate");
    public static final RegistryObject<Item> EMBERBRASS_PLATE = item("emberbrass_plate");
    public static final RegistryObject<Item> MOONSILVER_PLATE = item("moonsilver_plate");
    public static final RegistryObject<Item> EMBERBRASS_GEAR = item("emberbrass_gear");
    public static final RegistryObject<Item> MOONSILVER_SPRING = item("moonsilver_spring");
    public static final RegistryObject<Item> MOONSILVER_WIRE = item("moonsilver_wire");
    public static final RegistryObject<Item> MOONSILVER_SPOOL = item("moonsilver_spool");

    // ---- metals and ore (owner, 29 Dec): Cinderite, Voidstone, and a block, nugget and raw block for every metal ----
    private static BlockBehaviour.Properties metalBlock(MapColor c) { return BlockBehaviour.Properties.of().mapColor(c).requiresCorrectToolForDrops().strength(5.0f, 6.0f).sound(SoundType.METAL); }
    public static final RegistryObject<Block> EMBERBRASS_BLOCK = block("emberbrass_block", () -> new Block(metalBlock(MapColor.COLOR_ORANGE)));
    public static final RegistryObject<Block> MOONSILVER_BLOCK = block("moonsilver_block", () -> new Block(metalBlock(MapColor.COLOR_LIGHT_BLUE)));
    public static final RegistryObject<Block> STEEL_BLOCK = block("steel_block", () -> new Block(metalBlock(MapColor.METAL)));
    public static final RegistryObject<Block> RUNESTEEL_BLOCK = block("runesteel_block", () -> new Block(metalBlock(MapColor.COLOR_PURPLE).lightLevel(s -> 3)));
    public static final RegistryObject<Block> CINDERITE_BLOCK = block("cinderite_block", () -> new Block(metalBlock(MapColor.COLOR_RED)));
    public static final RegistryObject<Block> RAW_EMBERSTONE_BLOCK = block("raw_emberstone_block", () -> new Block(metalBlock(MapColor.COLOR_ORANGE).sound(SoundType.STONE)));
    public static final RegistryObject<Block> RAW_MOONSILVER_BLOCK = block("raw_moonsilver_block", () -> new Block(metalBlock(MapColor.COLOR_LIGHT_BLUE).sound(SoundType.STONE)));
    public static final RegistryObject<Block> RAW_CINDERITE_BLOCK = block("raw_cinderite_block", () -> new Block(metalBlock(MapColor.COLOR_RED).sound(SoundType.STONE)));
    public static final RegistryObject<Block> CINDERITE_ORE = block("cinderite_ore", () -> new Block(stoneOre().mapColor(MapColor.COLOR_BLACK).lightLevel(s -> 4)));
    public static final RegistryObject<Block> BASALT_CINDERITE_ORE = block("basalt_cinderite_ore", () -> new Block(stoneOre().mapColor(MapColor.COLOR_BLACK).sound(SoundType.BASALT).lightLevel(s -> 4)));
    public static final RegistryObject<Block> VOIDSTONE_ORE = block("voidstone_ore", () -> new net.minecraft.world.level.block.DropExperienceBlock(stoneOre().mapColor(MapColor.SAND).strength(4.5f, 9f).lightLevel(s -> 3), net.minecraft.util.valueproviders.UniformInt.of(3, 7)));
    public static final RegistryObject<Item> EMBERBRASS_NUGGET = item("emberbrass_nugget"), STEEL_NUGGET = item("steel_nugget"), RUNESTEEL_NUGGET = item("runesteel_nugget"), CINDERITE_NUGGET = item("cinderite_nugget");
    public static final RegistryObject<Item> RAW_CINDERITE = item("raw_cinderite"), CINDERITE_INGOT = item("cinderite_ingot"), CINDERITE_PLATE = item("cinderite_plate"), CRUSHED_CINDERITE = item("crushed_cinderite"), SIFTED_CINDERITE = item("sifted_cinderite");
    public static final RegistryObject<Item> VOIDSTONE_SHARD = item("voidstone_shard");
    public static final RegistryObject<Item> BLAZING_CHARGE = ITEMS.register("blazing_charge", () -> new EmberChargeItem(new Item.Properties().fireResistant(), EmberChargeItem.BURN_TICKS * 2));
    public static final RegistryObject<Item> SAWDUST = ITEMS.register("sawdust", () -> new EmberChargeItem(new Item.Properties(), 100));
    public static final RegistryObject<Block> PARTICLE_BOARD = block("particle_board", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f, 2f).sound(SoundType.WOOD).ignitedByLava()));
    public static final RegistryObject<Block> SAWMILL = block("sawmill", () -> new MachineBlock(machine(0).sound(SoundType.WOOD), () -> Registry.SAWMILL_BE.get()));
    public static final RegistryObject<BlockEntityType<com.aof.industry.saw.SawmillBlockEntity>> SAWMILL_BE = BLOCK_ENTITIES.register("sawmill",
            () -> BlockEntityType.Builder.of(com.aof.industry.saw.SawmillBlockEntity::new, SAWMILL.get()).build(null));
    public static final RegistryObject<Block> PUMP = block("pump", () -> new MachineBlock(machine(0), () -> Registry.PUMP_BE.get()));
    public static final RegistryObject<BlockEntityType<com.aof.industry.pump.PumpBlockEntity>> PUMP_BE = BLOCK_ENTITIES.register("pump",
            () -> BlockEntityType.Builder.of(com.aof.industry.pump.PumpBlockEntity::new, PUMP.get()).build(null));

    // ---- working the world (the full pass, batch 7) ----
    public static final RegistryObject<Block> HARVESTER = block("harvester", () -> new MachineBlock(machine(0), () -> Registry.HARVESTER_BE.get())), TREE_FELLER = block("tree_feller", () -> new MachineBlock(machine(0), () -> Registry.TREE_FELLER_BE.get())),
            RANCHER = block("rancher", () -> new MachineBlock(machine(0).sound(SoundType.WOOD), () -> Registry.RANCHER_BE.get())), SPRINKLER = block("sprinkler", () -> new com.aof.industry.farm.SprinklerBlock(machine(0).lightLevel(s -> 0))),
            WEATHER_WARD = block("weather_ward", () -> new com.aof.industry.ward.WeatherWardBlock(runeStone().lightLevel(s -> s.getValue(com.aof.industry.ward.WeatherWardBlock.LIT) ? 11 : 2)));
    public static final RegistryObject<BlockEntityType<com.aof.industry.farm.HarvesterBlockEntity>> HARVESTER_BE = BLOCK_ENTITIES.register("harvester", () -> BlockEntityType.Builder.of(com.aof.industry.farm.HarvesterBlockEntity::new, HARVESTER.get()).build(null));
    public static final RegistryObject<BlockEntityType<com.aof.industry.farm.TreeFellerBlockEntity>> TREE_FELLER_BE = BLOCK_ENTITIES.register("tree_feller", () -> BlockEntityType.Builder.of(com.aof.industry.farm.TreeFellerBlockEntity::new, TREE_FELLER.get()).build(null));
    public static final RegistryObject<BlockEntityType<com.aof.industry.farm.RancherBlockEntity>> RANCHER_BE = BLOCK_ENTITIES.register("rancher", () -> BlockEntityType.Builder.of(com.aof.industry.farm.RancherBlockEntity::new, RANCHER.get()).build(null));
    public static final RegistryObject<BlockEntityType<com.aof.industry.farm.SprinklerBlockEntity>> SPRINKLER_BE = BLOCK_ENTITIES.register("sprinkler", () -> BlockEntityType.Builder.of(com.aof.industry.farm.SprinklerBlockEntity::new, SPRINKLER.get()).build(null));
    public static final RegistryObject<BlockEntityType<com.aof.industry.ward.WeatherWardBlockEntity>> WEATHER_WARD_BE = BLOCK_ENTITIES.register("weather_ward", () -> BlockEntityType.Builder.of(com.aof.industry.ward.WeatherWardBlockEntity::new, WEATHER_WARD.get()).build(null));

    // ---- shape plates: lie on the press bed and never wear out ----
    public static final RegistryObject<Item> GEAR_SHAPE = ITEMS.register("gear_shape", () -> new com.aof.industry.press.ShapeItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> WIRE_SHAPE = ITEMS.register("wire_shape", () -> new com.aof.industry.press.ShapeItem(new Item.Properties().stacksTo(1)));

    // ---- upgrades ----
    public static final RegistryObject<Item> UPGRADE_FRAME = item("upgrade_frame");
    public static final RegistryObject<Item> SPEED_UPGRADE = upgrade("speed_upgrade", 4);
    public static final RegistryObject<Item> EFFICIENCY_UPGRADE = upgrade("efficiency_upgrade", 4);
    public static final RegistryObject<Item> ARTIFICERS_WRENCH = ITEMS.register("artificers_wrench", () -> new com.aof.industry.wrench.WrenchItem(new Item.Properties()));
    public static final RegistryObject<Item> PARTS_POUCH = ITEMS.register("parts_pouch", () -> new com.aof.industry.pouch.PartsPouchItem(false, new Item.Properties()));
    public static final RegistryObject<Item> VOID_POUCH = ITEMS.register("void_pouch", () -> new com.aof.industry.pouch.PartsPouchItem(true, new Item.Properties().rarity(net.minecraft.world.item.Rarity.RARE)));
    // ---- decor and fun (full pass, batch 9) ----
    public static final RegistryObject<Block> METAL_CUTTER = block("metal_cutter", () -> new com.aof.industry.decor.MetalCutterBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5f).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistryObject<MenuType<com.aof.industry.decor.MetalCutterMenu>> METAL_CUTTER_MENU = MENUS.register("metal_cutter", () -> new MenuType<>(com.aof.industry.decor.MetalCutterMenu::new, net.minecraft.world.flag.FeatureFlags.VANILLA_SET));
    public static final RegistryObject<RecipeType<com.aof.industry.decor.MetalCutting>> METAL_CUTTING = RECIPE_TYPES.register("metal_cutting", () -> RecipeType.simple(new ResourceLocation(Industry.MODID, "metal_cutting")));
    public static final RegistryObject<RecipeSerializer<com.aof.industry.decor.MetalCutting>> METAL_CUTTING_SERIALIZER = SERIALIZERS.register("metal_cutting", com.aof.industry.decor.MetalCutting.Serializer::new);
    static { com.aof.industry.decor.Decor.init(); }
    private static BlockBehaviour.Properties wooden() { return BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f, 3f).sound(SoundType.WOOD).noOcclusion().ignitedByLava(); }
    public static final RegistryObject<Block> TELESCOPE = block("telescope", () -> new com.aof.industry.decor.Pieces.Telescope(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(1.5f, 3f).sound(SoundType.METAL).noOcclusion()));
    public static final RegistryObject<Block> WALL_CLOCK = block("wall_clock", () -> new com.aof.industry.decor.Pieces.WallClock(wooden().noCollission()));
    public static final RegistryObject<BlockEntityType<com.aof.industry.decor.Pieces.WallClockEntity>> WALL_CLOCK_BE = BLOCK_ENTITIES.register("wall_clock", () -> BlockEntityType.Builder.of(com.aof.industry.decor.Pieces.WallClockEntity::new, WALL_CLOCK.get()).build(null));
    public static final RegistryObject<Block> TOOL_RACK = block("tool_rack", () -> new com.aof.industry.decor.Pieces.ToolRack(wooden().noCollission()));
    public static final RegistryObject<BlockEntityType<com.aof.industry.decor.Pieces.ToolRackEntity>> TOOL_RACK_BE = BLOCK_ENTITIES.register("tool_rack", () -> BlockEntityType.Builder.of(com.aof.industry.decor.Pieces.ToolRackEntity::new, TOOL_RACK.get()).build(null));
    public static final RegistryObject<Block> RAIN_BARREL = block("rain_barrel", () -> new com.aof.industry.decor.Pieces.RainBarrel(wooden().strength(2.5f)));
    public static final RegistryObject<BlockEntityType<com.aof.industry.decor.Pieces.RainBarrelEntity>> RAIN_BARREL_BE = BLOCK_ENTITIES.register("rain_barrel", () -> BlockEntityType.Builder.of(com.aof.industry.decor.Pieces.RainBarrelEntity::new, RAIN_BARREL.get()).build(null));
    /** Small, medium and large. */
    public static final java.util.List<RegistryObject<Block>> SKY_LANTERNS = java.util.List.of(lantern("small_sky_lantern", 3, 5.5, 13.25, 11), lantern("sky_lantern", 4, 4, 14.75, 13), lantern("large_sky_lantern", 5, 2.5, 16, 15));
    private static RegistryObject<Block> lantern(String n, double side, double low, double high, int light) {
        return block(n, () -> new com.aof.industry.decor.Pieces.SkyLantern(BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).instabreak().sound(SoundType.BAMBOO).noOcclusion().noCollission().lightLevel(s -> light), side, low, high), b -> new com.aof.industry.decor.Pieces.LanternItem(b, new Item.Properties()));
    }
    public static final RegistryObject<RecipeSerializer<com.aof.industry.decor.Pieces.LanternDye>> LANTERN_DYE = SERIALIZERS.register("sky_lantern_dye", () -> new net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<>(com.aof.industry.decor.Pieces.LanternDye::new));
    // the Music Box and its songs (client/MusicBoxPlayer plays them); the last is the Old Cylinder's, only ever found by brushing
    public static final java.util.List<String> SONGS = java.util.List.of("cog", "starlit", "rivet", "tinker", "ember", "spindle", "lantern", "brass", "drift", "sprocket", "kettle", "cinder");
    public static final java.util.Map<String, RegistryObject<Item>> CYLINDERS = new java.util.LinkedHashMap<>();
    static { for (String n : SONGS) { var snd = sound("music." + n); CYLINDERS.put(n, ITEMS.register(n.equals("cinder") ? "old_cylinder" : "music_cylinder_" + n, () -> new com.aof.industry.music.MusicCylinderItem(n, snd, new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE)))); } }
    public static final RegistryObject<Item> MUSIC_BOX = ITEMS.register("music_box", () -> new com.aof.industry.music.MusicBoxItem(new Item.Properties().stacksTo(1)));
    // the Kettle, its cups and teas
    public static final net.minecraft.tags.TagKey<Block> KETTLE_HEAT = net.minecraft.tags.TagKey.create(Registries.BLOCK, new ResourceLocation(Industry.MODID, "kettle_heat"));
    public static final RegistryObject<net.minecraft.sounds.SoundEvent> KETTLE_WHISTLE = sound("kettle.whistle");
    public static final RegistryObject<Block> KETTLE = block("kettle", () -> new com.aof.industry.tea.KettleBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(1f, 3f).sound(SoundType.COPPER).noOcclusion()));
    public static final RegistryObject<BlockEntityType<com.aof.industry.tea.KettleBlockEntity>> KETTLE_BE = BLOCK_ENTITIES.register("kettle", () -> BlockEntityType.Builder.of(com.aof.industry.tea.KettleBlockEntity::new, KETTLE.get()).build(null));
    public static final RegistryObject<Item> UNFIRED_TEACUP = item("unfired_teacup"), TEACUP = item("teacup");
    public static final java.util.Map<String, RegistryObject<Item>> TEAS = new java.util.LinkedHashMap<>();
    static { for (String n : com.aof.industry.tea.TeaItem.KINDS.keySet()) TEAS.put(n, ITEMS.register(n + "_tea", () -> new com.aof.industry.tea.TeaItem(n, new Item.Properties()))); }
    public static final RegistryObject<RecipeType<com.aof.industry.tea.TeaRecipe>> TEA = RECIPE_TYPES.register("tea", () -> RecipeType.simple(new ResourceLocation(Industry.MODID, "tea")));
    public static final RegistryObject<RecipeSerializer<com.aof.industry.tea.TeaRecipe>> TEA_SERIALIZER = SERIALIZERS.register("tea", com.aof.industry.tea.TeaRecipe.Serializer::new);
    // post and the Pin Board
    public static final RegistryObject<Item> LETTER = ITEMS.register("letter", () -> new com.aof.industry.mail.LetterItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Block> MAILBOX = block("mailbox", () -> new com.aof.industry.mail.MailboxBlock(wooden().strength(2f)));
    public static final RegistryObject<BlockEntityType<com.aof.industry.mail.MailboxBlock.Entity>> MAILBOX_BE = BLOCK_ENTITIES.register("mailbox", () -> BlockEntityType.Builder.of(com.aof.industry.mail.MailboxBlock.Entity::new, MAILBOX.get()).build(null));
    public static final RegistryObject<Block> PIN_BOARD = block("pin_board", () -> new com.aof.industry.board.PinBoardBlock(wooden().strength(1f).noCollission()));
    public static final RegistryObject<BlockEntityType<com.aof.industry.board.PinBoardBlock.Entity>> PIN_BOARD_BE = BLOCK_ENTITIES.register("pin_board", () -> BlockEntityType.Builder.of(com.aof.industry.board.PinBoardBlock.Entity::new, PIN_BOARD.get()).build(null));
    public static final RegistryObject<Item> STICKER_BASE = item("sticker_base"), STICKER = ITEMS.register("sticker", () -> new com.aof.industry.board.Stickers.Shape(new Item.Properties())),
            PICTURE_STICKER = ITEMS.register("picture_sticker", () -> new com.aof.industry.board.Stickers.Picture(new Item.Properties())), STICKY_NOTE = ITEMS.register("sticky_note", () -> new com.aof.industry.board.Stickers.Note(new Item.Properties()));
    public static final RegistryObject<RecipeSerializer<com.aof.industry.board.Stickers.Make>> STICKER_MAKING = SERIALIZERS.register("sticker_making", () -> new net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<>(com.aof.industry.board.Stickers.Make::new));
    /** One for each place, and the mod whose world it shows ("" for vanilla's). */
    public static final java.util.Map<String, String> GLOBE_PLACES = com.aof.industry.decor.Decor.globes();
    public static final java.util.Map<String, RegistryObject<Block>> GLOBES = new java.util.LinkedHashMap<>();
    static { GLOBE_PLACES.keySet().forEach(k -> GLOBES.put(k, block("snow_globe_" + k, () -> new com.aof.industry.decor.Pieces.SnowGlobe(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(.5f).sound(SoundType.GLASS).noOcclusion().lightLevel(s -> k.equals("nether") ? 4 : 0))))); }

    // ---- discovery (full pass, batch 8): the abandoned workshops' rare shapes, notes and the End's broken telescope ----
    public static final RegistryObject<Item> CLOCKWORK_SHAPE = rareShape("clockwork_shape"), CHAIN_SHAPE = rareShape("chain_shape"), LENS_SHAPE = rareShape("lens_shape");
    private static RegistryObject<Item> rareShape(String n) { return ITEMS.register(n, () -> new com.aof.industry.press.ShapeItem(new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON))); }
    public static final RegistryObject<Item> WORKSHOP_NOTES = ITEMS.register("workshop_notes", () -> new com.aof.industry.discovery.WorkshopNotesItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Block> BROKEN_TELESCOPE = block("broken_telescope", () -> new com.aof.industry.discovery.TelescopeBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(1.5f, 3f).sound(SoundType.METAL).noOcclusion()));
    public static final RegistryObject<Item> GEAR_FRAGMENT = item("gear_fragment"), LOST_BLUEPRINT = ITEMS.register("lost_blueprint", () -> new com.aof.industry.discovery.LostBlueprintItem(new Item.Properties().stacksTo(16).rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final RegistryObject<Item> CLOCKWORK = item("clockwork"), CINDERITE_CHAIN = item("cinderite_chain"), VOID_LENS = item("void_lens");
    // ---- gear (the full pass, batch 6): made on the anvil ----
    public static final RegistryObject<Item> BUILDERS_WAND = ITEMS.register("builders_wand", () -> new com.aof.industry.gear.BuildersWandItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> GRAPPLE_GUN = ITEMS.register("grapple_gun", () -> new com.aof.industry.gear.GrappleGunItem(false, new Item.Properties()));
    public static final RegistryObject<Item> VOID_GRAPPLE_GUN = ITEMS.register("void_grapple_gun", () -> new com.aof.industry.gear.GrappleGunItem(true, new Item.Properties().rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final RegistryObject<Item> GRAPPLE_ROPE = ITEMS.register("grapple_rope", () -> new Item(new Item.Properties().stacksTo(16))), CHAIN_LINE = ITEMS.register("chain_line", () -> new Item(new Item.Properties().stacksTo(16).fireResistant()));
    public static final RegistryObject<Item> TOOL_BELT = ITEMS.register("tool_belt", () -> new com.aof.industry.gear.ToolBeltItem(new Item.Properties()));
    public static final RegistryObject<MenuType<com.aof.industry.gear.ToolBeltMenu>> TOOL_BELT_MENU = MENUS.register("tool_belt", () -> IForgeMenuType.create(com.aof.industry.gear.ToolBeltMenu::new));
    private static final net.minecraftforge.registries.DeferredRegister<net.minecraft.world.item.enchantment.Enchantment> ENCHANTMENTS = net.minecraftforge.registries.DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ENCHANTMENTS, Industry.MODID);
    public static final RegistryObject<net.minecraft.world.item.enchantment.Enchantment> REACH = ENCHANTMENTS.register("reach", com.aof.industry.gear.GrappleGunItem.Reach::new), SWIFT_REEL = ENCHANTMENTS.register("swift_reel", com.aof.industry.gear.GrappleGunItem.SwiftReel::new);
    public static final RegistryObject<net.minecraft.world.entity.EntityType<com.aof.industry.gear.GrappleHook>> GRAPPLE_HOOK = ENTITIES.register("grapple_hook",
            () -> net.minecraft.world.entity.EntityType.Builder.<com.aof.industry.gear.GrappleHook>of(com.aof.industry.gear.GrappleHook::new, net.minecraft.world.entity.MobCategory.MISC)
                    .sized(0.25f, 0.25f).noSave().clientTrackingRange(8).updateInterval(2).build("grapple_hook"));
    // ---- Void Links (the full pass, batch 5) ----
    public static final RegistryObject<Block> VOID_LINK = block("void_link", () -> new com.aof.industry.voidlink.VoidLinkBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(0.8f, 6f).sound(SoundType.AMETHYST).noOcclusion().lightLevel(x -> 6).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)),
            b -> new com.aof.industry.voidlink.VoidLinkItem(b, new Item.Properties().rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final RegistryObject<BlockEntityType<com.aof.industry.voidlink.VoidLinkBlockEntity>> VOID_LINK_BE = BLOCK_ENTITIES.register("void_link",
            () -> BlockEntityType.Builder.of(com.aof.industry.voidlink.VoidLinkBlockEntity::new, VOID_LINK.get()).build(null));
    public static final RegistryObject<MenuType<com.aof.industry.pouch.PouchMenu>> POUCH_MENU = MENUS.register("parts_pouch",
            () -> IForgeMenuType.create(com.aof.industry.pouch.PouchMenu::new));

    // ---- recipes ----
    public static final RegistryObject<RecipeType<PressingRecipe>> PRESSING = RECIPE_TYPES.register("pressing",
            () -> RecipeType.simple(new ResourceLocation(Industry.MODID, "pressing")));
    public static final RegistryObject<RecipeSerializer<com.aof.industry.machine.TierUpgradeRecipe>> TIER_UPGRADE_SERIALIZER = SERIALIZERS.register("tier_upgrade",
            com.aof.industry.machine.TierUpgradeRecipe.Serializer::new);
    public static final RegistryObject<RecipeType<com.aof.industry.anvil.GearForgingRecipe>> GEAR_FORGING = RECIPE_TYPES.register("gear_forging", () -> RecipeType.simple(new ResourceLocation(Industry.MODID, "gear_forging")));
    public static final RegistryObject<RecipeSerializer<com.aof.industry.anvil.GearForgingRecipe>> GEAR_FORGING_SERIALIZER = SERIALIZERS.register("gear_forging", com.aof.industry.anvil.GearForgingRecipe.Serializer::new);
    public static final RegistryObject<RecipeType<com.aof.industry.anvil.HammeringRecipe>> HAMMERING = RECIPE_TYPES.register("hammering",
            () -> RecipeType.simple(new ResourceLocation(Industry.MODID, "hammering")));
    public static final RegistryObject<RecipeSerializer<com.aof.industry.anvil.HammeringRecipe>> HAMMERING_SERIALIZER =
            SERIALIZERS.register("hammering", com.aof.industry.anvil.HammeringRecipe.Serializer::new);
    public static final RegistryObject<RecipeType<com.aof.industry.rune.RuneRitualRecipe>> RUNE_RITUAL = RECIPE_TYPES.register("rune_ritual",
            () -> RecipeType.simple(new ResourceLocation(Industry.MODID, "rune_ritual")));
    public static final RegistryObject<RecipeSerializer<com.aof.industry.rune.RuneRitualRecipe>> RUNE_RITUAL_SERIALIZER =
            SERIALIZERS.register("rune_ritual", com.aof.industry.rune.RuneRitualRecipe.Serializer::new);
    public static final RegistryObject<RecipeSerializer<PressingRecipe>> PRESSING_SERIALIZER = SERIALIZERS.register("pressing", () -> new PressingSerializer(PressingRecipe.Kind.PRESSING));
    public static final RegistryObject<RecipeType<PressingRecipe>> ALLOYING = RECIPE_TYPES.register("alloying",
            () -> RecipeType.simple(new ResourceLocation(Industry.MODID, "alloying")));
    public static final RegistryObject<RecipeSerializer<PressingRecipe>> ALLOYING_SERIALIZER = SERIALIZERS.register("alloying", () -> new PressingSerializer(PressingRecipe.Kind.ALLOYING));
    public static final RegistryObject<RecipeType<PressingRecipe>> CRUSHING = RECIPE_TYPES.register("crushing",
            () -> RecipeType.simple(new ResourceLocation(Industry.MODID, "crushing")));
    public static final RegistryObject<RecipeSerializer<PressingRecipe>> CRUSHING_SERIALIZER = SERIALIZERS.register("crushing", () -> new PressingSerializer(PressingRecipe.Kind.CRUSHING));
    public static final RegistryObject<RecipeType<com.aof.industry.ore.SiftingRecipe>> SIFTING = RECIPE_TYPES.register("sifting",
            () -> RecipeType.simple(new ResourceLocation(Industry.MODID, "sifting")));
    public static final RegistryObject<RecipeSerializer<com.aof.industry.ore.SiftingRecipe>> SIFTING_SERIALIZER = SERIALIZERS.register("sifting", com.aof.industry.ore.SiftingRecipe.Serializer::new);
    public static final RegistryObject<RecipeType<com.aof.industry.ore.SiftingFinds>> SIFTING_FINDS = RECIPE_TYPES.register("sifting_finds",
            () -> RecipeType.simple(new ResourceLocation(Industry.MODID, "sifting_finds")));
    public static final RegistryObject<RecipeSerializer<com.aof.industry.ore.SiftingFinds>> SIFTING_FINDS_SERIALIZER = SERIALIZERS.register("sifting_finds", com.aof.industry.ore.SiftingFinds.Serializer::new);
    public static final RegistryObject<RecipeType<com.aof.industry.vat.VatRecipe>> VAT_MIXING = RECIPE_TYPES.register("vat_mixing",
            () -> RecipeType.simple(new ResourceLocation(Industry.MODID, "vat_mixing")));
    public static final RegistryObject<RecipeSerializer<com.aof.industry.vat.VatRecipe>> VAT_MIXING_SERIALIZER = SERIALIZERS.register("vat_mixing", com.aof.industry.vat.VatRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<com.aof.industry.blueprint.BlueprintRecipe>> BLUEPRINT_TYPE = RECIPE_TYPES.register("blueprint",
            () -> RecipeType.simple(new ResourceLocation(Industry.MODID, "blueprint")));
    public static final RegistryObject<RecipeSerializer<com.aof.industry.blueprint.BlueprintRecipe>> BLUEPRINT_SERIALIZER =
            SERIALIZERS.register("blueprint", com.aof.industry.blueprint.BlueprintRecipe.Serializer::new);

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.aof_industry"))
            .icon(() -> new ItemStack(MOONSILVER_INGOT.get()))
            .displayItems((params, out) -> ITEMS.getEntries().forEach(e -> { if (e == WORKSHOP_NOTES) for (var k : com.aof.industry.discovery.Workshops.Kind.values()) out.accept(com.aof.industry.discovery.WorkshopNotesItem.of(k)); else if (e == PICTURE_STICKER || com.aof.industry.decor.Decor.hidden(e.getId().getPath())) { } else if (GLOBES.entrySet().stream().anyMatch(g -> g.getValue().getId().equals(e.getId()) && !GLOBE_PLACES.get(g.getKey()).isEmpty() && !net.minecraftforge.fml.ModList.get().isLoaded(GLOBE_PLACES.get(g.getKey())))) { } else if (e != BLUEPRINT && !Registry.CUT.contains(e)) out.accept(e.get()); }))   // a Blueprint needs a building on it
            .build());

    // ---- cut in the full pass: only what's left of them in old worlds (cut/CutBlock) ----
    public static final java.util.Set<RegistryObject<? extends Item>> CUT = new java.util.LinkedHashSet<>();
    private static java.util.List<ItemStack> parts(Object... a) {
        java.util.List<ItemStack> out = new java.util.ArrayList<>();
        for (int i = 0; i < a.length; i += 2) out.add(new ItemStack(a[i] instanceof RegistryObject<?> r ? (net.minecraft.world.level.ItemLike) r.get() : (net.minecraft.world.level.ItemLike) a[i], (Integer) a[i + 1]));
        return out;
    }
    private static void cut(String name, int makes, Supplier<java.util.List<ItemStack>> parts) {
        RegistryObject<Block> b = BLOCKS.register(name, () -> new com.aof.industry.cut.CutBlock(parts, BlockBehaviour.Properties.of().strength(0.5f).sound(SoundType.WOOD)));
        CUT.add(ITEMS.register(name, () -> new com.aof.industry.cut.CutBlock.Held(b.get(), parts, makes)));
    }

    public static RegistryObject<Block> block(String name, Supplier<? extends Block> sup) { return block(name, sup, b -> new BlockItem(b, new Item.Properties())); }
    private static RegistryObject<Block> block(String name, Supplier<? extends Block> sup, java.util.function.Function<Block, ? extends Item> item) {
        RegistryObject<Block> b = BLOCKS.register(name, sup);
        ITEMS.register(name, () -> item.apply(b.get()));
        return b;
    }
    private static RegistryObject<Item> item(String name) { return ITEMS.register(name, () -> new Item(new Item.Properties())); }
    private static RegistryObject<Item> hammer(String name, com.aof.industry.anim.AnvilWork.Hammer tier) {
        return ITEMS.register(name, () -> new com.aof.industry.anvil.HammerItem(tier, new Item.Properties()));
    }
    private static RegistryObject<Item> upgrade(String name, int max) { return ITEMS.register(name, () -> new Item(new Item.Properties().stacksTo(max))); }

    static {
        cut("ember_engine", 1, () -> parts(EMBER_BOILER, 1, STEEL_PLATE, 4, EMBERBRASS_PLATE, 2, STEEL_GEAR, 2));
        cut("sorting_station", 1, () -> parts(net.minecraft.world.item.Items.AMETHYST_SHARD, 2, net.minecraft.world.item.Items.GLASS, 1, ITEM_FILTER, 2, net.minecraft.world.item.Items.ENDER_EYE, 1, net.minecraft.world.item.Items.POLISHED_DEEPSLATE, 2, MOONSILVER_PLATE, 1));
        cut("wisp_lantern", 2, () -> parts(EMBERBRASS_INGOT, 1, RESONANCE_SHARD, 1, RUNESTEEL_INGOT, 1, net.minecraft.world.item.Items.PURPLE_STAINED_GLASS_PANE, 2));
        CUT.add(ITEMS.register("pickaxe_upgrade", () -> new com.aof.industry.cut.CutBlock.HeldItem(() -> parts(UPGRADE_FRAME, 1, MOONSILVER_SPRING, 2, net.minecraft.world.item.Items.IRON_PICKAXE, 1))));
        cut("storage_bridge", 4, () -> parts(net.minecraft.world.item.Items.OAK_PLANKS, 1));
    }

    public static void init(IEventBus bus) {
        ENCHANTMENTS.register(bus);
        com.aof.industry.discovery.Workshops.register(bus); com.aof.industry.discovery.Artificers.register(bus);
        com.aof.industry.compat.Molten.register(bus);     // before BLOCKS and ITEMS, which carry its blocks and buckets
        com.aof.industry.resonance.ResonanceFluid.init();          // Resonance itself, in the same registers
        com.aof.industry.resonance.RawResonance.register(bus);   // the same for Raw Resonance
        com.aof.industry.tank.LiquidExperience.register(bus);   // and liquid experience
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        MENUS.register(bus);
        ENTITIES.register(bus);
        TABS.register(bus);
        RECIPE_TYPES.register(bus);
        SERIALIZERS.register(bus);
        LOOT_MODIFIERS.register(bus);
        SOUNDS.register(bus);
        PARTICLES.register(bus);
        FEATURES.register(bus);
        POI_TYPES.register(bus);
    }
}
