package com.aof.buddies.book;

import com.aof.buddies.books.BookPrefs;

/**
 * The reader's page font choice. It's kept in config/aof_books.properties, shared with the Adventure Book and the
 * Field Guide, so the Aa button switches the font in every AOF book at once.
 */
public final class BookConfig {
    private BookConfig() {}

    public static boolean readable() { return BookPrefs.readable(); }

    public static void setReadable(boolean on) { BookPrefs.setReadable(on); }
}
