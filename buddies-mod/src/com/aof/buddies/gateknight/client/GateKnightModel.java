package com.aof.buddies.gateknight.client;

import com.aof.buddies.BuddiesMod;
import com.aof.buddies.gateknight.entity.GateKnightEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class GateKnightModel extends GeoModel<GateKnightEntity> {
    private static final ResourceLocation GEO = new ResourceLocation(BuddiesMod.MODID, "geo/gate_knight.geo.json");
    private static final ResourceLocation ANIM = new ResourceLocation(BuddiesMod.MODID, "animations/gate_knight.animation.json");
    private static final ResourceLocation TEX = new ResourceLocation(BuddiesMod.MODID, "textures/entity/gate_knight.png");
    /** same albedo; its _glowmask burns brighter once he has roared */
    private static final ResourceLocation TEX_ENRAGED = new ResourceLocation(BuddiesMod.MODID, "textures/entity/gate_knight_enraged.png");

    @Override public ResourceLocation getModelResource(GateKnightEntity e) { return GEO; }
    @Override public ResourceLocation getTextureResource(GateKnightEntity e) { return e.enraged() ? TEX_ENRAGED : TEX; }
    @Override public ResourceLocation getAnimationResource(GateKnightEntity e) { return ANIM; }
}
