package com.aof.industry.client;

import com.aof.industry.engine.EngineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** The Ember Engine: one fuel slot under its flame, with its name below. */
public final class EngineScreen extends MachineScreen<EngineMenu> {
    public EngineScreen(EngineMenu m, Inventory inv, Component title) { super(m, inv, title); }

    @Override protected void renderMachine(GuiGraphics g, int mx, int my) {
        slotFrame(g, EngineMenu.FUEL_X, EngineMenu.FUEL_Y);
        flame(g, EngineMenu.FUEL_X + 1, EngineMenu.FUEL_Y - 18, menu.burn());
    }
    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        super.renderLabels(g, mx, my);
        Component c = Component.translatable("gui.aof_industry.engine.fuel");
        g.drawString(font, c, (imageWidth - font.width(c)) / 2, EngineMenu.FUEL_Y + 21, 0x404040, false);
    }
    @Override protected void renderTooltip(GuiGraphics g, int mx, int my) {
        if (hoveredSlot == menu.slots.get(0) && !hoveredSlot.hasItem() && menu.getCarried().isEmpty()) g.renderTooltip(font, Component.translatable("gui.aof_industry.engine.any_fuel"), mx, my);
        else super.renderTooltip(g, mx, my);
    }
}
