package com.aof.buddies.book;

import com.aof.buddies.BuddiesMod;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.registries.RegistryObject;

/**
 * The Book of Creatures: a field guide that fills in as you meet, watch and befriend creatures. Wiring it up takes
 * one line in BuddiesMod's constructor, before ITEMS is registered: {@code com.aof.buddies.book.Books.init(bus);}
 */
public final class Books {
    private Books() {}

    public static final RegistryObject<Item> BOOK_OF_CREATURES = BuddiesMod.ITEMS.register("book_of_creatures", BookOfCreaturesItem::new);

    /** Call before BuddiesMod.ITEMS is registered: the book's item goes into that register. */
    public static void init(IEventBus modBus) {
        BookNetwork.register();
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, BookConfig.SPEC, "aof_buddies-book.toml");
        MinecraftForge.EVENT_BUS.register(new KnowledgeTracker());
    }
}
