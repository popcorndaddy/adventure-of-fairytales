package com.aof.industry.client;

import com.aof.industry.machine.PressMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.aof.industry.machine.PressMenu.*;

public final class PressScreen extends MachineScreen<PressMenu> {
    public PressScreen(PressMenu m, Inventory inv, Component title) { super(m, inv, title); }

    @Override protected void renderMachine(GuiGraphics g, int mx, int my) {
        for (int i = 0; i < 3; i++) slotFrame(g, IN_X + i * 18, IN_Y);
        slotFrame(g, DIE_X, DIE_Y);
        slotFrame(g, FUEL_X, FUEL_Y);
        bigFrame(g, OUT_X, OUT_Y);
        flame(g, FUEL_X + 1, 22, menu.burn());
        arrow(g, 97, 35, menu.progress());
    }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        super.renderLabels(g, mx, my);
        g.drawString(font, Component.translatable("gui.aof_industry.die"), DIE_X - 19, DIE_Y + 4, 0x404040, false);
    }
}
