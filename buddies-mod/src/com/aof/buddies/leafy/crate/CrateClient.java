package com.aof.buddies.leafy.crate;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public final class CrateClient {
    private CrateClient() {}

    public static void setup(FMLClientSetupEvent e) { e.enqueueWork(() -> MenuScreens.register(Crates.MENU.get(), CrateScreen::new)); }

    /** The chest screen, with the bottom row tinted green and explained: it's where Leafy leaves what he wasn't sure of. */
    static final class CrateScreen extends ContainerScreen {
        CrateScreen(ChestMenu menu, Inventory inv, Component title) { super(menu, inv, title); }

        @Override
        protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
            super.renderBg(g, pt, mx, my);
            int y = topPos + 18 + 5 * 18;
            g.fill(leftPos + 7, y - 1, leftPos + 7 + 9 * 18, y + 17, 0x5531A84C);
        }

        @Override
        public void render(GuiGraphics g, int mx, int my, float pt) {
            super.render(g, mx, my, pt);
            if (hoveredSlot != null && hoveredSlot.index >= SortingCrateBlockEntity.INBOX && hoveredSlot.index < SortingCrateBlockEntity.SIZE && !hoveredSlot.hasItem())
                g.renderTooltip(font, java.util.List.of(Component.translatable("tooltip.aof_buddies.crate.unsure_1"),
                        Component.translatable("tooltip.aof_buddies.crate.unsure_2")), java.util.Optional.empty(), mx, my);
        }
    }
}
