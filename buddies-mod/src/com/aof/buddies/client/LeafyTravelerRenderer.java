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

        private static final String[] MOODS = {"sad", "nervous", "curious", "sleepy"};

        /**
         * His face shows his mood: after the animations have posed him, the matching face set is shown and the others
         * hidden. Happy keeps his usual face (it already reads as happy). Open-eyed mood faces blink on his own rhythm
         * (every 3.5 to 5.5 s, a 4-tick blink); the sleepy face's eyes are already closed.
         */
        @Override
        public void setCustomAnimations(LeafyTravelerEntity e, long id, software.bernie.geckolib.core.animation.AnimationState<LeafyTravelerEntity> st) {
            super.setCustomAnimations(e, id, st);
            String face = e.moodFace();
            boolean usual = face == null || face.isEmpty();
            for (String m : MOODS) {
                boolean on = m.equals(face);
                getBone(m + "_face").ifPresent(b -> b.setHidden(!on));
                getBone(m + "_eyes").ifPresent(b -> b.setHidden(!on));
            }
            if (face == null) return;                                   // hiding: the hide animations own his face
            getBone("friendly_face").ifPresent(b -> b.setHidden(!usual));
            getBone("friendly_eyes").ifPresent(b -> b.setHidden(!usual));
            if (!usual && !face.equals("sleepy")) {
                int period = 70 + Math.floorMod(e.getId() * 37, 41);   // his own blink rhythm
                double t = (e.tickCount + st.getPartialTick()) % period;
                float s = t < 1 ? (float) (1 - 0.9 * t) : t < 3 ? 0.1f : t < 4 ? (float) (0.1 + 0.9 * (t - 3)) : 1f;
                getBone(face + "_eyes").ifPresent(b -> b.setScaleY(s));
            }
        }
    }

}
