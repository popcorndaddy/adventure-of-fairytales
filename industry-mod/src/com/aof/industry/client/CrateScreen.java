package com.aof.industry.client;

import com.aof.industry.crate.SortingCrateBlockEntity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;

/** The chest screen, with the bottom row tinted green and explained: it's where a sorter leaves what it wasn't sure of. */
public final class CrateScreen extends ContainerScreen {
    public CrateScreen(ChestMenu menu, Inventory inv, Component title) { super(menu, inv, title); }

    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        super.renderBg(g, pt, mx, my);
        int y = topPos + 18 + 5 * 18;
        g.fill(leftPos + 7, y - 1, leftPos + 7 + 9 * 18, y + 17, 0x5531A84C);
    }

    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        if (hoveredSlot != null && hoveredSlot.index >= SortingCrateBlockEntity.INBOX && hoveredSlot.index < SortingCrateBlockEntity.SIZE && !hoveredSlot.hasItem())
            g.renderTooltip(font, java.util.List.of(Component.translatable("tooltip.aof_industry.crate.unsure_1"),
                    Component.translatable("tooltip.aof_industry.crate.unsure_2")), java.util.Optional.empty(), mx, my);
    }
}
