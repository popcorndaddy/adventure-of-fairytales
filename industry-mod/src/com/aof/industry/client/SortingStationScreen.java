package com.aof.industry.client;

import com.aof.industry.sorting.SortRules;
import com.aof.industry.sorting.SortingStationBlockEntity;
import com.aof.industry.sorting.SortingStationMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** The Sorting Station's screen: a six-row chest of what's waiting, and beside it a list of what can't go anywhere yet and why
 *  (owner, 21 Dec 15:41: "a simple hovering over it and bright red text saying that chest is full"). */
public class SortingStationScreen extends AbstractContainerScreen<SortingStationMenu> {
    private static final ResourceLocation CHEST = new ResourceLocation("textures/gui/container/generic_54.png");
    private static final int PANEL = 132, LINES = 7;

    public SortingStationScreen(SortingStationMenu m, Inventory inv, Component title) {
        super(m, inv, title);
        imageHeight = 114 + 6 * 18; inventoryLabelY = imageHeight - 94;
    }
    @Override protected void init() { super.init(); leftPos = (width - imageWidth - PANEL - 4) / 2; }

    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        g.blit(CHEST, leftPos, topPos, 0, 0, imageWidth, 6 * 18 + 17);
        g.blit(CHEST, leftPos, topPos + 6 * 18 + 17, 0, 126, imageWidth, 96);
        int x = leftPos + imageWidth + 4, y = topPos, h = 22 + LINES * 20;
        g.fill(x, y, x + PANEL, y + h, 0xFF000000); g.fill(x + 1, y + 1, x + PANEL - 1, y + h - 1, 0xFFC6C6C6);
        g.fill(x + 1, y + 1, x + PANEL - 2, y + 2, 0xFFFFFFFF); g.fill(x + 1, y + 1, x + 2, y + h - 2, 0xFFFFFFFF);
        g.fill(x + 2, y + h - 2, x + PANEL - 1, y + h - 1, 0xFF555555); g.fill(x + PANEL - 2, y + 2, x + PANEL - 1, y + h - 1, 0xFF555555);
    }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g); super.render(g, mx, my, pt); renderTooltip(g, mx, my);
        int x = leftPos + imageWidth + 4 + 7, y = topPos + 7;
        g.drawString(font, Component.translatable("screen.aof_industry.sorting_station.waiting"), x, y, 0x404040, false);
        var be = minecraft.level != null && minecraft.level.getBlockEntity(menu.pos) instanceof SortingStationBlockEntity s ? s : null;
        var list = be == null ? java.util.List.<SortingStationBlockEntity.Notice>of() : be.notices();
        y += 14;
        if (list.isEmpty()) { g.drawString(font, Component.translatable("screen.aof_industry.sorting_station.all_sorted"), x, y, 0x606060, false); return; }
        int shown = 0;
        for (SortingStationBlockEntity.Notice n : list) {
            if (shown++ == LINES) { g.drawString(font, Component.translatable("screen.aof_industry.sorting_station.more", list.size() - LINES), x, y, 0x606060, false); break; }
            g.renderItem(new ItemStack(n.item()), x, y);
            Component line, sub = null; int color;
            if (n.why() == SortRules.Why.FULL) {
                line = Component.translatable("screen.aof_industry.sorting_station.full"); color = 0xE01010;
                if (n.at() != null) sub = Component.translatable("screen.aof_industry.sorting_station.at", n.at().getX(), n.at().getY(), n.at().getZ());
            } else if (n.why() == SortRules.Why.NO_WAY) {
                line = Component.translatable("screen.aof_industry.sorting_station.no_way"); color = 0x404040;
            } else { line = Component.translatable("screen.aof_industry.sorting_station.no_home"); color = 0x404040;
                sub = Component.translatable("screen.aof_industry.sorting_station.no_home_hint"); }
            Gui.text(g, font, line, x + 18, y, PANEL - 30, color);
            if (sub != null) Gui.text(g, font, sub, x + 18, y + 9, PANEL - 30, n.why() == SortRules.Why.FULL ? 0xE01010 : 0x606060);
            if (mx >= x && mx < x + 16 && my >= y && my < y + 16) g.renderTooltip(font, new ItemStack(n.item()), mx, my);
            y += 20;
        }
    }
}
