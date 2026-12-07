package com.aof.buddies.butterfly.client;

import com.aof.buddies.BuddiesMod;
import com.aof.buddies.butterfly.ButterflyEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

/** Butterflies glow faintly, so the garden still has them at night. */
public class ButterflyRenderer extends MobRenderer<ButterflyEntity, ButterflyModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(BuddiesMod.MODID, "butterfly"), "main");
    private static final ResourceLocation[] TEX = new ResourceLocation[ButterflyEntity.COLORS.length];
    static { for (int i = 0; i < TEX.length; i++) TEX[i] = new ResourceLocation(BuddiesMod.MODID, i == 0 ? "textures/entity/butterfly.png" : "textures/entity/butterfly_" + ButterflyEntity.COLORS[i] + ".png"); }
    public ButterflyRenderer(EntityRendererProvider.Context c) { super(c, new ButterflyModel(c.bakeLayer(LAYER)), .15f); }
    @Override public ResourceLocation getTextureLocation(ButterflyEntity e) { return TEX[e.variant()]; }
    @Override protected int getBlockLightLevel(ButterflyEntity e, BlockPos p) { return Math.max(11, super.getBlockLightLevel(e, p)); }
}
