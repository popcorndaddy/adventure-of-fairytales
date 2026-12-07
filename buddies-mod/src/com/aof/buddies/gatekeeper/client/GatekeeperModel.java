package com.aof.buddies.gatekeeper.client;

import com.aof.buddies.gatekeeper.Gatekeepers;
import com.aof.buddies.gatekeeper.entity.GatekeeperEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class GatekeeperModel extends GeoModel<GatekeeperEntity> {
    private static final ResourceLocation GEO = new ResourceLocation(Gatekeepers.MODID, "geo/gatekeeper.geo.json");
    private static final ResourceLocation ANIM = new ResourceLocation(Gatekeepers.MODID, "animations/gatekeeper.animation.json");
    private static final ResourceLocation TEX = new ResourceLocation(Gatekeepers.MODID, "textures/entity/gatekeeper.png");
    private static final ResourceLocation TEX_DORMANT = new ResourceLocation(Gatekeepers.MODID, "textures/entity/gatekeeper_dormant.png");

    @Override
    public ResourceLocation getModelResource(GatekeeperEntity entity) {
        return GEO;
    }

    /** While he sleeps, his eyes, core and fire are dark (the glowmask of the dormant texture omits them). */
    @Override
    public ResourceLocation getTextureResource(GatekeeperEntity entity) {
        return entity.eyesOpen() ? TEX : TEX_DORMANT;
    }

    @Override
    public ResourceLocation getAnimationResource(GatekeeperEntity entity) {
        return ANIM;
    }
}
