package com.aof.industry.client;

import com.aof.industry.heat.BoilerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** The Ember Boiler: a fuel slot under its flame, and one line saying how many machines it's heating. */
public final class BoilerScreen extends MachineScreen<BoilerMenu> {
    public BoilerScreen(BoilerMenu m, Inventory inv, Component title) { super(m, inv, title); }

    @Override protected void renderMachine(GuiGraphics g, int mx, int my) {
        slotFrame(g, BoilerMenu.FUEL_X, BoilerMenu.FUEL_Y);
        flame(g, BoilerMenu.FUEL_X + 1, 36, menu.burn());
    }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        super.renderLabels(g, mx, my);
        Component c = menu.machines() == 0 ? Component.translatable("gui.aof_industry.boiler.none")
                : Component.translatable("gui.aof_industry.boiler.heating", menu.heating(), menu.machines());
        g.drawString(font, c, (imageWidth - font.width(c)) / 2, 22, 0x404040, false);
    }
}
