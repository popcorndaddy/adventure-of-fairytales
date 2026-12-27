package com.aof.industry.client;

import com.aof.industry.Net;
import com.aof.industry.runecore.CoreMenu;
import com.aof.industry.runecore.CoreStore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * The Rune Core's Storage tab (mock-up approved 22 Dec, tools/industry_art/core/screen.py; owner: "it needs to resemble" AE2's
 * terminal "with 3 options on tab size like AE2 has"). The title and search across the top, nine columns of everything the Core
 * holds, a scroll bar, four buttons down the left (sort by, direction, what to show, size), a 3x3 crafting grid in the medium size,
 * then your inventory. Left-click takes a stack, right-click half, shift-click straight to your inventory; with something on the
 * cursor, left-click puts it all away and right-click one.
 */
public final class CoreScreen extends AbstractContainerScreen<CoreMenu> {
    // remembered while the game runs, like AE2's terminal settings
    private static int sortBy, view; private static boolean descending = true;
    private static String lastSearch = "";
    private static final String[] SORTS = {"count", "name", "mod"}, VIEWS = {"all", "blocks", "items"};
    private static final int SIDE = 22;
    private EditBox search; private int scroll;
    private List<CoreStore.Kind> shown = List.of();
    private List<CoreMenu.Craft> craftable = List.of();                 // "Craft" tiles after what's stored (tall size, Ch 13)

    public CoreScreen(CoreMenu m, Inventory inv, Component title) {
        super(m, inv, title);
        imageWidth = CoreMenu.W; imageHeight = CoreMenu.height(m.size); inventoryLabelY = 10000; titleLabelY = 10000;
    }
    /** New contents from the server. */
    public static void view(int menu, List<CoreStore.Kind> kinds, long[] totals, List<CoreMenu.Craft> crafts) {
        if (Minecraft.getInstance().screen instanceof CoreScreen s && s.menu.containerId == menu) { s.menu.kinds = kinds; s.menu.totals = totals; s.menu.crafts = crafts; s.refilter(); }
    }
    private int tiles() { return shown.size() + craftable.size(); }

    /** Owner, 25 Dec: "too small and hard to read; make it bigger"; 26 Dec: "about 15-20% smaller, it's too zoomed in now". The
     *  screen is drawn at coreScreenSize (default 82%) of the most that fits (up to 1.75x), rounded to quarter screen pixels.
     *  Mouse positions are scaled back before anything reads them. */
    private float zoom = 1;
    private double sx(double mx) { return mx / zoom; }
    @Override protected void init() {
        super.init();
        double gui = minecraft.getWindow().getGuiScale();
        double fit = Math.min(1.75, Math.min(0.94 * height / (imageHeight + 18.0), 0.94 * width / (imageWidth + 2.0 * SIDE + 4)));
        double want = Math.floor(gui * fit) / gui * ClientConfig.CORE_SCREEN_SIZE.get();
        zoom = (float) Math.max(1, Math.round(gui * want * 4) / (gui * 4));
        leftPos = (int) ((width / zoom - imageWidth) / 2); topPos = (int) ((height / zoom - imageHeight) / 2 + 8);
        search = new EditBox(font, leftPos + 72, topPos + 5, imageWidth - 82, 9, Component.translatable("gui.aof_industry.core.search"));
        search.setBordered(false); search.setMaxLength(50); search.setTextColor(0xFFFFFF); search.setValue(lastSearch);
        search.setResponder(t -> { lastSearch = t; scroll = 0; refilter(); });
        addRenderableWidget(search);
        refilter();
    }
    private int rows() { return CoreMenu.ROWS[menu.size]; }
    private int moreRows() { return Math.max(0, (tiles() + 8) / 9 - rows()); }

