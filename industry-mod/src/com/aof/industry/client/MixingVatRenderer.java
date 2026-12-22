package com.aof.industry.client;

import com.aof.industry.vat.MixingVatBlock;
import com.aof.industry.vat.MixingVatBlockEntity;
import com.aof.industry.vat.VatMotion;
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
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;

/**
 * Draws what moves in the Mixing Vat: the brew's surface (its height shows how full it is; its colour is the potion's, the
 * liquid's own, or the dye's as dyeing goes on), a few ingredients floating in it, and the paddle ({@link VatMotion}).
 * The pot itself is the block model (tools/industry_art/vat/models.py). Model pixels; the pot sits {@code dy} down its block.
 */
public class MixingVatRenderer implements BlockEntityRenderer<MixingVatBlockEntity> {
    private static final ResourceLocation TEX = new ResourceLocation("aof_industry", "block/mixing_vat");
    private static final ResourceLocation WATER = new ResourceLocation("minecraft", "block/water_still");
    // regions of mixing_vat.png in 0..16 units (tools/industry_art/vat/art.py)
    private static final float[] STICK = {9, 1.5f, 15, 2}, BLADE = {9, 2, 10.5f, 4};
    private static final int WATER_TINT = 0x3F76E4;

    public MixingVatRenderer(BlockEntityRendererProvider.Context c) {}

    /** The brew's surface, lowest and highest, in pixels (models.py SURFACE). */
    static float[] surface(MixingVatBlock.Mount m) {
        return switch (m) { case STAND -> new float[]{8.25f, 9.8f}; case HANG -> new float[]{9.75f, 11.3f}; default -> new float[]{1.34f, 1.46f}; };
    }

    @Override public void render(MixingVatBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        if (be.getLevel() == null) return;
        MixingVatBlock.Mount mount = be.mount();
        float rim = (float) (16 + mount.dy());
        ps.pushPose();
        ps.scale(1 / 16f, 1 / 16f, 1 / 16f);
        float fill = be.fill(), y = 0;
        if (fill > 0) {
            float[] s = surface(mount); y = s[0] + (s[1] - s[0]) * fill;
            surface(be, ps, buf, y, pt, light);
            floating(be, ps, buf, y, pt, light);
        }
        paddle(be.paddle(pt), rim, ps, buf, light);
        ps.popPose();
    }

