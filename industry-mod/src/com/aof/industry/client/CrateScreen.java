package com.aof.industry.client;

import com.aof.industry.Registry;
import com.aof.industry.crate.CrateMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.Locale;

/**
 * The crate screen (approved mock-ups in dev/screens): a vanilla-gray panel that grows to fit the crate, a search box
 * (type "@" and a mod name to search by mod), Sort with its mode, Take out and Put in, the unsure row tinted green, the
 * player's inventory, and the Upgrades tab on the left. It only scrolls when the window is too short for every row.
 */
public final class CrateScreen extends AbstractContainerScreen<CrateMenu> {
    private static final int BTN = 16;
    private int rows, scroll;
    private EditBox search;
    private String query = "";

    public CrateScreen(CrateMenu menu, Inventory inv, Component title) { super(menu, inv, title); }

    private boolean scrolls() { return rows < menu.totalRows; }
    private int maxScroll() { return menu.totalRows - rows; }

    @Override protected void init() {
        int fit = (height - 8 - CrateMenu.height(0)) / 18;                     // rows that fit this window
        rows = Math.max(3, Math.min(menu.totalRows, fit));
        scroll = Math.min(scroll, maxScroll());
        imageWidth = CrateMenu.width(menu.cols) + (scrolls() ? 10 : 0);
        imageHeight = CrateMenu.height(rows);
        super.init();
        int whole = imageWidth + CrateMenu.TAB_W - 4;                          // centre the panel and its tab together
        leftPos = (width - whole) / 2 + CrateMenu.TAB_W - 4;
        topPos = Math.max(4, (height - imageHeight) / 2);
        titleLabelX = 8; titleLabelY = 6;
        inventoryLabelX = 8; inventoryLabelY = CrateMenu.labelY(rows) + 2;
        menu.layout(rows, scroll);
        search = new EditBox(font, leftPos + 9, topPos + 18, 70, 10, Component.translatable("gui.aof_industry.search"));
        search.setBordered(false);
        search.setMaxLength(40);
        search.setTextColor(0xFFFFFF);
        search.setValue(query);
        search.setResponder(s -> query = s.toLowerCase(Locale.ROOT).trim());
        addRenderableWidget(search);
    }

