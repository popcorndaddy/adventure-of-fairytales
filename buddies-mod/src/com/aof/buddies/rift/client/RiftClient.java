package com.aof.buddies.rift.client;

import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** Client wiring for the Rift Blade: its two extra models and the starlight around it. */
public final class RiftClient {
    private RiftClient() {}
    public static void init(IEventBus mod) {
        mod.addListener((ModelEvent.RegisterAdditional e) -> { e.register(RiftBladeRenderer.FRAME); e.register(RiftBladeRenderer.VOID); e.register(RiftBladeRenderer.ICON); });
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> { if (e.phase == TickEvent.Phase.END) RiftBladeFx.tick(); });
    }
}
