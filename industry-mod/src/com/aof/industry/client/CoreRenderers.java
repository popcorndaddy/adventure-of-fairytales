package com.aof.industry.client;

import com.aof.industry.runecore.CoreRules;
import com.aof.industry.runecore.CorePylonBlockEntity;
import com.aof.industry.runecore.GemItem;
import com.aof.industry.runecore.RuneCoreBlockEntity;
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
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The Rune Core's moving parts (the Armillary, owner's pick 22 Dec; frames in tools/industry_art/core/options.py and awaken.py):
 * the circle lit into the floor, three glyph rings turning at their own tilts round the great crystal, four shards circling it,
 * beams from the pylon gems, soft halos, the awakening, and the turn toward you when you come close (CoreRules.attention).
 * Pylons draw their gem, floating and turning in the prongs, in its grade's colour; each beam shows how full its own gem is.
 */
public final class CoreRenderers {
    private CoreRenderers() {}
    static final String NS = "aof_industry";
    /** Each ring is 32 tiles drawn as two models of 16, the second turned 11.25 degrees (models only turn in steps of 22.5). */
    public static final ResourceLocation[][] RINGS = rings("_lit"), RINGS_DIM = rings("");
    private static ResourceLocation[][] rings(String lit) {
        ResourceLocation[][] out = new ResourceLocation[3][2];
        for (int n = 0; n < 3; n++) for (int h = 0; h < 2; h++) out[n][h] = new ResourceLocation(NS, "block/core_ring_" + n + "_" + h + lit);
        return out;
    }
    public static final ResourceLocation CRYSTAL = new ResourceLocation(NS, "block/core_crystal"), SHARD = new ResourceLocation(NS, "block/core_shard");
    public static final ResourceLocation[] GEMS = {new ResourceLocation(NS, "block/core_gem_rough"), new ResourceLocation(NS, "block/core_gem_cut"),
            new ResourceLocation(NS, "block/core_gem_polished"), new ResourceLocation(NS, "block/core_gem_radiant")};
    static final ResourceLocation FLOOR = new ResourceLocation(NS, "block/core_floor"), FLOOR_LIT = new ResourceLocation(NS, "block/core_floor_lit");
    /** Each ring: the axis it tilts about, its tilt, its turning speed (degrees a tick) and where it starts. */
    static final float[][] RING = {{1, 0, 0, 64, 2.2f, 0}, {0, 0, 1, -48, -1.4f, 30}, {1, 0, 0, 12, 0.6f, 60}};
    static final double CRYSTAL_Y = 1 + 30 / 16.0, REST_Y = 1 + 8 / 16.0;

