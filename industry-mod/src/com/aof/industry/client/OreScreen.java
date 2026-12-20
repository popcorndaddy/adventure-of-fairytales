package com.aof.industry.client;

import com.aof.industry.ore.OreMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.aof.industry.ore.OreMenu.*;

/** The Crusher and the Sifter. */
public final class OreScreen extends MachineScreen<OreMenu> {
    public OreScreen(OreMenu m, Inventory inv, Component title) { super(m, inv, title); }
    @Override protected void renderMachine(GuiGraphics g, int mx, int my) {
        slotFrame(g, IN_X, IN_Y); slotFrame(g, FUEL_X, FUEL_Y);
        for (int i = 0; i < menu.outs; i++) bigFrame(g, menu.outX(i), OUT_Y);
        flame(g, FUEL_X + 1, 36, menu.burn());
        arrow(g, 75, 38, menu.progress());
    }
}