    private static void surface(MixingVatBlockEntity be, PoseStack ps, MultiBufferSource buf, float y, float pt, int light) {
        var atlas = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
        TextureAtlasSprite sp; int tint;
        FluidStack f = be.fluid(); int c = be.brewColour();
        if (c < 0 && !f.isEmpty()) {
            IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(f.getFluid());
            sp = atlas.apply(ext.getStillTexture(f)); tint = ext.getTintColor(f) & 0xFFFFFF;
        } else {
            sp = atlas.apply(WATER); tint = c < 0 ? WATER_TINT : c;
            if (be.dyeing()) tint = mix(WATER_TINT, c, be.progress(pt));       // the water takes the dye's colour as it works
        }
        float r = (tint >> 16 & 255) / 255f, g = (tint >> 8 & 255) / 255f, b = (tint & 255) / 255f;
        VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS));
        Matrix4f m = ps.last().pose(); Matrix3f n = ps.last().normal();
        float x0 = 3.2f, x1 = 12.8f, u0 = sp.getU(3.2), u1 = sp.getU(12.8), v0 = sp.getV(3.2), v1 = sp.getV(12.8);
        vc.vertex(m, x0, y, x0).color(r, g, b, .92f).uv(u0, v0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, 0, 1, 0).endVertex();
        vc.vertex(m, x0, y, x1).color(r, g, b, .92f).uv(u0, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, 0, 1, 0).endVertex();
        vc.vertex(m, x1, y, x1).color(r, g, b, .92f).uv(u1, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, 0, 1, 0).endVertex();
        vc.vertex(m, x1, y, x0).color(r, g, b, .92f).uv(u1, v0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, 0, 1, 0).endVertex();
    }
    static int mix(int a, int b, float k) {
        int r = (int) ((a >> 16 & 255) * (1 - k) + (b >> 16 & 255) * k), g = (int) ((a >> 8 & 255) * (1 - k) + (b >> 8 & 255) * k), bl = (int) ((a & 255) * (1 - k) + (b & 255) * k);
        return r << 16 | g << 8 | bl;
    }

    /** Up to four ingredients bobbing half-sunk in the brew; while it stirs they drift round with the paddle. */
    private static void floating(MixingVatBlockEntity be, PoseStack ps, MultiBufferSource buf, float y, float pt, int light) {
        List<ItemStack> items = be.floating();
        if (items.isEmpty()) return;
        double t = be.getLevel().getGameTime() + pt;
        VatMotion.Pose p = be.paddle(pt);
        double turn = Math.atan2(p.bz(), p.bx());
        for (int i = 0; i < items.size(); i++) {
            double a = (be.working() ? turn + Math.PI : 0.7) + i * (2 * Math.PI / items.size());
            double rr = 2.6 + 0.4 * Math.sin(i * 2.1);
            ps.pushPose();
            ps.translate(8 + rr * Math.cos(a), y + 0.15 + 0.25 * Math.sin(t * 0.08 + i * 1.7), 8 + rr * Math.sin(a));
            ps.mulPose(Axis.YP.rotationDegrees((float) (-Math.toDegrees(a) + i * 40)));
            ps.mulPose(Axis.XP.rotationDegrees(80));
            ps.scale(5, 5, 5);
            Minecraft.getInstance().getItemRenderer().renderStatic(items.get(i), ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY, ps, buf, be.getLevel(), i);
            ps.popPose();
        }
    }

    /** The paddle: a stick from the blade's centre to the top of the handle, the blade across it. */
    private static void paddle(VatMotion.Pose p, float rim, PoseStack ps, MultiBufferSource buf, int light) {
        Vector3f b = new Vector3f((float) (8 + p.bx()), (float) (rim + p.by()), (float) (8 + p.bz()));
        Vector3f t = new Vector3f((float) (8 + p.tx()), (float) (rim + p.ty()), (float) (8 + p.tz()));
        Vector3f d = new Vector3f(t).sub(b); float len = d.length(); d.div(len);
        float rl = (float) Math.hypot(p.bx(), p.bz());
        Vector3f u = rl < 1e-4 ? new Vector3f(1, 0, 0) : new Vector3f((float) (-p.bz() / rl), 0, (float) (p.bx() / rl));   // round the pot
        u.sub(new Vector3f(d).mul(u.dot(d))).normalize();
        Vector3f v = new Vector3f(u).cross(d);                                         // right-handed: a turn, not a mirror
        Quaternionf q = new Quaternionf().setFromNormalized(new Matrix3f(u.x, u.y, u.z, d.x, d.y, d.z, v.x, v.y, v.z));
        TextureAtlasSprite sp = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(TEX);
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS));
        ps.pushPose();
        ps.translate(b.x, b.y, b.z); ps.mulPose(q);
        box(ps, vc, sp, -.5f, 0, -.5f, .5f, len, .5f, STICK, true, light);
        box(ps, vc, sp, -1.5f, -1.75f, -.5f, 1.5f, 1.75f, .5f, BLADE, false, light);
        ps.popPose();
    }

    /** A box; {@code along}: the texture's length runs up the box (the stick). */
    private static void box(PoseStack ps, VertexConsumer vc, TextureAtlasSprite t, float x0, float y0, float z0, float x1, float y1, float z1, float[] uv, boolean along, int light) {
        Matrix4f m = ps.last().pose(); Matrix3f n = ps.last().normal();
        float[] end = along ? new float[]{uv[0], uv[1], uv[0] + .5f, uv[3]} : uv;
        face(m, n, vc, t, end, false, new float[]{x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0}, 0, 1, 0, light);
        face(m, n, vc, t, end, false, new float[]{x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1}, 0, -1, 0, light);
        face(m, n, vc, t, uv, along, new float[]{x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0}, 0, 0, -1, light);
        face(m, n, vc, t, uv, along, new float[]{x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1}, 0, 0, 1, light);
        face(m, n, vc, t, uv, along, new float[]{x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0}, 1, 0, 0, light);
        face(m, n, vc, t, uv, along, new float[]{x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1}, -1, 0, 0, light);
    }
    /** Corners go top-left, bottom-left, bottom-right, top-right; {@code turned} runs the texture's u down the face instead. */
    private static void face(Matrix4f m, Matrix3f n, VertexConsumer vc, TextureAtlasSprite t, float[] uv, boolean turned, float[] c, float nx, float ny, float nz, int light) {
        float u0 = t.getU(uv[0]), v0 = t.getV(uv[1]), u1 = t.getU(uv[2]), v1 = t.getV(uv[3]);
        float[] us = turned ? new float[]{u1, u0, u0, u1} : new float[]{u0, u0, u1, u1};
        float[] vs = turned ? new float[]{v0, v0, v1, v1} : new float[]{v0, v1, v1, v0};
        for (int i = 0; i < 4; i++)
            vc.vertex(m, c[i * 3], c[i * 3 + 1], c[i * 3 + 2]).color(1f, 1f, 1f, 1f).uv(us[i], vs[i]).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, nx, ny, nz).endVertex();
    }
}
