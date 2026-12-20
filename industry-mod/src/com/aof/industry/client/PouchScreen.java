package com.aof.industry.client;

import com.aof.industry.pouch.PouchMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** The Parts Pouch: Minecraft's own one-row chest screen, so it looks like the rest of the game. */
public class PouchScreen extends AbstractContainerScreen<PouchMenu> {
    private static final ResourceLocation CHEST = new ResourceLocation("textures/gui/container/generic_54.png");

    public PouchScreen(PouchMenu m, Inventory inv, Component title) {
        super(m, inv, title);
        imageHeight = 114 + 18;
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        super.render(g, mx, my, pt);
        renderTooltip(g, mx, my);
    }

    @Override
    protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = (width - imageWidth) / 2, y = (height - imageHeight) / 2;
        g.blit(CHEST, x, y, 0, 0, imageWidth, 18 + 17);
        g.blit(CHEST, x, y + 18 + 17, 0, 126, imageWidth, 96);
    }
}
