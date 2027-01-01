package com.aof.industry.client;

import com.aof.industry.decor.Pieces;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.time.LocalTime;

/** What moves on the Wall Clock, and the tools on the Tool Rack. */
public final class PieceRenderers {
    private PieceRenderers() {}
    private static ResourceLocation id(String s) { return new ResourceLocation("aof_industry", "block/" + s); }
    static final ResourceLocation HOUR = id("wall_clock_hour"), MINUTE = id("wall_clock_minute"), PENDULUM = id("wall_clock_pendulum"), DISC = id("wall_clock_disc");
    static final ResourceLocation[] MODELS = {HOUR, MINUTE, PENDULUM, DISC};
    private static void face(PoseStack ps, BlockState s) { ps.translate(.5, 0, .5); ps.mulPose(Axis.YP.rotationDegrees(180 - s.getValue(HorizontalDirectionalBlock.FACING).toYRot())); ps.translate(-.5, 0, -.5); }

    public static final class Clock implements BlockEntityRenderer<Pieces.WallClockEntity> {
        public Clock(BlockEntityRendererProvider.Context c) {}
        /** Clockwise as you look at the face, about its middle (8, y). The face looks north, so your clockwise is the axis's own. */
        private static void part(PoseStack ps, MultiBufferSource buf, ResourceLocation m, BlockState s, int light, int over, double deg, float y) {
            ps.pushPose(); ps.translate(.5, y / 16, 0); ps.mulPose(Axis.ZP.rotationDegrees((float) deg)); ps.translate(-.5, -y / 16, 0); MachineRenderers.model(ps, buf, m, s, light, over); ps.popPose();
        }
        /** How far through the minute a hand that steps has got: it jumps the last tenth of a second and settles with a small bounce. */
        private static double step(double frac) { double t = (frac - .9) / .1; return t <= 0 ? 0 : 1 - Math.pow(1 - t, 3) + .25 * Math.sin(t * Math.PI) * (1 - t); }
        @Override public void render(Pieces.WallClockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int over) {
            BlockState s = be.getBlockState(); if (be.getLevel() == null) return;
            ps.pushPose(); face(ps, s);
            if (s.getValue(Pieces.WallClock.GAME)) part(ps, buf, DISC, s, light, over, be.getLevel().getTimeOfDay(pt) * 360, 10);
            else {
                LocalTime t = LocalTime.now(); double sec = t.getSecond() + t.getNano() / 1e9, min = t.getMinute() + step(sec / 60 > .9983 ? .9 + (sec / 60 - .9983) * 58 : 0);
                part(ps, buf, HOUR, s, light, over, (t.getHour() % 12 + t.getMinute() / 60.0) * 30, 10); part(ps, buf, MINUTE, s, light, over, min * 6, 10);
            }
            part(ps, buf, PENDULUM, s, light, over, 11 * Math.sin(Util.getMillis() / 1000.0 * Math.PI), 9);                       // a two-second swing, as a longcase clock's
            ps.popPose();
        }
    }

    public static final class Rack implements BlockEntityRenderer<Pieces.ToolRackEntity> {
        private static final float[] X = {4.75f, 12.5f, 20.5f, 27.75f};
        public Rack(BlockEntityRendererProvider.Context c) {}
        @Override public void render(Pieces.ToolRackEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int over) {
            ps.pushPose(); face(ps, be.getBlockState());
            for (int i = 0; i < 4; i++) {
                ItemStack t = be.tools.get(i); if (t.isEmpty()) continue;
                boolean blade = t.getItem() instanceof net.minecraft.world.item.SwordItem || t.is(net.minecraft.tags.ItemTags.SWORDS); float size = blade ? 12.5f : 11, y = blade ? 9.65f : 7.9f;
                ps.pushPose(); ps.translate(X[i] / 16, y / 16, 12.5 / 16); ps.mulPose(Axis.ZP.rotationDegrees(blade ? 135 : -45)); ps.scale(size / 16, size / 16, size / 16);
                Minecraft.getInstance().getItemRenderer().renderStatic(t, ItemDisplayContext.FIXED, light, over, ps, buf, be.getLevel(), i); ps.popPose();
            }
            ps.popPose();
        }
    }
}