    // ---- buttons: Sort, mode, Take out along the top right; Put in beside the Inventory label ----
    private int btnX(int i) { return leftPos + CrateMenu.width(menu.cols) - 8 - 3 * 17 + 1 + i * 17; }
    private int btnY() { return topPos + 15; }
    private int putX() { return leftPos + CrateMenu.width(menu.cols) - 8 - BTN; }
    private int putY() { return topPos + CrateMenu.labelY(rows) - 2; }
    private static boolean in(double mx, double my, int x, int y) { return mx >= x && mx < x + BTN && my >= y && my < y + BTN; }
    private int hoveredButton(double mx, double my) {
        for (int i = 0; i < 3; i++) if (in(mx, my, btnX(i), btnY())) return i;
        return in(mx, my, putX(), putY()) ? 3 : -1;
    }

    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        super.render(g, mx, my, pt);
        int b = hoveredButton(mx, my);
        if (b >= 0) g.renderComponentTooltip(font, buttonTip(b), mx, my);
        else if (hoveredSlot != null && menu.isUnsureSlot(hoveredSlot) && !hoveredSlot.hasItem())
            g.renderComponentTooltip(font, List.of(Component.translatable("tooltip.aof_industry.crate.unsure_1"),
                    Component.translatable("tooltip.aof_industry.crate.unsure_2")), mx, my);
        else renderTooltip(g, mx, my);
    }

    private List<Component> buttonTip(int b) {
        String mode = "gui.aof_industry.sort." + menu.mode().name().toLowerCase(Locale.ROOT);
        return switch (b) {
            case 0 -> List.of(Component.translatable("gui.aof_industry.sort"), Component.translatable("gui.aof_industry.sort.by", Component.translatable(mode)).withStyle(s -> s.withColor(0xA0A0A0)));
            case 1 -> List.of(Component.translatable("gui.aof_industry.sort.by", Component.translatable(mode)), Component.translatable("gui.aof_industry.sort.change").withStyle(s -> s.withColor(0xA0A0A0)));
            case 2 -> List.of(Component.translatable("gui.aof_industry.take_out"), Component.translatable("gui.aof_industry.take_out.hint").withStyle(s -> s.withColor(0xA0A0A0)));
            default -> List.of(Component.translatable("gui.aof_industry.put_in"), Component.translatable("gui.aof_industry.put_in.hint").withStyle(s -> s.withColor(0xA0A0A0)));
        };
    }

    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos, w = imageWidth;
        // the Upgrades tab, joined to the panel's left edge
        int th = 16 + Math.max(1, menu.upgradeSlotCount()) * 18 + 7, tx = x - CrateMenu.TAB_W + 4, ty = y + 22;
        Gui.panel(g, tx, ty, CrateMenu.TAB_W, th);
        Gui.panel(g, x, y, w, imageHeight);
        g.fill(x, ty + 2, x + 3, ty + th - 3, Gui.PANEL);                                     // the join
        for (int i = 0; i < menu.upgradeSlotCount(); i++) {
            Slot s = menu.upgradeSlot(i);
            Gui.slot(g, x + s.x - 1, y + s.y - 1, 0);
            if (!s.hasItem()) {                                                         // a faded hint of what goes here
                g.renderFakeItem(new ItemStack(i % 2 == 0 ? Registry.SPEED_UPGRADE.get() : Registry.REACH_UPGRADE.get()), x + s.x, y + s.y);
                g.fill(x + s.x, y + s.y, x + s.x + 16, y + s.y + 16, 300, 0xB08B8B8B);
            }
        }
        // the search box (vanilla style), then the inbox
        g.fill(x + 8, y + 16, x + 8 + 72, y + 28, 0xFFA0A0A0);
        g.fill(x + 9, y + 17, x + 8 + 71, y + 27, 0xFF000000);
        int first = scroll * menu.cols;
        for (int i = first; i < Math.min(menu.tier.inbox(), first + rows * menu.cols); i++) {
            Slot s = menu.inboxSlot(i);
            Gui.slot(g, x + s.x - 1, y + s.y - 1, 0);
        }
        int mid = (CrateMenu.width(menu.cols) - 162) / 2, uy = y + CrateMenu.unsureY(rows);
        for (int c = 0; c < 9; c++) Gui.slot(g, x + mid + c * 18, uy, 0xFF849684);
        int iy = y + CrateMenu.labelY(rows) + 15;
        for (int k = 0; k < 27; k++) Gui.slot(g, x + mid + (k % 9) * 18, iy + (k / 9) * 18, 0);
        for (int c = 0; c < 9; c++) Gui.slot(g, x + mid + c * 18, iy + 58, 0);
        // buttons
        Gui.Icon[] top = {Gui.Icon.SORT, modeIcon(), Gui.Icon.TO_INV};
        for (int i = 0; i < 3; i++) Gui.button(g, btnX(i), btnY(), BTN, top[i], in(mx, my, btnX(i), btnY()));
        Gui.button(g, putX(), putY(), BTN, Gui.Icon.TO_CRATE, in(mx, my, putX(), putY()));
        if (scrolls()) scrollbar(g);
    }

    private Gui.Icon modeIcon() {
        return switch (menu.mode()) { case NAME -> Gui.Icon.BY_NAME; case MOD -> Gui.Icon.BY_MOD; case COUNT -> Gui.Icon.BY_COUNT; case TAGS -> Gui.Icon.BY_TAGS; };
    }

    private int barX() { return leftPos + CrateMenu.width(menu.cols) - 2; }
    private int barTop() { return topPos + CrateMenu.GRID_Y; }
    private int barH() { return rows * 18; }
    private void scrollbar(GuiGraphics g) {
        int bx = barX(), by = barTop(), h = barH();
        g.fill(bx, by, bx + 6, by + h, 0xFF373737);
        g.fill(bx + 1, by + 1, bx + 6, by + h, 0xFF8B8B8B);
        int kh = Math.max(10, h * rows / menu.totalRows), ky = by + (int) ((h - kh) * (scroll / (double) maxScroll()));
        g.fill(bx + 1, ky, bx + 5, ky + kh, 0xFFC6C6C6);
        g.fill(bx + 1, ky, bx + 4, ky + kh - 1, 0xFFFFFFFF);
        g.fill(bx + 2, ky + 1, bx + 4, ky + kh - 1, 0xFFC6C6C6);
    }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        super.renderLabels(g, mx, my);
        g.drawString(font, Component.translatable("gui.aof_industry.upgrades"), -CrateMenu.TAB_W + 4 + 7, 28, 0x404040, false);
        if (!query.isEmpty()) {                                         // dim what doesn't match the search
            g.pose().pushPose();
            g.pose().translate(0, 0, 300);
            int first = scroll * menu.cols;
            for (int i = first; i < Math.min(menu.tier.inbox(), first + rows * menu.cols); i++) {
                Slot s = menu.inboxSlot(i);
                if (!matches(s.getItem())) g.fill(s.x, s.y, s.x + 16, s.y + 16, 0xC08B8B8B);
            }
            g.pose().popPose();
        }
    }

    private boolean matches(ItemStack s) {
        if (s.isEmpty()) return false;
        var id = ForgeRegistries.ITEMS.getKey(s.getItem());
        if (query.startsWith("@")) {
            String mod = query.substring(1);
            if (id == null) return false;
            String name = net.minecraftforge.fml.ModList.get().getModContainerById(id.getNamespace())
                    .map(c -> c.getModInfo().getDisplayName()).orElse(id.getNamespace()).toLowerCase(Locale.ROOT);
            return id.getNamespace().contains(mod) || name.contains(mod);
        }
        return s.getHoverName().getString().toLowerCase(Locale.ROOT).contains(query) || (id != null && id.getPath().contains(query));
    }

    // ---- input ----
    private void press(int id) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0f));
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        int b = hoveredButton(mx, my);
        if (button == 0 && b >= 0) {
            boolean all = Screen.hasShiftDown();
            press(switch (b) { case 0 -> CrateMenu.SORT; case 1 -> CrateMenu.MODE; case 2 -> all ? CrateMenu.TAKE_ALL : CrateMenu.TAKE; default -> all ? CrateMenu.PUT_ALL : CrateMenu.PUT; });
            return true;
        }
        if (scrolls() && button == 0 && mx >= barX() && mx < barX() + 6 && my >= barTop() && my < barTop() + barH()) {
            setScroll((int) Math.round((my - barTop()) / barH() * maxScroll()));
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override public boolean mouseScrolled(double mx, double my, double delta) {
        if (scrolls()) { setScroll(scroll - (int) Math.signum(delta)); return true; }
        return super.mouseScrolled(mx, my, delta);
    }

    private void setScroll(int to) {
        int s = Math.max(0, Math.min(maxScroll(), to));
        if (s != scroll) { scroll = s; menu.layout(rows, scroll); }
    }

    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (search.isFocused()) {
            if (key == 256) { search.setFocused(false); return true; }               // Escape leaves the box first
            if (search.keyPressed(key, scan, mods) || search.canConsumeInput()) return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override protected boolean hasClickedOutside(double mx, double my, int left, int top, int button) {
        int th = 16 + Math.max(1, menu.upgradeSlotCount()) * 18 + 7;
        if (mx >= left - CrateMenu.TAB_W + 4 && mx < left && my >= top + 22 && my < top + 22 + th) return false;
        return super.hasClickedOutside(mx, my, left, top, button);
    }

    @Override public void removed() { super.removed(); menu.layout(menu.totalRows, 0); }
}
