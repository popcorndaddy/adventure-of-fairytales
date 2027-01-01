package com.aof.industry.client;

import com.aof.industry.decor.MetalCutterMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

/** The stonecutter's own screen, over the Metal Cutter's recipes. */
public class MetalCutterScreen extends AbstractContainerScreen<MetalCutterMenu> {
    private static final ResourceLocation BG = new ResourceLocation("textures/gui/container/stonecutter.png");
    private float scroll; private boolean dragging; private int first;
    public MetalCutterScreen(MetalCutterMenu m, Inventory i, Component t) { super(m, i, t); titleLabelY--; m.onChange(() -> { if (!menu.any()) { scroll = 0; first = 0; } }); }
    private int hidden() { return (menu.recipes().size() + 3) / 4 - 3; }
    private boolean scrolls() { return menu.any() && menu.recipes().size() > 12; }
    @Override public void render(GuiGraphics g, int mx, int my, float t) { renderBackground(g); super.render(g, mx, my, t); renderTooltip(g, mx, my); }
    @Override protected void renderBg(GuiGraphics g, float t, int mx, int my) {
        g.blit(BG, leftPos, topPos, 0, 0, imageWidth, imageHeight); g.blit(BG, leftPos + 119, topPos + 15 + (int) (41 * scroll), 176 + (scrolls() ? 0 : 12), 0, 12, 15);
        if (!menu.any()) return;
        for (int i = first; i < first + 12 && i < menu.recipes().size(); i++) {
            int x = leftPos + 52 + (i - first) % 4 * 16, y = topPos + 14 + (i - first) / 4 * 18 + 2, v = imageHeight;
            if (i == menu.picked()) v += 18; else if (mx >= x && my >= y && mx < x + 16 && my < y + 18) v += 36;
            g.blit(BG, x, y - 1, 0, v, 16, 18);
        }
        for (int i = first; i < first + 12 && i < menu.recipes().size(); i++) g.renderItem(menu.recipes().get(i).output(), leftPos + 52 + (i - first) % 4 * 16, topPos + 16 + (i - first) / 4 * 18);
    }
    @Override protected void renderTooltip(GuiGraphics g, int mx, int my) { super.renderTooltip(g, mx, my); int i = at(mx, my); if (i >= 0) g.renderTooltip(font, menu.recipes().get(i).output(), mx, my); }
    private int at(double mx, double my) {
        if (!menu.any()) return -1;
        for (int i = first; i < first + 12 && i < menu.recipes().size(); i++) { double x = mx - (leftPos + 52 + (i - first) % 4 * 16), y = my - (topPos + 14 + (i - first) / 4 * 18); if (x >= 0 && y >= 0 && x < 16 && y < 18) return i; }
        return -1;
    }
    @Override public boolean mouseClicked(double mx, double my, int b) {
        dragging = false; int i = at(mx, my);
        if (i >= 0 && menu.clickMenuButton(minecraft.player, i)) { minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1)); minecraft.gameMode.handleInventoryButtonClick(menu.containerId, i); return true; }
        if (mx >= leftPos + 119 && mx < leftPos + 131 && my >= topPos + 9 && my < topPos + 63) dragging = true;
        return super.mouseClicked(mx, my, b);
    }
    private void to(float s) { scroll = Mth.clamp(s, 0, 1); first = (int) (scroll * hidden() + 0.5) * 4; }
    @Override public boolean mouseDragged(double mx, double my, int b, double dx, double dy) { if (dragging && scrolls()) { to(((float) my - topPos - 14 - 7.5f) / 39f); return true; } return super.mouseDragged(mx, my, b, dx, dy); }
    @Override public boolean mouseScrolled(double mx, double my, double d) { if (scrolls()) to(scroll - (float) d / hidden()); return true; }
}
