// Copied from books-lib/src/com/aof/books by tools/book_style/sync_lib.py: edit it there, not here.
package com.aof.mysticalbees.books;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;

/**
 * One book's look: its sheet (leather, tabs, buttons, tab icons), its page palette and accent ink, and its fonts.
 * Read from assets/<ns>/aof_books/<book>.json, which tools/book_style/export_assets.py writes from the same art as
 * the approved previews, so the screen code never carries colours or coordinates of its own.
 */
public final class BookTheme {
    public final ResourceLocation sheet, hand, read, readItalic;
    public final int sheetW, sheetH;
    /** Tabs split evenly between the two edges and spread down the cover with a gap (Adventure Book); otherwise
     *  nine down the right edge 18 px apart, the rest down the left. */
    public final boolean tabSpread;
    /** Height of a one-line chapter row on the contents page (13 unless the theme sets contents_row). */
    public final int contentsRow;
    public final int[] textLeft, textRight;
    public final int p0, p1, p2, p3, i0, i1, i2;
    private final Map<String, int[]> sprites = new HashMap<>();
    private final Map<String, int[]> icons = new HashMap<>();

    private BookTheme(JsonObject o) {
        sheet = new ResourceLocation(o.get("sheet").getAsString());
        JsonArray size = o.getAsJsonArray("sheet_size");
        sheetW = size.get(0).getAsInt();
        sheetH = size.get(1).getAsInt();
        tabSpread = o.has("tab_spread") && o.get("tab_spread").getAsBoolean();
        contentsRow = o.has("contents_row") ? o.get("contents_row").getAsInt() : 13;
        textLeft = ints(o.getAsJsonArray("text_left"));
        textRight = ints(o.getAsJsonArray("text_right"));
        JsonObject pal = o.getAsJsonObject("palette");
        p0 = argb(pal, "p0"); p1 = argb(pal, "p1"); p2 = argb(pal, "p2"); p3 = argb(pal, "p3");
        i0 = argb(pal, "i0"); i1 = argb(pal, "i1"); i2 = argb(pal, "i2");
        JsonObject f = o.getAsJsonObject("fonts");
        hand = new ResourceLocation(f.get("hand").getAsString());
        read = new ResourceLocation(f.get("read").getAsString());
        readItalic = new ResourceLocation(f.get("read_italic").getAsString());
        for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("sprites").entrySet())
            sprites.put(e.getKey(), ints(e.getValue().getAsJsonArray()));
        for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("tab_icons").entrySet())
            icons.put(e.getKey(), ints(e.getValue().getAsJsonArray()));
    }

    public static BookTheme load(ResourceManager rm, ResourceLocation file) throws IOException {
        try (Reader r = rm.getResourceOrThrow(file).openAsReader()) {
            StringBuilder sb = new StringBuilder();
            char[] buf = new char[4096];
            for (int n; (n = r.read(buf)) > 0; ) sb.append(buf, 0, n);
            return new BookTheme(BookModel.parse(sb.toString()).getAsJsonObject());
        }
    }

    /** A sprite on the sheet: u, v, width, height. Never null (a missing one is an empty 0x0 sprite). */
    public int[] sprite(String name) { return sprites.getOrDefault(name, new int[4]); }

    /** The tab icon for a category, by the category's path ("bees" for patchouli:bees); null if it has none. */
    public int[] icon(String categoryId) {
        String key = categoryId.substring(categoryId.indexOf(':') + 1);
        return icons.get(key);
    }

    public int textW() { return textLeft[2] - textLeft[0]; }

    private static int[] ints(JsonArray a) {
        int[] out = new int[a.size()];
        for (int i = 0; i < out.length; i++) out[i] = a.get(i).getAsInt();
        return out;
    }

    private static int argb(JsonObject pal, String k) {
        return 0xFF000000 | BookModel.parseColor(pal.get(k).getAsString(), 0);
    }
}
