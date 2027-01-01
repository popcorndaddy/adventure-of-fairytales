package com.aof.industry.client;

import com.aof.industry.Net;
import com.aof.industry.Registry;
import com.aof.industry.quarry.QuarryControllerBlockEntity;
import com.aof.industry.quarry.QuarryControllerBlockEntity.Dig;
import com.aof.industry.quarry.QuarryIgnore;
import com.aof.industry.quarry.QuarryMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * The Quarry Controller's screen. Main page: Width, Length, Depth and Offset, each typed into its box or stepped with its arrows
 * (sneak-click for 8 at a time); which way it digs; Bedrock; the pickaxe; Ignore list; Show area; Start or Stop; and a status line.
 * The four upgrade slots sit on a tab behind the right edge that opens and shuts from its icon, like the machines'. Ignore list
 * page (after Mekanism's Digital Miner): a scrolling list of what it throws away, each entry with a button to take it off; add one
 * by typing an item, a #tag or an @mod, or by dropping an item in the box. Vanilla's grey panel throughout.
 */
public class QuarryScreen extends AbstractContainerScreen<QuarryMenu> {
    private record Button(Rect2i r, int id, String label) {}
    private static final int ADD = -3, BACK = -2, IGNORE = -1, DROP = -4, REMOVE = -100, ROWS = 5, ROW_H = 18, TAB_W = 44;
    private static final String[] NAMES = {"width", "length", "depth", "offset"};
    private final List<Button> buttons = new ArrayList<>();
    private final EditBox[] numbers = new EditBox[4];
    private EditBox entry;
    private int scroll;

    public QuarryScreen(QuarryMenu m, Inventory inv, Component title) {
        super(m, inv, title); imageWidth = 176; imageHeight = 240; inventoryLabelY = 148;
    }

    @Override protected void init() {
        super.init();
        for (int n = 0; n < 4; n++) {
            EditBox b = new EditBox(font, leftPos + 8 + n * 41, topPos + 27, 26, 16, Component.translatable("screen.aof_industry.quarry." + NAMES[n]));
            b.setMaxLength(4); b.setFilter(s -> s.chars().allMatch(Character::isDigit)); b.setValue(String.valueOf(menu.value(n == 3 ? 4 : n)));
            numbers[n] = addRenderableWidget(b);
        }
        entry = addRenderableWidget(new EditBox(font, leftPos + 8, topPos + 115, 92, 14, Component.translatable("screen.aof_industry.quarry.ignore.hint")));
        entry.setMaxLength(128);
        pages();
    }
    private void pages() {
        for (EditBox b : numbers) b.visible = !menu.filterPage;
        entry.visible = menu.filterPage;
        if (!menu.filterPage) entry.setFocused(false); else for (EditBox b : numbers) b.setFocused(false);
    }
    private int stored(int n) { return menu.value(n == 3 ? 4 : n); }
    private List<String> list() {
        return minecraft != null && minecraft.level != null && minecraft.level.getBlockEntity(menu.pos) instanceof QuarryControllerBlockEntity e ? e.ignoreList() : List.of();
    }

    private void layout() {
        buttons.clear();
        if (!menu.filterPage) {
            for (int n = 0; n < 4; n++) {
                int x = 8 + n * 41 + 27;
                buttons.add(new Button(new Rect2i(x, 26, 9, 9), n * 2 + 1, "+"));
                buttons.add(new Button(new Rect2i(x, 35, 9, 9), n * 2, "-"));
            }
            buttons.add(new Button(new Rect2i(8, 50, 78, 16), QuarryControllerBlockEntity.DIG, "dig"));
            buttons.add(new Button(new Rect2i(90, 50, 78, 16), QuarryControllerBlockEntity.BEDROCK, "bedrock"));
            buttons.add(new Button(new Rect2i(32, 79, 72, 18), IGNORE, "ignore"));
            buttons.add(new Button(new Rect2i(8, 100, 78, 16), QuarryControllerBlockEntity.SHOW, "show"));
            buttons.add(new Button(new Rect2i(90, 100, 78, 16), QuarryControllerBlockEntity.START, "start"));
        } else {
            buttons.add(new Button(new Rect2i(120, 4, 48, 14), BACK, "back"));
            buttons.add(new Button(new Rect2i(103, 114, 38, 16), ADD, "ignore.add"));
            List<String> l = list();
            for (int r = 0; r < ROWS && scroll + r < l.size(); r++) buttons.add(new Button(new Rect2i(146, 18 + r * ROW_H + 4, 9, 9), REMOVE - (scroll + r), "x"));
        }
    }
    private int tabH() { return menu.tabOpen ? 70 : 24; }

    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        layout();
        int x0 = leftPos, y0 = topPos;
        if (!menu.filterPage) {                                           // the upgrade tab behind the panel's right edge
            Gui.panel(g, x0 + imageWidth - 4, y0 + 4, menu.tabOpen ? TAB_W + 4 : 26, tabH());
            g.renderItem(new ItemStack(Registry.SPEED_UPGRADE.get()), x0 + imageWidth + 1, y0 + 8);
        }
        Gui.panel(g, x0, y0, imageWidth, imageHeight);
        for (var s : menu.slots) if (s.isActive()) Gui.slot(g, x0 + s.x - 1, y0 + s.y - 1, 0);
        if (menu.filterPage) {
            g.fill(x0 + 7, y0 + 17, x0 + 169, y0 + 18 + ROWS * ROW_H + 1, 0xFF373737);
            g.fill(x0 + 8, y0 + 18, x0 + 168, y0 + 18 + ROWS * ROW_H, 0xFF8B8B8B);
            int n = list().size();                                        // the scroll bar
            if (n > ROWS) {
                int h = ROWS * ROW_H, bar = Math.max(10, h * ROWS / n), top = (h - bar) * scroll / (n - ROWS);
                g.fill(x0 + 160, y0 + 18 + top, x0 + 168, y0 + 18 + top + bar, 0xFFC6C6C6);
            }
            Gui.slot(g, x0 + 149, y0 + 113, 0);                           // drop an item here
        }
    }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        int grey = 0x404040; boolean running = menu.flag(4);
        if (!menu.filterPage) {
            g.drawString(font, title, 8, 6, grey, false);
            for (int n = 0; n < 4; n++) g.drawString(font, Component.translatable("screen.aof_industry.quarry." + NAMES[n]), 8 + n * 41, 17, grey, false);
            g.drawString(font, Component.translatable("screen.aof_industry.quarry.pickaxe"), 8, 70, grey, false);
            g.fill(7, 119, imageWidth - 7, 144, 0xFF373737); g.fill(8, 120, imageWidth - 7, 144, 0xFFAAAAAA);
            var st = QuarryControllerBlockEntity.Status.values()[Math.min(QuarryControllerBlockEntity.Status.values().length - 1, menu.value(5))];
            int col = switch (st) { case READY, DIGGING, DONE -> 0x2E7D32; default -> 0xB71C1C; };
            Component line1 = switch (st) {
                case DIGGING -> Component.translatable(st.key(), menu.value(6) + 1, menu.value(8));
                case READY -> Component.translatable(st.key(), menu.value(0), menu.value(1), menu.flag(1) ? Component.translatable("screen.aof_industry.quarry.to_bedrock") : Component.translatable("screen.aof_industry.quarry.deep", menu.value(2)));
                case PILLARS -> Component.translatable(st.key(), menu.value(7));
                case TOO_BIG -> Component.translatable(st.key(), menu.value(10));
                default -> Component.translatable(st.key());
            };
            Gui.text(g, font, line1, 12, 123, imageWidth - 23, col);
            Component line2 = menu.flag(2) ? Component.translatable("screen.aof_industry.quarry.showing") : Component.translatable("screen.aof_industry.quarry.pillars", menu.value(7));
            Gui.text(g, font, line2, 12, 133, imageWidth - 23, grey);
        } else {
            g.drawString(font, Component.translatable("screen.aof_industry.quarry.ignore_title"), 8, 7, grey, false);
            List<String> l = list();
            if (l.isEmpty()) g.drawString(font, Component.translatable("screen.aof_industry.quarry.ignore.empty"), 12, 23, 0xE0E0E0, false);
            for (int r = 0; r < ROWS && scroll + r < l.size(); r++) {
                String e = l.get(scroll + r); int y = 18 + r * ROW_H;
                ItemStack icon = QuarryIgnore.icon(e);
                if (!icon.isEmpty()) g.renderItem(icon, 10, y + 1);
                else g.renderItem(new ItemStack(net.minecraft.world.item.Items.BOOK), 10, y + 1);
                g.drawString(font, font.plainSubstrByWidth(describe(e).getString(), 112), 30, y + 5, 0xFFFFFF, true);
            }
            g.pose().pushPose(); g.pose().translate(8, 134, 0); g.pose().scale(0.75f, 0.75f, 1);
            g.drawString(font, Component.translatable("screen.aof_industry.quarry.ignore.hint"), 0, 0, grey, false);
            g.pose().popPose();
        }
        g.drawString(font, playerInventoryTitle, 8, inventoryLabelY, grey, false);
        for (Button b : buttons) drawButton(g, b, running);
    }
    /** How an entry reads in the list: the item's name, the tag, or the mod's name. */
    private static Component describe(String e) {
        return switch (QuarryIgnore.kind(e)) {
            case ITEM -> { ItemStack s = QuarryIgnore.icon(e); yield s.isEmpty() ? Component.literal(e) : s.getHoverName(); }
            case TAG -> Component.literal(e);
            case MOD -> Component.translatable("screen.aof_industry.quarry.ignore.mod",
                    net.minecraftforge.fml.ModList.get().getModContainerById(e.substring(1)).map(c -> c.getModInfo().getDisplayName()).orElse(e.substring(1)));
        };
    }
    private void drawButton(GuiGraphics g, Button b, boolean running) {
        Rect2i r = b.r(); String k = b.label();
        boolean on = switch (k) { case "show" -> menu.flag(2); case "start" -> !running; case "bedrock" -> menu.flag(1); default -> false; };
        boolean off = running && (k.equals("+") || k.equals("-") || k.equals("bedrock") || k.equals("dig"));
        int x = r.getX(), y = r.getY(), w = r.getWidth(), h = r.getHeight();
        g.fill(x, y, x + w, y + h, 0xFF000000);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, off ? 0xFF8C8C8C : on ? 0xFFAA96DC : 0xFFACACAC);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, on ? 0xFFE6DCFF : 0xFFDCDCDC);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, on ? 0xFF5A468C : 0xFF5F5F5F);
        Component label = switch (k) {
            case "+" -> Component.literal("\u25B2"); case "-" -> Component.literal("\u25BC"); case "x" -> Component.literal("\u2715");
            case "start" -> Component.translatable(running ? "screen.aof_industry.quarry.stop" : "screen.aof_industry.quarry.start");
            case "dig" -> Component.translatable(Dig.values()[Math.min(2, menu.value(9))].key());
            default -> Component.translatable("screen.aof_industry.quarry." + k);
        };
        float sc = k.length() == 1 ? 0.6f : 1f;
        g.pose().pushPose(); g.pose().translate(x + w / 2f, y + h / 2f - 3.5f * sc, 0); g.pose().scale(sc, sc, 1);
        g.drawString(font, label, -font.width(label) / 2, 0, off ? 0x606060 : on ? 0x281446 : 0x404040, false);
        g.pose().popPose();
    }

    @Override protected void containerTick() {
        super.containerTick();
        for (int n = 0; n < 4; n++) if (!numbers[n].isFocused()) {        // show what's stored unless you're typing
            String v = n == 2 && menu.flag(1) ? "" : String.valueOf(stored(n));
            if (!numbers[n].getValue().equals(v)) numbers[n].setValue(v);
            numbers[n].setEditable(!menu.flag(4));
        }
        entry.tick(); for (EditBox b : numbers) b.tick();
    }
    /** Sends a typed number (on Enter, or when you click away from its box). */
    private void send(int n) {
        String s = numbers[n].getValue(); numbers[n].setFocused(false);
        if (s.isEmpty() || menu.flag(4)) return;
        int v = Math.min(9999, Integer.parseInt(s));
        if (v != stored(n)) press(10000 * (n + 1) + v);
    }
    private void press(int id) { minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id); click(); }
    private void click() { minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1f)); }
    private void add(String e) {
        if (e.isBlank()) return;
        Net.toServer(new Net.QuarryIgnore(menu.containerId, e.trim(), true)); click();
    }
    private static boolean in(double mx, double my, int x, int y, int w, int h) { return mx >= x && my >= y && mx < x + w && my < y + h; }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        layout();
        double lx = mx - leftPos, ly = my - topPos;
        for (int n = 0; n < 4; n++) if (numbers[n].isFocused() && !numbers[n].isMouseOver(mx, my)) send(n);
        if (!menu.filterPage && in(lx, ly, imageWidth - 2, 4, 24, 22)) {  // the tab's icon opens or shuts it
            menu.tabOpen = !menu.tabOpen; click(); return true;
        }
        if (menu.filterPage && in(lx, ly, 149, 113, 18, 18)) {            // an item dropped in the box goes on the list
            ItemStack held = menu.getCarried();
            if (!held.isEmpty()) { var id = ForgeRegistries.ITEMS.getKey(held.getItem()); if (id != null) add(id.toString()); }
            return true;
        }
        for (Button b : buttons) {
            if (!b.r().contains((int) lx, (int) ly)) continue;
            int id = b.id();
            if (id == IGNORE) { menu.filterPage = true; scroll = 0; pages(); return true; }
            if (id == BACK) { menu.filterPage = false; pages(); return true; }
            if (id == ADD) { add(entry.getValue()); entry.setValue(""); return true; }
            if (id <= REMOVE) {
                List<String> l = list(); int i = REMOVE - id;
                if (i < l.size()) Net.toServer(new Net.QuarryIgnore(menu.containerId, l.get(i), false));
                return true;
            }
            if (id < 8 && hasShiftDown()) id += 8;
            press(id);
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }
    @Override public boolean mouseScrolled(double mx, double my, double delta) {
        if (menu.filterPage) { scroll = Math.max(0, Math.min(Math.max(0, list().size() - ROWS), scroll - (int) Math.signum(delta))); return true; }
        return super.mouseScrolled(mx, my, delta);
    }
    @Override public boolean keyPressed(int key, int scan, int mods) {
        for (int n = 0; n < 4; n++) if (numbers[n].isFocused()) {
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) { send(n); return true; }
            if (key == GLFW.GLFW_KEY_ESCAPE) { numbers[n].setFocused(false); return true; }
            return numbers[n].keyPressed(key, scan, mods) || true;
        }
        if (entry.isFocused()) {
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) { add(entry.getValue()); entry.setValue(""); return true; }
            if (key == GLFW.GLFW_KEY_ESCAPE) { entry.setFocused(false); return true; }
            return entry.keyPressed(key, scan, mods) || true;
        }
        return super.keyPressed(key, scan, mods);
    }
    /** The open tab counts as part of the screen, so clicking it doesn't throw the held item. */
    @Override protected boolean hasClickedOutside(double mx, double my, int left, int top, int button) {
        if (!menu.filterPage && in(mx - left, my - top, imageWidth - 4, 4, menu.tabOpen ? TAB_W + 4 : 26, tabH())) return false;
        return super.hasClickedOutside(mx, my, left, top, button);
    }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g); super.render(g, mx, my, pt);
        double lx = mx - leftPos, ly = my - topPos;
        if (!menu.filterPage && in(lx, ly, imageWidth - 2, 4, 24, 22)) g.renderTooltip(font, Component.translatable("screen.aof_industry.quarry.upgrades"), mx, my);
        else if (!menu.filterPage && in(lx, ly, 131, 17, 37, 27)) g.renderTooltip(font, Component.translatable("screen.aof_industry.quarry.offset.desc"), mx, my);
        else if (!menu.filterPage && in(lx, ly, 8, 50, 78, 16)) g.renderTooltip(font, Component.translatable("screen.aof_industry.quarry.dig.desc"), mx, my);
        else if (menu.filterPage && in(lx, ly, 149, 113, 18, 18) && menu.getCarried().isEmpty()) g.renderTooltip(font, Component.translatable("screen.aof_industry.quarry.ignore.drop"), mx, my);
        else renderTooltip(g, mx, my);
    }
}
