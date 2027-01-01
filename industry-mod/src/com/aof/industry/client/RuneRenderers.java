package com.aof.industry.client;

import com.aof.industry.rune.RunePedestalBlockEntity;
import com.aof.industry.rune.RuneRules;
import com.aof.industry.rune.RuneTableBlockEntity;
import com.aof.industry.rune.SigilItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * The Rune Table and its pedestals (Ch 11). The ritual's motion is worked out in {@link RuneRules}; this only draws it:
 * the glyph circle on its top lighting up, then lifting off the stone and turning, the ingredients spiralling in,
 * the sigil's glyph drawn in light, the flash, and the finished piece hovering. A pedestal floats its item, turning, in a faint glow.
 */
public final class RuneRenderers {
    private RuneRenderers() {}
    /** The glyph circle on the table's top, lit. */
    static final ResourceLocation CIRCLE = new ResourceLocation("aof_industry", "block/rune_table_top_lit");

    static TextureAtlasSprite sprite(ResourceLocation id) { return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(id); }

    /** A camera-facing or flat quad centred on the pose's origin, size s, the sprite's uv from v0 to v1 (to draw a glyph in). */
    static void quad(PoseStack ps, VertexConsumer vc, TextureAtlasSprite t, float s, float reveal, int alpha) {
        Matrix4f m = ps.last().pose(); Matrix3f n = ps.last().normal();
        float h = s / 2, top = -h + s * reveal, v1 = t.getV1(), v0 = v1 + (t.getV0() - v1) * reveal;   // drawn from the bottom up
        // owner, 25 Dec ("the sigils are backwards"): wound so it faces +z (out of the block's face) and reads the right way round
        // from there; it used to face into the block, mirrored
        float[][] c = {{-h, -h}, {h, -h}, {h, top}, {-h, top}};
        float[] us = {t.getU0(), t.getU1(), t.getU1(), t.getU0()}, vs = {v1, v1, v0, v0};
        for (int i = 0; i < 4; i++)
            vc.vertex(m, c[i][0], c[i][1], 0).color(255, 255, 255, alpha).uv(us[i], vs[i]).overlayCoords(OverlayTexture.NO_OVERLAY)
                    .uv2(LightTexture.FULL_BRIGHT).normal(n, 0, 0, 1).endVertex();
    }

    static void item(PoseStack ps, MultiBufferSource buf, ItemStack s, double x, double y, double z, double yaw, double scale, int light, BlockPos at) {
        if (s.isEmpty() || scale <= 0.01) return;
        ps.pushPose(); ps.translate(x, y, z); ps.mulPose(Axis.YP.rotationDegrees((float) yaw)); ps.scale((float) scale, (float) scale, (float) scale);
        Minecraft.getInstance().getItemRenderer().renderStatic(s, ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY, ps, buf, Minecraft.getInstance().level, (int) at.asLong());
        ps.popPose();
    }
    static void halo(PoseStack ps, MultiBufferSource buf, double x, double y, double z, float size, int alpha) { halo(ps, buf, x, y, z, size, alpha, Glow.VIOLET); }
    /** A soft glowing dot facing the camera, that adds light (Glow), tinted. */
    static void halo(PoseStack ps, MultiBufferSource buf, double x, double y, double z, float size, int alpha, int rgb) {
        if (alpha <= 2) return;
        ps.pushPose(); ps.translate(x, y, z); ps.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
        CoreRenderers.quad(ps, buf.getBuffer(Glow.ADD), sprite(Glow.SPRITE), size, rgb, Math.min(255, alpha));
        ps.popPose();
    }

    /** The table's glyph circle as light, flat at height y, turned, {@code px} pixels wide. */
    private static void circle(PoseStack ps, MultiBufferSource buf, double y, double turn, float px, int alpha) {
        ps.pushPose(); ps.translate(.5, y, .5); ps.mulPose(Axis.YP.rotationDegrees((float) turn));
        TextureAtlasSprite t = sprite(CIRCLE); var vc = buf.getBuffer(Looks.GLOW); Matrix4f m = ps.last().pose(); Matrix3f n = ps.last().normal();
        float h = px / 32f, u0 = t.getU(4), u1 = t.getU(12), v0 = t.getV(4), v1 = t.getV(12);
        float[][] c = {{-h, -h, u0, v0}, {-h, h, u0, v1}, {h, h, u1, v1}, {h, -h, u1, v0}};
        for (float[] q : c) vc.vertex(m, q[0], 0, q[1]).color(255, 255, 255, alpha).uv(q[2], q[3]).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(n, 0, 1, 0).endVertex();
        ps.popPose();
    }

