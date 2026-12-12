package com.aof.buddies.book.client;

import com.aof.buddies.book.BookContents;
import net.minecraft.client.Minecraft;

/** Client side only: opens the book on the pages the server sent. */
public final class BookClient {
    private BookClient() {}

    public static void open(BookContents contents) {
        Minecraft.getInstance().setScreen(new BookOfCreaturesScreen(contents));
    }
}
