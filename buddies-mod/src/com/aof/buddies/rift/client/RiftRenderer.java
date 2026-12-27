package com.aof.buddies.rift.client;

import com.aof.buddies.rift.RiftEntity;
import com.aof.buddies.rift.RiftMotion;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/**
 * Draws a rift from {@link RiftMotion}: the inside is the End portal's own starfield (so it looks right with or without
 * shaders), the torn edge a white-hot line inside a violet glow, both full-bright and seen from either side.
 */
public class RiftRenderer extends EntityRenderer<RiftEntity> {
    private static final int ROWS = 24;
    public RiftRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = 0; }
    @Override public ResourceLocation getTextureLocation(RiftEntity e) { return TextureAtlas.LOCATION_BLOCKS; }

    @Override public void render(RiftEntity e, float yaw, float partial, PoseStack ps, MultiBufferSource buf, int light) {
        float t = e.tickCount + partial;
        int c0 = e.closing();
        float c = c0 >= 0 ? t - c0 : -1;
        float[] o = RiftMotion.outline(t, c, ROWS);
        float glow = RiftMotion.glow(t, c);
        ps.pushPose();
        ps.mulPose(Axis.YP.rotationDegrees(-e.getYRot()));
        Matrix4f m = ps.last().pose();
        // the void
        VertexConsumer v = buf.getBuffer(RenderType.endPortal());
        for (int r = 0; r < ROWS - 1; r++) {
            float rx0 = o[r * 2], ry0 = o[r * 2 + 1], rx1 = o[(r + 1) * 2], ry1 = o[(r + 1) * 2 + 1];
            int l0 = 2 * ROWS - 1 - r, l1 = 2 * ROWS - 2 - r;
            float lx0 = o[l0 * 2], ly0 = o[l0 * 2 + 1], lx1 = o[l1 * 2], ly1 = o[l1 * 2 + 1];
            quad(v, m, rx0, ry0, rx1, ry1, lx1, ly1, lx0, ly0);
            quad(v, m, lx0, ly0, lx1, ly1, rx1, ry1, rx0, ry0);
        }
        // the glowing edge
        VertexConsumer g = buf.getBuffer(RenderType.lightning());
        float cy = RiftMotion.HEIGHT / 2;
        int n = ROWS * 2;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            float ax = o[i * 2], ay = o[i * 2 + 1], bx = o[j * 2], by = o[j * 2 + 1];
            float[] na = normal(o, i, n, cy), nb = normal(o, j, n, cy);
            band(g, m, ax, ay, bx, by, na, nb, -.02f, .035f, 255, 228, 255, .95f * Math.min(1, glow), .95f * Math.min(1, glow));   // the white-hot tear
            band(g, m, ax, ay, bx, by, na, nb, .035f, .2f * glow, 200, 90, 255, .7f * Math.min(1, glow), 0);                          // its violet glow
            band(g, m, ax, ay, bx, by, na, nb, -.12f, -.02f, 160, 60, 240, 0, .5f * Math.min(1, glow));                                // light spilling inward
        }
        ps.popPose();
        super.render(e, yaw, partial, ps, buf, light);
    }

    /** Outward normal of the outline at point i (pointing away from the middle). */
    private static float[] normal(float[] o, int i, int n, float cy) {
        int a = (i - 1 + n) % n, b = (i + 1) % n;
        float tx = o[b * 2] - o[a * 2], ty = o[b * 2 + 1] - o[a * 2 + 1];
        float nx = ty, ny = -tx, len = (float) Math.sqrt(nx * nx + ny * ny);
        if (len < 1e-5f) return new float[]{o[i * 2] >= 0 ? 1 : -1, 0};
        nx /= len; ny /= len;
        if (nx * o[i * 2] + ny * (o[i * 2 + 1] - cy) < 0) { nx = -nx; ny = -ny; }
        return new float[]{nx, ny};
    }
    private static void quad(VertexConsumer v, Matrix4f m, float x0, float y0, float x1, float y1, float x2, float y2, float x3, float y3) {
        v.vertex(m, x0, y0, 0).endVertex(); v.vertex(m, x1, y1, 0).endVertex(); v.vertex(m, x2, y2, 0).endVertex(); v.vertex(m, x3, y3, 0).endVertex();
    }
    /** A strip along one edge segment from offset {@code in} to {@code out}, its alpha fading from aIn to aOut; both faces. */
    private static void band(VertexConsumer g, Matrix4f m, float ax, float ay, float bx, float by, float[] na, float[] nb,
                             float in, float out, int r, int gr, int b, float aIn, float aOut) {
        float[][] p = {{ax + na[0] * in, ay + na[1] * in, aIn}, {bx + nb[0] * in, by + nb[1] * in, aIn},
                {bx + nb[0] * out, by + nb[1] * out, aOut}, {ax + na[0] * out, ay + na[1] * out, aOut}};
        for (int face = 0; face < 2; face++)
            for (int k = 0; k < 4; k++) {
                float[] q = p[face == 0 ? k : 3 - k];
                g.vertex(m, q[0], q[1], face == 0 ? .002f : -.002f).color(r, gr, b, (int) (255 * Math.max(0, Math.min(1, q[2])))).endVertex();
            }
    }
}