    public static class Table implements BlockEntityRenderer<RuneTableBlockEntity> {
        public Table(BlockEntityRendererProvider.Context c) {}
        @Override public void render(RuneTableBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            var level = be.getLevel(); if (level == null) return;
            // owner, 24 Dec: like the Rune Core, the table shows where its pedestals go until all four stand
            for (BlockPos o : com.aof.industry.rune.RuneTableBlockEntity.PEDESTALS)
                MultiblockGhost.one(level, be.getBlockPos().offset(o), com.aof.industry.Registry.RUNE_PEDESTAL.get().defaultBlockState(), ps, be.getBlockPos(), buf);
            double now = level.getGameTime() + pt, t = be.busy() ? now - be.start() : RuneRules.END;
            int lit = 0; for (int i = 0; i < 8; i++) if (RuneRules.glyph(i, t) > 0.5) lit++;
            if (lit > 0) {                                                       // the circle lights on the stone, then lifts off it, turning
                float glow = lit / 8f;
                circle(ps, buf, RuneRules.TOP + 0.002, 0, 8, (int) (255 * glow));
                circle(ps, buf, RuneRules.TOP + 0.02 + RuneRules.ringLift(t) / 16, RuneRules.ringTurn(t), 9.5f, (int) (200 * glow));
            }

            double spin = now * 1.5;
            if (!be.busy()) {                                                   // at rest: the item lies on the plate; a result hovers
                if (!be.centre().isEmpty()) {
                    ps.pushPose(); ps.translate(0.5, RuneRules.TOP + 0.03, 0.5); ps.mulPose(Axis.XP.rotationDegrees(90)); ps.scale(.5f, .5f, .5f);
                    Minecraft.getInstance().getItemRenderer().renderStatic(be.centre(), ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, ps, buf, level, 0);
                    ps.popPose();
                }
                if (!be.result().isEmpty()) {
                    item(ps, buf, be.result(), .5, RuneRules.TOP + RuneRules.resultHeight(now), .5, spin, 0.9, LightTexture.FULL_BRIGHT, be.getBlockPos());
                    halo(ps, buf, .5, RuneRules.TOP + RuneRules.resultHeight(now) + .12, .5, .7f, 70);
                }
                return;
            }
            double my = RuneRules.MEET_Y;
            for (int i = 0; i < be.taken().size(); i++) {                       // the ingredients, spiralling in
                BlockPos o = be.from().get(i);
                if (o.equals(BlockPos.ZERO)) {
                    double[] c = RuneRules.centreItem(t);
                    item(ps, buf, be.taken().get(i), .5, RuneRules.TOP + c[0], .5, spin, 0.8 * c[1], light, be.getBlockPos());
                    continue;
                }
                double[] q = RuneRules.ingredient(t, o.getX(), RuneRules.PEDESTAL_Y - my, o.getZ());
                item(ps, buf, be.taken().get(i), .5 + q[0], my + q[1], .5 + q[2], spin + i * 40, 0.8 * q[3], light, be.getBlockPos());
                halo(ps, buf, .5 + q[0], my + q[1] + .1, .5 + q[2], (float) (.45 * q[3]), (int) (120 * q[3]));
            }
            float a = (float) RuneRules.glyphAlpha(t);                         // the glyph, drawn in light
            if (a > 0) {
                ItemStack making = be.making().isEmpty() ? be.result() : be.making();
                String mark = making.getItem() instanceof SigilItem s ? s.type().id() : "rune";
                ps.pushPose(); ps.translate(.5, my + .1, .5); ps.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
                ps.mulPose(Axis.YP.rotationDegrees(180));                       // the camera looks down +z: turn the glyph to face it
                quad(ps, buf.getBuffer(Looks.GLOW), sprite(new ResourceLocation("aof_industry", "block/sigil_mark_" + mark)), 1.1f,
                        (float) RuneRules.glyphDrawn(t), (int) (255 * a));
                ps.popPose();
            }
            halo(ps, buf, .5, my, .5, (float) RuneRules.flashSize(t), (int) (230 * RuneRules.flashAlpha(t)));
            if (!be.result().isEmpty()) {                                       // the finished piece pops in
                item(ps, buf, be.result(), .5, RuneRules.TOP + RuneRules.resultHeight(t), .5, spin, 0.9 * RuneRules.resultScale(t), LightTexture.FULL_BRIGHT, be.getBlockPos());
                halo(ps, buf, .5, RuneRules.TOP + RuneRules.resultHeight(t) + .12, .5, (float) (.7 * RuneRules.resultScale(t)), 90);
            }
        }
        @Override public boolean shouldRenderOffScreen(RuneTableBlockEntity be) { return true; }
    }

    public static class Pedestal implements BlockEntityRenderer<RunePedestalBlockEntity> {
        public Pedestal(BlockEntityRendererProvider.Context c) {}
        @Override public void render(RunePedestalBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            var level = be.getLevel(); if (level == null || be.item().isEmpty()) return;
            double now = level.getGameTime() + pt;
            double y = RuneRules.PEDESTAL_Y + 0.05 * Math.sin(now * 0.07 + be.getBlockPos().getX());
            item(ps, buf, be.item(), .5, y, .5, now * 1.5, 0.8, light, be.getBlockPos());
            halo(ps, buf, .5, y + .1, .5, .45f, 60);
        }
    }
}
