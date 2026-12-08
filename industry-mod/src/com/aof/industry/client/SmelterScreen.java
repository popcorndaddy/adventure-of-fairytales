package com.aof.industry.client;

import com.aof.industry.machine.SmelterMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.aof.industry.machine.SmelterMenu.*;

public final class SmelterScreen extends MachineScreen<SmelterMenu> {
    public SmelterScreen(SmelterMenu m, Inventory inv, Component title) { super(m, inv, title); }

    @Override protected void renderMachine(GuiGraphics g, int mx, int my) {
        if (!menu.columns()) {                                   // one lane: exactly a furnace
            slotFrame(g, A_IN_X, A_IN_Y);
            slotFrame(g, A_IN_X, A_FUEL_Y);
            bigFrame(g, A_OUT_X, A_OUT_Y);
            flame(g, A_IN_X + 1, 36, menu.burn());
            arrow(g, 80, 37, menu.progress(0));
            return;
        }
        slotFrame(g, B_FUEL_X, B_FUEL_Y);
        flame(g, B_FUEL_X + 1, 18, menu.burn());
        for (int l = 0; l < com.aof.industry.machine.HearthSmelterBlockEntity.MAX_LANES; l++) {
            if (!menu.laneShown(l)) continue;
            int x = B_X + l * B_STEP;
            slotFrame(g, x, B_IN_Y);
            slotFrame(g, x, B_OUT_Y);
            arrowDown(g, x + 2, 32, l < menu.lanes() ? menu.progress(l) : 0);   // 32-51: between the input frame and the output frame
        }
    }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        super.renderLabels(g, mx, my);
        if (menu.columns()) {                                    // on the Inventory label's line, right-aligned, clear of every slot
            Component c = Component.translatable("gui.aof_industry.lanes_short", menu.lanes());
            g.drawString(font, c, imageWidth - 8 - font.width(c), inventoryLabelY, 0x404040, false);
        }
    }
}
