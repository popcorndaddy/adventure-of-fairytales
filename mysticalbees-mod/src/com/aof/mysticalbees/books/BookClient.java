// Copied from books-lib/src/com/aof/books by tools/book_style/sync_lib.py: edit it there, not here.
package com.aof.mysticalbees.books;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/** Client side only: which files make up each book, and opening it. */
public final class BookClient {
    private BookClient() {}

    @FunctionalInterface
    public interface Loader { BookModel load() throws IOException; }

    private record Spec(ResourceLocation theme, Loader loader) {}

    private static final Map<ResourceLocation, Spec> SPECS = new HashMap<>();

    /** Call from the mod's client setup: the book's theme file and how to read its pages. */
    public static void register(ResourceLocation book, ResourceLocation themeFile, Loader loader) {
        SPECS.put(book, new Spec(themeFile, loader));
        Tooltips.wrap(themeFile.getNamespace());
    }

    /** Whether this copy of the engine has the book (each of our mods has its own copy). */
    public static boolean has(ResourceLocation book) { return SPECS.containsKey(book); }

    /**
     * Opens a book on its contents. The pages are read fresh each time (a few dozen small files), so a changed book
     * or a resource pack shows at once. If anything goes wrong the reader still gets a book: Patchouli's own.
     */
    public static void open(ResourceLocation book) {
        Minecraft mc = Minecraft.getInstance();
        Spec spec = SPECS.get(book);
        if (spec == null || BookPrefs.classic()) { Hooks.openPatchouli(book); return; }
        try {
            BookModel model = spec.loader().load();
            BookTheme theme = BookTheme.load(mc.getResourceManager(), spec.theme());
            mc.setScreen(new BookScreen(model, theme));
        } catch (IOException | RuntimeException e) {
            BookModel.LOG.error("couldn't open {}; opening it in Patchouli instead", book, e);
            Hooks.openPatchouli(book);
        }
    }
}
