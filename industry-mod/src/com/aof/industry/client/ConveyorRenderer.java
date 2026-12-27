package com.aof.industry.client;

import com.aof.industry.conveyor.BeltMesh;
import com.aof.industry.conveyor.BeltPath;
import com.aof.industry.conveyor.ConveyorBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/** The belt's slats and what rides on it, both moving a pixel a tick, the leather's own speed. */
public final class ConveyorRenderer implements BlockEntityRenderer<ConveyorBlockEntity> {
    private static final double SLATS = 40 * 40;
    public ConveyorRenderer(BlockEntityRendererProvider.Context c) {}
    @Override public int getViewDistance() { return 64; }

    @Override public void render(ConveyorBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        var level = be.getLevel(); if (level == null) return;
        Direction f = be.facing(); int s = be.shape();
        if (BeltPath.slopeUp(s) || BeltPath.slopeDown(s)) light = Math.max(light, LevelRenderer.getLightColor(level, be.getBlockPos().above()));
        if (Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(be.getBlockPos().getCenter()) < SLATS) {
            VertexConsumer vc = buf.getBuffer(RenderType.solid()); TextureAtlasSprite t = ConveyorModel.sprite(ConveyorModel.FRAME); Matrix4f m = ps.last().pose(); Matrix3f nm = ps.last().normal();
            for (var q : BeltMesh.slats(s, (level.getGameTime() % 8 + pt) % 8)) {
                double[] n = ConveyorModel.turn(f, q.n()[0], q.n()[2]); float k = level.getShade(Direction.getNearest(n[0], q.n()[1], n[1]), true);
                for (int i = 0; i < 4; i++) {
                    double[] p = ConveyorModel.turn(f, q.p()[i][0] - 8, q.p()[i][2] - 8);
                    vc.vertex(m, (float) (p[0] + 8) / 16, (float) q.p()[i][1] / 16, (float) (p[1] + 8) / 16).color(k, k, k, 1).uv(t.getU(q.uv()[i][0]), t.getV(q.uv()[i][1])).uv2(light).normal(nm, (float) n[0], (float) q.n()[1], (float) n[1]).endVertex();
                }
            }
        }
        // a short chute down the side into each chest beside the belt (walkthrough, 23 Dec; owner, 26 Dec: chests without a filter too)
        if (BeltPath.flat(s)) for (int k = BeltPath.LEFT; k <= BeltPath.RIGHT; k++) if (be.feeds(k)) {
            double dz = chuteShift(be, f, k);
            if (!Double.isNaN(dz)) chute(ps, buf.getBuffer(RenderType.solid()), f, k == BeltPath.LEFT, light, dz);
        }
        if (be.rides().isEmpty()) return;
        var items = Minecraft.getInstance().getItemRenderer();
        ps.pushPose();
        ps.translate(0.5, 0, 0.5); ps.mulPose(Axis.YP.rotationDegrees(f == Direction.WEST ? -90 : f == Direction.NORTH ? 180 : f == Direction.EAST ? 90 : 0)); ps.translate(-0.5, 0, -0.5);
        for (var r : be.rides()) {
            BeltPath.Spot a = be.path(r).at(r.moved ? r.pos - 1 + pt : r.pos); boolean block = items.getModel(r.stack, level, null, 0).isGui3d(); int copies = r.stack.getCount() > 16 ? 3 : r.stack.getCount() > 1 ? 2 : 1;
            for (int i = 0; i < copies; i++) {
                double up = (block ? 3 + i * 1.6 : 1.3 + i * 0.6) / 16, over = i == 0 ? 0 : (i == 1 ? 0.7 : -0.6) / 16;
                ps.pushPose();
                ps.translate(a.p()[0] / 16 + a.n()[0] * up + a.w()[0] * over, a.p()[1] / 16 + a.n()[1] * up, a.p()[2] / 16 + a.n()[2] * up + a.w()[2] * over);
                // lying on its back: its top towards where it's going, its face out of the belt
                ps.mulPose(new Quaternionf().setFromNormalized(new Matrix3f((float) -a.w()[0], (float) -a.w()[1], (float) -a.w()[2], (float) a.t()[0], (float) a.t()[1], (float) a.t()[2], (float) -a.n()[0], (float) -a.n()[1], (float) -a.n()[2])));
                float k = block ? 0.45f : 0.4f; ps.scale(k, k, k);
                items.renderStatic(r.stack, ItemDisplayContext.FIXED, light, overlay, ps, buf, level, r.id + i);
                ps.popPose();
            }
        }
        ps.popPose();
    }

