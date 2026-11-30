package com.aof.buddies.client;

import com.aof.buddies.BuddiesMod;
import com.aof.buddies.leafy.LeafyTravelerEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class LeafyTravelerRenderer extends GeoEntityRenderer<LeafyTravelerEntity> {
    public LeafyTravelerRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new Model());
        this.shadowRadius = 0.4f;
    }

    static class Model extends GeoModel<LeafyTravelerEntity> {
        private static final ResourceLocation GEO = new ResourceLocation(BuddiesMod.MODID, "geo/leafy_traveler.geo.json");
        private static final ResourceLocation ANIM = new ResourceLocation(BuddiesMod.MODID, "animations/leafy_traveler.animation.json");
        private static final String[] TIER = {"", "_leather", "_copper", "_iron", "_gold", "_diamond", "_netherite"};
        private static final ResourceLocation[] TEX = new ResourceLocation[TIER.length];
        static { for (int i = 0; i < TIER.length; i++) TEX[i] = new ResourceLocation(BuddiesMod.MODID, "textures/entity/leafy_traveler" + TIER[i] + ".png"); }
        @Override public ResourceLocation getModelResource(LeafyTravelerEntity e) { return GEO; }
        /** The pack's buckle, rim and stitching take the colour of the backpack he's carrying. */
        @Override public ResourceLocation getTextureResource(LeafyTravelerEntity e) { return TEX[Math.min(e.getBackpackTier(), TEX.length - 1)]; }
        @Override public ResourceLocation getAnimationResource(LeafyTravelerEntity e) { return ANIM; }
    }

    @Mod.EventBusSubscriber(modid = BuddiesMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class Registration {
        @SubscribeEvent
        public static void register(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(BuddiesMod.LEAFY_TRAVELER.get(), LeafyTravelerRenderer::new);
        }
    }
}
