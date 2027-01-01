package com.aof.industry.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;

/** Workshop Notes open in vanilla's book screen. */
public final class NotesScreen {
    private NotesScreen() {}
    public static void open(String workshop) {
        String key = "notes.aof_industry." + workshop + "."; int n = 0; while (I18n.exists(key + (n + 1))) n++;
        int pages = n;
        Minecraft.getInstance().setScreen(new BookViewScreen(new BookViewScreen.BookAccess() {
            @Override public int getPageCount() { return pages; }
            @Override public FormattedText getPageRaw(int i) { return Component.translatable(key + (i + 1)); }
        }));
    }
}
