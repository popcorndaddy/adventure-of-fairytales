package com.aof.industry.client;

import com.aof.industry.gear.ToolBeltItem;
import com.aof.industry.gear.ToolBeltMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Packing the Tool Belt: six places over your inventory, in Minecraft's own grey panel. */
public final class ToolBeltScreen extends AbstractContainerScreen<ToolBeltMenu> {
    public ToolBeltScreen(ToolBeltMenu m, Inventory inv, Component t) { super(m, inv, t); imageHeight = 132; inventoryLabelY = imageHeight - 94; }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) { renderBackground(g); super.render(g, mx, my, pt); renderTooltip(g, mx, my); }
    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) { Gui.panel(g, leftPos, topPos, imageWidth, imageHeight); for (var s : menu.slots) Gui.slot(g, leftPos + s.x - 1, topPos + s.y - 1, 0); }
}
