package com.aof.industry.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** A done note (Ch 15, look approved 23 Dec): vanilla's light pop-up with an icon, a title (red when something stopped) and a line,
 *  like the Assembler's. The Quarry sends one when it finishes or stops. */
public final class NoteToast implements Toast {
    private final ItemStack icon; private final Component title, line; private final boolean warn;
    private NoteToast(ItemStack icon, Component title, Component line, boolean warn) { this.icon = icon; this.title = title; this.line = line; this.warn = warn; }
    public static void show(ItemStack icon, Component title, Component line, boolean warn) { Minecraft.getInstance().getToasts().addToast(new NoteToast(icon, title, line, warn)); }

    @Override public Visibility render(GuiGraphics g, ToastComponent tc, long time) {
        g.blit(TEXTURE, 0, 0, 0, 32, width(), height());
        var font = tc.getMinecraft().font;
        g.drawString(font, title, 30, 7, warn ? 0xFF961414 : 0xFF500050, false);
        g.drawString(font, line, 30, 18, 0xFF000000, false);
        g.renderFakeItem(icon, 8, 8);
        return time >= 6000L ? Visibility.HIDE : Visibility.SHOW;
    }
}
