package com.aof.industry.client;

import com.aof.industry.anim.AssemblerMotion;
import com.aof.industry.anim.AssemblerMotion.Mode;
import com.aof.industry.anim.AssemblerMotion.Pose;
import com.aof.industry.assembler.AssemblerBlock;
import com.aof.industry.assembler.AssemblerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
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
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.List;

/**
 * The Assembler's moving parts, drawn the way the approved preview draws them (tools/industry_art/assembler/anim.py and
 * sequence.py, motion from {@link AssemblerMotion}): the rune plate brightening, the crystal bobbing and flaring in its two
 * turning rings, the ingredients spiralling in, the purple swirls taking the item from the plate to the dome, and the dome's
 * pile with its count. Everything is in the model's pixels (x 0..48 from the boiler end, y up, z 0 at the glass).
 */
public final class AssemblerRenderer implements BlockEntityRenderer<AssemblerBlockEntity> {
    private static final ResourceLocation ATLAS_TEX = new ResourceLocation("aof_industry", "block/assembler_medieval");
    private static final ResourceLocation SPARK_TEX = new ResourceLocation("aof_industry", "block/assembler_spark");
    private static final ResourceLocation GLOW_TEX = new ResourceLocation("aof_industry", "block/assembler_glow");
    // regions of assembler_medieval.png in 0..16 units (tools/industry_art/assembler_medieval/textures.py uv())
    private static final float[] AMETHYST = {8, 8, 11, 12}, BRASS = {11, 11, 16, 12}, IRON = {12, 0, 16, 2}, ALTAR = {0, 12, 8, 15};
    private final Font font;

    public AssemblerRenderer(BlockEntityRendererProvider.Context c) { font = c.getFont(); }

    @Override public boolean shouldRenderOffScreen(AssemblerBlockEntity be) { return true; }

    @Override public void render(AssemblerBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        Mode mode = be.mode();
        double t = be.prevTick + (be.tick() - be.prevTick) * pt;
        Pose p = AssemblerMotion.at(mode, t);
        double a = be.prevRing + (be.ring - be.prevRing) * pt;
        var atlas = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
        TextureAtlasSprite tex = atlas.apply(ATLAS_TEX), spark = atlas.apply(SPARK_TEX);
        flights(be, pt, ps, buf, atlas.apply(GLOW_TEX));

        ps.pushPose();
        int turn = switch (be.getBlockState().getValue(AssemblerBlock.FACING)) { case EAST -> 90; case SOUTH -> 180; case WEST -> 270; default -> 0; };
        ps.translate(.5, 0, .5); ps.mulPose(Axis.YP.rotationDegrees(-turn)); ps.translate(-.5, 0, -.5);
        ps.scale(1 / 16f, 1 / 16f, 1 / 16f); ps.translate(-16, 0, 0);
        VertexConsumer solid = buf.getBuffer(RenderType.cutout());
        int blockLight = LightTexture.block(light), sky = LightTexture.sky(light);

        // the rune plate, brightening with the craft
        box(ps, solid, 20.5f, 5.5f, 4.5f, 27.5f, 6f, 11.5f, tex, ALTAR, glow(blockLight, sky, .55 + .45 * p.glow()), true);
        // the crystal in its rings
        ps.pushPose(); ps.translate(24, 15 + p.bob(), 8);
        float fl = (float) p.flare();
        ps.pushPose(); ps.mulPose(Axis.YP.rotationDegrees((float) (a * .3)));
        box(ps, solid, -1.2f * fl, -1.8f * fl, -1.2f * fl, 1.2f * fl, 1.8f * fl, 1.2f * fl, tex, AMETHYST, glow(blockLight, sky, .6 + .4 * p.glow()), false);
        ps.popPose();
        if (p.flash() > 0) {
            ps.pushPose(); ps.mulPose(Axis.YP.rotationDegrees((float) a));
            box(ps, solid, -1.4f, -2f, -1.4f, 1.4f, 2f, 1.4f, tex, AMETHYST, LightTexture.FULL_BRIGHT, false);
            ps.popPose();
        }
        ring(ps, solid, Axis.XP.rotationDegrees(70), Axis.ZP.rotationDegrees((float) a), 4f, tex, BRASS, light);
        ring(ps, solid, Axis.ZP.rotationDegrees(70), Axis.XP.rotationDegrees((float) (-a * 1.3)), 3.2f, tex, IRON, light);
        ps.popPose();

        // the ingredients spiralling in
        double pl = p.pull();
        List<ItemStack> in = be.ingredients();
        if (pl > 0) for (int i = 0; i < in.size(); i++) {
            double ang = t * .1 + pl * 3 + i * Math.PI / 2, r = 5.5 * (1 - pl), y = 10 + 5 * pl + .5 * Math.sin(t * .2 + i);
            item(be, ps, buf, in.get(i), 24 + r * Math.cos(ang), y, 8 + r * .9 * Math.sin(ang), 1.6 * (1 - .7 * pl * pl * pl), Math.toDegrees(-ang) + 90, light);
        }
        // the finished item over the plate, then (if it's what was asked for) in the dome; parts for a chain stay inside
        ItemStack made = be.showing();
        boolean toDome = !made.isEmpty() && made.is(be.domeItem());
        if (p.here() > 0 && !made.isEmpty()) item(be, ps, buf, made, 24, 20.5 + p.bob(), 6.5, 2.4 * p.here(), p.hereSpin(), light);
        swirl(ps, buf, spark, 24, 20.5, 7, p.swirlHere(), p.windHere(), t * .35);
        int pile = be.domeCount();
        boolean combined = mode == Mode.FIRST || mode == Mode.REPEAT ? t >= AssemblerMotion.flash(mode) : false;
        if (toDome && combined) pile -= made.getCount();                    // already counted, not yet arrived
        ItemStack domeItem = new ItemStack(be.domeItem());
        if (pile > 0 && p.stack() > 0) for (int j = 0; j < Math.min(3, pile); j++)
            item(be, ps, buf, domeItem, 40 + (j - 1) * 1.1, 13 + j * .6, 8 - j * .4, 2.0 * p.stack(), 15 + j * 40, light);
        if (toDome && p.there() > 0) item(be, ps, buf, made, 40, pile > 0 ? 15.2 : 14, 8, 2.2 * p.there(), p.thereSpin(), light);
        swirl(ps, buf, spark, 40, 14.5, 8, p.swirlThere(), p.windThere(), -t * .35);
        int shown = pile + (toDome && p.there() > 0 ? made.getCount() : 0);
        if (shown > 1 && p.stack() > .5) count(ps, buf, shown, light);
        ps.popPose();
    }

