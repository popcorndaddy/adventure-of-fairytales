package com.aof.buddies.stamp;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ChunkWatchEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

/** The Stamp and ink: registration, syncing marks to players, and clearing marks whose container is gone. */
public final class Stamps {
    private Stamps() {}
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "aof_buddies");
    static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, "aof_buddies");

    public static final RegistryObject<Item> STAMP = ITEMS.register("stamp", () -> new StampItem(new Item.Properties()));
    public static final RegistryObject<Item> INK = ITEMS.register("ink", () -> new InkItem(new Item.Properties()));
    public static final RegistryObject<RecipeSerializer<InkRecipes.FromDye>> INK_FROM_DYE = SERIALIZERS.register("ink_from_dye", () -> new SimpleCraftingRecipeSerializer<>(InkRecipes.FromDye::new));
    public static final RegistryObject<RecipeSerializer<InkRecipes.Glow>> GLOW_INK = SERIALIZERS.register("glow_ink", () -> new SimpleCraftingRecipeSerializer<>(InkRecipes.Glow::new));
    public static final RegistryObject<RecipeSerializer<InkRecipes.InkStamp>> INK_STAMP = SERIALIZERS.register("ink_stamp", () -> new SimpleCraftingRecipeSerializer<>(InkRecipes.InkStamp::new));

    public static void init(IEventBus modBus) {
        ITEMS.register(modBus);
        SERIALIZERS.register(modBus);
        StampNet.register();
        MinecraftForge.EVENT_BUS.addListener(Stamps::onBreak);
        MinecraftForge.EVENT_BUS.addListener(Stamps::onWatch);
        MinecraftForge.EVENT_BUS.addListener(Stamps::onLevelTick);
    }

    private static void onBreak(BlockEvent.BreakEvent e) {
        if (e.getLevel() instanceof ServerLevel sl && StampStore.get(sl).at(e.getPos()) != null) StampStore.get(sl).put(sl, e.getPos(), null);
    }
    private static void onWatch(ChunkWatchEvent.Watch e) { StampNet.sendChunk(e.getPlayer(), e.getLevel(), e.getPos()); }

    /** Every 5 seconds: a mark whose block is no longer a container (exploded, replaced, pushed) is removed. */
    private static void onLevelTick(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.level instanceof ServerLevel sl) || sl.getGameTime() % 100 != 0) return;
        StampStore store = StampStore.get(sl);
        if (store.all().isEmpty()) return;
        List<BlockPos> gone = new ArrayList<>();
        for (long l : store.all().keySet()) {
            BlockPos p = BlockPos.of(l);
            if (sl.isLoaded(p) && !StampItem.isContainer(sl, p)) gone.add(p);
        }
        for (BlockPos p : gone) store.put(sl, p, null);
    }
}
