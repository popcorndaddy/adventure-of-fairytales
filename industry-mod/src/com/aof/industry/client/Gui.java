package com.aof.industry.client;

import net.minecraft.client.gui.GuiGraphics;

/**
 * Vanilla-style screen pieces drawn with fills: the gray panel with its bevel and 18x18 slots.
 */
public final class Gui {
    private Gui() {}
    public static final int PANEL = 0xFFC6C6C6, EDGE = 0xFF000000, LIGHT = 0xFFFFFFFF, SHADOW = 0xFF555555;
    private static final int SLOT = 0xFF8B8B8B, SLOT_D = 0xFF373737, SLOT_L = 0xFFFFFFFF;

    /** Text that never leaves its space: a line too long for w is drawn a little smaller instead of running out of its box. */
    static void text(GuiGraphics g, net.minecraft.client.gui.Font font, net.minecraft.network.chat.Component t, int x, int y, int w, int color) {
        int tw = font.width(t);
        if (tw <= w) { g.drawString(font, t, x, y, color, false); return; }
        float k = w / (float) tw;
        g.pose().pushPose();
        g.pose().translate(x, y + (8 - 8 * k) / 2f, 0);
        g.pose().scale(k, k, 1f);
        g.drawString(font, t, 0, 0, color, false);
        g.pose().popPose();
    }

    public static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x + 1, y, x + w - 1, y + h, EDGE); g.fill(x, y + 1, x + w, y + h - 1, EDGE);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, PANEL);
        g.fill(x + 1, y + 1, x + w - 3, y + 3, LIGHT); g.fill(x + 1, y + 1, x + 3, y + h - 3, LIGHT);
        g.fill(x + 3, y + h - 3, x + w - 1, y + h - 1, SHADOW); g.fill(x + w - 3, y + 3, x + w - 1, y + h - 1, SHADOW);
        g.fill(x + w - 3, y + 2, x + w - 2, y + 3, PANEL); g.fill(x + 2, y + h - 3, x + 3, y + h - 2, PANEL);
    }

    /** An 18x18 slot frame at (x, y); {@code tint} 0 for the plain gray. */
    public static void slot(GuiGraphics g, int x, int y, int tint) {
        g.fill(x, y, x + 18, y + 18, SLOT_L); g.fill(x, y, x + 17, y + 17, SLOT_D);
        g.fill(x + 1, y + 1, x + 17, y + 17, tint != 0 ? tint : SLOT);
        g.fill(x + 17, y, x + 18, y + 1, SLOT); g.fill(x, y + 17, x + 1, y + 18, SLOT);
    }
}
