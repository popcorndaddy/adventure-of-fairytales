package com.aof.mysticalbees.client;

import com.aof.mysticalbees.shrine.ShrineScenes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Draws a ritual's set piece (ShrineScenes) at the Shrine Core: block-textured boxes and panels from the block atlas, so
 * fire, magma and sculk animate as they do in the world; rain and snow from vanilla's own environment textures; lightning
 * as layered ribbons that face the camera, a white core inside a coloured edge. Positions are in the core's own space,
 * which is the block entity renderer's. Called each frame with the partial tick, so the motion is smooth.
 */
final class ShrineSceneRenderer {
    private ShrineSceneRenderer() {}

    private static final ResourceLocation RAIN = new ResourceLocation("minecraft", "textures/environment/rain.png");
    private static final ResourceLocation SNOW = new ResourceLocation("minecraft", "textures/environment/snow.png");

    static void draw(String key, double t, PoseStack ps, MultiBufferSource buf, int light, Vec3 origin) {
        var list = ShrineScenes.scene(key, t);
        if (list.isEmpty()) return;
        VertexConsumer blocks = buf.getBuffer(RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS));
        for (ShrineScenes.Prim p : list) {
            if (p instanceof ShrineScenes.Cube c) cube(blocks, ps, c, light);
            else if (p instanceof ShrineScenes.Shape s) shape(blocks, ps, s, light);
            else if (p instanceof ShrineScenes.Quad q) quad(blocks, ps, q, light);
            else if (p instanceof ShrineScenes.Plane q) plane(q.tex().startsWith("env:") ? buf.getBuffer(RenderType.entityTranslucent(q.tex().equals("env:rain") ? RAIN : SNOW)) : blocks, ps, q, light, t);
        }
        VertexConsumer glow = buf.getBuffer(RenderType.lightning());
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().subtract(origin);
        for (ShrineScenes.Prim p : list) if (p instanceof ShrineScenes.Bolt b) bolt(glow, ps.last().pose(), b, cam);
    }

    static TextureAtlasSprite sprite(String ref) {
        return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(new ResourceLocation(ref));
    }

    /** A box: its bottom middle at (x, y, z), turned about its own upright axis. Each face shows as much of the texture as
     *  the face is big (up to a whole block), from the texture's top, as a carpet or a slab shows it. */
    private static void cube(VertexConsumer vc, PoseStack ps, ShrineScenes.Cube c, int light) {
        ps.pushPose();
        ps.translate(c.x(), c.y(), c.z());
        ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees((float) -c.yaw()));
        Matrix4f m = ps.last().pose(); Matrix3f n = ps.last().normal();
        float x0 = (float) (-c.sx() / 2), x1 = -x0, y0 = 0, y1 = (float) c.sy(), z0 = (float) (-c.sz() / 2), z1 = -z0;
        int li = c.glow() ? ShrineRenderers.FULL : light, a = (int) (c.alpha() * 255), tint = c.tint();
        float shade = c.glow() ? 1 : 0.8f, side = c.glow() ? 1 : 0.6f;
        TextureAtlasSprite f = sprite(c.front()), s = sprite(c.side()), top = sprite(c.top());
        float w = (float) c.sx(), h = (float) c.sy(), d = (float) c.sz();
        face(vc, m, n, f, w, h, li, a, tint, shade, 0, 0, -1, x1, y1, z0, x0, y1, z0, x0, y0, z0, x1, y0, z0);      // north (front)
        face(vc, m, n, s, w, h, li, a, tint, shade, 0, 0, 1, x0, y1, z1, x1, y1, z1, x1, y0, z1, x0, y0, z1);       // south
        face(vc, m, n, s, d, h, li, a, tint, side, 1, 0, 0, x1, y1, z1, x1, y1, z0, x1, y0, z0, x1, y0, z1);        // east
        face(vc, m, n, s, d, h, li, a, tint, side, -1, 0, 0, x0, y1, z0, x0, y1, z1, x0, y0, z1, x0, y0, z0);       // west
        face(vc, m, n, top, w, d, li, a, tint, 1, 0, 1, 0, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1);         // up
        face(vc, m, n, top, w, d, li, a, tint, c.glow() ? 1 : 0.5f, 0, -1, 0, x0, y0, z1, x1, y0, z1, x1, y0, z0, x0, y0, z0);   // down
        ps.popPose();
    }

    /** A box turned any way: its eight corners from its middle and half-sides, each face textured like a cube's. */
    private static void shape(VertexConsumer vc, PoseStack ps, ShrineScenes.Shape s, int light) {
        Matrix4f m = ps.last().pose(); Matrix3f n = ps.last().normal();
        double[] c = s.c(), x = s.ax(), y = s.ay(), z = s.az();
        float[][] k = new float[8][3];
        for (int i = 0; i < 8; i++) {
            int sx = (i & 1) == 0 ? -1 : 1, sy = (i & 2) == 0 ? -1 : 1, sz = (i & 4) == 0 ? -1 : 1;
            for (int d = 0; d < 3; d++) k[i][d] = (float) (c[d] + sx * x[d] + sy * y[d] + sz * z[d]);
        }
        float w = (float) (2 * len(x)), h = (float) (2 * len(y)), d = (float) (2 * len(z));
        int li = s.glow() ? ShrineRenderers.FULL : light, a = (int) (s.alpha() * 255);
        TextureAtlasSprite sd = sprite(s.side()), tp = sprite(s.top());
        float sh = s.glow() ? 1 : 0.8f;
        int[][] faces = {{6, 7, 5, 4}, {3, 2, 0, 1}, {7, 3, 1, 5}, {2, 6, 4, 0}, {6, 2, 3, 7}, {4, 5, 1, 0}};   // front, back, right, left, top, bottom
        float[] fw = {w, w, d, d, w, w}, fh = {h, h, h, h, d, d};
        for (int f = 0; f < 6; f++) {
            int[] q = faces[f];
            float[] p = new float[12];
            for (int j = 0; j < 4; j++) System.arraycopy(k[q[j]], 0, p, j * 3, 3);
            float[] nn = normalOf(p);
            face(vc, m, n, f >= 4 ? tp : sd, fw[f], fh[f], li, a, s.tint(), f == 5 ? sh * 0.6f : sh, nn[0], nn[1], nn[2], p);
        }
    }

    /** A flat four-cornered piece, its texture stretched over it once. */
    private static void quad(VertexConsumer vc, PoseStack ps, ShrineScenes.Quad q, int light) {
        Matrix4f m = ps.last().pose(); Matrix3f n = ps.last().normal();
        float[] p = new float[12];
        for (int i = 0; i < 12; i++) p[i] = (float) q.pts()[i];
        float[] nn = normalOf(p);
        face(vc, m, n, sprite(q.tex()), 1, 1, q.glow() ? ShrineRenderers.FULL : light, (int) (q.alpha() * 255), q.tint(), 1, nn[0], nn[1], nn[2], p);
    }

    private static double len(double[] v) { return Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]); }

    private static float[] normalOf(float[] p) {
        float ax = p[3] - p[0], ay = p[4] - p[1], az = p[5] - p[2], bx = p[9] - p[0], by = p[10] - p[1], bz = p[11] - p[2];
        float nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
        float l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        return l < 1e-6 ? new float[]{0, 1, 0} : new float[]{nx / l, ny / l, nz / l};
    }

    /** One face: corners top-left, top-right, bottom-right, bottom-left as seen from outside. */
    private static void face(VertexConsumer vc, Matrix4f m, Matrix3f n, TextureAtlasSprite sp, float w, float h, int light, int a, int tint,
                             float shade, float nx, float ny, float nz, float... p) {
        float u0 = sp.getU0(), v0 = sp.getV0();
        float u1 = sp.getU(Math.min(16, w * 16)), v1 = sp.getV(Math.min(16, h * 16));
        int r = (int) ((tint >> 16 & 255) * shade), g = (int) ((tint >> 8 & 255) * shade), b = (int) ((tint & 255) * shade);
        float[][] uv = {{u0, v0}, {u1, v0}, {u1, v1}, {u0, v1}};
        for (int k = 0; k < 4; k++)
            vc.vertex(m, p[k * 3], p[k * 3 + 1], p[k * 3 + 2]).color(r, g, b, a).uv(uv[k][0], uv[k][1]).overlayCoords(OverlayTexture.NO_OVERLAY)
                    .uv2(light).normal(n, nx, ny, nz).endVertex();
    }

    /** An upright panel, seen from both sides; rain and snow scroll down their own textures as vanilla's weather does. */
    private static void plane(VertexConsumer vc, PoseStack ps, ShrineScenes.Plane q, int light, double t) {
        Matrix4f m = ps.last().pose(); Matrix3f n = ps.last().normal();
        double a = Math.toRadians(q.yaw());
        float rx = (float) (Math.cos(a) * q.w() / 2), rz = (float) (Math.sin(a) * q.w() / 2);
        float x = (float) q.x(), y = (float) q.y(), z = (float) q.z(), h = (float) q.h();
        int li = q.glow() ? ShrineRenderers.FULL : light, al = (int) (q.alpha() * 255), tint = q.tint();
        int r = tint >> 16 & 255, g = tint >> 8 & 255, b = tint & 255;
        float u0, u1, v0, v1;
        if (q.tex().startsWith("env:")) {   // vanilla's weather sheets: a quarter of the width, scrolled down by time
            boolean rain = q.tex().equals("env:rain");
            float scroll = (float) ((t * (rain ? 0.12 : 0.02)) % 1.0);
            u0 = (float) ((Math.abs(x * 7 + z * 3) % 4) / 4); u1 = u0 + 0.25f;
            v0 = -scroll; v1 = v0 + h / 4f;
        } else {
            TextureAtlasSprite sp = sprite(q.tex());
            u0 = sp.getU0(); u1 = sp.getU1(); v0 = sp.getV0(); v1 = sp.getV1();
        }
        float[][] pts = {{x - rx, y + h, z - rz, u0, v0}, {x + rx, y + h, z + rz, u1, v0}, {x + rx, y, z + rz, u1, v1}, {x - rx, y, z - rz, u0, v1}};
        for (float[] p : pts)   // entityTranslucent draws both sides, so one face shows from either side
            vc.vertex(m, p[0], p[1], p[2]).color(r, g, b, al).uv(p[3], p[4]).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(li)
                    .normal(n, -rz, 0, rx).endVertex();
    }

    /** Lightning: each leg a ribbon turned to the camera, a wide faint coloured edge then a thin bright white core. */
    private static void bolt(VertexConsumer vc, Matrix4f m, ShrineScenes.Bolt b, Vec3 cam) {
        double[] p = b.pts();
        int col = b.colour();
        for (int layer = 0; layer < 2; layer++) {
            float w = (float) (layer == 0 ? b.width() * 1.6 : b.width() * 0.45);
            int r = layer == 0 ? col >> 16 & 255 : 255, g = layer == 0 ? col >> 8 & 255 : 255, bl = layer == 0 ? col & 255 : 255;
            int a = (int) (b.alpha() * (layer == 0 ? 120 : 255));
            for (int k = 0; k + 5 < p.length; k += 3) {
                Vector3f from = new Vector3f((float) p[k], (float) p[k + 1], (float) p[k + 2]);
                Vector3f to = new Vector3f((float) p[k + 3], (float) p[k + 4], (float) p[k + 5]);
                Vector3f dir = new Vector3f(to).sub(from), view = new Vector3f((float) cam.x, (float) cam.y, (float) cam.z).sub(from);
                Vector3f side = dir.cross(view, new Vector3f());
                if (side.lengthSquared() < 1e-8) continue;
                side.normalize().mul(w / 2);
                vc.vertex(m, from.x - side.x, from.y - side.y, from.z - side.z).color(r, g, bl, a).endVertex();
                vc.vertex(m, from.x + side.x, from.y + side.y, from.z + side.z).color(r, g, bl, a).endVertex();
                vc.vertex(m, to.x + side.x, to.y + side.y, to.z + side.z).color(r, g, bl, a).endVertex();
                vc.vertex(m, to.x - side.x, to.y - side.y, to.z - side.z).color(r, g, bl, a).endVertex();
            }
        }
    }
}
