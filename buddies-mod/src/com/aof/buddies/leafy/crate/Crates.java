package com.aof.buddies.leafy.crate;

import com.aof.buddies.BuddiesMod;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** The Sorting Crate: where you dump a long trip's haul for a Leafy Traveler to put away. */
public final class Crates {
    private Crates() {}

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, BuddiesMod.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, BuddiesMod.MODID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, BuddiesMod.MODID);

    public static final RegistryObject<Block> CRATE = BLOCKS.register("sorting_crate", () -> new SortingCrateBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5f).sound(SoundType.WOOD).ignitedByLava()));
    public static final RegistryObject<Item> CRATE_ITEM = BuddiesMod.ITEMS.register("sorting_crate",
            () -> new BlockItem(CRATE.get(), new Item.Properties()) {
                @Override public void appendHoverText(net.minecraft.world.item.ItemStack st, @org.jetbrains.annotations.Nullable net.minecraft.world.level.Level l,
                                                      java.util.List<net.minecraft.network.chat.Component> tip, net.minecraft.world.item.TooltipFlag f) {
                    tip.add(net.minecraft.network.chat.Component.translatable("tooltip.aof_buddies.sorting_crate").withStyle(net.minecraft.ChatFormatting.GRAY));
                }
            });
    @SuppressWarnings("ConstantConditions")
    public static final RegistryObject<BlockEntityType<SortingCrateBlockEntity>> CRATE_BE = BLOCK_ENTITIES.register("sorting_crate",
            () -> BlockEntityType.Builder.of(SortingCrateBlockEntity::new, CRATE.get()).build(null));
    public static final RegistryObject<MenuType<ChestMenu>> MENU = MENUS.register("sorting_crate",
            () -> IForgeMenuType.create((id, inv, buf) -> new ChestMenu(Crates.MENU.get(), id, inv, new SimpleContainer(SortingCrateBlockEntity.SIZE), 6)));

    /** Call before BuddiesMod.ITEMS is registered: the crate's item goes into that register. */
    public static void init(IEventBus bus) {
        BLOCKS.register(bus);
        BLOCK_ENTITIES.register(bus);
        MENUS.register(bus);
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT)
            bus.addListener(CrateClient::setup);
    }
}
