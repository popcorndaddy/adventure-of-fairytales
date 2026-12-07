package com.aof.industry.client;

import com.aof.industry.machine.MachineMenu;
import com.aof.industry.machine.Upgrade;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Vanilla-gray machine screen with the upgrade tab on its right edge that opens the side panel. */
public abstract class MachineScreen<T extends MachineMenu> extends AbstractContainerScreen<T> {
    public static final ResourceLocation TEX = new ResourceLocation("aof_industry", "textures/gui/machine.png");
    public static final ResourceLocation PANEL = new ResourceLocation("aof_industry", "textures/gui/upgrade_panel.png");
    protected static final int PANEL_W = 76, TAB_W = 28, TAB_H = 26;

    protected MachineScreen(T menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 176; imageHeight = 166;
    }

    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        super.render(g, mx, my, pt);
        renderTooltip(g, mx, my);
    }

    protected void slotFrame(GuiGraphics g, int x, int y) { g.blit(TEX, leftPos + x - 1, topPos + y - 1, 176, 0, 18, 18); }
    protected void bigFrame(GuiGraphics g, int x, int y) { g.blit(TEX, leftPos + x - 5, topPos + y - 5, 194, 0, 26, 26); }

    /** Flame gauge: gray tongues when spent, burning from the bottom up as {@code permille} of fuel remains. */
    protected void flame(GuiGraphics g, int x, int y, int permille) {
        g.blit(TEX, leftPos + x, topPos + y, 176, 26, 14, 14);
        int h = (int) Math.ceil(permille * 14 / 1000.0);
        if (h > 0) g.blit(TEX, leftPos + x, topPos + y + 14 - h, 190, 26 + 14 - h, 14, h);
    }
    protected void arrow(GuiGraphics g, int x, int y, int permille) {
        g.blit(TEX, leftPos + x, topPos + y, 176, 40, 20, 11);
        int w = permille * 20 / 1000;
        if (w > 0) g.blit(TEX, leftPos + x, topPos + y, 196, 40, w, 11);
    }
    protected void arrowDown(GuiGraphics g, int x, int y, int permille) {
        g.blit(TEX, leftPos + x, topPos + y, 216, 26, 11, 20);
        int h = permille * 20 / 1000;
        if (h > 0) g.blit(TEX, leftPos + x, topPos + y, 227, 26, 11, h);
    }

    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        g.blit(TEX, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        renderMachine(g, mx, my);
        int px = leftPos + MachineMenu.PANEL_X;
        if (menu.panelOpen) {
            int h = 22 + menu.upgradeSlots().size() * MachineMenu.PANEL_STEP;
            g.blit(PANEL, px, topPos + 4, 0, 0, PANEL_W, h - 4, 128, 128);
            g.blit(PANEL, px, topPos + 4 + h - 4, 0, 118 - 4, PANEL_W, 4, 128, 128);
            for (MachineMenu.UpgradeSlot s : menu.upgradeSlots()) {
                slotFrame(g, s.x, s.y);
                if (!s.hasItem()) {                                  // faded hint of what goes here
                    g.renderFakeItem(new ItemStack(s.kind.item()), leftPos + s.x, topPos + s.y);
                    g.fill(leftPos + s.x, topPos + s.y, leftPos + s.x + 16, topPos + s.y + 16, 300, 0xB08B8B8B);
                }
            }
        } else {
            g.blit(PANEL, px, topPos + 4, 0, 0, TAB_W - 4, TAB_H - 4, 128, 128);
            g.blit(PANEL, px + TAB_W - 4, topPos + 4, PANEL_W - 4, 0, 4, TAB_H - 4, 128, 128);
            g.blit(PANEL, px, topPos + 4 + TAB_H - 4, 0, 118 - 4, TAB_W - 4, 4, 128, 128);
            g.blit(PANEL, px + TAB_W - 4, topPos + 4 + TAB_H - 4, PANEL_W - 4, 118 - 4, 4, 4, 128, 128);
            g.renderItem(new ItemStack(Upgrade.SPEED.item()), px + 5, topPos + 9);
        }
    }

    protected abstract void renderMachine(GuiGraphics g, int mx, int my);

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        super.renderLabels(g, mx, my);
        if (!menu.panelOpen) return;
        int x = MachineMenu.PANEL_X;
        g.drawString(font, Component.translatable("gui.aof_industry.upgrades"), x + 8, 11, 0x404040, false);
        for (MachineMenu.UpgradeSlot s : menu.upgradeSlots()) {
            int n = s.hasItem() ? s.getItem().getCount() : 0;
            int col = n > 0 ? 0x404040 : 0x8B8B8B;
            g.drawString(font, effect(s.kind, n), s.x + 20, s.y - 1, col, false);
            g.drawString(font, n + "/" + s.kind.max, s.x + 20, s.y + 8, n > 0 ? 0x5A5A5A : 0x9A9A9A, false);
        }
    }

    private static Component effect(Upgrade u, int n) {
        return switch (u) {
            case SPEED -> Component.translatable("gui.aof_industry.speed", n == 0 ? "1" : trim(Math.pow(1.5, n)));
            case PARALLEL -> Component.translatable("gui.aof_industry.lanes", 1 + n);
            case EFFICIENCY -> Component.translatable("gui.aof_industry.fuel", n == 0 ? "1" : trim(Math.pow(1.25, n)));
            case OUTPUT -> Component.translatable(n > 0 ? "gui.aof_industry.output_on" : "gui.aof_industry.output_off");
        };
    }
    private static String trim(double v) { String s = String.format("%.2f", v); return s.endsWith("0") ? s.substring(0, s.length() - 1) : s; }

    private boolean inTab(double mx, double my) {
        double x = mx - leftPos - MachineMenu.PANEL_X, y = my - topPos - 4;
        return menu.panelOpen ? (x >= 0 && x < PANEL_W && y >= 0 && y < 16) : (x >= 0 && x < TAB_W && y >= 0 && y < TAB_H);
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && inTab(mx, my)) {
            menu.panelOpen = !menu.panelOpen;
            minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0f));
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override protected boolean hasClickedOutside(double mx, double my, int left, int top, int button) {
        double x = mx - left - MachineMenu.PANEL_X, y = my - top - 4;
        int h = menu.panelOpen ? 22 + menu.upgradeSlots().size() * MachineMenu.PANEL_STEP : TAB_H;
        int w = menu.panelOpen ? PANEL_W : TAB_W;
        if (x >= 0 && x < w && y >= 0 && y < h) return false;
        return super.hasClickedOutside(mx, my, left, top, button);
    }
}