    private static int glow(int block, int sky, double k) { return LightTexture.pack(Math.max(block, (int) Math.round(15 * k)), sky); }

    /** An item standing upright, {@code k} pixels from its middle to its edge, turned about y. */
    private static void item(AssemblerBlockEntity be, PoseStack ps, MultiBufferSource buf, ItemStack s, double x, double y, double z, double k, double spin, int light) {
        if (s.isEmpty() || k <= .01) return;
        ps.pushPose(); ps.translate(x, y, z); ps.mulPose(Axis.YP.rotationDegrees((float) spin));
        float sc = (float) (2 * k); ps.scale(sc, sc, sc);
        Minecraft.getInstance().getItemRenderer().renderStatic(s, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, ps, buf, be.getLevel(), 0);
        ps.popPose();
    }

    /** Items floating to and from the machines ({@link com.aof.industry.anim.TransitMotion}): the game's own item model (a block
     *  item as a 3D block), turning slowly through the air, in a faint violet glow facing the camera. */
    private static void flights(AssemblerBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, TextureAtlasSprite glow) {
        var level = be.getLevel(); if (level == null || be.flights().isEmpty()) return;
        var base = be.getBlockPos(); long now = level.getGameTime();
        var items = Minecraft.getInstance().getItemRenderer(); var cam = Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation();
        for (var f : be.flights()) {
            double t = now - f.start() + pt;
            var q = com.aof.industry.anim.TransitMotion.at(t, new double[]{f.from().x, f.from().y, f.from().z}, new double[]{f.to().x, f.to().y, f.to().z});
            if (t < 0 || q.gone()) continue;
            int light = net.minecraft.client.renderer.LevelRenderer.getLightColor(level, net.minecraft.core.BlockPos.containing(q.x(), q.y(), q.z()));
            ps.pushPose();
            ps.translate(q.x() - base.getX(), q.y() - base.getY(), q.z() - base.getZ());
            ps.pushPose();
            ps.mulPose(Axis.YP.rotationDegrees((float) q.yaw())); ps.mulPose(Axis.XP.rotationDegrees((float) q.pitch())); ps.mulPose(Axis.ZP.rotationDegrees((float) q.roll()));
            float k = (float) q.scale(); ps.scale(k, k, k);
            items.renderStatic(f.stack(), ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY, ps, buf, level, 0);
            ps.popPose();
            if (q.glow() > 0.02) {
                ps.mulPose(cam); float g = (float) (.42 * (.6 + .4 * q.glow()) * q.scale());
                quad(ps.last().pose(), ps.last().normal(), buf.getBuffer(RenderType.translucent()), -g, -g, g, g, glow.getU0(), glow.getV0(), glow.getU1(), glow.getV1(),
                        LightTexture.FULL_BRIGHT, (int) (255 * Math.min(1, q.glow())));
            }
            ps.popPose();
        }
    }

