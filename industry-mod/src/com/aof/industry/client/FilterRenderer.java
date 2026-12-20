package com.aof.industry.client;

import com.aof.industry.filter.ItemFilter;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** The Item Filter as it's clipped on: an iron gate over a belt's start, or a grate and tag on a pipe end, each showing its items.
 *  More items than fit take turns, a group every two seconds. */
public final class FilterRenderer {
    private FilterRenderer() {}
    public static final ResourceLocation GATE = new ResourceLocation("aof_industry", "block/item_filter_belt"),
            GRATE = new ResourceLocation("aof_industry", "block/item_filter_pipe");

    /** Turn the pose so the model's north side faces {@code d}. */
    private static void face(PoseStack ps, Direction d) {
        ps.translate(0.5, 0.5, 0.5);
        if (d == Direction.UP) ps.mulPose(Axis.XP.rotationDegrees(90));
        else if (d == Direction.DOWN) ps.mulPose(Axis.XP.rotationDegrees(-90));
        else ps.mulPose(Axis.YP.rotationDegrees(180 - d.toYRot()));
        ps.translate(-0.5, -0.5, -0.5);
    }

    public static void gate(PoseStack ps, MultiBufferSource buf, BlockState state, Direction in, ItemFilter f, long time, int light, int overlay) {
        ps.pushPose(); face(ps, in);
        MachineRenderers.model(ps, buf, GATE, state, light, overlay);
        icons(ps, buf, f, time, 3, new double[]{4, 8, 12}, 16.5, 1.45, 2.55, 4, light);
        ps.popPose();
    }
    public static void grate(PoseStack ps, MultiBufferSource buf, BlockState state, Direction end, ItemFilter f, long time, int light, int overlay) {
        ps.pushPose(); face(ps, end);
        MachineRenderers.model(ps, buf, GRATE, state, light, overlay);
        icons(ps, buf, f, time, 2, new double[]{6, 10}, 16, 0.95, 2.05, 3.5, light);
        ps.popPose();
    }

    /** The items on both faces of a plate whose faces sit at {@code front} and {@code back} (pixels, along z). */
    private static void icons(PoseStack ps, MultiBufferSource buf, ItemFilter f, long time, int fit, double[] xs, double y, double front, double back, double size, int light) {
        var items = f.items(); if (items.isEmpty()) return;
        int groups = (items.size() + fit - 1) / fit, g = (int) (time / 40 % groups), from = g * fit;
        var r = Minecraft.getInstance().getItemRenderer(); var level = Minecraft.getInstance().level;
        int n = Math.min(fit, items.size() - from);
        for (int i = 0; i < n; i++) {
            ItemStack s = new ItemStack(items.get(from + i));
            double x = n == fit ? xs[i] : 8 + (i - (n - 1) / 2.0) * (xs[1] - xs[0]);        // fewer than fit: centred
            for (int side = 0; side < 2; side++) {
                ps.pushPose();
                ps.translate(x / 16, y / 16, (side == 0 ? front : back) / 16);
                if (side == 0) ps.mulPose(Axis.YP.rotationDegrees(180));
                float k = (float) (size / 16); ps.scale(k, k, 0.002f);
                r.renderStatic(s, ItemDisplayContext.GUI, light, OverlayTexture.NO_OVERLAY, ps, buf, level, 0);
                ps.popPose();
            }
        }
    }
}
