package com.aof.industry.client;

import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import com.aof.industry.Registry;
import com.aof.industry.sorting.SortMotion;
import com.aof.industry.sorting.SortingStationBlock;
import com.aof.industry.sorting.SortingStationBlockEntity;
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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Draws what moves on the Sorting Station (owner approved the preview, 21 Dec 17:10): the hovering top orb, items sinking through
 * the glass and out of a port ({@link SortMotion}), sparks round them, motes drifting up the column, and the rune light: each
 * glowing part gets the bright copy of its pixels laid over it, as strong as it is lit. Holding a backpack makes the backpack sign
 * in the glass glow; holding a pipe or a belt makes the ports glow (owner, 17:06 and 17:10). Model pixels, front at z = 0.
 */
public class SortingStationRenderer implements BlockEntityRenderer<SortingStationBlockEntity> {
    private static final ResourceLocation TEX = new ResourceLocation("aof_industry", "block/sorting_station"),
            GLOW = new ResourceLocation("aof_industry", "block/sorting_station_glow"), SPARK = new ResourceLocation("aof_industry", "block/assembler_spark");
    // regions of sorting_station.png in 0..16 units (tools/industry_art/sorting_station/station.py)
    private static final float[] RUNE_L = {13, 0, 14.5f, 5}, RUNE_R = {14.5f, 0, 16, 5}, PORT_L = {8, 6, 12, 10}, PORT_R = {12, 6, 16, 10},
            ORB_T = {8, 10, 10, 12}, ORB_L = {10, 10, 12, 12}, ORB_R = {12, 10, 14, 12}, RING = {8, 12, 13.5f, 12.5f}, PACK = {5, 8, 8, 11.5f};

    public SortingStationRenderer(BlockEntityRendererProvider.Context c) {}
    /** A point of the station's model (pixels, front at z = 0, before the station is turned to face its way) in block units. */
    private static Vec3 local(double x, double y, double z, int turn) {
        double lx = x / 16 - .5, lz = z / 16 - .5, a = Math.toRadians(-turn), c = Math.cos(a), sn = Math.sin(a);
        return new Vec3(lx * c + lz * sn + .5, y / 16, -lx * sn + lz * c + .5);
    }
    @Override public boolean shouldRenderOffScreen(SortingStationBlockEntity be) { return true; }

