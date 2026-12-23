package com.aof.industry.client;

import com.aof.industry.Registry;
import com.aof.industry.machine.MachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * The Hearth Smelter's and Ember Generator's screen (walkthrough, 23 Dec). Vanilla's grey furnace look: the flame over the fuel slot,
 * one down arrow per lane, the Auto-output switch, and an upgrade tab on the right edge that opens and shuts from its icon.
 */
public class MachineScreen extends AbstractContainerScreen<MachineMenu> {
    private static final ResourceLocation FURNACE = new ResourceLocation("minecraft", "textures/gui/container/furnace.png");
    private static final int TAB_W = 34;

    public MachineScreen(MachineMenu m, Inventory inv, Component title) {
        super(m, inv, title); imageWidth = 176; imageHeight = 166; inventoryLabelY = 72;
    }
    private boolean smelter() { return menu.kind == MachineMenu.SMELTER; }
    private int tabH() { return !menu.tabOpen ? 24 : smelter() ? 68 : 48; }

    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x0 = leftPos, y0 = topPos;
        // the upgrade tab sits behind the panel's right edge
        Gui.panel(g, x0 + imageWidth - 4, y0 + 4, menu.tabOpen ? TAB_W + 4 : 26, tabH());
        g.renderItem(new ItemStack(Registry.SPEED_UPGRADE.get()), x0 + imageWidth + 1, y0 + 8);
        Gui.panel(g, x0, y0, imageWidth, imageHeight);
        for (var s : menu.slots) if (s.isActive()) Gui.slot(g, x0 + s.x - 1, y0 + s.y - 1, 0);
        boolean burning = menu.flag(4);
        int fire = burning ? Math.max(1, menu.data.get(MachineMenu.FIRE) * 13 / 1000) : 0;
        if (smelter()) {
            flame(g, x0 + 10, y0 + 39, fire, burning || menu.powered());
            int lx = MachineMenu.laneX(menu.lanes);
            for (int l = 0; l < menu.lanes; l++) arrow(g, x0 + lx + l * 18 + 6, y0 + 37, menu.data.get(MachineMenu.LANE + l));
            // the Auto-output switch: a hopper with a little light
            int bx = x0 + 8, by = y0 + 17; boolean on = menu.flag(1);
            g.fill(bx, by, bx + 18, by + 18, 0xFF373737); g.fill(bx + 1, by + 1, bx + 17, by + 17, 0xFFACACAC);
            g.fill(bx + 1, by + 1, bx + 17, by + 2, 0xFFDCDCDC);
            g.renderItem(new ItemStack(Items.HOPPER), bx + 1, by + 1);
            g.fill(bx + 13, by + 13, bx + 17, by + 17, 0xFF373737); g.fill(bx + 14, by + 14, bx + 16, by + 16, on ? 0xFF55D255 : 0xFFAA3333);
        } else {
            flame(g, x0 + 81, y0 + 36, fire, burning);
        }
    }
    /** Vanilla's furnace flame, burning down as the fuel goes. */
    private static void flame(GuiGraphics g, int x, int y, int k, boolean lit) {
        if (!lit || k <= 0) return;
        g.blit(FURNACE, x, y + 12 - k, 176, 12 - k, 14, k + 1);
    }
    /** A slim down arrow (3 px stem) that fills from the top as the lane's item cooks. */
    private static void arrow(GuiGraphics g, int x, int y, int permille) {
        int len = 14, fill = permille * len / 1000;
        for (int i = 0; i < len; i++) {
            int c = i < fill ? 0xFFFFFFFF : 0xFF8B8B8B;
            if (i < 10) g.fill(x + 1, y + i, x + 4, y + i + 1, c);
            else { int w = 13 - i; g.fill(x + 2 - w, y + i, x + 3 + w, y + i + 1, c); }
        }
    }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        int grey = 0x404040;
        g.drawString(font, title, (imageWidth - font.width(title)) / 2, 6, grey, false);
        g.drawString(font, playerInventoryTitle, 8, inventoryLabelY, grey, false);
        if (!smelter()) {
            Component c = Component.translatable("screen.aof_industry.machine.heating", menu.data.get(MachineMenu.HEATED));
            g.drawString(font, c, (imageWidth - font.width(c)) / 2, 20, grey, false);
        }
    }

    private boolean in(double mx, double my, int x, int y, int w, int h) { return mx >= leftPos + x && mx < leftPos + x + w && my >= topPos + y && my < topPos + y + h; }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        if (in(mx, my, imageWidth - 2, 4, 24, 22)) {                         // the tab's icon opens or shuts it
            menu.tabOpen = !menu.tabOpen; click(); return true;
        }
        if (smelter() && in(mx, my, 8, 17, 18, 18)) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0); click(); return true;
        }
        return super.mouseClicked(mx, my, button);
    }
    private void click() { minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1f)); }

    /** The open tab counts as part of the screen, so clicking it doesn't throw the held item. */
    @Override protected boolean hasClickedOutside(double mx, double my, int left, int top, int button) {
        if (in(mx, my, imageWidth - 4, 4, (menu.tabOpen ? TAB_W + 4 : 26), tabH())) return false;
        return super.hasClickedOutside(mx, my, left, top, button);
    }

    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g); super.render(g, mx, my, pt); renderTooltip(g, mx, my);
        if (smelter() && in(mx, my, 8, 17, 18, 18))
            g.renderComponentTooltip(font, List.of(Component.translatable(menu.flag(1) ? "screen.aof_industry.machine.auto_output.on" : "screen.aof_industry.machine.auto_output.off"),
                    Component.translatable("screen.aof_industry.machine.auto_output.desc").withStyle(net.minecraft.ChatFormatting.GRAY)), mx, my);
        else if (smelter() && menu.powered() && in(mx, my, 8, 38, 18, 36))
            g.renderTooltip(font, Component.translatable("screen.aof_industry.machine.powered"), mx, my);
        else if (in(mx, my, imageWidth - 2, 4, 24, 22) && menu.getCarried().isEmpty())
            g.renderTooltip(font, Component.translatable("screen.aof_industry.machine.upgrades"), mx, my);
    }
}
