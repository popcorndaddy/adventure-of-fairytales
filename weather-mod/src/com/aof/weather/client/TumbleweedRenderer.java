package com.aof.weather.client;

import com.aof.weather.TumbleweedEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** A ball of twigs: the tumbleweed texture on eight planes crossed through its centre, rolling the way it travels. */
public class TumbleweedRenderer extends EntityRenderer<TumbleweedEntity> {
    private static final ResourceLocation TEX = new ResourceLocation("aof_weather", "textures/entity/tumbleweed.png");
    /** Plane turns (yaw, pitch) in degrees: the three axes and five between them, so no side looks flat. */
    private static final float[][] PLANES = {{0, 0}, {90, 0}, {0, 90}, {45, 0}, {-45, 0}, {0, 45}, {90, 45}, {45, 60}};

    public TumbleweedRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = .3f; shadowStrength = .5f; }
    @Override public ResourceLocation getTextureLocation(TumbleweedEntity e) { return TEX; }

    @Override public void render(TumbleweedEntity e, float yaw, float partial, PoseStack ps, MultiBufferSource buf, int light) {
        ps.pushPose();
        ps.translate(0, .38, 0);
        var v = e.getDeltaMovement();
        float heading = (float) Math.atan2(v.z, v.x) * Mth.RAD_TO_DEG;
        ps.mulPose(Axis.YP.rotationDegrees(-heading));                      // face the way it rolls ...
        ps.mulPose(Axis.ZP.rotationDegrees(-Mth.lerp(partial, e.prevRoll, e.roll)));   // ... and turn over that way
        ps.mulPose(Axis.XP.rotationDegrees(e.getId() * 37 % 360));          // each one a little different
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(TEX));
        float s = .4f;
        for (float[] pl : PLANES) {
            ps.pushPose();
            ps.mulPose(Axis.YP.rotationDegrees(pl[0])); ps.mulPose(Axis.XP.rotationDegrees(pl[1]));
            Matrix4f m = ps.last().pose(); Matrix3f n = ps.last().normal();
            vert(vc, m, n, -s, -s, 0, 1, light); vert(vc, m, n, s, -s, 1, 1, light);
            vert(vc, m, n, s, s, 1, 0, light); vert(vc, m, n, -s, s, 0, 0, light);
            ps.popPose();
        }
        ps.popPose();
        super.render(e, yaw, partial, ps, buf, light);
    }
    private static void vert(VertexConsumer vc, Matrix4f m, Matrix3f n, float x, float y, float u, float v, int light) {
        vc.vertex(m, x, y, 0).color(255, 255, 255, 255).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, 0, 0, 1).endVertex();
    }
}
