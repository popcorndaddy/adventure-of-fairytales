package com.aof.industry.client;

import com.aof.industry.quarry.QuarryControllerBlockEntity;
import com.aof.industry.quarry.QuarryRules;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.OptionalDouble;

/**
 * The Arcane Quarry in the world, drawn from the controller for all four pillars (previews approved 23 Dec:
 * ch14_quarry_area_before_start, ch14_quarry_at_work, ch14_quarry_in_a_wall, ch14_pickaxe_strike):
 *  - before it starts, with Show area on: a see-through purple box through the ground down to the depth set, its edges, a cross and a
 *    light on the centre, labels for the size and depth, and an outline where each missing pillar goes;
 *  - idle: your pickaxe circles pillar A (one for each pickaxe it will use);
 *  - digging: light runs pillar to pillar round the square, from all four to a point over the middle, and down to the layer it's on;
 *    each pickaxe swings at its block with the approved strike (wind-up, strike, recoil, recovery); what breaks twirls up through the
 *    light in a purple mist (the Assembler's flight) and floats on.
 */
public class QuarryRenderer implements BlockEntityRenderer<QuarryControllerBlockEntity> {
    public QuarryRenderer(BlockEntityRendererProvider.Context c) {}
    @Override public boolean shouldRenderOffScreen(QuarryControllerBlockEntity be) { return true; }
    @Override public int getViewDistance() { return 128; }
    static final int VIOLET = 0xC4A0FF, WHITE = 0xFFFFFF;
    static final double LENS = 25.0 / 16;                                   // the pillar's floating crystal
    public static final net.minecraft.resources.ResourceLocation GEM = new net.minecraft.resources.ResourceLocation("aof_industry", "block/quarry_gem"),
            WISP = new net.minecraft.resources.ResourceLocation("aof_industry", "block/quarry_wisp");

