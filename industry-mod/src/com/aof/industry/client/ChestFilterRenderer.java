package com.aof.industry.client;

import com.aof.industry.filter.ChestFilter;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Two label plates beside the chest's latch (owner, 21 Dec 18:46), the same plate the filter shows on a pipe end. With more than
 * two items set they take turns, two at a time, every two seconds. Drawn in face pixels: x across the face, y up from the
 * block's bottom, z out of the face.
 */
public class ChestFilterRenderer extends EntityRenderer<ChestFilter> {
    private static final ResourceLocation TEX = new ResourceLocation("aof_industry", "block/item_filter");
    private static final float[][] PLATES = {{-6, -1.5f}, {1.5f, 6}};     // left and right of the latch, as you face the chest
    private static final float Y0 = 5.2f, Y1 = 9, OUT = 1.2f;

    public ChestFilterRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = 0; }
    @Override public ResourceLocation getTextureLocation(ChestFilter e) { return InventoryMenu.BLOCK_ATLAS; }

    @Override public void render(ChestFilter e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        ps.pushPose();
        int turn = switch (e.face()) { case WEST -> 90; case SOUTH -> 180; case EAST -> -90; default -> 0; };
        ps.mulPose(Axis.YP.rotationDegrees(turn));                    // now -z points out of the face
        ps.translate(0, -0.5, -0.02);                                 // to the face, at the block's bottom
        ps.scale(1 / 16f, 1 / 16f, 1 / 16f);
        TextureAtlasSprite t = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(TEX);
        VertexConsumer vc = buf.getBuffer(RenderType.cutout());
        var items = e.filter().items();
        int n = items.size(); long turnNo = (e.level().getGameTime() + (long) pt) / 40;
        for (int k = 0; k < 2; k++) {
            float x0 = PLATES[k][0], x1 = PLATES[k][1];
            plate(ps, vc, t, x0, x1, light);
            if (n == 0 || (n == 1 && k == 1)) continue;
            int shown = n <= 2 ? k : (int) ((k + 2 * turnNo) % n);
            ps.pushPose();
            ps.translate((x0 + x1) / 2, (Y0 + Y1) / 2, -OUT - 0.05f);
            ps.mulPose(Axis.YP.rotationDegrees(180));
            ps.scale(2.8f, 2.8f, 2.8f);
            Minecraft.getInstance().getItemRenderer().renderStatic(new ItemStack(items.get(shown)), ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, ps, buf, e.level(), 0);
            ps.popPose();
        }
        ps.popPose();
        super.render(e, yaw, pt, ps, buf, light);
    }
    /** The plate: the filter's tag picture on the front, its edge on the sides. */
    private static void plate(PoseStack ps, VertexConsumer vc, TextureAtlasSprite t, float x0, float x1, int light) {
        Matrix4f m = ps.last().pose(); Matrix3f n = ps.last().normal(); float z0 = -OUT, z1 = 0.3f;
        quad(m, n, vc, t, new float[]{x1, Y1, z0, x1, Y0, z0, x0, Y0, z0, x0, Y1, z0}, 0, 0, -1, 1, 1, 13, 6, light, 1f);
        quad(m, n, vc, t, new float[]{x0, Y1, z1, x1, Y1, z1, x1, Y1, z0, x0, Y1, z0}, 0, 1, 0, 11, 7, 14, 8, light, 1f);
        quad(m, n, vc, t, new float[]{x0, Y0, z0, x1, Y0, z0, x1, Y0, z1, x0, Y0, z1}, 0, -1, 0, 11, 7, 14, 8, light, .5f);
        quad(m, n, vc, t, new float[]{x1, Y1, z0, x1, Y1, z1, x1, Y0, z1, x1, Y0, z0}, 1, 0, 0, 11, 8, 12, 12, light, .6f);
        quad(m, n, vc, t, new float[]{x0, Y1, z1, x0, Y1, z0, x0, Y0, z0, x0, Y0, z1}, -1, 0, 0, 11, 8, 12, 12, light, .6f);
    }
    private static void quad(Matrix4f m, Matrix3f n, VertexConsumer vc, TextureAtlasSprite t, float[] c, float nx, float ny, float nz, float u0, float v0, float u1, float v1, int light, float shade) {
        float[] us = {t.getU(u0), t.getU(u0), t.getU(u1), t.getU(u1)}, vs = {t.getV(v0), t.getV(v1), t.getV(v1), t.getV(v0)};
        for (int i = 0; i < 4; i++)
            vc.vertex(m, c[i * 3], c[i * 3 + 1], c[i * 3 + 2]).color(shade, shade, shade, 1f).uv(us[i], vs[i]).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, nx, ny, nz).endVertex();
    }
}
