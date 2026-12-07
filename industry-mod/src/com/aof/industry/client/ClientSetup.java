package com.aof.industry.client;

import com.aof.industry.Registry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Client-only wiring; never loaded on a dedicated server. */
public final class ClientSetup {
    private ClientSetup() {}

    public static void init(IEventBus modBus) {
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            MenuScreens.register(Registry.SMELTER_MENU.get(), SmelterScreen::new);
            MenuScreens.register(Registry.PRESS_MENU.get(), PressScreen::new);
            MenuScreens.register(Registry.SORTING_CRATE_MENU.get(), CrateScreen::new);
        }));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            e.registerBlockEntityRenderer(Registry.MECHANICAL_PRESS_BE.get(), MachineRenderers.Press::new);
            e.registerBlockEntityRenderer(Registry.HEARTH_SMELTER_BE.get(), MachineRenderers.Smelter::new);
        });
        modBus.addListener((ModelEvent.RegisterAdditional e) -> {
            e.register(MachineRenderers.PRESS_HEAD);
            e.register(MachineRenderers.PRESS_GEAR);
            e.register(MachineRenderers.SMELTER_GEAR);
        });
        MinecraftForge.EVENT_BUS.addListener(FrameRecorder::register);
        MinecraftForge.EVENT_BUS.addListener(FrameRecorder::onRenderTick);
    }
}