    @Override public void render(SortingStationBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        if (be.getLevel() == null) return;
        double now = be.getLevel().getGameTime() + pt;
        var atlas = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
        TextureAtlasSprite tex = atlas.apply(TEX), glow = atlas.apply(GLOW), spark = atlas.apply(SPARK);

        // how lit each part is: a slow idle breath, raised by whatever is passing through, and by what you're holding
        double idle = .25 + .12 * Math.sin(now / 12.0);
        double orb = idle, rings = idle, packSign = .2 + .1 * Math.sin(now / 9.0), lift = .6 * Math.sin(now * 2 * Math.PI / 50);
        double[] strip = {idle, idle}, sideOrb = {idle, idle}, port = {idle, idle};
        for (SortingStationBlockEntity.Flight f : be.flights()) {
            double t = now - f.start; int s = f.side < 0 ? 0 : 1;
            orb = Math.max(orb, idle + SortMotion.orb(t)); lift += SortMotion.lift(t);
            rings = Math.max(rings, idle + SortMotion.rings(t));
            strip[s] = Math.max(strip[s], idle + SortMotion.strip(t)); sideOrb[s] = Math.max(sideOrb[s], idle + SortMotion.sideOrb(t));
            if (f.face != SortMotion.FRONT) port[s] = Math.max(port[s], idle + SortMotion.portFlash(t));
            else strip[s] = Math.max(strip[s], idle + SortMotion.portFlash(t));
        }
        var me = Minecraft.getInstance().player;
        if (me != null) {
            ItemStack held = me.getMainHandItem();
            String ns = held.isEmpty() ? "" : BuiltInRegistries.ITEM.getKey(held.getItem()).getNamespace();
            if (ns.equals("sophisticatedbackpacks")) packSign = Math.max(packSign, 1.0 + .35 * Math.sin(now / 5.0));
            if (held.is(Registry.ITEM_PIPE.get().asItem()) || held.is(Registry.CONVEYOR.get().asItem())) {
                double h = .8 + .25 * Math.sin(now / 5.0);
                for (int s = 0; s < 2; s++) { port[s] = Math.max(port[s], h); strip[s] = Math.max(strip[s], h); }
            }
        }

        ps.pushPose();
        int turn = switch (be.getBlockState().getValue(SortingStationBlock.FACING)) { case EAST -> 90; case SOUTH -> 180; case WEST -> 270; default -> 0; };
        ps.translate(.5, 0, .5); ps.mulPose(Axis.YP.rotationDegrees(-turn)); ps.translate(-.5, 0, -.5);
        ps.scale(1 / 16f, 1 / 16f, 1 / 16f);
        int blockLight = LightTexture.block(light), sky = LightTexture.sky(light);

        // the top orb, hovering over its plate
        float oy = (float) (31 + lift);
        VertexConsumer solid = buf.getBuffer(RenderType.cutout());
        orb(ps, solid, 16, oy, 8, tex, ORB_T, LightTexture.pack(Math.max(blockLight, 10), sky), 0);

        // rune light
        VertexConsumer lit = buf.getBuffer(Looks.GLOW);
        int full = LightTexture.FULL_BRIGHT;
        orb(ps, lit, 16, oy, 8, glow, ORB_T, full, a(orb));
        orb(ps, lit, 5.5f, 18, 8, glow, ORB_L, full, a(sideOrb[0]));
        orb(ps, lit, 26.5f, 18, 8, glow, ORB_R, full, a(sideOrb[1]));
        north(ps, lit, 4, 4, 7, 14, 1.88f, glow, RUNE_L, full, a(strip[0]));
        north(ps, lit, 25, 4, 28, 14, 1.88f, glow, RUNE_R, full, a(strip[1]));
        north(ps, lit, 13, 11, 19, 18, 2.93f, glow, PACK, full, a(packSign));
        // owner, 26 Dec: a hung backpack sits on the glass over the sign while it empties
        if (!be.pack().isEmpty()) {
            ps.pushPose();
            ps.translate(16, 14.5, 1.2); ps.mulPose(Axis.YP.rotationDegrees(180)); ps.scale(11, 11, 11);
            Minecraft.getInstance().getItemRenderer().renderStatic(be.pack(), net.minecraft.world.item.ItemDisplayContext.FIXED,
                    LightTexture.pack(Math.max(blockLight, 6), sky), net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, ps, buf, be.getLevel(), 0);
            ps.popPose();
        }
        side(ps, lit, -0.02f, 4, 4, 12, 12, glow, PORT_L, full, a(port[0]), -1);
        side(ps, lit, 32.02f, 4, 4, 12, 12, glow, PORT_R, full, a(port[1]), 1);
        south(ps, lit, 1.5f, 4, 9.5f, 12, 14.13f, glow, PORT_L, full, a(port[0]));
        south(ps, lit, 22.5f, 4, 30.5f, 12, 14.13f, glow, PORT_R, full, a(port[1]));
        for (float y : new float[]{8, 20}) ring(ps, lit, y, glow, full, a(rings));

        // what's passing through, with sparks round it
        for (SortingStationBlockEntity.Flight f : be.flights()) {
            double t = now - f.start;
            SortMotion.Pose p = SortMotion.item(t, f.side, f.face);
            if (p.shown()) {
                ps.pushPose(); ps.translate(p.x(), p.y(), p.z()); ps.mulPose(Axis.YP.rotationDegrees((float) p.spin()));
                float sc = (float) (6.5 * p.scale()); ps.scale(sc, sc, sc);
                Minecraft.getInstance().getItemRenderer().renderStatic(f.stack, ItemDisplayContext.FIXED, full, OverlayTexture.NO_OVERLAY, ps, buf, be.getLevel(), 0);
                ps.popPose();
            }
            if (t >= 11.5 && t < 48 && p.shown())
                for (int i = 0; i < 3; i++) {
                    double ang = t * .41 + i * 2.094, r = 3.4 + .6 * Math.sin(t * .22 + i);
                    spark(ps, buf, spark, p.x() + r * Math.cos(ang), p.y() + .9 * Math.sin(ang * 1.5), p.z() + r * Math.sin(ang), 1.2 * Math.min(1, p.scale() + .2));
                }
            burst(ps, buf, spark, 16, 26.5, 7, SortMotion.seg(t, 9.5, 16), 5, .4);                                   // the bloom under the orb
            double bx = 16 + f.side * 4.5, by = 11;
            burst(ps, buf, spark, bx, by, 7, SortMotion.seg(t, 49, 58), 5, 1.0);                                      // folding into the light
        }
        for (int i = 0; i < 4; i++) {                                    // motes drifting up the column
            double k = ((now / 55.0) + i / 4.0) % 1;
            spark(ps, buf, spark, 12.5 + 7 * ((i * .37) % 1), 5 + 21 * k, 4 + 8 * ((i * .61) % 1), .75 * Math.sin(Math.PI * k));
        }
        ps.popPose();

        // owner, 24 Dec: the same violet trail and glow as items floating to the Rune Core, Assembler and Quarry (Flights)
        BlockPos o = be.getBlockPos();
        for (SortingStationBlockEntity.Flight f : be.flights()) {
            double t = now - f.start;
            SortMotion.Pose p = SortMotion.item(t, f.side, f.face);
            if (!p.shown()) continue;
            Vec3 last = local(p.x(), p.y(), p.z(), turn);
            RuneRenderers.halo(ps, buf, last.x, last.y, last.z, (float) (.55 * p.scale()), 180, Glow.VIOLET);
            for (int k = 1; k <= 8; k++) {
                SortMotion.Pose q = SortMotion.item(t - k * 1.2, f.side, f.face);
                if (!q.shown()) break;
                Vec3 at = local(q.x(), q.y(), q.z(), turn);
                float fade = 1 - (k - 1) / 8f;
                CoreRenderers.beam(ps, buf, o, last, at, .035f * fade + .008f, Glow.VIOLET, (int) (190 * fade));
                if (k % 3 == 0) RuneRenderers.halo(ps, buf, at.x, at.y, at.z, .07f + .05f * fade, (int) (200 * fade), Glow.PALE);
                last = at;
            }
        }
    }

