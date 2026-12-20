package com.aof.industry.client;

import com.aof.industry.machine.MachineMenu;
import com.aof.industry.machine.Upgrade;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Vanilla-gray machine screen with the Upgrades tab on its left edge (when it takes any), like the crate
 *  screen, and the fuel panel on its right edge. */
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
        leftPos = (width - imageWidth - left() - POWER_W + 4) / 2 + left();
    }

    private boolean tab() { return !menu.upgradeSlots().isEmpty(); }
    /** How far the Upgrades tab sticks out on the left. */
    private int left() { return tab() ? com.aof.industry.crate.CrateMenu.TAB_W - 4 : 0; }
    private static final int POWER_W = 80, POWER_H = 82, POWER_Y = 22;
    /** Everything drawn outside the main panel, so JEI keeps clear of it. */
    public java.util.List<net.minecraft.client.renderer.Rect2i> extraAreas() {
        var out = new java.util.ArrayList<net.minecraft.client.renderer.Rect2i>();
        out.add(new net.minecraft.client.renderer.Rect2i(leftPos + imageWidth - 4, topPos + POWER_Y, POWER_W, POWER_H));
        if (tab()) out.add(new net.minecraft.client.renderer.Rect2i(leftPos - left(), topPos + 22, left(), tabH()));
        return out;
    }
    private boolean overPower(double mx, double my) { return mx >= leftPos + imageWidth && mx < leftPos + imageWidth - 4 + POWER_W && my >= topPos + POWER_Y && my < topPos + POWER_Y + POWER_H; }

    /** The fuel panel on the right edge: how much is in there, how fast it goes and what each item takes. */
    private void power(GuiGraphics g) {
        var p = menu.power(); int x = leftPos + imageWidth + 4, y = topPos + POWER_Y + 18, w = POWER_W - 15;
        g.fill(x, y, x + w, y + 7, 0xFF373737); g.fill(x + 1, y + 1, x + w, y + 7, 0xFFFFFFFF); g.fill(x + 1, y + 1, x + w - 1, y + 6, 0xFF8B8B8B);
        int lit = p.full() <= 0 || p.left() <= 0 ? 0 : Math.max(1, (int) Math.round((w - 2) * Math.min(1, p.left() / p.full())));
        if (lit > 0) { g.fill(x + 1, y + 1, x + 1 + lit, y + 6, 0xFFD9701E); g.fill(x + 1, y + 1, x + 1 + lit, y + 2, 0xFFF6B04A); g.fill(x + 1, y + 5, x + 1 + lit, y + 6, 0xFF9A3F12); }
    }
    private void powerLabels(GuiGraphics g) {
        var p = menu.power(); int x = imageWidth + 4, y = POWER_Y + 7; boolean item = p.each() > 0;
        g.drawString(font, Component.translatable("gui.aof_industry.power"), x, y, 0x404040, false);
        row(g, y + 22, "left", com.aof.industry.power.PowerReading.number(p.left()));
        row(g, y + 32, "using", com.aof.industry.power.PowerReading.number(p.perSecond()) + "/s");
        row(g, y + 42, "each", item ? com.aof.industry.power.PowerReading.number(p.each()) : "-");
        row(g, y + 52, "makes", item ? com.aof.industry.power.PowerReading.number(p.makes()) : "-");
        Component s = Component.translatable(p.state().key());
        g.drawString(font, s, x, y + 63, switch (p.state()) { case EMPTY -> 0xA02020; case BURNING -> 0xA04A10; case HEATED, TURNED -> 0x2F6B2F; default -> 0x707070; }, false);
    }
    private void row(GuiGraphics g, int y, String key, String value) {
        g.drawString(font, Component.translatable("gui.aof_industry.power." + key), imageWidth + 4, y, 0x707070, false);
        g.drawString(font, value, imageWidth - 11 + POWER_W - font.width(value), y, 0x404040, false);
    }
    private java.util.List<Component> explain() {
        var p = menu.power(); var out = new java.util.ArrayList<Component>();
        out.add(Component.translatable("gui.aof_industry.power"));
        for (String k : new String[]{"left", "using", "each", "makes"}) out.add(Component.translatable("gui.aof_industry.power." + k + ".tip").withStyle(s -> s.withColor(0xA0A0A0)));
        out.add(Component.translatable(p.state().key() + ".tip").withStyle(s -> s.withColor(0xF6B04A)));
        return out;
    }

    private int tabH() { return 16 + menu.upgradeSlots().size() * 18 + 7; }

    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int tx = leftPos - com.aof.industry.crate.CrateMenu.TAB_W + 4, ty = topPos + 22;
        Gui.panel(g, leftPos + imageWidth - 4, topPos + POWER_Y, POWER_W, POWER_H);
        if (tab()) Gui.panel(g, tx, ty, com.aof.industry.crate.CrateMenu.TAB_W, tabH());
        g.blit(TEX, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        if (tab()) g.fill(leftPos, ty + 2, leftPos + 3, ty + tabH() - 3, Gui.PANEL);                 // join the tab to the panel
        g.fill(leftPos + imageWidth - 3, topPos + POWER_Y + 2, leftPos + imageWidth, topPos + POWER_Y + POWER_H - 3, Gui.PANEL);
        power(g);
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
        powerLabels(g);
        if (tab()) g.drawString(font, Component.translatable("gui.aof_industry.upgrades"), -com.aof.industry.crate.CrateMenu.TAB_W + 4 + 7, 28, 0x404040, false);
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
        if (hoveredSlot == null && menu.getCarried().isEmpty() && overPower(mx, my)) { g.renderComponentTooltip(font, explain(), mx, my); return; }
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
        if (overPower(mx, my)) return false;
        if (tab() && mx >= left - com.aof.industry.crate.CrateMenu.TAB_W + 4 && mx < left && my >= top + 22 && my < top + 22 + tabH()) return false;
        return super.hasClickedOutside(mx, my, left, top, button);
    }
}