    /** The chute: a tilted plate from the belt's edge up into the chest's side, with two low cheeks, in the belt's own frame. Drawn in
     *  the belt's frame of reference (running south; +x is its left). */
    private static void chute(PoseStack ps, VertexConsumer vc, Direction f, boolean left, int light, double dz) {
        TextureAtlasSprite t = ConveyorModel.sprite(ConveyorModel.FRAME);
        double x0 = left ? 12.5 : 0, x1 = left ? 16 : 3.5;
        box(ps, vc, t, f, x0, 6, 4.5 + dz, x1, 6.8, 11.5 + dz, light);                       // the plate on the belt's rim
        double wall = left ? 15 : 0;
        box(ps, vc, t, f, wall, 6, 4.5 + dz, wall + 1, 10, 11.5 + dz, light);                // the lip against the chest
        box(ps, vc, t, f, x0, 6, 4 + dz, x1, 8, 4.5 + dz, light);                            // cheeks either side
        box(ps, vc, t, f, x0, 6, 11.5 + dz, x1, 8, 12 + dz, light);
    }
    /** Owner, 25 Dec: one chute per double chest, in its middle. When the chest beside this belt is half of a double chest lying
     *  along the belt, and the other half is beside the next belt too, only the back half's belt draws it, half a block forward
     *  (on the seam between the halves); the other draws none (NaN). Otherwise 0: the chute where it always was. */
    private static double chuteShift(ConveyorBlockEntity be, Direction f, int k) {
        var level = be.getLevel(); if (level == null) return 0;
        Direction side = com.aof.industry.conveyor.ConveyorRules.side(f, k);
        net.minecraft.core.BlockPos q = be.getBlockPos().relative(side);
        var st = level.getBlockState(q);
        if (!(st.getBlock() instanceof net.minecraft.world.level.block.ChestBlock) || st.getValue(net.minecraft.world.level.block.ChestBlock.TYPE) == net.minecraft.world.level.block.state.properties.ChestType.SINGLE) return 0;
        Direction cd = net.minecraft.world.level.block.ChestBlock.getConnectedDirection(st);
        if (cd.getAxis() != f.getAxis()) return 0;
        var next = level.getBlockEntity(be.getBlockPos().relative(cd));
        if (!(next instanceof ConveyorBlockEntity nb) || nb.facing() != f || !nb.feeds(k)) return 0;   // the other half has no belt beside it
        return cd == f ? 8 : Double.NaN;
    }
    /** An axis-aligned box in pixels, turned with the belt. */
    private static void box(PoseStack ps, VertexConsumer vc, TextureAtlasSprite t, Direction f, double x0, double y0, double z0, double x1, double y1, double z1, int light) {
        Matrix4f m = ps.last().pose(); Matrix3f nm = ps.last().normal();
        double[][][] faces = {
            {{x0, y1, z0}, {x0, y1, z1}, {x1, y1, z1}, {x1, y1, z0}, {0, 1, 0}},
            {{x0, y0, z1}, {x0, y0, z0}, {x1, y0, z0}, {x1, y0, z1}, {0, -1, 0}},
            {{x0, y0, z0}, {x0, y1, z0}, {x1, y1, z0}, {x1, y0, z0}, {0, 0, -1}},
            {{x1, y0, z1}, {x1, y1, z1}, {x0, y1, z1}, {x0, y0, z1}, {0, 0, 1}},
            {{x0, y0, z1}, {x0, y1, z1}, {x0, y1, z0}, {x0, y0, z0}, {-1, 0, 0}},
            {{x1, y0, z0}, {x1, y1, z0}, {x1, y1, z1}, {x1, y0, z1}, {1, 0, 0}}};
        for (double[][] q : faces) {
            double[] n = ConveyorModel.turn(f, q[4][0], q[4][2]);
            float k = q[4][1] > 0 ? 1f : q[4][1] < 0 ? .5f : q[4][0] != 0 ? .6f : .8f;
            for (int i = 0; i < 4; i++) {
                double[] p = ConveyorModel.turn(f, q[i][0] - 8, q[i][2] - 8);
                // texture: the frame's own pixels, laid on by the face's two in-plane axes
                double u = q[4][0] != 0 ? q[i][2] : q[i][0], v = q[4][1] != 0 ? q[i][2] : 16 - q[i][1];
                vc.vertex(m, (float) (p[0] + 8) / 16, (float) q[i][1] / 16, (float) (p[1] + 8) / 16).color(k, k, k, 1f).uv(t.getU(u), t.getV(v)).uv2(light).normal(nm, (float) n[0], (float) q[4][1], (float) n[1]).endVertex();
            }
        }
    }
}