    @Override public void render(QuarryControllerBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        var level = be.getLevel(); if (level == null) return;
        double now = level.getGameTime() + pt;
        BlockPos o = be.getBlockPos();
        QuarryRules.Area ar = be.area();
        ItemStack pick = be.pickaxe();
        gem(be, ps, buf, now);
        int[][] pil = ar.pillars(); int[] d = ar.dig();
        Vec3 up = new Vec3(-d[0], -d[1], -d[2]);
        Vec3[] lens = new Vec3[4];
        for (int i = 0; i < 4; i++) lens[i] = new Vec3(pil[i][0] + .5, pil[i][1] + .5, pil[i][2] + .5).add(up.scale(LENS - .5)).subtract(o.getX(), o.getY(), o.getZ());
        if (be.showing()) outline(be, ar, ps, buf, o, now);                         // owner, 25 Dec: the toggle works running or not
        if (!be.running()) {
            // your pickaxes circle the pillars while idle, shared out among the ones standing (owner, 25 Dec: not all on one, and
            // none left hanging where a pillar was broken)
            boolean[] there = be.pillarsThere(ar); int[] standing = new int[4]; int ns = 0;
            for (int i = 0; i < 4; i++) if (there[i]) standing[ns++] = i;
            if (!pick.isEmpty() && ns > 0) {
                int n = QuarryRules.picks(be.pickaxeUpgrades());
                for (int k = 0; k < n; k++) {
                    int pi = standing[k % ns], round = (n - k % ns + ns - 1) / ns, slot = k / ns;   // pickaxes on this pillar, and which one
                    double a = Math.toRadians(slot * 360.0 / round + now * 1.2 + pi * 40);
                    Vec3 c = new Vec3(pil[pi][0] + .5, pil[pi][1] + .5, pil[pi][2] + .5).add(up.scale(.5)).subtract(o.getX(), o.getY(), o.getZ())
                            .add(orbit(up, a, .75)).add(up.scale(.05 * Math.sin(now * .1 + k * 1.7)));
                    ps.pushPose(); ps.translate(c.x, c.y, c.z);
                    ps.mulPose(Axis.YP.rotationDegrees((float) (-Math.toDegrees(a) + 25 * Math.sin(now * .05 + k))));
                    ps.mulPose(Axis.ZP.rotationDegrees(-45)); ps.scale(.55f, .55f, .55f);   // upright: handle down, head up (owner, 24 Dec)
                    Minecraft.getInstance().getItemRenderer().renderStatic(pick, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ps, buf, level, k);
                    ps.popPose();
                    RuneRenderers.halo(ps, buf, c.x, c.y, c.z, .35f, 60);
                }
            }
            return;
        }
        // the light: round the square, to the meeting point, down to the layer being dug
        Vec3 meet = be.meet(ar).subtract(o.getX(), o.getY(), o.getZ());
        int[] order = {0, 1, 3, 2};
        for (int i = 0; i < 4; i++) CoreRenderers.beam(ps, buf, o, lens[order[i]], lens[order[(i + 1) % 4]], .05f, VIOLET, 170);
        for (Vec3 l : lens) { CoreRenderers.beam(ps, buf, o, l, meet, .055f, VIOLET, 130); RuneRenderers.halo(ps, buf, l.x, l.y, l.z, .3f, 150); }
        double[] c = ar.centre();
        Vec3 floor = new Vec3(c[0], c[1], c[2]).add(new Vec3(d[0], d[1], d[2]).scale(be.layer() + .6)).subtract(o.getX(), o.getY(), o.getZ());
        CoreRenderers.beam(ps, buf, o, meet, floor, .16f, VIOLET, 120);
        RuneRenderers.halo(ps, buf, meet.x, meet.y, meet.z, .6f, 170);
        // the pickaxes
        if (!pick.isEmpty()) for (var p : be.picks()) swing(ps, buf, level, o, p, up, now, pick);
        // what it mined, twirling up in the mist
        for (var f : be.flights()) {
            double ft = now - f.start();
            Flights.draw(ps, buf, level, o, f.stack(), ft, f.from(), f.to());
            var q = com.aof.industry.anim.TransitMotion.at(ft, new double[]{f.from().x, f.from().y, f.from().z}, new double[]{f.to().x, f.to().y, f.to().z});
            if (ft < 0 || q.gone()) continue;
            double x = q.x() - o.getX(), y = q.y() - o.getY(), z = q.z() - o.getZ();
            for (int m = 1; m <= 4; m++)                                            // the mist trailing under it
                RuneRenderers.halo(ps, buf, x + .12 * Math.sin(ft * .2 + m), y - .14 * m, z + .12 * Math.cos(ft * .17 + m * 2), (float) (.22 + .03 * m), (int) (110 * Math.min(1, q.glow()) * (1 - m * .2)));
        }
    }

    /** The tiny gem over the slate, turning slowly and bobbing, with five orbs circling it like the Core's; faster while digging. */
    static void gem(QuarryControllerBlockEntity be, PoseStack ps, MultiBufferSource buf, double now) {
        boolean on = be.running(); double spin = now * (on ? 3.0 : 1.2);
        Vec3 c = new Vec3(.5, 17.6 / 16 + .03 * Math.sin(now * .08), .5);
        CoreRenderers.model(ps, buf, GEM, c, new org.joml.Quaternionf().rotateY((float) Math.toRadians(spin)), 1f, LightTexture.FULL_BRIGHT, true);
        for (int k = 0; k < 5; k++) {
            double a = Math.toRadians(k * 72 + spin * 1.6), y = c.y - 1 / 16.0 + .06 * Math.sin(now * .1 + k * 1.9);
            Vec3 w = new Vec3(.5 + 3.4 / 16 * Math.cos(a), y, .5 + 3.4 / 16 * Math.sin(a));
            CoreRenderers.model(ps, buf, WISP, w, new org.joml.Quaternionf(), 1f, LightTexture.FULL_BRIGHT, true);
        }
        if (on) RuneRenderers.halo(ps, buf, c.x, c.y, c.z, .25f, 120);
    }

