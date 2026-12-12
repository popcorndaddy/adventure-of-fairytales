package com.aof.buddies.book;

import net.minecraftforge.common.ForgeConfigSpec;

/** The player's own choice of page font, kept on their computer (config/aof_buddies-book.toml). */
public final class BookConfig {
    private BookConfig() {}

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue READABLE;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("book_of_creatures");
        READABLE = b.comment("Page text in the book face (Literata). Off shows the Minecraft font. The Aa button in the book switches it.")
                .define("readableFont", true);
        b.pop();
        SPEC = b.build();
    }

    public static boolean readable() {
        return !SPEC.isLoaded() || READABLE.get();
    }

    public static void setReadable(boolean on) {
        if (!SPEC.isLoaded()) return;
        READABLE.set(on);
        READABLE.save();
    }
}