    private void refilter() {
        String q = search == null ? "" : search.getValue().trim().toLowerCase(Locale.ROOT);
        List<CoreStore.Kind> out = new ArrayList<>();
        for (var k : menu.kinds) {
            ItemStack s = k.key();
            if (view == 1 && !(s.getItem() instanceof BlockItem) || view == 2 && s.getItem() instanceof BlockItem) continue;
            if (!q.isEmpty()) {
                if (q.startsWith("@")) { var id = ForgeRegistries.ITEMS.getKey(s.getItem()); if (id == null || !id.getNamespace().startsWith(q.substring(1))) continue; }
                else if (!s.getHoverName().getString().toLowerCase(Locale.ROOT).contains(q)) continue;
            }
            out.add(k);
        }
        Comparator<CoreStore.Kind> c = switch (sortBy) {
            case 1 -> Comparator.comparing(k -> k.key().getHoverName().getString().toLowerCase(Locale.ROOT));
            case 2 -> Comparator.comparing((CoreStore.Kind k) -> String.valueOf(ForgeRegistries.ITEMS.getKey(k.key().getItem()))) ;
            default -> Comparator.comparingLong(CoreStore.Kind::count);
        };
        if (descending == (sortBy == 0)) c = c.reversed();            // most first by count; A to Z first by name and mod
        out.sort(c);
        shown = out;
        List<CoreMenu.Craft> cr = new ArrayList<>();
        for (var k : menu.crafts) {
            ItemStack s = k.result();
            if (view == 1 && !(s.getItem() instanceof BlockItem) || view == 2 && s.getItem() instanceof BlockItem) continue;
            if (!q.isEmpty() && !q.startsWith("@") && !s.getHoverName().getString().toLowerCase(Locale.ROOT).contains(q)) continue;
            cr.add(k);
        }
        craftable = cr; scroll = Math.min(scroll, moreRows());
    }

