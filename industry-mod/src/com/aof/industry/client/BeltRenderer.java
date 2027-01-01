package com.aof.industry.client;

import com.aof.industry.belt.BeltNode;
import com.aof.industry.belt.BeltPostBlockEntity;
import com.aof.industry.belt.Belts;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * A Drive Belt: two swivelling pulleys and the leather round them. The belt moves at the speed the wheel turns it (the
 * pulleys are geared up three times). The belt is thin and has some slack (owner, 20 Dec): the
 * strand coming back hangs and swings as it runs, the pulled one dips a little and shivers.
 */
final class BeltRenderer {
    private BeltRenderer() {}
    static final ResourceLocation PULLEY = new ResourceLocation("aof_industry", "block/belt_pulley"), BRACKET = new ResourceLocation("aof_industry", "block/belt_bracket"),
            FORK_BAR = new ResourceLocation("aof_industry", "block/belt_fork_bar"),
            FORK_ARM = new ResourceLocation("aof_industry", "block/belt_fork_arm"), FORK_ARM_TALL = new ResourceLocation("aof_industry", "block/belt_fork_arm_tall");
    private static final RenderType LEATHER = RenderType.entityCutoutNoCull(new ResourceLocation("aof_industry", "textures/entity/drive_belt.png"));
    private static final double R = Belts.RADIUS, HALF = 1 / 16.0, THICK = 0.25 / 16; static final double GEAR = 3;

    /** Draws the belts {@code node} looks after. {@code wheel} turns them; null when nothing does. */
    static void render(BeltNode node, com.aof.industry.wheel.WaterWheelBlockEntity wheel, float pt, PoseStack ps, MultiBufferSource buf, int overlay) {
        double angle = wheel == null ? 0 : wheel.prevAngle + (wheel.angle - wheel.prevAngle) * pt, speed = wheel == null ? 0 : wheel.speed;
        render(node, wheel == null ? new Vec3(0, 0, 1) : Vec3.atLowerCornerOf(wheel.front().getNormal()), angle, speed, pt, ps, buf, overlay);
    }
    /** The same for anything else that turns them: {@code facing} is the end of its axle that {@code angle} is seen from. */
    static void render(BeltNode node, Vec3 facing, double angle, double speed, float pt, PoseStack ps, MultiBufferSource buf, int overlay) {
        Level level = node.getLevel(); BlockPos o = node.getBlockPos(); double time = level.getGameTime() + pt;
        BeltPick.seen(node);
        for (BeltNode.Link l : node.links())
            if (l.mine()) draw(level, o, Belts.path(level, new Belts.End(o, Direction.UP), new Belts.End(l.pos(), l.face() == null ? Direction.UP : l.face())),
                    facing, angle, speed, time, node.getBlockState(), ps, buf, overlay, 0xFFFFFF);
    }

    /** One belt with its pulleys, drawn relative to the block {@code o}. */
    static void draw(Level level, BlockPos o, Belts.Path p, Vec3 facing, double angle, double speed, double time, BlockState state, PoseStack ps, MultiBufferSource buf, int overlay, int rgb) {
        Vec3 a = p.from().subtract(o.getX(), o.getY(), o.getZ()), c = p.to().subtract(o.getX(), o.getY(), o.getZ());
        // the wheel turns clockwise seen from in front; every pulley turns the same way round as seen from its end of the axle
        int way = p.axle().dot(facing) >= 0 ? 1 : -1;
        double turn = angle * GEAR * way;
        pulley(state, level, ps, buf, overlay, a, p.axle(), p.fromOut(), turn, p.from());
        pulley(state, level, ps, buf, overlay, c, p.axle(), p.toOut(), turn, p.to());
        leather(level, o, ps, buf, overlay, a, c, p.axle(), Math.toRadians(turn) * R, speed * way, time, rgb);
    }

    /** A Belt Post's renderer: its belts move with the wheel that turns them. */
    static final class Post implements net.minecraft.client.renderer.blockentity.BlockEntityRenderer<BeltPostBlockEntity> {
        Post(net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context c) {}
        @Override public void render(BeltPostBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            if (be.getLevel() == null) return;
            com.aof.industry.wheel.WaterWheelBlockEntity w = be.wheel() != null && be.getLevel().getBlockEntity(be.wheel()) instanceof com.aof.industry.wheel.WaterWheelBlockEntity x ? x : null;
            if (be.getBlockState().getValue(com.aof.industry.belt.BeltPostBlock.HEAD)) forks(be, ps, buf, light, overlay);
            if (be.wheel() != null && be.getLevel().getBlockEntity(be.wheel()) instanceof com.aof.industry.turning.TurnNode t)
                BeltRenderer.render(be, ShaftRenderer.axle(t.axis()), t.angle(pt) / GEAR, t.speed(pt), pt, ps, buf, overlay);
            else BeltRenderer.render(be, w, pt, ps, buf, overlay);
        }
        @Override public boolean shouldRenderOffScreen(BeltPostBlockEntity be) { return !be.links().isEmpty(); }
        @Override public int getViewDistance() { return 96; }
    }

