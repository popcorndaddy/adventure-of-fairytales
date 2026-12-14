package com.aof.industry.client;

import com.aof.industry.machine.MachineMenu;
import com.aof.industry.machine.Upgrade;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Vanilla-gray machine screen with the Upgrades tab on its left edge, like the crate screen. */
public abstract class MachineScreen<T extends MachineMenu> extends AbstractContainerScreen<T> {
    public static final ResourceLocation TEX = new ResourceLocation("aof_industry", "textures/gui/machine.png");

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

    @Override protected void init() {
        super.init();
        leftPos = (width - imageWidth - com.aof.industry.crate.CrateMenu.TAB_W + 4) / 2 + com.aof.industry.crate.CrateMenu.TAB_W - 4;
    }

    private int tabH() { return 16 + menu.upgradeSlots().size() * 18 + 7; }

    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int tx = leftPos - com.aof.industry.crate.CrateMenu.TAB_W + 4, ty = topPos + 22;
        Gui.panel(g, tx, ty, com.aof.industry.crate.CrateMenu.TAB_W, tabH());
        g.blit(TEX, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        g.fill(leftPos, ty + 2, leftPos + 3, ty + tabH() - 3, Gui.PANEL);                 // join the tab to the panel
        for (MachineMenu.UpgradeSlot s : menu.upgradeSlots()) {
            slotFrame(g, s.x, s.y);
            if (!s.hasItem()) {                                  // faded hint of what goes here
                g.renderFakeItem(new ItemStack(s.kind.item()), leftPos + s.x, topPos + s.y);
                g.fill(leftPos + s.x, topPos + s.y, leftPos + s.x + 16, topPos + s.y + 16, 300, 0xB08B8B8B);
            }
        }
        renderMachine(g, mx, my);
    }

    protected abstract void renderMachine(GuiGraphics g, int mx, int my);

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        super.renderLabels(g, mx, my);
        g.drawString(font, Component.translatable("gui.aof_industry.upgrades"), -com.aof.industry.crate.CrateMenu.TAB_W + 4 + 7, 28, 0x404040, false);
    }

    /** Hovering an upgrade slot says what it does now and how many fit. */
    @Override protected void renderTooltip(GuiGraphics g, int mx, int my) {
        if (hoveredSlot instanceof MachineMenu.UpgradeSlot s && menu.getCarried().isEmpty()) {
            int n = s.hasItem() ? s.getItem().getCount() : 0;
            java.util.List<Component> lines = new java.util.ArrayList<>();
            lines.add(Component.translatable(s.kind.item().getDescriptionId()));
            lines.add(effect(s.kind, n).copy().withStyle(st -> st.withColor(0xA0A0A0)));
            lines.add(Component.literal(n + "/" + s.kind.max).withStyle(st -> st.withColor(0xA0A0A0)));
            g.renderComponentTooltip(font, lines, mx, my);
            return;
        }
        super.renderTooltip(g, mx, my);
    }

    private static Component effect(Upgrade u, int n) {
        return switch (u) {
            case SPEED -> Component.translatable("gui.aof_industry.speed", n == 0 ? "1" : trim(Math.pow(1.5, n)));
            case EFFICIENCY -> Component.translatable("gui.aof_industry.fuel", n == 0 ? "1" : trim(Math.pow(1.25, n)));
            case OUTPUT -> Component.translatable(n > 0 ? "gui.aof_industry.output_on" : "gui.aof_industry.output_off");
        };
    }
    private static String trim(double v) { String s = String.format("%.2f", v); return s.endsWith("0") ? s.substring(0, s.length() - 1) : s; }

    @Override protected boolean hasClickedOutside(double mx, double my, int left, int top, int button) {
        if (mx >= left - com.aof.industry.crate.CrateMenu.TAB_W + 4 && mx < left && my >= top + 22 && my < top + 22 + tabH()) return false;
        return super.hasClickedOutside(mx, my, left, top, button);
    }
}
