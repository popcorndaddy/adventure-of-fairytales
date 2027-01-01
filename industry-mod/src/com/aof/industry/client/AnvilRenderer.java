package com.aof.industry.client;

import com.aof.industry.Registry;
import com.aof.industry.anim.AnvilMotion;
import com.aof.industry.anim.IngotShape;
import com.aof.industry.anvil.ArtificersAnvilBlock;
import com.aof.industry.anvil.ArtificersAnvilBlockEntity;
import com.aof.industry.anvil.MetalPlates;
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
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * The Artificer's Anvil's moving parts: the metal (a real ingot shape in the item's own colours, squashing and
 * spreading on each strike), the flash, and the hot coals' beat glow. Timings: anim/AnvilMotion (strike.py).
 */
public class AnvilRenderer implements BlockEntityRenderer<ArtificersAnvilBlockEntity> {
    public AnvilRenderer(BlockEntityRendererProvider.Context c) {}

    /** The coals' tops in the model (pixels), for their glow. */
    private static final float[][] COALS = {{4.5f, 5.25f, 2.7f, 1.0f}, {6.9f, 4.95f, 2.3f, 0.8f}, {10.9f, 5.35f, 2.7f, 1.0f}, {9.0f, 1.15f, 1.05f, 0.8f}};

    @Override
    public void render(ArtificersAnvilBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        if (be.getLevel() == null) return;
        double now = be.getLevel().getGameTime() + pt, dt = now - be.strikeTick;
        ps.pushPose();
        ps.translate(0.5, 0, 0.5);
        ps.mulPose(Axis.YP.rotationDegrees(-switch (be.getBlockState().getValue(ArtificersAnvilBlock.FACING)) {
            case EAST -> 90; case SOUTH -> 180; case WEST -> 270; default -> 0; }));
        ps.translate(-0.5, 0, -0.5);

        // the coals: always a soft glow, brighter on the beat and when a strike lands on it
        double g = AnvilMotion.glow(now);
        if (be.strikeBeat && dt >= 0 && dt < 6) g = Math.max(g, 1 - dt / 6);
        VertexConsumer glow = buf.getBuffer(RenderType.lightning());
        for (float[] c : COALS) halo(glow, ps.last().pose(), c[0], c[1], c[2], c[3] * 1.6f, (float) (0.10 + 0.32 * g));

        // the metal
        ItemStack metal = be.metal();
        boolean striking = dt >= 0 && dt < 8 && !be.strikeDone;
        if (!metal.isEmpty() && com.aof.industry.anvil.AnvilResults.isLump(be.getLevel(), metal)) {
            // not an ingot (Raw Emberstone): the item itself lies on the face and breaks down smaller with each strike
            double at = striking ? be.strikeFrom + (be.strikeTo - be.strikeFrom) * AnvilMotion.work(dt) : be.step();
            double squash = striking ? AnvilMotion.squash(dt) : 1, drop = striking ? AnvilMotion.drop(dt) : 0;
            float size = (float) (0.62 * (1 - 0.16 * at));
            ps.pushPose();
            ps.translate(0.5, (16.02 - drop) / 16.0, 0.5);
            ps.mulPose(Axis.XP.rotationDegrees(90));
            ps.scale(size * (float) (1 + (1 - squash) * 0.3), size * (float) (1 + (1 - squash) * 0.3), size * (float) squash);
            int lit = LightTexture.pack(Math.max(LightTexture.block(light), (int) Math.round(6 + 2 * at)), LightTexture.sky(light));
            net.minecraft.client.Minecraft.getInstance().getItemRenderer().renderStatic(metal, net.minecraft.world.item.ItemDisplayContext.FIXED,
                    lit, overlay, ps, buf, be.getLevel(), 0);
            ps.popPose();
        } else if (!metal.isEmpty()) {
            double[] shape; double squash = 1, drop = 0, at;
            if (striking) {
                double k = AnvilMotion.work(dt);
                shape = IngotShape.between(be.strikeFrom, be.strikeTo, k);
                squash = AnvilMotion.squash(dt); drop = AnvilMotion.drop(dt);
                at = be.strikeFrom + (be.strikeTo - be.strikeFrom) * k;
            } else { shape = IngotShape.STEPS[be.step()]; at = be.step(); }
            boolean plate = IngotShape.isPlate((int) Math.round(at));
            ItemStack look = plate ? MetalPlates.plateFor(metal) : metal;
            if (look.isEmpty()) look = metal;
            double heat = AnvilMotion.heat(at);
            int lit = LightTexture.pack(Math.max(LightTexture.block(light), (int) Math.round(15 * Math.min(1, heat * 1.2))), LightTexture.sky(light));
            VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(MetalLook.texture(look, heat)));
            double spread = 1 + (1 - squash) * 0.15;
            ingot(vc, ps, shape, squash, spread, 16 - drop, lit, overlay);
        }
        // the parts of a piece of gear, each lying where its recipe has it; they jump a little under the hammer
        if (!be.parts().isEmpty()) {
            var r = com.aof.industry.anvil.AnvilResults.gear(be.getLevel(), be.parts()); int[] at = r == null ? null : r.fit(be.parts());
            double drop = striking ? AnvilMotion.drop(dt) : 0;
            if (at != null) for (int i = 0; i < at.length; i++) {
                float x = 8 + (at[i] % r.width() - (r.width() - 1) / 2f) * 3.1f, z = 8 + (at[i] / r.width() - (r.height() - 1) / 2f) * 4.6f;
                ps.pushPose(); ps.translate(x / 16, (16.25 - drop + i * 0.04) / 16, z / 16); ps.mulPose(Axis.XP.rotationDegrees(90)); ps.mulPose(Axis.ZP.rotationDegrees(180)); ps.scale(.3f, .3f, .3f);
                Minecraft.getInstance().getItemRenderer().renderStatic(be.parts().get(i), net.minecraft.world.item.ItemDisplayContext.FIXED, light, overlay, ps, buf, be.getLevel(), i);
                ps.popPose();
            }
        }
        // the flash where the hammer landed
        if (dt >= 0 && dt < 3) {
            float f = (float) AnvilMotion.flash(dt, be.strikeBeat);
            if (f > 0) halo(glow, ps.last().pose(), 8, 17.6f, 8, be.strikeBeat ? 4.2f : 3.0f, 0.7f * f);
        }
        ps.popPose();
    }

    /** A frustum: base bw x bd, top tw x td, height h (pixels), centred on the anvil face at x 8, z 8, base at y. */
    private static void ingot(VertexConsumer vc, PoseStack ps, double[] s, double squash, double spread, double y0, int light, int overlay) {
        float bw = (float) (s[0] * spread / 2), bd = (float) (s[1] * spread / 2), tw = (float) (s[2] * spread / 2), td = (float) (s[3] * spread / 2);
        float h = (float) (s[4] * squash), y = (float) y0;
        Matrix4f m = ps.last().pose(); Matrix3f n = ps.last().normal();
        float[][] b = {{8 - bw, y, 8 - bd}, {8 + bw, y, 8 - bd}, {8 + bw, y, 8 + bd}, {8 - bw, y, 8 + bd}};
        float[][] t = {{8 - tw, y + h, 8 - td}, {8 + tw, y + h, 8 - td}, {8 + tw, y + h, 8 + td}, {8 - tw, y + h, 8 + td}};
        quad(vc, m, n, t[3], t[2], t[1], t[0], 0, MetalLook.TOP_V0, 1, MetalLook.TOP_V1, light, overlay);              // top
        quad(vc, m, n, t[0], t[1], b[1], b[0], 0, MetalLook.SLOPE_V0, 1, MetalLook.SLOPE_V1, light, overlay);          // north slope
        quad(vc, m, n, t[2], t[3], b[3], b[2], 0, MetalLook.SLOPE_V0, 1, MetalLook.SLOPE_V1, light, overlay);          // south slope
        quad(vc, m, n, t[1], t[2], b[2], b[1], 0, MetalLook.END_V0, 0.5f, MetalLook.END_V1, light, overlay);           // east end
        quad(vc, m, n, t[3], t[0], b[0], b[3], 0, MetalLook.END_V0, 0.5f, MetalLook.END_V1, light, overlay);           // west end
    }

    private static void quad(VertexConsumer vc, Matrix4f m, Matrix3f n, float[] a, float[] b, float[] c, float[] d,
                             float u0, float v0, float u1, float v1, int light, int overlay) {
        float ux = b[0] - a[0], uy = b[1] - a[1], uz = b[2] - a[2], wx = d[0] - a[0], wy = d[1] - a[1], wz = d[2] - a[2];
        float nx = uy * wz - uz * wy, ny = uz * wx - ux * wz, nz = ux * wy - uy * wx;
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz); if (len < 1e-6f) return;
        nx /= -len; ny /= -len; nz /= -len;
        vert(vc, m, n, a, u0, v0, light, overlay, nx, ny, nz);
        vert(vc, m, n, d, u0, v1, light, overlay, nx, ny, nz);
        vert(vc, m, n, c, u1, v1, light, overlay, nx, ny, nz);
        vert(vc, m, n, b, u1, v0, light, overlay, nx, ny, nz);
    }
    private static void vert(VertexConsumer vc, Matrix4f m, Matrix3f n, float[] p, float u, float v, int light, int overlay, float nx, float ny, float nz) {
        vc.vertex(m, p[0] / 16f, p[1] / 16f, p[2] / 16f).color(1f, 1f, 1f, 1f).uv(u, v).overlayCoords(overlay).uv2(light)
                .normal(n, nx, ny, nz).endVertex();
    }

    /** A soft warm glow: a few stacked, shrinking squares, flat over the point (additive, no texture). */
    private static void halo(VertexConsumer vc, Matrix4f m, float x, float y, float z, float r, float a) {
        for (int i = 0; i < 3; i++) {
            float k = r * (1 - i * 0.3f) / 16f, cx = x / 16f, cy = y / 16f + 0.001f * i, cz = z / 16f, al = a * (0.35f + 0.25f * i);
            vc.vertex(m, cx - k, cy, cz - k).color(1f, 0.55f, 0.2f, al).endVertex();
            vc.vertex(m, cx - k, cy, cz + k).color(1f, 0.55f, 0.2f, al).endVertex();
            vc.vertex(m, cx + k, cy, cz + k).color(1f, 0.55f, 0.2f, al).endVertex();
            vc.vertex(m, cx + k, cy, cz - k).color(1f, 0.55f, 0.2f, al).endVertex();
        }
    }

    // ---- what a strike sets off on this client ----
    public static void onStrike(ArtificersAnvilBlockEntity be) {
        var level = be.getLevel();
        if (level == null || !ClientConfig.ANVIL_SPARKS.get()) return;
        RandomSource r = level.getRandom();
        int count = be.strikeBeat ? 18 : 9;
        double x = be.getBlockPos().getX() + 0.5, y = be.getBlockPos().getY() + 1.12, z = be.getBlockPos().getZ() + 0.5;
        for (int i = 0; i < count; i++) {
            double a = r.nextDouble() * Math.PI * 2, hs = (0.015 + r.nextDouble() * 0.045) * (be.strikeBeat ? 1.3 : 1);
            double vy = (0.04 + r.nextDouble() * 0.06) * (be.strikeBeat ? 1.35 : 1);
            level.addParticle(Registry.ANVIL_SPARK.get(), x + (r.nextDouble() - 0.5) * 0.25, y, z + (r.nextDouble() - 0.5) * 0.2,
                    Math.cos(a) * hs, vy, Math.sin(a) * hs);
        }
    }

    public static void beatTick(ArtificersAnvilBlockEntity be) {
        if (!ClientConfig.ANVIL_BEAT_TICK.get() || be.getLevel() == null) return;
        var p = be.getBlockPos();
        if (Minecraft.getInstance().player == null || Minecraft.getInstance().player.distanceToSqr(p.getCenter()) > 8 * 8) return;
        be.getLevel().playLocalSound(p.getX() + 0.5, p.getY() + 0.4, p.getZ() + 0.3, Registry.ANVIL_BEAT.get(), SoundSource.BLOCKS, 0.5f, 1.0f, false);
    }

}