    private static int a(double level) { return (int) Math.round(255 * Math.max(0, Math.min(1, level / 2.0))); }

    private static void burst(PoseStack ps, MultiBufferSource buf, TextureAtlasSprite spark, double cx, double cy, double cz, double t, int n, double phase) {
        if (t <= 0 || t >= 1) return;
        double e = 1 - (1 - t) * (1 - t);
        for (int i = 0; i < n; i++) {
            double ang = i * 2 * Math.PI / n + phase;
            spark(ps, buf, spark, cx + 4 * e * Math.cos(ang), cy + 4 * e * Math.sin(ang), cz, 1.5 * (1 - t));
        }
    }
    private static void spark(PoseStack ps, MultiBufferSource buf, TextureAtlasSprite s, double x, double y, double z, double size) {
        if (size <= .05) return;
        VertexConsumer vc = buf.getBuffer(Looks.GLOW);
        ps.pushPose(); ps.translate(x, y, z); ps.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
        float k = (float) size; Matrix4f m = ps.last().pose(); Matrix3f n = ps.last().normal();
        float[][] c = {{-k, k}, {-k, -k}, {k, -k}, {k, k}}; float[] us = {s.getU0(), s.getU0(), s.getU1(), s.getU1()}, vs = {s.getV0(), s.getV1(), s.getV1(), s.getV0()};
        for (int i = 0; i < 4; i++)
            vc.vertex(m, c[i][0], c[i][1], 0).color(255, 255, 255, 255).uv(us[i], vs[i]).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(n, 0, 0, 1).endVertex();
        ps.popPose();
    }

