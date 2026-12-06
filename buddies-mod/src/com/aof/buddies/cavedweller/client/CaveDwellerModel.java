package com.aof.buddies.cavedweller.client;

import com.aof.buddies.BuddiesMod;
import com.aof.buddies.cavedweller.CaveDwellerEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class CaveDwellerModel extends GeoModel<CaveDwellerEntity> {
    private static final ResourceLocation GEO = new ResourceLocation(BuddiesMod.MODID, "geo/cave_dweller.geo.json");
    private static final ResourceLocation ANIM = new ResourceLocation(BuddiesMod.MODID, "animations/cave_dweller.animation.json");
    private static final ResourceLocation TEX = new ResourceLocation(BuddiesMod.MODID, "textures/entity/cave_dweller.png");

    @Override public ResourceLocation getModelResource(CaveDwellerEntity e) { return GEO; }
    @Override public ResourceLocation getTextureResource(CaveDwellerEntity e) { return TEX; }
    @Override public ResourceLocation getAnimationResource(CaveDwellerEntity e) { return ANIM; }
}
