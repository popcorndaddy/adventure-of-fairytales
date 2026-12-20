package com.aof.industry.client;

import com.aof.industry.crucible.CrucibleMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.aof.industry.crucible.CrucibleMenu.*;

public final class CrucibleScreen extends MachineScreen<CrucibleMenu> {
    public CrucibleScreen(CrucibleMenu m, Inventory inv, Component title) { super(m, inv, title); }

    @Override protected void renderMachine(GuiGraphics g, int mx, int my) {
        for (int i = 0; i < 3; i++) slotFrame(g, IN_X + i * 18, IN_Y);
        slotFrame(g, FUEL_X, FUEL_Y);
        bigFrame(g, OUT_X, OUT_Y);
        flame(g, FUEL_X + 1, 27, menu.burn());
        arrow(g, 97, 35, menu.progress());
    }
    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        super.renderLabels(g, mx, my);
        if (menu.ready()) g.drawString(font, Component.translatable("gui.aof_industry.crucible.ready"), 31, 50, 0xA04A10, false);
    }
}