    /** A point on a circle of radius r round the axis {@code up}, at angle a. */
    static Vec3 orbit(Vec3 up, double a, double r) {
        Vec3 s = Math.abs(up.y) > .5 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 t = up.cross(s).normalize(); s = t.cross(up).normalize();
        return s.scale(r * Math.cos(a)).add(t.scale(r * Math.sin(a)));
    }

    /** The approved strike, in degrees of the swing at tick t of a 16-tick swing: wind-up to -55, strike to +65 (the impact at 8),
     *  recoil to 50, recovery to 0 (tools/industry_art/quarry/strike.py). */
    static double swingAngle(double t) {
        if (t < 6) return -55 * smoother(t / 6);
        if (t < 8) { double k = (t - 6) / 2; return -55 + 120 * k * k; }
        if (t < 10) { double k = (t - 8) / 2; return 65 - 15 * (1 - (1 - k) * (1 - k)); }
        return 50 * (1 - smoother((t - 10) / 6));
    }
    /** Turns the pose so its +y points along {@code up} (the way out of the ground). */
    static void alignUp(PoseStack ps, Vec3 up) {
        if (up.y < -.5) ps.mulPose(Axis.XP.rotationDegrees(180));
        else if (up.z > .5) ps.mulPose(Axis.XP.rotationDegrees(90));
        else if (up.z < -.5) ps.mulPose(Axis.XP.rotationDegrees(-90));
        else if (up.x > .5) ps.mulPose(Axis.ZP.rotationDegrees(-90));
        else if (up.x < -.5) ps.mulPose(Axis.ZP.rotationDegrees(90));
    }
    static double smoother(double k) { k = Math.max(0, Math.min(1, k)); return k * k * k * (k * (k * 6 - 15) + 10); }

    void swing(PoseStack ps, MultiBufferSource buf, net.minecraft.world.level.Level level, BlockPos o, QuarryControllerBlockEntity.Pick p, Vec3 up, double now, ItemStack pick) {
        double t = now - p.start(); if (t < 0) return;
        double last = QuarryRules.ticksToBreak(p.strikes());
        double inSwing = Math.min(t, last) % QuarryRules.SWING;
        if (t >= last) inSwing = QuarryRules.IMPACT;                           // it holds the last impact until the block goes
        double ang = swingAngle(inSwing);
        // the grip hangs over the block's surface, the swing turns the pickaxe about it so the head comes down on the block
        Vec3 face = Vec3.atCenterOf(p.target()).add(up.scale(.5)).subtract(o.getX(), o.getY(), o.getZ());
        Vec3 grip = face.add(up.scale(.85)).add(orbit(up, Math.toRadians(30), .35));
        ps.pushPose(); ps.translate(grip.x, grip.y, grip.z);
        alignUp(ps, up);
        ps.mulPose(Axis.YP.rotationDegrees(-30));
        ps.mulPose(Axis.ZP.rotationDegrees((float) (-45 - ang)));
        ps.translate(.28, .28, 0);                                              // the item's middle sits up the handle from the grip
        ps.scale(.8f, .8f, .8f);
        Minecraft.getInstance().getItemRenderer().renderStatic(pick, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ps, buf, level, 1);
        ps.popPose();
        if (inSwing >= 8 && inSwing < 10) RuneRenderers.halo(ps, buf, face.x, face.y + .02 * up.y, face.z, (float) (.5 * (1 - (inSwing - 8) / 2)), 200);
    }

