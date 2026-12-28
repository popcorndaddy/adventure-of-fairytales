package com.aof.buddies.rift.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** The starfield inside the rift: our own seamless nebula and stars (tools/rift_art/sky.py),
 *  scrolled at two speeds for depth and drawn full-bright. Replaces the End portal shader, which shader packs often
 *  draw see-through or as a missing texture (owner's test, 27 Dec). */
final class RiftSky {
    static final ResourceLocation SKY = new ResourceLocation("aof_buddies", "textures/entity/rift_sky.png");
    static final ResourceLocation STARS = new ResourceLocation("aof_buddies", "textures/entity/rift_stars.png");
    private static final int FULL = LightTexture.FULL_BRIGHT;

    /** A quad given by four points in a plane; (sx, sy) are each point's coordinates in that plane, used for the texture.
     *  Drawn on both faces, so the rift looks the same from behind (owner's test, 27 Dec: the back was see-through). */
    static void quad(MultiBufferSource buf, Matrix4f m, Matrix3f n, float[][] p, float[][] s, float t, float scale) {
        VertexConsumer sky = buf.getBuffer(RenderType.entitySolid(SKY));
        layer(sky, m, n, p, s, scale * .35f, t * .0015f, t * .0006f, false);
        layer(sky, m, n, p, s, scale * .35f, t * .0015f, t * .0006f, true);
        VertexConsumer stars = buf.getBuffer(RenderType.entityCutoutNoCull(STARS));
        layer(stars, m, n, p, s, scale * .5f, t * .004f, -t * .0012f, false);
    }

    private static void layer(VertexConsumer vc, Matrix4f m, Matrix3f n, float[][] p, float[][] s, float k, float du, float dv, boolean back) {
        for (int j = 0; j < 4; j++) {
            int i = back ? 3 - j : j;
            vc.vertex(m, p[i][0], p[i][1], p[i][2]).color(255, 255, 255, 255).uv(s[i][0] * k + du, s[i][1] * k + dv)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL).normal(n, 0, 0, back ? -1 : 1).endVertex();
        }
    }
    private RiftSky() {}
}