    /** The orb: two crossed boxes, as in the still model. */
    private static void orb(PoseStack ps, VertexConsumer vc, float cx, float cy, float cz, TextureAtlasSprite t, float[] uv, int light, int alpha) {
        float g = alpha == 0 ? 0 : .02f; int al = alpha == 0 ? 255 : alpha;
        if (alpha == 0 && vc == null) return;
        box(ps, vc, cx - 2 - g, cy - 1.5f - g, cz - 2 - g, cx + 2 + g, cy + 1.5f + g, cz + 2 + g, t, uv, light, al);
        box(ps, vc, cx - 1.5f - g, cy - 2 - g, cz - 1.5f - g, cx + 1.5f + g, cy + 2 + g, cz + 1.5f + g, t, uv, light, al);
    }
    private static void ring(PoseStack ps, VertexConsumer vc, float y, TextureAtlasSprite t, int light, int alpha) {
        float g = .02f;
        box(ps, vc, 10.5f - g, y - g, 2.5f - g, 21.5f + g, y + 1 + g, 3 + g, t, RING, light, alpha);
        box(ps, vc, 10.5f - g, y - g, 13 - g, 21.5f + g, y + 1 + g, 13.5f + g, t, RING, light, alpha);
        box(ps, vc, 10.5f - g, y - g, 3, 11 + g, y + 1 + g, 13, t, RING, light, alpha);
        box(ps, vc, 21 - g, y - g, 3, 21.5f + g, y + 1 + g, 13, t, RING, light, alpha);
    }
    private static void box(PoseStack ps, VertexConsumer vc, float x0, float y0, float z0, float x1, float y1, float z1, TextureAtlasSprite t, float[] uv, int light, int alpha) {
        if (alpha <= 2) return;
        Matrix4f m = ps.last().pose(); Matrix3f n = ps.last().normal();
        float u0 = t.getU(uv[0]), v0 = t.getV(uv[1]), u1 = t.getU(uv[2]), v1 = t.getV(uv[3]);
        face(m, n, vc, new float[]{x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0}, 0, 1, 0, u0, v0, u1, v1, light, 1f, alpha);
        face(m, n, vc, new float[]{x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1}, 0, -1, 0, u0, v0, u1, v1, light, .5f, alpha);
        face(m, n, vc, new float[]{x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0}, 0, 0, -1, u0, v0, u1, v1, light, .8f, alpha);
        face(m, n, vc, new float[]{x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1}, 0, 0, 1, u0, v0, u1, v1, light, .8f, alpha);
        face(m, n, vc, new float[]{x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0}, 1, 0, 0, u0, v0, u1, v1, light, .6f, alpha);
        face(m, n, vc, new float[]{x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1}, -1, 0, 0, u0, v0, u1, v1, light, .6f, alpha);
    }
    /** One face looking out of the front (-z). */
    private static void north(PoseStack ps, VertexConsumer vc, float x0, float y0, float x1, float y1, float z, TextureAtlasSprite t, float[] uv, int light, int alpha) {
        if (alpha <= 2) return;
        face(ps.last().pose(), ps.last().normal(), vc, new float[]{x1, y1, z, x1, y0, z, x0, y0, z, x0, y1, z}, 0, 0, -1, t.getU(uv[0]), t.getV(uv[1]), t.getU(uv[2]), t.getV(uv[3]), light, 1f, alpha);
    }
    private static void south(PoseStack ps, VertexConsumer vc, float x0, float y0, float x1, float y1, float z, TextureAtlasSprite t, float[] uv, int light, int alpha) {
        if (alpha <= 2) return;
        face(ps.last().pose(), ps.last().normal(), vc, new float[]{x0, y1, z, x0, y0, z, x1, y0, z, x1, y1, z}, 0, 0, 1, t.getU(uv[0]), t.getV(uv[1]), t.getU(uv[2]), t.getV(uv[3]), light, 1f, alpha);
    }
    /** An end face: dir -1 looks out of the x = 0 end, +1 out of the x = 32 end. */
    private static void side(PoseStack ps, VertexConsumer vc, float x, float y0, float z0, float y1, float z1, TextureAtlasSprite t, float[] uv, int light, int alpha, int dir) {
        if (alpha <= 2) return;
        float[] c = dir < 0 ? new float[]{x, y1, z0, x, y0, z0, x, y0, z1, x, y1, z1} : new float[]{x, y1, z1, x, y0, z1, x, y0, z0, x, y1, z0};
        face(ps.last().pose(), ps.last().normal(), vc, c, dir, 0, 0, t.getU(uv[0]), t.getV(uv[1]), t.getU(uv[2]), t.getV(uv[3]), light, 1f, alpha);
    }
    private static void face(Matrix4f m, Matrix3f n, VertexConsumer vc, float[] c, float nx, float ny, float nz, float u0, float v0, float u1, float v1, int light, float shade, int alpha) {
        float[] us = {u0, u0, u1, u1}, vs = {v0, v1, v1, v0};
        for (int i = 0; i < 4; i++)
            vc.vertex(m, c[i * 3], c[i * 3 + 1], c[i * 3 + 2]).color(shade, shade, shade, alpha / 255f).uv(us[i], vs[i]).overlayCoords(OverlayTexture.NO_OVERLAY)
                    .uv2(light).normal(n, nx, ny, nz).endVertex();
    }
}
