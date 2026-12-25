package com.aof.mysticalbees.client;

import com.aof.mysticalbees.still.NectarStillBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/**
 * The liquid in the Nectar Still's glass head: honey gold, turning the tonic's colour once an essence is in. The level
 * eases up and down as honey goes in and tonics come out; while it brews the surface rolls gently and the liquid glows.
 */
public class NectarStillRenderer implements BlockEntityRenderer<NectarStillBlockEntity> {
    static final ResourceLocation LIQUID = new ResourceLocation("minecraft", "block/water_still");
    /** The inside of the glass head, in pixels (the model's glass head is 4.75..11.25 wide, 11.75..15 high). */
    static final float X0 = 4.9f / 16, X1 = 11.1f / 16, Y0 = 11.8f / 16, Y1 = 14.85f / 16;

    public NectarStillRenderer(BlockEntityRendererProvider.Context c) {}

    @Override public void render(NectarStillBlockEntity be, float partial, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        float dt = Minecraft.getInstance().getDeltaFrameTime();
        be.shownLevel += (be.level() - be.shownLevel) * Math.min(1f, 0.08f * dt);
        if (be.shownLevel < 0.01f) return;
        boolean brewing = be.brewing() != null;
        float time = (be.getLevel() == null ? 0 : be.getLevel().getGameTime()) + partial;
        float roll = brewing ? (float) Math.sin(time * 0.35f) * 0.15f / 16 : 0f;
        float top = Y0 + (Y1 - Y0) * be.shownLevel;
        int c = be.liquidColour();
        float r = ((c >> 16) & 255) / 255f, g = ((c >> 8) & 255) / 255f, b = (c & 255) / 255f;
        int lit = brewing ? LightTexture.FULL_BRIGHT : light;
        TextureAtlasSprite s = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(LIQUID);
        VertexConsumer v = buf.getBuffer(RenderType.translucent());
        Matrix4f m = ps.last().pose();
        // the surface (tilting a little as it rolls), then the four sides seen through the glass
        quad(v, m, s, X0, top + roll, X0, X1, top - roll, X0, X1, top - roll, X1, X0, top + roll, X1, r, g, b, lit, 0, 1, 0);
        side(v, m, s, X0, X0, X1, X0, top, r, g, b, lit, 0, 0, -1);
        side(v, m, s, X1, X1, X0, X1, top, r, g, b, lit, 0, 0, 1);
        side(v, m, s, X0, X1, X0, X0, top, r, g, b, lit, -1, 0, 0);
        side(v, m, s, X1, X0, X1, X1, top, r, g, b, lit, 1, 0, 0);
    }

    private static void side(VertexConsumer v, Matrix4f m, TextureAtlasSprite s, float xa, float za, float xb, float zb, float top,
                             float r, float g, float b, int light, float nx, float ny, float nz) {
        quad(v, m, s, xa, Y0, za, xb, Y0, zb, xb, top, zb, xa, top, za, r, g, b, light, nx, ny, nz);
    }

    private static void quad(VertexConsumer v, Matrix4f m, TextureAtlasSprite s,
                             float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4,
                             float r, float g, float b, int light, float nx, float ny, float nz) {
        float u0 = s.getU(4), u1 = s.getU(12), w0 = s.getV(4), w1 = s.getV(12);
        vert(v, m, x1, y1, z1, r, g, b, u0, w0, light, nx, ny, nz);
        vert(v, m, x2, y2, z2, r, g, b, u1, w0, light, nx, ny, nz);
        vert(v, m, x3, y3, z3, r, g, b, u1, w1, light, nx, ny, nz);
        vert(v, m, x4, y4, z4, r, g, b, u0, w1, light, nx, ny, nz);
    }

    private static void vert(VertexConsumer v, Matrix4f m, float x, float y, float z, float r, float g, float b, float u, float w,
                             int light, float nx, float ny, float nz) {
        v.vertex(m, x, y, z).color(r, g, b, 0.85f).uv(u, w).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(nx, ny, nz).endVertex();
    }
}
