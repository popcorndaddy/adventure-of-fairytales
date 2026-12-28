package com.aof.buddies.rift.client;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** Client wiring for the Rift Blade: the starlight around it while held. */
public final class RiftClient {
    private RiftClient() {}
    public static void init(IEventBus mod) {
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> { if (e.phase == TickEvent.Phase.END) RiftBladeFx.tick(); });
    }
}
