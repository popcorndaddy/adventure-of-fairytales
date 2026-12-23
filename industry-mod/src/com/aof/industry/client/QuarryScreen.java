package com.aof.industry.client;

import com.aof.industry.quarry.QuarryControllerBlockEntity;
import com.aof.industry.quarry.QuarryMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * The Quarry Controller's screen (mock-up approved 23 Dec, tools/industry_art/quarry/screen.py). Main page: Width, Length and Depth
 * with up and down arrows (sneak-click for 8 at a time), Bedrock, the pickaxe and four upgrade slots, Filter, Show area, Start or
 * Stop, and a status line. Filter page: tick common blocks to throw away, and nine slots for anything else. Vanilla's grey panel.
 */
public class QuarryScreen extends AbstractContainerScreen<QuarryMenu> {
    private record Button(Rect2i r, int id, String label) {}
    private final List<Button> buttons = new ArrayList<>();
    private static final String[] COMMON_ICONS = {"stone", "cobbled_deepslate", "dirt", "gravel", "andesite", "tuff", "netherrack", "sand"};
    private static final String[] COMMON_NAMES = {"stone", "deepslate", "dirt", "gravel", "andesite", "tuff", "netherrack", "sand"};

    public QuarryScreen(QuarryMenu m, Inventory inv, Component title) {
        super(m, inv, title); imageWidth = 176; imageHeight = 240; inventoryLabelY = 148;
    }

