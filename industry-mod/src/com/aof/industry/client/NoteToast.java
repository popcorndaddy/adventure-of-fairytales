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
        place(g, width());
        g.blit(TEXTURE, 0, 0, 0, 0, width(), height());                       // the dark achievement look (owner, 25 Dec)
        var font = tc.getMinecraft().font;
        g.drawString(font, title, 30, 7, warn ? 0xFFFF5555 : 0xFFFFFF00, false);
        g.drawString(font, line, 30, 18, 0xFFFFFFFF, false);
        g.renderFakeItem(icon, 8, 8);
        g.pose().popPose();
        return time >= 6000L ? Visibility.HIDE : Visibility.SHOW;
    }
    /** Owner, 25 Dec: our pop-ups look like the achievement and quest ones, a little bigger and lower than the top corner. Pushes a
     *  pose the caller pops: down by {@link #DROP}, scaled by {@link #SCALE} with the right edge kept at the screen's edge. */
    static final int DROP = 26; static final float SCALE = 1.15f;
    static void place(GuiGraphics g, int width) {
        g.pose().pushPose(); g.pose().translate(-width * (SCALE - 1), DROP, 0); g.pose().scale(SCALE, SCALE, 1);
    }
}