    /** Three spiral arms of seven sparks, facing the camera; {@code wind} 1 = wound tight. */
    private static void swirl(PoseStack ps, MultiBufferSource buf, TextureAtlasSprite spark, double cx, double cy, double cz, double strength, double wind, double phase) {
        if (strength <= 0) return;
        VertexConsumer vc = buf.getBuffer(RenderType.translucent());
        var cam = Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation();
        for (int arm = 0; arm < 3; arm++) for (int k = 0; k < 7; k++) {
            double f = k / 6.0, r = (1 - wind * .7) * (1.4 + 4.8 * f), ang = phase + arm * 2.094 + f * (2.6 + 2 * wind);
            float size = (float) ((.8 + .5 * (1 - f)) * strength);
            ps.pushPose();
            ps.translate(cx + r * Math.cos(ang), cy + (f - .5) * 3 * (1 - wind * .6), cz + r * .8 * Math.sin(ang));
            ps.mulPose(cam);
            quad(ps.last().pose(), ps.last().normal(), vc, -size, -size, size, size, spark.getU0(), spark.getV0(), spark.getU1(), spark.getV1(),
                    LightTexture.FULL_BRIGHT, (int) (255 * Math.min(1, strength * 1.2)));
            ps.popPose();
        }
    }

    /** The dome's count above its lid, facing the camera. */
    private void count(PoseStack ps, MultiBufferSource buf, int n, int light) {
        ps.pushPose(); ps.translate(40, 25.5, 8);
        ps.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
        ps.scale(-.25f, -.25f, .25f);
        String s = "\u00d7" + n;
        font.drawInBatch(s, -font.width(s) / 2f, 0, 0xF2E6FF, true, ps.last().pose(), buf, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        ps.popPose();
    }

    /** A ring of 18 short bars (as in the preview), turned by {@code tilt} then {@code spin}. */
    private static void ring(PoseStack ps, VertexConsumer vc, org.joml.Quaternionf tilt, org.joml.Quaternionf spin, float r, TextureAtlasSprite tex, float[] uv, int light) {
        float L = (float) (2 * Math.PI * r / 18 * 1.08), w = .35f, th = .5f;
        for (int k = 0; k < 18; k++) {
            ps.pushPose(); ps.mulPose(tilt); ps.mulPose(spin); ps.mulPose(Axis.YP.rotationDegrees(-20f * k));
            box(ps, vc, r - w, -th, -L / 2, r + w, th, L / 2, tex, uv, light, false);
            ps.popPose();
        }
    }

    /** A textured box with Minecraft's face shading; {@code topOnly} draws just its top (the plate). */
    private static void box(PoseStack ps, VertexConsumer vc, float x0, float y0, float z0, float x1, float y1, float z1, TextureAtlasSprite tex, float[] uv, int light, boolean topOnly) {
        Matrix4f m = ps.last().pose(); Matrix3f n = ps.last().normal();
        float u0 = tex.getU(uv[0]), v0 = tex.getV(uv[1]), u1 = tex.getU(uv[2]), v1 = tex.getV(uv[3]);
        face(m, n, vc, new float[]{x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0}, 0, 1, 0, u0, v0, u1, v1, light, 1f);
        if (topOnly) return;
        face(m, n, vc, new float[]{x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1}, 0, -1, 0, u0, v0, u1, v1, light, .5f);
        face(m, n, vc, new float[]{x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0}, 0, 0, -1, u0, v0, u1, v1, light, .8f);
        face(m, n, vc, new float[]{x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1}, 0, 0, 1, u0, v0, u1, v1, light, .8f);
        face(m, n, vc, new float[]{x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0}, 1, 0, 0, u0, v0, u1, v1, light, .6f);
        face(m, n, vc, new float[]{x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1}, -1, 0, 0, u0, v0, u1, v1, light, .6f);
    }
    private static void face(Matrix4f m, Matrix3f n, VertexConsumer vc, float[] c, float nx, float ny, float nz, float u0, float v0, float u1, float v1, int light, float shade) {
        float[] us = {u0, u0, u1, u1}, vs = {v0, v1, v1, v0};
        for (int i = 0; i < 4; i++)
            vc.vertex(m, c[i * 3], c[i * 3 + 1], c[i * 3 + 2]).color(shade, shade, shade, 1f).uv(us[i], vs[i]).overlayCoords(OverlayTexture.NO_OVERLAY)
                    .uv2(light).normal(n, nx, ny, nz).endVertex();
    }
    private static void quad(Matrix4f m, Matrix3f n, VertexConsumer vc, float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1, int light, int alpha) {
        float[][] c = {{x0, y1}, {x0, y0}, {x1, y0}, {x1, y1}}; float[] us = {u0, u0, u1, u1}, vs = {v0, v1, v1, v0};
        for (int i = 0; i < 4; i++)
            vc.vertex(m, c[i][0], c[i][1], 0).color(255, 255, 255, alpha).uv(us[i], vs[i]).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, 0, 0, 1).endVertex();
    }
}
