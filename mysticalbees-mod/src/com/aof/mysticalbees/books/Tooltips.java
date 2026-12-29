// Copied from books-lib/src/com/aof/books by tools/book_style/sync_lib.py: edit it there, not here.
package com.aof.mysticalbees.books;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Wraps the long tooltip lines of our own items to a readable width, so they never run across the screen. */
final class Tooltips {
    private Tooltips() {}

    private static final int WIDTH = 200;
    private static final Set<String> MODS = new HashSet<>();

    static synchronized void wrap(String modId) {
        if (MODS.isEmpty()) MinecraftForge.EVENT_BUS.addListener(Tooltips::onTooltip);
        MODS.add(modId);
    }

    private static void onTooltip(ItemTooltipEvent e) {
        var id = ForgeRegistries.ITEMS.getKey(e.getItemStack().getItem());
        if (id == null || !MODS.contains(id.getNamespace())) return;
        var font = Minecraft.getInstance().font;
        List<Component> tip = e.getToolTip();
        for (int i = 1; i < tip.size(); i++) {
            if (font.width(tip.get(i)) <= WIDTH) continue;
            List<FormattedText> parts = font.getSplitter().splitLines(tip.get(i), WIDTH, Style.EMPTY);
            tip.remove(i);
            for (int k = 0; k < parts.size(); k++) {
                MutableComponent c = Component.empty();
                parts.get(k).visit((style, s) -> { c.append(Component.literal(s).withStyle(style)); return Optional.empty(); }, Style.EMPTY);
                tip.add(i + k, c);
            }
            i += parts.size() - 1;
        }
    }
}
