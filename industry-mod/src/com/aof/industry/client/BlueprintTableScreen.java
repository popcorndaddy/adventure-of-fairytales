package com.aof.industry.client;

import com.aof.industry.Net;
import com.aof.industry.Registry;
import com.aof.industry.blueprint.BlueprintItem;
import com.aof.industry.blueprint.BlueprintRecipe;
import com.aof.industry.blueprint.BlueprintTableMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The Blueprint Table's screen, laid out like vanilla's stonecutter and cartography table: the slot on the left; beside it the
 * list of Blueprints you can write (with a Blank in the slot) or the materials the one in the slot needs, against what your
 * storage holds; Write or Copy, and a name box, underneath.
 */
public class BlueprintTableScreen extends AbstractContainerScreen<BlueprintTableMenu> {
    private static final int LX = 30, LY = 17, LW = 138, LH = 76, ROW = 10, ROWS = 7;
    private Button write, copy, name;
    private EditBox nameBox;
    private int scroll;
    private String picked;

    public BlueprintTableScreen(BlueprintTableMenu m, Inventory inv, Component title) {
        super(m, inv, title); imageWidth = 176; imageHeight = 204; inventoryLabelY = imageHeight - 94;
    }
    /** The server's latest materials list for an open table screen. */
    public static void view(int menu, BlueprintTableMenu.View v) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.containerMenu instanceof BlueprintTableMenu m && m.containerId == menu) m.view = v;
    }

    @Override protected void init() {
        super.init();
        write = addRenderableWidget(Button.builder(Component.translatable("screen.aof_industry.blueprint_table.write"), b -> {
            if (picked != null) Net.toServer(new Net.BlueprintAct(menu.containerId, BlueprintTableMenu.WRITE, picked));
        }).bounds(leftPos + 8, topPos + 97, 48, 16).build());
        copy = addRenderableWidget(Button.builder(Component.translatable("screen.aof_industry.blueprint_table.copy"),
                b -> Net.toServer(new Net.BlueprintAct(menu.containerId, BlueprintTableMenu.COPY, ""))).bounds(leftPos + 8, topPos + 97, 48, 16).build());
        nameBox = addRenderableWidget(new EditBox(font, leftPos + 60, topPos + 98, 74, 14, Component.translatable("screen.aof_industry.blueprint_table.name")));
        nameBox.setMaxLength(50);
        name = addRenderableWidget(Button.builder(Component.translatable("screen.aof_industry.blueprint_table.name"),
                b -> { Net.toServer(new Net.BlueprintAct(menu.containerId, BlueprintTableMenu.NAME, nameBox.getValue())); nameBox.setFocused(false); })
                .bounds(leftPos + 136, topPos + 97, 32, 16).build());
    }
    private boolean blank() { return menu.held().is(Registry.BLANK_BLUEPRINT.get()); }
    private boolean written() { return menu.held().is(Registry.BLUEPRINT.get()); }

    /** The ready-made Blueprints the table can write, by name. */
    private List<BlueprintRecipe> writable() {
        List<BlueprintRecipe> out = new ArrayList<>();
        if (minecraft == null || minecraft.level == null) return out;
        for (BlueprintRecipe r : minecraft.level.getRecipeManager().getAllRecipesFor(Registry.BLUEPRINT_TYPE.get())) if (!r.found()) out.add(r);
        out.sort(Comparator.comparing(r -> BlueprintItem.buildingName(r.getId()).getString()));
        return out;
    }

    @Override protected void containerTick() {
        super.containerTick();
        write.visible = blank(); write.active = picked != null;
        copy.visible = written();
        nameBox.visible = name.visible = written();
        if (!written()) nameBox.setValue("");
    }

    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        Gui.panel(g, leftPos, topPos, imageWidth, imageHeight);
        Gui.slot(g, leftPos + 7, topPos + 19, 0);
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) Gui.slot(g, leftPos + 7 + c * 18, topPos + 121 + r * 18, 0);
        for (int c = 0; c < 9; c++) Gui.slot(g, leftPos + 7 + c * 18, topPos + 179, 0);
        int x = leftPos + LX, y = topPos + LY;
        g.fill(x - 1, y - 1, x + LW + 1, y + LH + 1, 0xFF373737); g.fill(x, y, x + LW + 1, y + LH + 1, 0xFFFFFFFF); g.fill(x, y, x + LW, y + LH, 0xFF8B8B8B);
        if (blank()) writeList(g, x, y, mx, my);
        else if (written()) materials(g, x, y, mx, my);
        else g.drawWordWrap(font, Component.translatable("screen.aof_industry.blueprint_table.hint"), x + 4, y + 4, LW - 8, 0xFFE0E0E0);
    }
    private void writeList(GuiGraphics g, int x, int y, int mx, int my) {
        List<BlueprintRecipe> all = writable();
        scroll = Math.max(0, Math.min(scroll, Math.max(0, all.size() - ROWS)));
        for (int i = 0; i < ROWS && scroll + i < all.size(); i++) {
            BlueprintRecipe r = all.get(scroll + i); int ry = y + 3 + i * ROW;
            boolean on = r.getId().toString().equals(picked), over = mx >= x && mx < x + LW && my >= ry - 1 && my < ry + ROW - 1;
            if (on || over) g.fill(x + 1, ry - 1, x + LW - 1, ry + ROW - 1, on ? 0xFF5A6E9C : 0xFF9E9E9E);
            g.drawString(font, BlueprintItem.buildingName(r.getId()), x + 4, ry, on ? 0xFFFFFFFF : 0xFFF0F0F0, false);
        }
    }
    private void materials(GuiGraphics g, int x, int y, int mx, int my) {
        ItemStack held = menu.held();
        var b = BlueprintItem.plan(held, minecraft.level);
        if (b == null) { g.drawString(font, Component.translatable("item.aof_industry.blueprint.missing"), x + 4, y + 4, 0xFFFF8080, false); return; }
        g.drawString(font, font.plainSubstrByWidth(held.getHoverName().getString(), LW - 8), x + 4, y + 3, 0xFFFFFFFF, false);
        List<BlueprintTableMenu.Line> lines = menu.view.lines();
        int rows = 3, cols = 2, perPage = rows * cols;
        scroll = Math.max(0, Math.min(scroll, Math.max(0, (lines.size() + cols - 1) / cols - rows)));
        for (int i = 0; i < perPage; i++) {
            int at = scroll * cols + i; if (at >= lines.size()) break;
            var l = lines.get(at); int cx = x + 3 + (i % cols) * 68, cy = y + 13 + (i / cols) * 18;
            ItemStack icon = new ItemStack(l.item());
            g.renderItem(icon, cx, cy);
            boolean enough = l.have() >= l.need();
            g.drawString(font, l.need() + "", cx + 18, cy + 1, 0xFFFFFFFF, false);
            g.drawString(font, Component.translatable("screen.aof_industry.blueprint_table.have", shortCount(l.have())), cx + 18, cy + 9, enough ? 0xFF7FE07F : 0xFFFF8F8F, false);
            if (mx >= cx && mx < cx + 66 && my >= cy && my < cy + 17)
                g.renderTooltip(font, List.of(icon.getHoverName(), Component.translatable("screen.aof_industry.blueprint_table.need_have", l.need(), l.have())), java.util.Optional.empty(), mx, my);
        }
        if (lines.isEmpty()) return;
        g.drawString(font, Component.translatable(menu.view.core() ? "screen.aof_industry.blueprint_table.core" : "screen.aof_industry.blueprint_table.near"), x + 4, y + LH - 10, 0xFFDCDCDC, false);
    }

    private static String shortCount(long n) {
        return n < 10_000 ? Long.toString(n) : n < 1_000_000 ? n / 1000 + "k" : n / 1_000_000 + "M";
    }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        g.drawString(font, title, titleLabelX, titleLabelY, 0x404040, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);
    }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g); super.render(g, mx, my, pt); renderTooltip(g, mx, my);
    }
    @Override public boolean mouseClicked(double mx, double my, int button) {
        int x = leftPos + LX, y = topPos + LY;
        if (blank() && mx >= x && mx < x + LW && my >= y && my < y + LH) {
            int i = (int) ((my - y - 2) / ROW); List<BlueprintRecipe> all = writable();
            if (i >= 0 && i < ROWS && scroll + i < all.size()) {
                picked = all.get(scroll + i).getId().toString();
                minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1f));
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }
    @Override public boolean mouseScrolled(double mx, double my, double delta) {
        int x = leftPos + LX, y = topPos + LY;
        if (mx >= x && mx < x + LW && my >= y && my < y + LH) { scroll = Math.max(0, scroll - (int) Math.signum(delta)); return true; }
        return super.mouseScrolled(mx, my, delta);
    }
    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (nameBox.isFocused()) {
            if (key == 256) { nameBox.setFocused(false); return true; }
            if (key == 257 || key == 335) { name.onPress(); return true; }
            return nameBox.keyPressed(key, scan, mods) || true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
