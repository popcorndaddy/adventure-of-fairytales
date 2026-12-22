package com.aof.industry.client;

import com.aof.industry.reclaim.ReclaimMotion;
import com.aof.industry.reclaim.ReclaimerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Draws the Reclaimer's hammer (lying on the anvil, or rolling, floating and swinging round its grip; {@link ReclaimMotion})
 * and the item lying on the front of the anvil, jumping at each blow. Model pixels, front at z = 0.
 */
public class ReclaimerRenderer implements BlockEntityRenderer<ReclaimerBlockEntity> {
    private static final ResourceLocation TEX = new ResourceLocation("aof_industry", "block/reclaimer");
    // regions of reclaimer.png in 0..16 units (tools/industry_art/reclaimer/art.py)
    private static final float[] SIDE = {13, 4, 14.5f, 6}, END = {14.5f, 4, 16, 5.5f}, BRASS = {14.5f, 5.5f, 16, 7.5f}, HANDLE = {9, 8, 13, 8.5f}, WRAP = {9, 8.5f, 10.5f, 9};

    public ReclaimerRenderer(BlockEntityRendererProvider.Context c) {}

    @Override public void render(ReclaimerBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        if (be.getLevel() == null) return;
        double t = be.since(pt);
        ps.pushPose();
        int turn = switch (be.front()) { case EAST -> 90; case SOUTH -> 180; case WEST -> 270; default -> 0; };
        ps.translate(.5, 0, .5); ps.mulPose(Axis.YP.rotationDegrees(-turn)); ps.translate(-.5, 0, -.5);
        ps.scale(1 / 16f, 1 / 16f, 1 / 16f);

        if (!be.item().isEmpty() && (t < 0 || t < ReclaimMotion.BREAK)) {      // the item, lying on the anvil
            ps.pushPose();
            double tt = Math.max(0, t);
            ps.translate(ReclaimMotion.IX + ReclaimMotion.shake(tt), ReclaimMotion.TOP + ReclaimMotion.PX / 2 + ReclaimMotion.jump(tt), ReclaimMotion.IZ);
            ps.mulPose(Axis.YP.rotationDegrees(15)); ps.mulPose(Axis.XP.rotationDegrees(-90));
            float s = (float) (16 * ReclaimMotion.PX); ps.scale(s, s, s);
            Minecraft.getInstance().getItemRenderer().renderStatic(be.item(), ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, ps, buf, be.getLevel(), 0);
            ps.popPose();
        }

        ReclaimMotion.Pose p = ReclaimMotion.hammer(t);                          // the hammer
        TextureAtlasSprite sp = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(TEX);
        VertexConsumer vc = buf.getBuffer(RenderType.cutout());
        ps.pushPose();
        ps.translate(p.x(), p.y(), p.z());
        if (Math.abs(p.roll()) > 1e-6) { ps.mulPose(Axis.ZP.rotationDegrees((float) ReclaimMotion.tilt(p))); ps.mulPose(Axis.XP.rotationDegrees((float) p.roll())); } else ps.mulPose(Axis.ZP.rotationDegrees((float) p.swing()));
        float A = (float) ReclaimMotion.ARM, H = (float) ReclaimMotion.HEAD, W = (float) ReclaimMotion.W, hx = -A;
        box(ps, vc, sp, hx - W, -H, -W, hx + W, H, W, SIDE, END, light);
        box(ps, vc, sp, hx - W - .15f, -H - .01f, -W - .15f, hx + W + .15f, -H + .5f, W + .15f, BRASS, BRASS, light);
        box(ps, vc, sp, hx - W - .15f, H - .5f, -W - .15f, hx + W + .15f, H + .01f, W + .15f, BRASS, BRASS, light);
        box(ps, vc, sp, hx + W, -.5f, -.5f, -1.5f, .5f, .5f, HANDLE, HANDLE, light);
        box(ps, vc, sp, -1.5f, -.55f, -.55f, .5f, .55f, .55f, WRAP, WRAP, light);
        ps.popPose();
        ps.popPose();
    }

    /** A box with {@code side} on its four sides and {@code ends} on top and bottom. */
    private static void box(PoseStack ps, VertexConsumer vc, TextureAtlasSprite t, float x0, float y0, float z0, float x1, float y1, float z1, float[] side, float[] ends, int light) {
        Matrix4f m = ps.last().pose(); Matrix3f n = ps.last().normal();
        face(m, n, vc, t, ends, new float[]{x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0}, 0, 1, 0, light, 1f);
        face(m, n, vc, t, ends, new float[]{x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1}, 0, -1, 0, light, .5f);
        face(m, n, vc, t, side, new float[]{x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0}, 0, 0, -1, light, .8f);
        face(m, n, vc, t, side, new float[]{x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1}, 0, 0, 1, light, .8f);
        face(m, n, vc, t, side, new float[]{x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0}, 1, 0, 0, light, .6f);
        face(m, n, vc, t, side, new float[]{x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1}, -1, 0, 0, light, .6f);
    }
    private static void face(Matrix4f m, Matrix3f n, VertexConsumer vc, TextureAtlasSprite t, float[] uv, float[] c, float nx, float ny, float nz, int light, float shade) {
        float u0 = t.getU(uv[0]), v0 = t.getV(uv[1]), u1 = t.getU(uv[2]), v1 = t.getV(uv[3]);
        float[] us = {u0, u0, u1, u1}, vs = {v0, v1, v1, v0};
        for (int i = 0; i < 4; i++)
            vc.vertex(m, c[i * 3], c[i * 3 + 1], c[i * 3 + 2]).color(shade, shade, shade, 1f).uv(us[i], vs[i]).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, nx, ny, nz).endVertex();
    }
}
