package com.aof.industry.client;

import com.aof.industry.wheel.WaterWheelBlock;
import com.aof.industry.wheel.WaterWheelBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/**
 * Turns the wheel (model block/water_wheel_wheel, drawn facing north) about its axle, interpolated every frame between
 * the client ticks that advance it (anim/WheelMotion). The trestle is the block's own still model. Its Drive Belts are drawn by
 * BeltRenderer.
 */
public class WaterWheelRenderer implements BlockEntityRenderer<WaterWheelBlockEntity> {
    public static final ResourceLocation WHEEL = new ResourceLocation("aof_industry", "block/water_wheel_wheel");

    public WaterWheelRenderer(BlockEntityRendererProvider.Context c) {}

    @Override
    public void render(WaterWheelBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        if (be.getLevel() == null) return;
        double angle = be.prevAngle + (be.angle - be.prevAngle) * pt;
        ps.pushPose();
        ps.translate(0.5, 0.5, 0.5);
        switch (be.getBlockState().getValue(WaterWheelBlock.FACING)) {
            case SOUTH -> ps.mulPose(Axis.YP.rotationDegrees(180));
            case EAST -> ps.mulPose(Axis.YP.rotationDegrees(-90));
            case WEST -> ps.mulPose(Axis.YP.rotationDegrees(90));
            default -> {}
        }
        ps.mulPose(Axis.ZP.rotationDegrees((float) angle));    // clockwise, as seen from in front
        ps.translate(-0.5, -0.5, -0.5);
        MachineRenderers.model(ps, buf, WHEEL, be.getBlockState(), light, overlay);
        ps.popPose();
        BeltRenderer.render(be, be, pt, ps, buf, overlay);
    }
    @Override public boolean shouldRenderOffScreen(WaterWheelBlockEntity be) { return !be.links().isEmpty(); }
    @Override public int getViewDistance() { return 96; }
}