    private void layout() {
        buttons.clear();
        if (!menu.filterPage) {
            for (int n = 0; n < 3; n++) {
                int x = 8 + n * 42 + 26;
                buttons.add(new Button(new Rect2i(x, 26, 11, 9), n * 2 + 1, "+"));
                buttons.add(new Button(new Rect2i(x, 35, 11, 9), n * 2, "-"));
            }
            buttons.add(new Button(new Rect2i(132, 25, 36, 20), 6, "bedrock"));
            buttons.add(new Button(new Rect2i(120, 65, 48, 20), -1, "filter"));
            buttons.add(new Button(new Rect2i(8, 92, 78, 20), 7, "show"));
            buttons.add(new Button(new Rect2i(90, 92, 78, 20), 8, "start"));
        } else {
            buttons.add(new Button(new Rect2i(120, 4, 48, 14), -2, "back"));
            for (int k = 0; k < 8; k++) buttons.add(new Button(new Rect2i(8 + (k % 2) * 82, 22 + (k / 2) * 20, 80, 18), 20 + k, "tick"));
        }
    }

    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        layout();
        int x0 = leftPos, y0 = topPos;
        Gui.panel(g, x0, y0, imageWidth, imageHeight);
        for (Slot sl : slotsShown()) Gui.slot(g, x0 + sl.x - 1, y0 + sl.y - 1, 0);
    }
    private record Slot(int x, int y) {}
    private List<Slot> slotsShown() {
        List<Slot> out = new ArrayList<>();
        for (var s : menu.slots) if (s.isActive()) out.add(new Slot(s.x, s.y));
        return out;
    }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        int grey = 0x404040; boolean running = menu.flag(4);
        if (!menu.filterPage) {
            g.drawString(font, title, 8, 6, grey, false);
            String[] names = {"width", "length", "depth"};
            for (int n = 0; n < 3; n++) {
                int x = 8 + n * 42;
                g.drawString(font, Component.translatable("screen.aof_industry.quarry." + names[n]), x, 17, grey, false);
                g.fill(x, 26, x + 26, 44, 0xFF000000); g.fill(x + 1, 27, x + 25, 43, 0xFF141414);
                String v = n == 2 && menu.flag(1) ? "--" : String.valueOf(menu.value(n));
                g.drawString(font, v, x + 13 - font.width(v) / 2, 31, running ? 0x808080 : 0xFFFFFF, false);
            }
            g.drawString(font, Component.translatable("screen.aof_industry.quarry.pickaxe"), 8, 57, grey, false);
            g.drawString(font, Component.translatable("screen.aof_industry.quarry.upgrades"), 40, 57, grey, false);
            // the status line
            g.fill(7, 117, imageWidth - 7, 142, 0xFF373737); g.fill(8, 118, imageWidth - 7, 142, 0xFFAAAAAA);
            var st = QuarryControllerBlockEntity.Status.values()[Math.min(QuarryControllerBlockEntity.Status.values().length - 1, menu.value(5))];
            int col = switch (st) { case READY, DIGGING, DONE -> 0x2E7D32; case PILLARS, NO_PILLAR, NO_PICK, PICK_WORN, NO_POWER, FULL -> 0xB71C1C; };
            Component line1 = switch (st) {
                case DIGGING -> Component.translatable(st.key(), menu.value(6) + 1, menu.value(8));
                case READY -> Component.translatable(st.key(), menu.value(0), menu.value(1), menu.flag(1) ? Component.translatable("screen.aof_industry.quarry.to_bedrock") : Component.translatable("screen.aof_industry.quarry.deep", menu.value(2)));
                case PILLARS -> Component.translatable(st.key(), menu.value(7));
                default -> Component.translatable(st.key());
            };
            g.drawString(font, line1, 12, 121, col, false);
            Component line2 = menu.flag(2) && !running ? Component.translatable("screen.aof_industry.quarry.showing") : Component.translatable("screen.aof_industry.quarry.pillars", menu.value(7));
            g.drawString(font, line2, 12, 131, grey, false);
        } else {
            g.drawString(font, Component.translatable("screen.aof_industry.quarry.filter_title"), 8, 7, grey, false);
            for (int k = 0; k < 8; k++) {
                int x = 8 + (k % 2) * 82, y = 22 + (k / 2) * 20; boolean on = (menu.value(4) >> k & 1) == 1;
                g.fill(x, y + 4, x + 10, y + 14, 0xFF000000); g.fill(x + 1, y + 5, x + 9, y + 13, 0xFFE6E6E6);
                if (on) { g.fill(x + 2, y + 9, x + 4, y + 11, 0xFF2E7D32); g.fill(x + 4, y + 10, x + 5, y + 12, 0xFF2E7D32); g.fill(x + 5, y + 7, x + 6, y + 11, 0xFF2E7D32); g.fill(x + 6, y + 6, x + 8, y + 8, 0xFF2E7D32); }
                Gui.slot(g, x + 13, y, 0);
                var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft", COMMON_ICONS[k]));
                if (item != null) g.renderItem(new ItemStack(item), x + 14, y + 1);
                g.drawString(font, Component.translatable("screen.aof_industry.quarry.common." + COMMON_NAMES[k]), x + 34, y + 5, grey, false);
            }
            g.drawString(font, Component.translatable("screen.aof_industry.quarry.anything_else"), 8, 111, grey, false);
        }
        g.drawString(font, playerInventoryTitle, 8, inventoryLabelY, grey, false);
        for (Button b : buttons) drawButton(g, b, running);
    }
    private void drawButton(GuiGraphics g, Button b, boolean running) {
        if (b.label().equals("tick")) return;
        Rect2i r = b.r(); boolean on = switch (b.label()) { case "show" -> menu.flag(2); case "start" -> !running; case "bedrock" -> menu.flag(1); default -> false; };
        boolean off = running && (b.label().equals("+") || b.label().equals("-") || b.label().equals("bedrock"));
        int x = r.getX(), y = r.getY(), w = r.getWidth(), h = r.getHeight();
        g.fill(x, y, x + w, y + h, 0xFF000000);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, off ? 0xFF8C8C8C : on ? 0xFFAA96DC : 0xFFACACAC);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, on ? 0xFFE6DCFF : 0xFFDCDCDC);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, on ? 0xFF5A468C : 0xFF5F5F5F);
        Component label = switch (b.label()) {
            case "+" -> Component.literal("\u25B2"); case "-" -> Component.literal("\u25BC");
            case "start" -> Component.translatable(running ? "screen.aof_industry.quarry.stop" : "screen.aof_industry.quarry.start");
            default -> Component.translatable("screen.aof_industry.quarry." + b.label());
        };
        float sc = b.label().length() == 1 ? 0.6f : 1f;
        g.pose().pushPose(); g.pose().translate(x + w / 2f, y + h / 2f - 3.5f * sc, 0); g.pose().scale(sc, sc, 1);
        g.drawString(font, label, -font.width(label) / 2, 0, off ? 0x606060 : on ? 0x281446 : 0x404040, false);
        g.pose().popPose();
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        layout();
        for (Button b : buttons) {
            Rect2i r = b.r();
            if (!r.contains((int) mx - leftPos, (int) my - topPos)) continue;
            if (b.id() == -1) { menu.filterPage = true; return true; }
            if (b.id() == -2) { menu.filterPage = false; return true; }
            int id = b.id();
            if (id < 6 && hasShiftDown()) id += 10;
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
            minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1f));
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) { renderBackground(g); super.render(g, mx, my, pt); renderTooltip(g, mx, my); }
}
