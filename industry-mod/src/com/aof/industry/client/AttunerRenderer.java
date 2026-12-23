package com.aof.industry.client;

import com.aof.industry.resonance.AttunerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/**
 * The one-block Attuner's moving parts (walkthrough, 23 Dec): the brass ring (block/resonance_attuner_ring) turns round the glass neck,
 * quickly while it attunes and slowly at rest; the crystal (block/resonance_attuner_crystal) floats over the collar, bobbing gently
 * and turning the other way, always lit.
 */
public class AttunerRenderer implements BlockEntityRenderer<AttunerBlockEntity> {
    public static final ResourceLocation RING = new ResourceLocation("aof_industry", "block/resonance_attuner_ring"),
            CRYSTAL = new ResourceLocation("aof_industry", "block/resonance_attuner_crystal");

    public AttunerRenderer(BlockEntityRendererProvider.Context c) {}

    @Override public void render(AttunerBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        if (be.getLevel() == null) return;
        float a = be.prevAngle + (be.angle - be.prevAngle) * pt, t = be.age + pt;
        ps.pushPose();
        ps.translate(0.5, 0, 0.5); ps.mulPose(Axis.YP.rotationDegrees(a)); ps.translate(-0.5, 0, -0.5);
        MachineRenderers.model(ps, buf, RING, be.getBlockState(), light, overlay);
        ps.popPose();
        ps.pushPose();
        ps.translate(0.5, Math.sin(t * 0.06) * 0.05, 0.5);                  // a slow bob of under a pixel each way
        ps.mulPose(Axis.YP.rotationDegrees(-a * 0.5f));
        ps.translate(-0.5, 0, -0.5);
        MachineRenderers.model(ps, buf, CRYSTAL, be.getBlockState(), LightTexture.FULL_BRIGHT, overlay);
        ps.popPose();
    }
}