    // ---- drawing ----
    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos;
        tab(g, x, y);
        Gui.panel(g, x, y, imageWidth, imageHeight);
        inset(g, x + 70, y + 3, imageWidth - 77, 12, 0xFF1E1E1E);                                        // the search field
        for (int i = 0; i < 4; i++) sideButton(g, x - SIDE, y + 4 + i * 22, i, hit(mx, my, x - SIDE, y + 4 + i * 22, 20, 20));
        int gx = x + 8, gy = y + CoreMenu.gridY(menu.size);
        for (int r = 0; r < rows(); r++) for (int c = 0; c < 9; c++) {
            int sx = gx + c * 18, sy = gy + r * 18; Gui.slot(g, sx, sy, 0);
            int k = (r + scroll) * 9 + c;
            if (k < shown.size()) {
                ItemStack s = shown.get(k).key(); g.renderItem(s, sx + 1, sy + 1);
                count(g, sx, sy, shown.get(k).count());
                if (hit(mx, my, sx, sy, 18, 18)) g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0x80FFFFFF);
            } else if (k - shown.size() < craftable.size()) {                                       // something the Craft tab can make
                g.renderItem(craftable.get(k - shown.size()).result(), sx + 1, sy + 1);
                g.pose().pushPose(); g.pose().translate(0, 0, 250); g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0x60303030); g.pose().popPose();
                label(g, sx, sy, Component.translatable("gui.aof_industry.core.craft").getString());
                if (hit(mx, my, sx, sy, 18, 18)) g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0x80FFFFFF);
            }
        }
        int sb = gx + 9 * 18 + 4, sh = rows() * 18;                                                       // the scroll bar
        inset(g, sb, gy, 12, sh, 0xFF8B8B8B);
        int more = moreRows(), ky = gy + 1 + (more == 0 ? 0 : (sh - 17) * scroll / more);
        g.fill(sb + 1, ky, sb + 11, ky + 15, 0xFFC6C6C6); g.fill(sb + 1, ky, sb + 10, ky + 1, 0xFFFFFFFF); g.fill(sb + 1, ky, sb + 2, ky + 14, 0xFFFFFFFF);
        g.fill(sb + 2, ky + 14, sb + 11, ky + 15, 0xFF555555); g.fill(sb + 10, ky + 1, sb + 11, ky + 15, 0xFF555555);
        if (menu.size == CoreMenu.MEDIUM) {                                                               // the crafting grid's frames
            int cy = y + CoreMenu.belowGrid(menu.size) + 12;
            for (int r = 0; r < 3; r++) for (int c = 0; c < 3; c++) Gui.slot(g, x + 30 + c * 18, cy + r * 18, 0);
            int ax = x + 30 + 3 * 18 + 8, ay = cy + 22;
            g.fill(ax, ay + 3, ax + 15, ay + 7, 0xFF8B8B8B);
            for (int i = 0; i < 6; i++) g.fill(ax + 15 + i, ay - 1 + i, ax + 16 + i, ay + 11 - i, 0xFF8B8B8B);
            inset(g, ax + 26, ay - 8, 26, 26, 0xFF8B8B8B);
        }
        int iy = y + CoreMenu.invY(menu.size);
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) Gui.slot(g, x + 8 + c * 18, iy + r * 18, 0);
        for (int c = 0; c < 9; c++) Gui.slot(g, x + 8 + c * 18, iy + 58, 0);
    }
    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        g.drawString(font, Component.translatable("block.aof_industry.rune_core"), 7, 5, 0x404040, false);
        if (menu.size == CoreMenu.MEDIUM) g.drawString(font, Component.translatable("gui.aof_industry.core.crafting"), 7, CoreMenu.belowGrid(menu.size) + 2, 0x404040, false);
        g.drawString(font, playerInventoryTitle, 8, CoreMenu.invY(menu.size) - 10, 0x404040, false);
    }
    private void tab(GuiGraphics g, int x, int y) {
        // Storage, the open tab, joins the panel; Craft sits behind it, darker
        g.fill(x + 64, y - 14, x + 123, y + 1, 0xFF000000); g.fill(x + 65, y - 13, x + 122, y, 0xFFA0A0A0);
        g.drawString(font, Component.translatable("gui.aof_industry.core.craft"), x + 70, y - 9, 0x404040, false);
        g.fill(x + 4, y - 16, x + 63, y + 1, 0xFF000000); g.fill(x + 5, y - 15, x + 62, y + 1, Gui.PANEL); g.fill(x + 5, y - 15, x + 62, y - 14, 0xFFFFFFFF);
        g.drawString(font, Component.translatable("gui.aof_industry.core.storage"), x + 10, y - 11, 0x404040, false);
    }
    /** The small "Craft" word on a tile, where a count would be. */
    private void label(GuiGraphics g, int x, int y, String s) {
        g.pose().pushPose(); g.pose().translate(x + 17, y + 13, 300); g.pose().scale(0.5f, 0.5f, 1);
        g.drawString(font, s, -font.width(s), 0, 0xD6C4FF, true);
        g.pose().popPose();
    }
    /** AE2-style counts: small, white, bottom right, shortened (1.2k, 34k, 5.6M). */
    private void count(GuiGraphics g, int x, int y, long n) {
        String s = n < 1000 ? String.valueOf(n) : n < 10_000 ? String.format(Locale.ROOT, "%.1fk", n / 1000.0) : n < 1_000_000 ? (n / 1000) + "k"
                : n < 10_000_000 ? String.format(Locale.ROOT, "%.1fM", n / 1_000_000.0) : (n / 1_000_000) + "M";
        g.pose().pushPose(); g.pose().translate(x + 17, y + 13, 300); g.pose().scale(0.5f, 0.5f, 1);
        g.drawString(font, s, -font.width(s), 0, 0xFFFFFF, true);
        g.pose().popPose();
    }
    private void sideButton(GuiGraphics g, int x, int y, int which, boolean hover) {
        g.fill(x, y, x + 20, y + 20, 0xFF000000); g.fill(x + 1, y + 1, x + 19, y + 19, hover ? 0xFFB8B8B8 : 0xFFACACAC);
        g.fill(x + 1, y + 1, x + 18, y + 2, 0xFFFFFFFF); g.fill(x + 1, y + 1, x + 2, y + 18, 0xFFFFFFFF);
        g.fill(x + 2, y + 18, x + 19, y + 19, 0xFF555555); g.fill(x + 18, y + 2, x + 19, y + 19, 0xFF555555);
        switch (which) {
            case 0 -> g.drawString(font, sortBy == 0 ? "#" : sortBy == 1 ? "AZ" : "@", x + 10 - font.width(sortBy == 0 ? "#" : sortBy == 1 ? "AZ" : "@") / 2, y + 6, 0x303030, false);
            case 1 -> { for (int i = 0; i < 5; i++) { int yy = descending ? y + 14 - i : y + 6 + i; g.fill(x + 10 - i, yy, x + 11 + i, yy + 1, 0xFF303030); } }
            case 2 -> g.renderItem(new ItemStack(view == 1 ? net.minecraft.world.item.Items.GRASS_BLOCK : view == 2 ? net.minecraft.world.item.Items.IRON_INGOT : net.minecraft.world.item.Items.CHEST), x + 2, y + 2);
            default -> { for (int i = 0; i < 3; i++) { int h = 4 + i * 4; g.fill(x + 5 + i * 4, y + 15 - h, x + 8 + i * 4, y + 15, i == menu.size ? 0xFF7A52C8 : 0xFF5A5A5A); } }
        }
    }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        int smx = (int) sx(mx), smy = (int) sx(my);
        g.pose().pushPose(); g.pose().scale(zoom, zoom, 1);
        super.render(g, smx, smy, pt);
        g.pose().popPose();
        tooltips(g, smx, smy, mx, my);                                     // tooltips at normal size, where the mouse really is
        renderTooltip(g, mx, my);
    }
    @Override public boolean mouseReleased(double mx, double my, int b) { return super.mouseReleased(sx(mx), sx(my), b); }
    @Override public boolean mouseDragged(double mx, double my, int b, double dx, double dy) { return super.mouseDragged(sx(mx), sx(my), b, dx / zoom, dy / zoom); }
    @Override public void mouseMoved(double mx, double my) { super.mouseMoved(sx(mx), sx(my)); }
    private void tooltips(GuiGraphics g, int mx, int my, int rx, int ry) {
        int x = leftPos, y = topPos;
        if (menu.getCarried().isEmpty()) {
            int k = cellAt(mx, my);
            if (k >= 0 && k < shown.size()) {
                List<Component> lines = new ArrayList<>(getTooltipFromContainerItem(shown.get(k).key()));
                lines.add(Component.translatable("gui.aof_industry.core.stored", String.format("%,d", shown.get(k).count())).withStyle(net.minecraft.ChatFormatting.GRAY));
                g.renderComponentTooltip(font, lines, rx, ry); return;
            }
            if (k >= shown.size() && k - shown.size() < craftable.size()) {
                List<Component> lines = new ArrayList<>(getTooltipFromContainerItem(craftable.get(k - shown.size()).result()));
                lines.add(Component.translatable("gui.aof_industry.core.craft_tip").withStyle(net.minecraft.ChatFormatting.GRAY));
                g.renderComponentTooltip(font, lines, rx, ry); return;
            }
        }
        String[] tips = {"sort." + SORTS[sortBy], descending ? "down" : "up", "view." + VIEWS[view], "size." + menu.size};
        for (int i = 0; i < 4; i++) if (hit(mx, my, x - SIDE, y + 4 + i * 22, 20, 20)) {
            g.renderComponentTooltip(font, List.of(Component.translatable("gui.aof_industry.core." + tips[i])), rx, ry); return;
        }
        if (hit(mx, my, x + 7, y + 4, 60, 10)) {
            long[] t = menu.totals;
            g.renderComponentTooltip(font, List.of(Component.translatable("gui.aof_industry.core.gems", String.format("%,d", t[0]), String.format("%,d", t[1]), t[2], t[3])), rx, ry);
        }
    }

    // ---- input ----
    private int cellAt(double mx, double my) {
        int gx = leftPos + 8, gy = topPos + CoreMenu.gridY(menu.size);
        if (mx < gx || my < gy || mx >= gx + 9 * 18 || my >= gy + rows() * 18) return -1;
        return ((int) (my - gy) / 18 + scroll) * 9 + (int) (mx - gx) / 18;
    }
    private boolean onGrid(double mx, double my) {
        int gx = leftPos + 8, gy = topPos + CoreMenu.gridY(menu.size);
        return mx >= gx && my >= gy && mx < gx + 9 * 18 && my < gy + rows() * 18;
    }
    @Override public boolean mouseClicked(double rmx, double rmy, int b) {
        double mx = sx(rmx), my = sx(rmy);
        int x = leftPos, y = topPos;
        for (int i = 0; i < 4; i++) if (hit(mx, my, x - SIDE, y + 4 + i * 22, 20, 20)) {
            switch (i) {
                case 0 -> sortBy = (sortBy + (b == 1 ? 2 : 1)) % 3;
                case 1 -> descending = !descending;
                case 2 -> view = (view + (b == 1 ? 2 : 1)) % 3;
                default -> { Net.toServer(new Net.CoreSize(menu.containerId, (menu.size + (b == 1 ? 2 : 1)) % 3)); }
            }
            click(); refilter(); return true;
        }
        if (hit(mx, my, x + 64, y - 14, 59, 15)) { Net.toServer(new Net.CoreTab(menu.containerId, false, java.util.Optional.empty())); click(); return true; }
        if (onGrid(mx, my)) {
            boolean carrying = !menu.getCarried().isEmpty();
            int k = cellAt(mx, my);
            if (!carrying && k >= shown.size() && k - shown.size() < craftable.size()) {
                Net.toServer(new Net.CoreTab(menu.containerId, false, java.util.Optional.of(craftable.get(k - shown.size()).recipe()))); click(); return true;
            }
            ItemStack key = k >= 0 && k < shown.size() ? shown.get(k).key() : ItemStack.EMPTY;
            int action;
            if (carrying) action = b == 1 ? CoreMenu.PUT_ONE : CoreMenu.PUT;
            else if (key.isEmpty()) return true;
            else action = hasShiftDown() ? CoreMenu.TAKE_TO_INVENTORY : b == 1 ? CoreMenu.TAKE_HALF : CoreMenu.TAKE;
            Net.toServer(new Net.CoreClick(menu.containerId, key, action));
            return true;
        }
        return super.mouseClicked(mx, my, b);
    }
    @Override public boolean mouseScrolled(double mx, double my, double d) {
        scroll = Math.max(0, Math.min(moreRows(), scroll - (int) Math.signum(d)));
        return true;
    }
    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (search.isFocused() && key != 256) { search.keyPressed(key, scan, mods); return true; }   // typing doesn't close the screen (Esc still does)
        return super.keyPressed(key, scan, mods);
    }
    private static void click() {
        Minecraft.getInstance().getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1f));
    }
    private static boolean hit(double mx, double my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    private static void inset(GuiGraphics g, int x, int y, int w, int h, int fill) {
        g.fill(x, y, x + w, y + h, fill); g.fill(x, y, x + w - 1, y + 1, 0xFF373737); g.fill(x, y, x + 1, y + h - 1, 0xFF373737);
        g.fill(x + 1, y + h - 1, x + w, y + h, 0xFFFFFFFF); g.fill(x + w - 1, y + 1, x + w, y + h, 0xFFFFFFFF);
    }
}
