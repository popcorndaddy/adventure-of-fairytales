// Copied from books-lib/src/com/aof/books by tools/book_style/sync_lib.py: edit it there, not here.
package com.aof.mysticalbees.books;

import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * The reader's own choices for every AOF book, kept on their computer in config/aof_books.properties and shared by
 * all the books (the Adventure Book, the Field Guide and the Book of Creatures), so switching the font in one book
 * switches it in all of them.
 *
 *   readableFont=true   page text in the book face (Literata); false shows the Minecraft font. The Aa button sets it.
 *   classicBook=false   true opens the Adventure Book and the Field Guide in Patchouli's own book instead.
 */
public final class BookPrefs {
    private BookPrefs() {}

    private static Properties props;

    private static Path file() { return FMLPaths.CONFIGDIR.get().resolve("aof_books.properties"); }

    private static synchronized Properties props() {
        if (props == null) {
            props = new Properties();
            Path f = file();
            if (Files.exists(f)) {
                try (Reader r = Files.newBufferedReader(f, StandardCharsets.UTF_8)) {
                    props.load(r);
                } catch (IOException e) {
                    BookModel.LOG.warn("couldn't read {}: {}", f, e.toString());
                }
            }
        }
        return props;
    }

    public static boolean readable() { return !"false".equals(props().getProperty("readableFont")); }

    public static boolean classic() { return "true".equals(props().getProperty("classicBook")); }

    public static synchronized void setReadable(boolean on) {
        props().setProperty("readableFont", String.valueOf(on));
        props().putIfAbsent("classicBook", "false");
        Path f = file();
        try (Writer w = Files.newBufferedWriter(f, StandardCharsets.UTF_8)) {
            props().store(w, "AOF books: readableFont = book face (true) or Minecraft font (false); "
                    + "classicBook = open the Adventure Book and Field Guide in Patchouli's own book");
        } catch (IOException e) {
            BookModel.LOG.warn("couldn't save {}: {}", f, e.toString());
        }
    }
}