    /** A post's forks, turned to face their belts. They hold the pulleys by the ends of the axle, so nothing is in a belt's way. */
    private static void forks(BeltPostBlockEntity be, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        var forks = Belts.forks(be.getLevel(), be.getBlockPos(), be, null);
        if (forks.isEmpty()) forks = java.util.List.of(new Belts.Fork(new Vec3(1, 0, 0), java.util.List.of(0)));
        for (int t = 0; t < forks.size(); t++) {
            var f = forks.get(t); int n = f.belts().size(); boolean last = t == forks.size() - 1;
            ps.pushPose();
            ps.translate(0.5, Belts.FORK + t * Belts.TIER, 0.5);
            ps.mulPose(new Quaternionf().rotationTo(new Vector3f(0, 0, -1), new Vector3f((float) f.axle().x, 0, (float) f.axle().z)));
            for (int k = 0; k < n; k++) piece(be, ps, buf, light, overlay, FORK_BAR, 0, (k - (n - 1) / 2.0) * Belts.STEP, false);
            for (int side = -1; side <= 1; side += 2) piece(be, ps, buf, light, overlay, last ? FORK_ARM : FORK_ARM_TALL, 0, side * (n * Belts.STEP / 2 + 0.5 / 16), side > 0);
            if (!last) for (int k = 0; k < n; k++) piece(be, ps, buf, light, overlay, FORK_BAR, 15 / 16.0, (k - (n - 1) / 2.0) * Belts.STEP, false);
            ps.popPose();
        }
    }
    private static void piece(BeltPostBlockEntity be, PoseStack ps, MultiBufferSource buf, int light, int overlay, ResourceLocation model, double up, double along, boolean turned) {
        ps.pushPose();
        ps.translate(0, up, along);
        if (turned) ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180));
        ps.translate(-0.5, -0.5, -0.5);
        MachineRenderers.model(ps, buf, model, be.getBlockState(), light, overlay);
        ps.popPose();
    }

    private static void pulley(BlockState state, Level level, PoseStack ps, MultiBufferSource buf, int overlay, Vec3 at, Vec3 axle, Direction out, double turn, Vec3 world) {
        int light = LevelRenderer.getLightColor(level, BlockPos.containing(world));
        if (out != null) {
        ps.pushPose();                                            // the arm that holds it, standing off the face
        ps.translate(at.x, at.y, at.z);
        ps.mulPose(new Quaternionf().rotationTo(new Vector3f(0, 0, -1), out.step()));
        ps.translate(-0.5, -0.5, -0.5);
        MachineRenderers.model(ps, buf, BRACKET, state, light, overlay);
        ps.popPose();
        }
        ps.pushPose();                                            // drawn facing north, so its axle starts along z
        ps.translate(at.x, at.y, at.z);
        ps.mulPose(new Quaternionf().rotationTo(new Vector3f(0, 0, -1), new Vector3f((float) axle.x, (float) axle.y, (float) axle.z)));
        ps.mulPose(com.mojang.math.Axis.ZP.rotationDegrees((float) (turn % 360)));
        ps.translate(-0.5, -0.5, -0.5);
        MachineRenderers.model(ps, buf, PULLEY, state, light, overlay);
        ps.popPose();
    }

    /** One loop: along the first strand, round the far pulley, back along the second, round the near one. */
    private static void leather(Level level, BlockPos o, PoseStack ps, MultiBufferSource buf, int overlay, Vec3 a, Vec3 c, Vec3 axle, double slid, double speed, double time, int rgb) {
        Vec3 run = c.subtract(a); double len = run.length(); Vec3 u = run.scale(1 / len), n = axle.cross(u);      // n: outwards from the first strand
        boolean firstUp = n.y >= 0; double go = Math.min(1, Math.abs(speed) / 4);
        // slack: the strand coming back hangs (about 3 pixels over 5 blocks) and swings as it runs; the pulled one only dips
        double hang = Belts.hang(len);
        VertexConsumer vc = buf.getBuffer(LEATHER); Matrix4f m = ps.last().pose(); Matrix3f nm = ps.last().normal();
        int k = Math.max(2, (int) Math.ceil(len * 2));
        double at = -(slid % 1);                                      // the pattern moves along the loop with the pulleys
        Vec3 prev = null, prevN = null;
        java.util.List<Vec3> pts = new java.util.ArrayList<>(), outs = new java.util.ArrayList<>();
        for (int side = 0; side < 2; side++) {
            Vec3 s = side == 0 ? a : c, d = side == 0 ? u : u.scale(-1), w = side == 0 ? n : n.scale(-1);
            boolean hangs = side == 0 ? !firstUp : firstUp;        // the lower strand hangs
            for (int i = 0; i <= k; i++) {
                double t = i / (double) k, bow = 4 * t * (1 - t);
                double y = hangs ? -hang * bow * (1 + go * 0.18 * Math.sin(time * 0.35)) + go * 0.012 * bow * Math.sin(time * 0.9 - t * 11)
                        : -hang * bow * (0.45 - 0.25 * go) + go * 0.008 * bow * Math.sin(time * 1.3 + t * 9);
                pts.add(s.add(d.scale(len * t)).add(w.scale(R)).add(0, y, 0)); outs.add(w);
            }
            for (int i = 1; i < 6; i++) {                          // round the pulley at the end of this strand
                double q = Math.PI * i / 6; Vec3 r = w.scale(Math.cos(q)).add(d.scale(Math.sin(q)));
                pts.add((side == 0 ? c : a).add(r.scale(R))); outs.add(r);
            }
        }
        pts.add(pts.get(0)); outs.add(outs.get(0));
        for (int i = 1; i < pts.size(); i++) {
            prev = pts.get(i - 1); prevN = outs.get(i - 1); Vec3 q = pts.get(i), qn = outs.get(i);
            double step = q.distanceTo(prev);
            int light = LevelRenderer.getLightColor(level, BlockPos.containing(o.getX() + (q.x + prev.x) / 2, o.getY() + (q.y + prev.y) / 2, o.getZ() + (q.z + prev.z) / 2));
            strip(vc, m, nm, light, overlay, prev, q, prevN, qn, axle, at, at + step, rgb);
            at += step;
        }
    }

    private static void strip(VertexConsumer vc, Matrix4f m, Matrix3f nm, int light, int overlay, Vec3 p, Vec3 q, Vec3 pn, Vec3 qn, Vec3 ax, double u0, double u1, int rgb) {
        Vec3 w = ax.scale(HALF), po = p.add(pn.scale(THICK)), qo = q.add(qn.scale(THICK));
        float a = (float) u0, b = (float) u1;                     // the texture is 16 pixels, one block, long
        quad(vc, m, nm, light, overlay, pn, po.subtract(w), po.add(w), qo.add(w), qo.subtract(w), a, b, 0, .75f, rgb);
        quad(vc, m, nm, light, overlay, pn.scale(-1), p.add(w), p.subtract(w), q.subtract(w), q.add(w), a, b, 0, .75f, rgb);
        quad(vc, m, nm, light, overlay, ax, po.add(w), p.add(w), q.add(w), qo.add(w), a, b, .75f, 1, rgb);
        quad(vc, m, nm, light, overlay, ax.scale(-1), p.subtract(w), po.subtract(w), qo.subtract(w), q.subtract(w), a, b, .75f, 1, rgb);
    }
    private static void quad(VertexConsumer vc, Matrix4f m, Matrix3f nm, int light, int overlay, Vec3 n, Vec3 a, Vec3 b, Vec3 c, Vec3 d, float u0, float u1, float v0, float v1, int rgb) {
        put(vc, m, nm, light, overlay, n, a, u0, v0, rgb); put(vc, m, nm, light, overlay, n, b, u0, v1, rgb);
        put(vc, m, nm, light, overlay, n, c, u1, v1, rgb); put(vc, m, nm, light, overlay, n, d, u1, v0, rgb);
    }
    private static void put(VertexConsumer vc, Matrix4f m, Matrix3f nm, int light, int overlay, Vec3 n, Vec3 p, float u, float v, int rgb) {
        vc.vertex(m, (float) p.x, (float) p.y, (float) p.z).color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, 255).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
                .normal(nm, (float) n.x, (float) n.y, (float) n.z).endVertex();
    }
}