    public static class Core implements BlockEntityRenderer<RuneCoreBlockEntity> {
        public Core(BlockEntityRendererProvider.Context c) {}
        @Override public boolean shouldRenderOffScreen(RuneCoreBlockEntity be) { return true; }
        @Override public int getViewDistance() { return 96; }
        @Override public void render(RuneCoreBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            var level = be.getLevel(); if (level == null) return;
            double now = level.getGameTime() + pt;
            boolean awake = be.awake();
            double t = !awake ? -1 : be.state() == RuneCoreBlockEntity.State.AWAKE ? Math.max(CoreRules.AWAKEN, now - be.start()) : now - be.start();
            double a = be.noticeSince >= 0 ? CoreRules.attention(be.noticeSince + pt, -1, 0) : be.noticeGone >= 0 ? CoreRules.attention(-1, be.noticeGone + pt, be.noticeHeld) : 0;
            // the floor circle: cut dark asleep, lit from the centre out as it wakes
            floor(ps, buf, sprite(FLOOR), 1, light);
            if (awake) floor(ps, buf, sprite(FLOOR_LIT), Math.min(1, CoreRules.floorReach(t) / 58), LightTexture.FULL_BRIGHT);
            if (awake && CoreRules.wave(t) > 0 && CoreRules.wave(t) < 1) {
                float w = (float) (CoreRules.wave(t) * 5.2), al = (float) (1 - CoreRules.wave(t));
                ps.pushPose(); ps.translate(.5, .02, .5); ps.mulPose(Axis.XP.rotationDegrees(-90));
                quad(ps, buf.getBuffer(Glow.ADD), sprite(Glow.SPRITE), w, 0xD9B8FF, (int) (230 * al)); ps.popPose();
            }
            // the great crystal: rests in the crown asleep; rises as it wakes; points at you when you're close
            double lift = awake ? CoreRules.crystalLift(t) : 0, bob = awake ? 1.2 / 16 * Math.sin(now * 0.06) * CoreRules.settle(t) : 0;
            Vec3 c = new Vec3(.5, REST_Y + (CRYSTAL_Y - REST_Y) * lift + bob, .5);
            Vector3f you = toYou(be.getBlockPos(), c);
            Quaternionf point = new Quaternionf().rotationTo(new Vector3f(0, 1, 0), new Vector3f(0, 1, 0).lerp(you, (float) Math.min(1, a)).normalize());
            float spin = (float) Math.toRadians(45 + (awake ? 300 * CoreRules.smoother((t - 48) / 52) + Math.max(0, t - 100) * 1.5 : 0));
            model(ps, buf, CRYSTAL, c, point.mul(new Quaternionf().rotationY(spin)), 1, light, awake);
            if (awake) RuneRenderers.halo(ps, buf, c.x, c.y, c.z, (float) (0.9 + 1.1 * CoreRules.crystalLift(t) + 0.6 * CoreRules.flash(t) + 0.3 * a), (int) (150 + 100 * CoreRules.flash(t) + 40 * a));
            if (awake) RuneRenderers.halo(ps, buf, c.x, c.y, c.z, (float) (0.45 + 0.25 * Math.sin(now * 0.08)), (int) (170 * CoreRules.crystalLift(t)), Glow.PALE);
            // the rings: on the floor asleep; they lift and tilt as it wakes; they turn to face you, nested like an eye
            Quaternionf face = new Quaternionf().rotationTo(new Vector3f(0, 1, 0), you);
            for (int n = 0; n < 3; n++) {
                double turn = awake ? CoreRules.ringTurn(n, t, RING[n][4], RING[n][5]) : RING[n][5] + n * 11;
                Quaternionf flat = new Quaternionf().rotationY((float) Math.toRadians(turn));
                Quaternionf idle = new Quaternionf().rotationAxis((float) Math.toRadians(RING[n][3] + 6 * Math.sin(now * 0.03 + n * 2)), RING[n][0], RING[n][1], RING[n][2]).mul(flat);
                Quaternionf look = new Quaternionf(face).mul(new Quaternionf().rotationY((float) Math.toRadians(RING[n][5] + RING[n][4] * 0.35 * now)));
                Quaternionf q = awake ? flat.slerp(idle, (float) CoreRules.ringTilt(n, t), new Quaternionf()).slerp(look, (float) Math.min(1, a * (1 - .06 * n)), new Quaternionf()) : flat;
                double rise = awake ? CoreRules.ringLift(n, t) : 0;
                Vec3 at = new Vec3(.5, 0.05 + n * 0.025 + (c.y - 0.05) * rise, .5);
                boolean lit = awake && t >= 30 + 4 * n;
                for (int h = 0; h < 2; h++) model(ps, buf, (lit ? RINGS : RINGS_DIM)[n][h], at, h == 0 ? q : new Quaternionf(q).mul(new Quaternionf().rotationY((float) Math.toRadians(11.25))), 1, light, lit);
            }
            if (!awake) return;
            // four shards circling the crystal once it has settled
            double sh = CoreRules.smoother((t - 80) / 20);
            if (sh > 0) for (int k = 0; k < 4; k++) {
                double ang = Math.toRadians((t - 80) * 3.2 * sh + k * 90), rr = (8.5 + 2 * a) / 16;
                Vec3 p = c.add(rr * Math.cos(ang), 3 / 16.0 * Math.sin(ang * 2 + k), rr * Math.sin(ang));
                model(ps, buf, SHARD, p, new Quaternionf().rotationY((float) -ang), (float) (.58 * sh), light, true);
                RuneRenderers.halo(ps, buf, p.x, p.y, p.z, (float) (.4 * sh), 170);
            }
            // beams from each pylon's gem into the crystal, coloured by the gem's grade, reaching out as it wakes
            BlockPos o = be.getBlockPos();
            for (int i = 0; i < 4; i++) {
                BlockPos pp = o.offset(RuneCoreBlockEntity.PYLONS[i]);
                if (!(level.getBlockEntity(pp) instanceof CorePylonBlockEntity pyl) || !(pyl.gem().getItem() instanceof GemItem g)) continue;
                double k = CoreRules.beamReach(i, t); if (k <= 0) continue;
                Vec3 from = new Vec3(pp.getX() - o.getX() + .5, gemY(i, t, now), pp.getZ() - o.getZ() + .5);
                Vec3 end = from.add(c.subtract(from).scale(k));
                beam(ps, buf, o, from, end, (float) (.07 + .03 * a), Pylon.byFill(g.grade.colour, pyl.fill()), (int) (190 + 50 * a));
                for (int m = 0; m < 3; m++) {                                       // sparks running along it into the crystal
                    double u = (now * 0.04 + m / 3.0 + i * 0.21) % 1.0;
                    Vec3 sp = from.add(end.subtract(from).scale(u));
                    RuneRenderers.halo(ps, buf, sp.x, sp.y, sp.z, .2f, (int) (230 * Math.sin(Math.PI * u)), Glow.PALE);
                }
            }
            // what's floating in to be stored
            for (var f : be.flights()) Flights.draw(ps, buf, level, o, f.stack(), now - f.start(), f.from(), f.to());
        }
        /** The height a pylon's gem floats at, from the Core's block (it rides 22 px over the pylon's base once lifted). */
        static double gemY(int i, double t, double now) {
            double k = CoreRules.pylonLift(i, t);
            return (12 + 10 * k) / 16.0 + 1.0 / 16 * Math.sin(now * 0.09 + i * 1.7) * CoreRules.smoother((t - 30 - 3 * i) / 18);
        }
        /** Which way "you" are from the crystal (the camera), normalised. */
        static Vector3f toYou(BlockPos o, Vec3 c) {
            Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            Vec3 d = cam.subtract(o.getX() + c.x, o.getY() + c.y, o.getZ() + c.z);
            return d.lengthSqr() < 1e-6 ? new Vector3f(0, 1, 0) : new Vector3f((float) d.x, (float) d.y, (float) d.z).normalize();
        }
        static void floor(PoseStack ps, MultiBufferSource buf, TextureAtlasSprite s, double reveal, int light) {
            // the 5x5 circle over the floor under the Core (the floor's top is this block's bottom), revealed from the centre out
            float h = (float) (2.5 * reveal); if (h <= 0) return;
            VertexConsumer vc = buf.getBuffer(Looks.GLOW);
            Matrix4f m = ps.last().pose(); Matrix3f n = ps.last().normal();
            float u0 = s.getU(8 - 8 * reveal), u1 = s.getU(8 + 8 * reveal), v0 = s.getV(8 - 8 * reveal), v1 = s.getV(8 + 8 * reveal), y = 0.01f;
            float[][] p = {{.5f - h, .5f - h}, {.5f - h, .5f + h}, {.5f + h, .5f + h}, {.5f + h, .5f - h}};
            float[][] uv = {{u0, v0}, {u0, v1}, {u1, v1}, {u1, v0}};
            for (int i = 0; i < 4; i++) vc.vertex(m, p[i][0], y, p[i][1]).color(255, 255, 255, 255).uv(uv[i][0], uv[i][1]).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, 0, 1, 0).endVertex();
        }
    }

    public static class Pylon implements BlockEntityRenderer<CorePylonBlockEntity> {
        public Pylon(BlockEntityRendererProvider.Context c) {}
        @Override public boolean shouldRenderOffScreen(CorePylonBlockEntity be) { return true; }
        @Override public void render(CorePylonBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            if (!(be.gem().getItem() instanceof GemItem g) || be.getLevel() == null) return;
            double now = be.getLevel().getGameTime() + pt;
            boolean lit = be.core() != null;
            double t = AWAKE_T;
            if (lit && be.getLevel().getBlockEntity(be.core()) instanceof RuneCoreBlockEntity core && core.state() == RuneCoreBlockEntity.State.AWAKENING) t = now - core.start();
            int i = -1; if (lit) { var d = be.getBlockPos().subtract(be.core()); for (int k = 0; k < 4; k++) if (RuneCoreBlockEntity.PYLONS[k].equals(d)) i = k; }
            double y = lit ? Core.gemY(Math.max(0, i), i < 0 ? AWAKE_T : t, now) : 12.5 / 16;
            Vec3 at = new Vec3(.5, y, .5);
            float spin = (float) Math.toRadians(lit ? now * 2.5 + Math.max(0, i) * 40 : 45);
            model(ps, buf, GEMS[g.grade.ordinal()], at, new Quaternionf().rotationY(spin), 1, light, lit);
            // owner, 26 Dec: the gem's own glow keeps its grade colour; the beam into the Core shows how full this gem is
            if (lit) RuneRenderers.halo(ps, buf, at.x, at.y, at.z, .65f, 190, g.grade.colour);
            if (lit && i < 0 && be.getLevel().getBlockEntity(be.core()) instanceof RuneCoreBlockEntity core && core.state() == RuneCoreBlockEntity.State.AWAKE) {
                // an extra pylon (owner, 26 Dec): the same stream into the Core's crystal as the four corners
                BlockPos o = be.getBlockPos();
                Vec3 from = at, end = new Vec3(be.core().getX() - o.getX() + .5, CRYSTAL_Y, be.core().getZ() - o.getZ() + .5);
                beam(ps, buf, o, from, end, .1f, byFill(g.grade.colour, be.fill()), 240);
                for (int m = 0; m < 3; m++) {                                       // sparks running along it into the crystal
                    double u = (now * 0.04 + m / 3.0 + (o.getX() * 7 + o.getZ() * 3) * 0.013) % 1.0;
                    Vec3 sp = from.add(end.subtract(from).scale(u));
                    RuneRenderers.halo(ps, buf, sp.x, sp.y, sp.z, .2f, (int) (230 * Math.sin(Math.PI * u)), Glow.PALE);
                }
            }
        }
        static final double AWAKE_T = CoreRules.AWAKEN;
        /** A gem's beam colour by how full that gem is: its grade colour when empty, through amber, to red when full. */
        static int byFill(int rgb, float fill) {
            float t = Math.max(0, Math.min(1, fill)); t = t * t * (3 - 2 * t);
            int r = (rgb >> 16) & 255, g = (rgb >> 8) & 255, b = rgb & 255;
            int[] mid = {0xF0, 0xB0, 0x40}, end = {0xF0, 0x30, 0x30};
            float u = t < .5f ? t * 2 : (t - .5f) * 2;
            int[] from = t < .5f ? new int[]{r, g, b} : mid, to = t < .5f ? mid : end;
            return Math.round(from[0] + (to[0] - from[0]) * u) << 16 | Math.round(from[1] + (to[1] - from[1]) * u) << 8 | Math.round(from[2] + (to[2] - from[2]) * u);
        }
    }

    // ---- pieces ----
    static TextureAtlasSprite sprite(ResourceLocation id) { return RuneRenderers.sprite(id); }
    /** A block model turned by q about its own centre, with its centre at {@code at} (blocks, from this block's corner). */
    static void model(PoseStack ps, MultiBufferSource buf, ResourceLocation id, Vec3 at, Quaternionf q, float scale, int light, boolean bright) {
        ps.pushPose(); ps.translate(at.x, at.y, at.z); ps.mulPose(q); ps.scale(scale, scale, scale); ps.translate(-.5, -.5, -.5);
        MachineRenderers.model(ps, buf, id, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), bright ? LightTexture.FULL_BRIGHT : light, OverlayTexture.NO_OVERLAY);
        ps.popPose();
    }
    /** A flat square of the sprite, size s, tinted, centred on the pose's origin. */
    static void quad(PoseStack ps, VertexConsumer vc, TextureAtlasSprite t, float s, int rgb, int alpha) {
        Matrix4f m = ps.last().pose(); Matrix3f n = ps.last().normal(); float h = s / 2;
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
        float[][] c = {{-h, -h}, {-h, h}, {h, h}, {h, -h}}; float[] us = {t.getU0(), t.getU0(), t.getU1(), t.getU1()}, vs = {t.getV1(), t.getV0(), t.getV0(), t.getV1()};
        for (int i = 0; i < 4; i++) vc.vertex(m, c[i][0], c[i][1], 0).color(r, g, b, alpha).uv(us[i], vs[i]).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(n, 0, 0, 1).endVertex();
    }
    /** A beam of light from a to b (blocks, from block o's corner): strips turned to face the camera, adding light. */
    static void beam(PoseStack ps, MultiBufferSource buf, BlockPos o, Vec3 a, Vec3 b, float w, int rgb, int alpha) {
        // owner, 24 Dec: brighter and easier to see: a wide soft glow in the colour round a near-white core, both adding light
        int pale = (((rgb >> 16 & 255) + 2 * 255) / 3) << 16 | (((rgb >> 8 & 255) + 2 * 255) / 3) << 8 | ((rgb & 255) + 2 * 255) / 3;
        strip(ps, buf, o, a, b, w * 2.4f, rgb, Math.min(255, (int) (alpha * 0.9)));
        strip(ps, buf, o, a, b, w * 0.55f, pale, Math.min(255, alpha + 60));
    }
    private static void strip(PoseStack ps, MultiBufferSource buf, BlockPos o, Vec3 a, Vec3 b, float w, int rgb, int alpha) {
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        Vec3 along = b.subtract(a); if (along.lengthSqr() < 1e-6) return;
        Vec3 view = a.add(o.getX(), o.getY(), o.getZ()).subtract(cam);
        Vec3 side = along.cross(view); if (side.lengthSqr() < 1e-8) return; side = side.normalize().scale(w);
        TextureAtlasSprite t = sprite(Glow.SPRITE); VertexConsumer vc = buf.getBuffer(Glow.ADD);
        Matrix4f pose = ps.last().pose(); Matrix3f n = ps.last().normal();
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, bl = rgb & 255; float vm = (t.getV0() + t.getV1()) / 2;
        Vec3[] p = {a.subtract(side), a.add(side), b.add(side), b.subtract(side)};
        float[] us = {t.getU0(), t.getU1(), t.getU1(), t.getU0()};
        for (int i = 0; i < 4; i++) vc.vertex(pose, (float) p[i].x, (float) p[i].y, (float) p[i].z).color(r, g, bl, alpha).uv(us[i], vm)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(n, 0, 1, 0).endVertex();
    }
}
