package com.aof.buddies.client;

import com.aof.buddies.BuddiesMod;
import com.aof.buddies.gateknight.client.GateKnightRenderer;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** Every renderer in the mod, registered in one place from the mod constructor (client only). */
public final class ClientSetup {
    private ClientSetup() {}

    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(BuddiesMod.BUNNY_COURIER.get(), BunnyCourierRenderer::new);
        e.registerEntityRenderer(com.aof.buddies.rift.Rifts.RIFT.get(), com.aof.buddies.rift.client.RiftRenderer::new);
        e.registerEntityRenderer(BuddiesMod.LEAFY_TRAVELER.get(), LeafyTravelerRenderer::new);
        e.registerEntityRenderer(BuddiesMod.GATE_KNIGHT.get(), GateKnightRenderer::new);
        e.registerEntityRenderer(BuddiesMod.ERRANT_KNIGHT.get(), com.aof.buddies.knights.client.KnightRenderer::new);
        e.registerEntityRenderer(BuddiesMod.SWORN_KNIGHT.get(), com.aof.buddies.knights.client.KnightRenderer::new);
        e.registerEntityRenderer(BuddiesMod.DESERTER.get(), com.aof.buddies.knights.client.KnightRenderer::new);
        e.registerEntityRenderer(BuddiesMod.SPAWN_MARKER.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        e.registerEntityRenderer(BuddiesMod.BUTTERFLY.get(), com.aof.buddies.butterfly.client.ButterflyRenderer::new);
        e.registerEntityRenderer(com.aof.buddies.cavedweller.CaveDwellers.CAVE_DWELLER.get(), com.aof.buddies.cavedweller.client.CaveDwellerRenderer::new);
        BuddiesMod.LOG.info("AOF: Buddies and Bosses renderers registered");
    }

    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
        e.registerLayerDefinition(com.aof.buddies.butterfly.client.ButterflyRenderer.LAYER, com.aof.buddies.butterfly.client.ButterflyModel::createLayer);
    }
}
