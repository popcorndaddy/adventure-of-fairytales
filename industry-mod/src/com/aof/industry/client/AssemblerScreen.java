package com.aof.industry.client;

import com.aof.industry.Net;
import com.aof.industry.assembler.AssemblerMenu;
import com.aof.industry.assembler.AssemblerMenu.Cell;
import com.aof.industry.assembler.AssemblerMenu.Line;
import com.aof.industry.assembler.AssemblerMenu.View;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * The Assembler's screen, drawn to the approved mock-up (tools/industry_art/assembler/screen.py, owner 20 Dec 19:41-19:44): saved
 * recipes on the left, the recipe as a ghost grid with its result, how many to make, and below it the plan as Have / Need /
 * Missing cells (missing first, in red). Machines touching it are shown grouped by kind, one icon and a count each.
 */
public final class AssemblerScreen extends AbstractContainerScreen<AssemblerMenu> {
    static final int W = 256, H = 296;
    private static final int GX = 88, GY = 30, PX = 7, PY = 176, MY = 150, SHOWN = 10, CW = 77, CH = 22, COLS = 3, ROWS = 4;
    private static final int HAVE = 0xFFB5B5B5, NEED = 0xFFC9B98F, MISSING = 0xFFD39A9A, EMPTY = 0xFFA0A0A0;
    private static final int[] STEPS = {-20, -10, -1, 1, 10, 20},
            STEP_IDS = {AssemblerMenu.MINUS20, AssemblerMenu.MINUS10, AssemblerMenu.MINUS, AssemblerMenu.PLUS, AssemblerMenu.PLUS10, AssemblerMenu.PLUS20};
    private int scroll, machineScroll;

    public AssemblerScreen(AssemblerMenu m, Inventory inv, Component title) {
        super(m, inv, title);
        imageWidth = W; imageHeight = H; inventoryLabelY = 10000;
    }

    /** A new plan from the server. */
    public static void view(int menu, View v) {
        if (Minecraft.getInstance().screen instanceof AssemblerScreen s && s.menu.containerId == menu) s.menu.view = v;
    }

    private View v() { return menu.view; }

