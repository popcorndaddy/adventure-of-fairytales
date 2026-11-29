package com.aof.buddies.client;

import com.aof.buddies.BuddiesMod;
import com.aof.buddies.entity.BunnyCourierEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class BunnyCourierRenderer extends GeoEntityRenderer<BunnyCourierEntity> {
    public BunnyCourierRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new Model());
        withScale(0.75f);               // ~2 blocks as modelled -> about 1.5 blocks tall, ears included
        this.shadowRadius = 0.4f;
    }

    static class Model extends GeoModel<BunnyCourierEntity> {
        private static final ResourceLocation GEO = new ResourceLocation(BuddiesMod.MODID, "geo/bunny_courier.geo.json");
        private static final ResourceLocation ANIM = new ResourceLocation(BuddiesMod.MODID, "animations/bunny_courier.animation.json");
        private static final ResourceLocation TEX = new ResourceLocation(BuddiesMod.MODID, "textures/entity/bunny_courier.png");
        @Override public ResourceLocation getModelResource(BunnyCourierEntity e) { return GEO; }
        @Override public ResourceLocation getTextureResource(BunnyCourierEntity e) { return TEX; }
        @Override public ResourceLocation getAnimationResource(BunnyCourierEntity e) { return ANIM; }
    }

    @Mod.EventBusSubscriber(modid = BuddiesMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class Registration {
        @SubscribeEvent
        public static void register(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(BuddiesMod.BUNNY_COURIER.get(), BunnyCourierRenderer::new);
        }
    }
}