    // ---- the outline before it starts ----------------------------------------------------------------------------------------
    void outline(QuarryControllerBlockEntity be, QuarryRules.Area ar, PoseStack ps, MultiBufferSource buf, BlockPos o, double now) {
        int layers = Math.min(be.layers(ar), 384);
        int[] op = {o.getX(), o.getY(), o.getZ()};
        // the box: from the surface between the pillars to the depth set (corners of the blocks at the area's edges)
        double[] lo = new double[3], hi = new double[3];
        int[] b0 = ar.block(1, 1, 0), b1 = ar.block(ar.width(), ar.length(), layers - 1);
        for (int n = 0; n < 3; n++) { lo[n] = Math.min(b0[n], b1[n]) - op[n]; hi[n] = Math.max(b0[n], b1[n]) + 1 - op[n]; }
        // owner, 25 Dec: a thin white line only, with no colour fill or numbers
        VertexConsumer lines = buf.getBuffer(Types.SEE_LINES);
        edges(lines, ps, lo, hi, WHITE, 230);
        // where each missing pillar goes: a see-through pillar standing there, pointing the way it must, and a pulsing frame
        boolean[] there = be.pillarsThere(ar); int[][] pil = ar.pillars();
        var ghost = com.aof.industry.Registry.QUARRY_PILLAR.get().defaultBlockState().setValue(com.aof.industry.quarry.QuarryPillarBlock.FACING, be.pillarFacing());
        for (int i = 0; i < 4; i++) if (!there[i]) {
            double pulse = .5 + .5 * Math.sin(now * .15);
            double[] plo = {pil[i][0] - o.getX() + .05, pil[i][1] - o.getY() + .05, pil[i][2] - o.getZ() + .05}, phi = {plo[0] + .9, plo[1] + .9, plo[2] + .9};
            edges(lines, ps, plo, phi, WHITE, (int) (120 + 120 * pulse));
            BlockPos at = new BlockPos(pil[i][0], pil[i][1], pil[i][2]);
            MultiblockGhost.one(be.getLevel(), at, ghost, ps, o, buf);
        }
    }
    static void edges(VertexConsumer vc, PoseStack ps, double[] lo, double[] hi, int rgb, int alpha) {
        for (int ax = 0; ax < 3; ax++) for (int s1 = 0; s1 < 2; s1++) for (int s2 = 0; s2 < 2; s2++) {
            double[] p = new double[3], q = new double[3]; int b1 = (ax + 1) % 3, b2 = (ax + 2) % 3;
            p[ax] = lo[ax]; q[ax] = hi[ax];
            p[b1] = q[b1] = s1 == 0 ? lo[b1] : hi[b1]; p[b2] = q[b2] = s2 == 0 ? lo[b2] : hi[b2];
            line(vc, ps, new Vec3(p[0], p[1], p[2]), new Vec3(q[0], q[1], q[2]), rgb, alpha);
        }
    }
    static void line(VertexConsumer vc, PoseStack ps, Vec3 a, Vec3 b, int rgb, int alpha) {
        Matrix4f m = ps.last().pose(); Matrix3f n = ps.last().normal(); Vec3 dir = b.subtract(a).normalize();
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, bl = rgb & 255;
        vc.vertex(m, (float) a.x, (float) a.y, (float) a.z).color(r, g, bl, alpha).normal(n, (float) dir.x, (float) dir.y, (float) dir.z).endVertex();
        vc.vertex(m, (float) b.x, (float) b.y, (float) b.z).color(r, g, bl, alpha).normal(n, (float) dir.x, (float) dir.y, (float) dir.z).endVertex();
    }
    /** Render types that draw through blocks, for the area's box and lines (they show through the ground, as approved). */
    static final class Types extends RenderType {
        private Types(String n, VertexFormat f, VertexFormat.Mode m, int s, boolean c, boolean so, Runnable a, Runnable b) { super(n, f, m, s, c, so, a, b); }
        static final RenderType SEE_LINES = create("aof_quarry_lines", DefaultVertexFormat.POSITION_COLOR_NORMAL, VertexFormat.Mode.LINES, 256, false, false,
                CompositeState.builder().setShaderState(RENDERTYPE_LINES_SHADER).setLineState(new LineStateShard(OptionalDouble.of(1.5)))
                        .setLayeringState(VIEW_OFFSET_Z_LAYERING).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL)
                        .setDepthTestState(NO_DEPTH_TEST).setWriteMaskState(COLOR_WRITE).createCompositeState(false));
    }
}