    /** Owner, 25 Dec: the amount can be typed as well as stepped with the buttons (1 to 100). */
    private net.minecraft.client.gui.components.EditBox amountBox;
    @Override protected void init() {
        super.init();
        amountBox = new net.minecraft.client.gui.components.EditBox(font, leftPos + GX + 30 + 5, topPos + GY + 58 + 6, 28, 9, Component.translatable("gui.aof_industry.assembler.amount"));
        amountBox.setBordered(false); amountBox.setMaxLength(3); amountBox.setTextColor(0xFFFFFF);
        amountBox.setFilter(t -> t.isEmpty() || t.chars().allMatch(Character::isDigit));
        amountBox.setValue(String.valueOf(menu.view == null ? 1 : menu.view.amount()));
        amountBox.setResponder(t -> {
            if (t.isEmpty()) return;
            int n = Math.max(1, Math.min(AssemblerMenu.MOST, Integer.parseInt(t)));
            if (!String.valueOf(n).equals(t)) { amountBox.setValue(String.valueOf(n)); return; }
            if (menu.view == null || n != menu.view.amount()) Minecraft.getInstance().gameMode.handleInventoryButtonClick(menu.containerId, AssemblerMenu.SET_AMOUNT + n);
        });
        addRenderableWidget(amountBox);
    }
    @Override public void containerTick() {
        super.containerTick();
        if (amountBox != null && !amountBox.isFocused() && menu.view != null && !amountBox.getValue().equals(String.valueOf(menu.view.amount())))
            amountBox.setValue(String.valueOf(menu.view.amount()));   // the buttons, or a finished request, changed it
    }
    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (amountBox != null && amountBox.isFocused() && key != 256) {
            if (key == 257 || key == 335) { amountBox.setFocused(false); return true; }   // Enter
            amountBox.keyPressed(key, scan, mods); return true;                            // typing doesn't close the screen
        }
        return super.keyPressed(key, scan, mods);
    }
    private int rows() { return (v().plan().size() + COLS - 1) / COLS; }

    // drawing
    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos; View v = v();
        if (menu.core != null) {                                       // the Rune Core's Craft tab: Storage behind, Craft open
            g.fill(x + 4, y - 14, x + 63, y + 1, 0xFF000000); g.fill(x + 5, y - 13, x + 62, y, 0xFFA0A0A0);
            g.drawString(font, Component.translatable("gui.aof_industry.core.storage"), x + 10, y - 9, 0x404040, false);
        }
        Gui.panel(g, x, y, W, H);
        if (menu.core != null) {
            g.fill(x + 64, y - 16, x + 123, y + 1, 0xFF000000); g.fill(x + 65, y - 15, x + 122, y + 1, Gui.PANEL); g.fill(x + 65, y - 15, x + 122, y - 14, 0xFFFFFFFF);
            g.drawString(font, Component.translatable("gui.aof_industry.core.craft"), x + 70, y - 11, 0x404040, false);
        }
        // saved recipes
        int most = Math.min(20, v.savedMost());
        for (int i = 0; i < most; i++) {
            int sx = x + 7 + (i % 4) * 18, sy = y + 30 + (i / 4) * 18;
            Gui.slot(g, sx, sy, 0);
            if (i < v.saved().size()) {
                g.renderItem(v.saved().get(i), sx + 1, sy + 1);
                if (v.savedIds().get(i).equals(v.recipe())) outline(g, sx, sy, 18, 18, 0xFFFFFFFF);
            }
        }
        // the ghost grid, arrow and result
        for (int i = 0; i < 9; i++) {
            int sx = x + GX + (i % 3) * 18, sy = y + GY + (i / 3) * 18;
            Gui.slot(g, sx, sy, 0);
            if (i < v.ghost().size() && !v.ghost().get(i).isEmpty()) {
                g.renderItem(v.ghost().get(i), sx + 1, sy + 1);
                g.pose().pushPose(); g.pose().translate(0, 0, 250); g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0x908B8B8B); g.pose().popPose();
            }
        }
        int ax = x + GX + 58, ay = y + GY;
        g.fill(ax, ay + 25, ax + 16, ay + 29, 0xFF8B8B8B);
        for (int i = 0; i < 6; i++) g.fill(ax + 16 + i, ay + 21 + i, ax + 17 + i, ay + 33 - i, 0xFF8B8B8B);
        inset(g, ax + 26, ay + 15, 26, 26, 0xFF8B8B8B);
        if (!v.result().isEmpty()) {
            g.renderItem(v.result(), ax + 31, ay + 20);
            g.renderItemDecorations(font, v.result(), ax + 31, ay + 20);
        }
        // how many
        int qx = x + GX, qy = y + GY + 58;
        // how many, 1 to 100: typed, or stepped with the buttons under it (owner, 29 Dec: -20 to +20 in place of the arrows)
        inset(g, qx + 30, qy + 2, 34, 16, 0xFF000000);
        for (int i = 0; i < STEPS.length; i++)
            step(g, qx + i * 26, qy + 24, STEPS[i], STEPS[i] < 0 ? v.amount() > 1 : v.amount() < AssemblerMenu.MOST, hit(mx, my, qx + i * 26, qy + 24, 25, 14));
        boolean any = v.recipe() != null;
        button(g, qx + 96, qy, 56, I18n("save" + (v.isSaved() ? "d" : "")), v.isSaved(), any && (v.isSaved() || v.saved().size() < v.savedMost()), hit(mx, my, qx + 96, qy, 56, 20));
        // the machines it uses, grouped by kind, arrows when there are more kinds than fit
        List<ItemStack> mach = v.machines();
        machineScroll = Math.max(0, Math.min(machineScroll, mach.size() - SHOWN));
        for (int i = 0; i < Math.min(SHOWN, mach.size() - machineScroll); i++) {
            int sx = x + 7 + i * 20; ItemStack m = mach.get(i + machineScroll);
            Gui.slot(g, sx, y + MY, 0); g.renderItem(m, sx + 1, y + MY + 1);
            if (m.getCount() > 1) g.renderItemDecorations(font, m, sx + 1, y + MY + 1);
        }
        if (mach.size() > SHOWN) {
            button(g, x + W - 7 - 32, y + MY - 1, 15, "<", false, machineScroll > 0, hit(mx, my, x + W - 7 - 32, y + MY - 1, 15, 20));
            button(g, x + W - 7 - 16, y + MY - 1, 15, ">", false, machineScroll < mach.size() - SHOWN, hit(mx, my, x + W - 7 - 16, y + MY - 1, 15, 20));
        }
        // the plan
        int gx0 = x + PX, gy0 = y + PY;
        inset(g, gx0, gy0, COLS * CW + 8, ROWS * CH + 2, 0xFF8B8B8B);
        List<Line> plan = v.plan();
        for (int i = 0; i < COLS * ROWS; i++) {
            int k = i + scroll * COLS;
            int cx = gx0 + 1 + (i % COLS) * CW, cy = gy0 + 1 + (i / COLS) * CH;
            Line l = k < plan.size() ? plan.get(k) : null;
            g.fill(cx, cy, cx + CW - 1, cy + CH - 1, l == null ? EMPTY : l.kind() == Cell.HAVE ? HAVE : l.kind() == Cell.NEED ? NEED : MISSING);
            if (l == null) continue;
            String label = Component.translatable("gui.aof_industry.assembler." + l.kind().name().toLowerCase(java.util.Locale.ROOT), shortCount(l.count())).getString();
            g.drawString(font, label, cx + CW - 22 - font.width(label), cy + 7, l.kind() == Cell.MISSING ? 0xA01818 : 0x404040, false);
            g.renderItem(l.item(), cx + CW - 20, cy + 3);
        }
        int sbx = gx0 + COLS * CW + 1, sbh = ROWS * CH;
        g.fill(sbx, gy0 + 1, sbx + 6, gy0 + 1 + sbh, 0xFF555555);
        int more = Math.max(0, rows() - ROWS), kh = 18, ky = gy0 + 1 + (more == 0 ? 0 : (sbh - kh) * scroll / more);
        g.fill(sbx, ky, sbx + 6, ky + kh, 0xFFC6C6C6); g.fill(sbx, ky, sbx + 5, ky + kh - 1, 0xFFFFFFFF); g.fill(sbx + 1, ky + 1, sbx + 5, ky + kh - 1, 0xFFC6C6C6);
        // bottom: what it's doing, and the buttons
        int by = y + H - 26;
        button(g, x + W - 7 - 70, by, 70, I18n("start"), false, v.canMake(), hit(mx, my, x + W - 7 - 70, by, 70, 20));
        if (v.busy()) button(g, x + W - 7 - 70 - 4 - 56, by, 56, I18n("cancel"), false, true, hit(mx, my, x + W - 7 - 70 - 4 - 56, by, 56, 20));
    }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        View v = v();
        g.drawString(font, title, 8, 6, 0x404040, false);
        g.drawString(font, I18n("saved_label"), 8, 20, 0x404040, false);
        String c = v.saved().size() + "/" + v.savedMost();
        g.drawString(font, c, 7 + 72 - font.width(c), 20, 0x707070, false);
        if (!v.result().isEmpty()) g.drawString(font, font.plainSubstrByWidth(v.result().getHoverName().getString(), W - GX - 8), GX, 20, 0x404040, false);
        else g.drawString(font, I18n("pick"), GX, 20, 0x707070, false);
        g.drawString(font, I18n("make"), GX, GY + 64, 0x404040, false);
        g.drawString(font, I18n("machines"), 8, MY - 10, 0x404040, false);
        int n = v.machines().stream().mapToInt(ItemStack::getCount).sum();
        String joined = n == 0 ? I18n("no_machines") : Component.translatable("gui.aof_industry.assembler.joined", n).getString();
        g.drawString(font, joined, W - 8 - font.width(joined), MY - 10, 0x707070, false);
        g.drawString(font, I18n("plan"), 8, PY - 10, 0x404040, false);
        int left = W - 8 - 70 - (v.busy() ? 60 : 0) - 8;
        g.drawString(font, font.plainSubstrByWidth(v.status().getString(), left), 8, H - 19, v.warn() ? 0xA01818 : 0x404040, false);
    }

    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        super.render(g, mx, my, pt);
        tooltips(g, mx, my);
    }

    private void tooltips(GuiGraphics g, int mx, int my) {
        View v = v(); int x = leftPos, y = topPos;
        for (int i = 0; i < Math.min(20, v.saved().size()); i++)
            if (hit(mx, my, x + 7 + (i % 4) * 18, y + 30 + (i / 4) * 18, 18, 18)) {
                g.renderComponentTooltip(font, List.of(v.saved().get(i).getHoverName(), Component.translatable("gui.aof_industry.assembler.saved_hint").withStyle(net.minecraft.ChatFormatting.GRAY)), mx, my);
                return;
            }
        for (int i = 0; i < 9; i++) if (hit(mx, my, x + GX + (i % 3) * 18, y + GY + (i / 3) * 18, 18, 18)) {
            ItemStack s = i < v.ghost().size() ? v.ghost().get(i) : ItemStack.EMPTY;
            if (!s.isEmpty()) g.renderTooltip(font, s, mx, my);
            else if (v.recipe() == null) g.renderComponentTooltip(font, List.of(Component.translatable("gui.aof_industry.assembler.ghost_hint")), mx, my);
            return;
        }
        if (!v.result().isEmpty() && hit(mx, my, x + GX + 84, y + GY + 15, 26, 26)) { g.renderTooltip(font, v.result(), mx, my); return; }
        for (int i = 0; i < Math.min(SHOWN, v.machines().size() - machineScroll); i++)
            if (hit(mx, my, x + 7 + i * 20, y + MY, 18, 18)) { g.renderTooltip(font, v.machines().get(i + machineScroll), mx, my); return; }
        for (int i = 0; i < COLS * ROWS; i++) {
            int k = i + scroll * COLS;
            if (k < v.plan().size() && hit(mx, my, x + PX + 1 + (i % COLS) * CW, y + PY + 1 + (i / COLS) * CH, CW - 1, CH - 1)) { g.renderTooltip(font, v.plan().get(k).item(), mx, my); return; }
        }
    }

    // clicks
    @Override public boolean mouseClicked(double mx, double my, int b) {
        View v = v(); int x = leftPos, y = topPos;
        for (int i = 0; i < Math.min(20, v.saved().size()); i++)
            if (hit(mx, my, x + 7 + (i % 4) * 18, y + 30 + (i / 4) * 18, 18, 18)) {
                press(b == 1 || hasShiftDown() ? AssemblerMenu.FORGET_SAVED + i : AssemblerMenu.PICK_SAVED + i); return true;
            }
        // owner, 25 Dec: the recipe grid only shows the recipe; clicking it changes nothing (pick a recipe with JEI or a saved one)
        for (int i = 0; i < 9; i++) if (hit(mx, my, x + GX + (i % 3) * 18, y + GY + (i / 3) * 18, 18, 18)) return true;
        int qx = x + GX, qy = y + GY + 58, by = y + H - 26;
        for (int i = 0; i < STEPS.length; i++) if (hit(mx, my, qx + i * 26, qy + 24, 25, 14)) { press(STEP_IDS[i]); return true; }
        if (menu.core != null && hit(mx, my, x + 4, y - 14, 59, 15)) { Net.toServer(new Net.CoreTab(menu.containerId, true, java.util.Optional.empty())); click(); return true; }
        if (v.recipe() != null && hit(mx, my, qx + 96, qy, 56, 20)) { press(AssemblerMenu.SAVE); return true; }
        if (v.machines().size() > SHOWN && hit(mx, my, x + W - 7 - 32, y + MY - 1, 15, 20)) { machineScroll = Math.max(0, machineScroll - 1); click(); return true; }
        if (v.machines().size() > SHOWN && hit(mx, my, x + W - 7 - 16, y + MY - 1, 15, 20)) { machineScroll++; click(); return true; }
        if (v.canMake() && hit(mx, my, x + W - 7 - 70, by, 70, 20)) { press(AssemblerMenu.MAKE); return true; }
        if (v.busy() && hit(mx, my, x + W - 7 - 70 - 4 - 56, by, 56, 20)) { press(AssemblerMenu.CANCEL); return true; }
        return super.mouseClicked(mx, my, b);
    }
    @Override public boolean mouseScrolled(double mx, double my, double d) {
        int qx = leftPos + GX, qy = topPos + GY + 58;
        if (hit(mx, my, qx + 30, qy, 48, 20)) { press(d > 0 ? AssemblerMenu.PLUS : AssemblerMenu.MINUS); return true; }
        int more = Math.max(0, rows() - ROWS);
        scroll = Math.max(0, Math.min(more, scroll - (int) Math.signum(d)));
        return true;
    }
    private void press(int id) {
        Minecraft.getInstance().gameMode.handleInventoryButtonClick(menu.containerId, id);
        click();
    }
    private static void click() {
        Minecraft.getInstance().getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1f));
    }


    // pieces
    private static boolean hit(double mx, double my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    private static void outline(GuiGraphics g, int x, int y, int w, int h, int c) {
        g.fill(x, y, x + w, y + 1, c); g.fill(x, y + h - 1, x + w, y + h, c); g.fill(x, y, x + 1, y + h, c); g.fill(x + w - 1, y, x + w, y + h, c);
    }
    private static void inset(GuiGraphics g, int x, int y, int w, int h, int fill) {
        g.fill(x, y, x + w, y + h, fill); g.fill(x, y, x + w - 1, y + 1, 0xFF373737); g.fill(x, y, x + 1, y + h - 1, 0xFF373737);
        g.fill(x + 1, y + h - 1, x + w, y + h, 0xFFFFFFFF); g.fill(x + w - 1, y + 1, x + w, y + h, 0xFFFFFFFF);
    }
    /** A vanilla-style text button; {@code on} is the lit (saved) look, {@code live} false greys it out. */
    private void button(GuiGraphics g, int x, int y, int w, String label, boolean on, boolean live, boolean hover) {
        g.fill(x, y, x + w, y + 20, 0xFF000000);
        int fill = !live ? 0xFF6F6F6F : on ? 0xFFA9B4FF : hover ? 0xFFA8A8A8 : 0xFF8F8F8F;
        g.fill(x + 1, y + 1, x + w - 1, y + 19, fill);
        if (live) { g.fill(x + 1, y + 1, x + w - 1, y + 2, on ? 0xFFD6DCFF : 0xFFC8C8C8); g.fill(x + 1, y + 18, x + w - 1, y + 19, 0xFF555555); }
        g.drawString(font, label, x + (w - font.width(label)) / 2, y + 6, live ? 0xFFFFFF : 0xA0A0A0, live);
    }
    /** One of the -20 to +20 buttons. */
    private void step(GuiGraphics g, int x, int y, int by, boolean live, boolean hover) {
        g.fill(x, y, x + 25, y + 14, 0xFF000000);
        g.fill(x + 1, y + 1, x + 24, y + 13, !live ? 0xFF6F6F6F : hover ? 0xFFA8A8A8 : 0xFF8F8F8F);
        if (live) { g.fill(x + 1, y + 1, x + 24, y + 2, 0xFFC8C8C8); g.fill(x + 1, y + 12, x + 24, y + 13, 0xFF555555); }
        String s = (by > 0 ? "+" : "-") + Math.abs(by);
        g.drawString(font, s, x + (26 - font.width(s)) / 2, y + 3, live ? 0xFFFFFF : 0xA0A0A0, live);
    }
    private static String I18n(String key) { return Component.translatable("gui.aof_industry.assembler." + key).getString(); }
    static String shortCount(long n) {
        if (n < 10000) return String.valueOf(n);
        if (n < 1_000_000) return (n / 1000) + "k";
        return (n / 1_000_000) + "M";
    }
}
