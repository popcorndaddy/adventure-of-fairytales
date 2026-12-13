package com.aof.buddies.client;

import com.aof.buddies.books.BookClient;
import com.aof.buddies.books.BookModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.loading.FMLPaths;

/**
 * The Adventure Book in the shared AOF book screen. Its pages are the Patchouli book in the game folder
 * (patchouli_books/adventure_book, written there on every launch by the pack's KubeJS startup script), read as they
 * are; its look is aof_buddies:aof_books/adventure_book.json.
 */
public final class AdventureBookClient {
    private AdventureBookClient() {}

    public static final ResourceLocation BOOK = new ResourceLocation("patchouli", "adventure_book");

    public static void setup(FMLClientSetupEvent e) {
        BookClient.register(BOOK, new ResourceLocation("aof_buddies", "aof_books/adventure_book.json"),
                () -> BookModel.fromFolder(BOOK.toString(), FMLPaths.GAMEDIR.get().resolve("patchouli_books/adventure_book")));
    }
}
