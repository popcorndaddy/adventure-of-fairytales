package com.aof.industry.client;

import com.aof.industry.resonance.AttunerPartBlock;
import com.aof.industry.resonance.AttunerPartBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/**
 * The Attuner's moving parts. On the Column: three brass rings (block/resonance_attuner_ring) at three heights, the middle one
 * turning against the other two, each a little behind the one below so they read as a ripple. On the Crown: the crystal
 * (block/resonance_attuner_crystal) floats, bobbing gently and turning, always lit.
 */
public class AttunerRenderer implements BlockEntityRenderer<AttunerPartBlockEntity> {
    public static final ResourceLocation RING = new ResourceLocation("aof_industry", "block/resonance_attuner_ring"),
            CRYSTAL = new ResourceLocation("aof_industry", "block/resonance_attuner_crystal");

    public AttunerRenderer(BlockEntityRendererProvider.Context c) {}

    @Override public void render(AttunerPartBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        if (be.getLevel() == null) return;
        float a = be.prevAngle + (be.angle - be.prevAngle) * pt;
        if (be.getBlockState().getBlock() instanceof AttunerPartBlock b && b.crown()) {
            float t = be.age + pt;
            ps.pushPose();
            ps.translate(0.5, Math.sin(t * 0.06) * 0.05, 0.5);              // a slow bob of under a pixel each way
            ps.mulPose(Axis.YP.rotationDegrees(a));
            ps.translate(-0.5, 0, -0.5);
            MachineRenderers.model(ps, buf, CRYSTAL, be.getBlockState(), LightTexture.FULL_BRIGHT, overlay);
            ps.popPose();
            return;
        }
        float[] dy = {-3.5f / 16, 0, 3.5f / 16}, dir = {1, -1, 1}, lag = {0, 20, 40};
        for (int i = 0; i < 3; i++) {
            ps.pushPose();
            ps.translate(0.5, dy[i], 0.5);
            ps.mulPose(Axis.YP.rotationDegrees(dir[i] * a + lag[i]));
            ps.translate(-0.5, 0, -0.5);
            MachineRenderers.model(ps, buf, RING, be.getBlockState(), light, overlay);
            ps.popPose();
        }
    }
}
