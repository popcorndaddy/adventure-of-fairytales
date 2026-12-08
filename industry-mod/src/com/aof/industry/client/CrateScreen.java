package com.aof.industry.client;

import com.aof.industry.Registry;
import com.aof.industry.crate.CrateMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The crate screen, built from the vanilla chest texture: inbox rows (a scroll window on the bigger tiers, with the
 * creative-inventory scroller on the right), the unsure row tinted green below them, the player's inventory, and the
 * same upgrade tab and side panel as the machines.
 */
public final class CrateScreen extends AbstractContainerScreen<CrateMenu> {
    private static final ResourceLocation CHEST = new ResourceLocation("textures/gui/container/generic_54.png");
    private static final ResourceLocation TABS = new ResourceLocation("textures/gui/container/creative_inventory/tabs.png");
    private static final int PANEL_W = 76, TAB_W = 28, TAB_H = 26, BAR_X = 176, BAR_W = 14;
    private boolean dragging;

    public CrateScreen(CrateMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 176;
        imageHeight = menu.invY + 76 + 7;
        inventoryLabelY = menu.invY - 11;
    }

    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        super.render(g, mx, my, pt);
        renderTooltip(g, mx, my);
        if (hoveredSlot != null && menu.isUnsureSlot(hoveredSlot) && !hoveredSlot.hasItem())
            g.renderTooltip(font, java.util.List.of(Component.translatable("tooltip.aof_industry.crate.unsure_1"),
                    Component.translatable("tooltip.aof_industry.crate.unsure_2")), java.util.Optional.empty(), mx, my);
    }

    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos, rows = menu.rows;
        // title strip and the inbox rows, then one more row for the unsure row (with the 4px gap drawn as plain panel)
        g.blit(CHEST, x, y, 0, 0, imageWidth, 17 + rows * 18);
        g.blit(CHEST, x, y + 17 + rows * 18, 0, 4, imageWidth, 4);                                // plain panel (from beside the title)
        g.blit(CHEST, x, y + 21 + rows * 18, 0, 17, imageWidth, 18);                             // one row of slots
        g.blit(CHEST, x, y + menu.invY - 14, 0, 126, imageWidth, 96);                            // label gap + player inventory
        int uy = y + 18 + rows * 18 + 4;
        g.fill(x + 7, uy - 1, x + 7 + 9 * 18, uy + 17, 0x5531A84C);
        if (menu.maxScroll() > 0 && !menu.panelOpen) scrollbar(g);
        panel(g);
    }

    private int barTop() { return topPos + 34; }
    private int barHeight() { return menu.rows * 18 - 16; }

    private void scrollbar(GuiGraphics g) {
        int bx = leftPos + BAR_X, by = barTop(), h = barHeight();
        g.fill(bx - 1, by - 1, bx + BAR_W - 1, by + h + 1, 0xFFC6C6C6);
        g.fill(bx, by, bx + BAR_W - 2, by + h, 0xFF8B8B8B);
        g.fill(bx - 1, by - 1, bx + BAR_W - 1, by, 0xFF373737);
        g.fill(bx - 1, by - 1, bx, by + h + 1, 0xFF373737);
        g.fill(bx - 1, by + h, bx + BAR_W - 1, by + h + 1, 0xFFFFFFFF);
        int knob = by + (int) ((h - 15) * (menu.scroll() / (double) menu.maxScroll()));
        g.blit(TABS, bx, knob, 232, 0, 12, 15);
    }

    private void panel(GuiGraphics g) {
        int px = leftPos + CrateMenu.PANEL_X;
        ResourceLocation P = MachineScreen.PANEL;
        if (menu.panelOpen) {
            int h = 22 + menu.upgradeSlotCount() * CrateMenu.PANEL_STEP;
            g.blit(P, px, topPos + 4, 0, 0, PANEL_W, h - 4, 128, 128);
            g.blit(P, px, topPos + 4 + h - 4, 0, 118 - 4, PANEL_W, 4, 128, 128);
            for (int i = 0; i < menu.upgradeSlotCount(); i++) {
                Slot s = menu.upgradeSlot(i);
                g.blit(MachineScreen.TEX, leftPos + s.x - 1, topPos + s.y - 1, 176, 0, 18, 18);
                if (!s.hasItem()) {
                    g.renderFakeItem(new ItemStack(i % 2 == 0 ? Registry.SPEED_UPGRADE.get() : Registry.REACH_UPGRADE.get()), leftPos + s.x, topPos + s.y);
                    g.fill(leftPos + s.x, topPos + s.y, leftPos + s.x + 16, topPos + s.y + 16, 300, 0xB08B8B8B);
                }
            }
        } else {
            int ty = topPos + 4;
            g.blit(P, px, ty, 0, 0, TAB_W - 4, TAB_H - 4, 128, 128);
            g.blit(P, px + TAB_W - 4, ty, PANEL_W - 4, 0, 4, TAB_H - 4, 128, 128);
            g.blit(P, px, ty + TAB_H - 4, 0, 118 - 4, TAB_W - 4, 4, 128, 128);
            g.blit(P, px + TAB_W - 4, ty + TAB_H - 4, PANEL_W - 4, 118 - 4, 4, 4, 128, 128);
            g.renderItem(new ItemStack(Registry.SPEED_UPGRADE.get()), px + 5, ty + 5);
        }
    }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        super.renderLabels(g, mx, my);
        if (!menu.panelOpen) return;
        g.drawString(font, Component.translatable("gui.aof_industry.upgrades"), CrateMenu.PANEL_X + 8, 11, 0x404040, false);
        for (int i = 0; i < menu.upgradeSlotCount(); i++) {
            Slot s = menu.upgradeSlot(i);
            Component name = s.hasItem() ? Component.translatable(s.getItem().is(Registry.SPEED_UPGRADE.get()) ? "gui.aof_industry.crate_speed" : "gui.aof_industry.crate_reach")
                    : Component.translatable("gui.aof_industry.empty");
            g.drawString(font, name, s.x + 20, s.y + 4, s.hasItem() ? 0x404040 : 0x9A9A9A, false);
        }
    }

    private boolean inTab(double mx, double my) {
        double x = mx - leftPos - CrateMenu.PANEL_X, y = my - topPos - 4;
        return menu.panelOpen ? (x >= 0 && x < PANEL_W && y >= 0 && y < 16) : (x >= 0 && x < TAB_W && y >= 0 && y < TAB_H);
    }
    private boolean onBar(double mx, double my) {
        return menu.maxScroll() > 0 && !menu.panelOpen && mx >= leftPos + BAR_X - 1 && mx < leftPos + BAR_X + BAR_W && my >= barTop() && my < barTop() + barHeight();
    }
    private void button(int id) { minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id); menu.clickMenuButton(minecraft.player, id); }
    private void dragTo(double my) {
        int row = (int) Math.round((my - barTop() - 7.5) / (barHeight() - 15) * menu.maxScroll());
        row = Math.max(0, Math.min(menu.maxScroll(), row));
        if (row != menu.scroll()) button(CrateMenu.BUTTON_SET + row);
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && inTab(mx, my)) {
            menu.panelOpen = !menu.panelOpen;
            minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0f));
            return true;
        }
        if (button == 0 && onBar(mx, my)) { dragging = true; dragTo(my); return true; }
        return super.mouseClicked(mx, my, button);
    }
    @Override public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging) { dragTo(my); return true; }
        return super.mouseDragged(mx, my, button, dx, dy);
    }
    @Override public boolean mouseReleased(double mx, double my, int button) { dragging = false; return super.mouseReleased(mx, my, button); }
    @Override public boolean mouseScrolled(double mx, double my, double delta) {
        if (menu.maxScroll() > 0) { button(delta > 0 ? CrateMenu.BUTTON_UP : CrateMenu.BUTTON_DOWN); return true; }
        return super.mouseScrolled(mx, my, delta);
    }

    @Override protected boolean hasClickedOutside(double mx, double my, int left, int top, int button) {
        double x = mx - left - CrateMenu.PANEL_X, y = my - top - 4;
        int h = menu.panelOpen ? 22 + menu.upgradeSlotCount() * CrateMenu.PANEL_STEP : TAB_H, w = menu.panelOpen ? PANEL_W : TAB_W;
        if (x >= 0 && x < w && y >= 0 && y < h) return false;
        if (onBar(mx, my)) return false;
        return super.hasClickedOutside(mx, my, left, top, button);
    }
}
