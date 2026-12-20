package com.aof.industry.client;

import com.aof.industry.anim.CrankMotion;
import com.aof.industry.crank.HandCrankBlock;
import com.aof.industry.crank.HandCrankBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/**
 * Turns the crank's arm and handle (model block/hand_crank_arm, drawn facing north) about the hub, interpolated every
 * frame: the previous turns' full steps plus the current turn's eased progress (anim/CrankMotion's beat sheet).
 */
public class HandCrankRenderer implements BlockEntityRenderer<HandCrankBlockEntity> {
    public static final ResourceLocation ARM = new ResourceLocation("aof_industry", "block/hand_crank_arm");

    public HandCrankRenderer(BlockEntityRendererProvider.Context c) {}

    @Override
    public void render(HandCrankBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        if (be.getLevel() == null) return;
        double dt = be.getLevel().getGameTime() + pt - be.lastTurn;
        double angle = (be.turns - 1) * CrankMotion.STEP + CrankMotion.STEP * CrankMotion.turn(dt);
        if (be.turns == 0) angle = 0;
        ps.pushPose();
        ps.translate(0.5, 0.5, 0.5);
        switch (be.getBlockState().getValue(HandCrankBlock.FACING)) {
            case SOUTH -> ps.mulPose(Axis.YP.rotationDegrees(180));
            case EAST -> ps.mulPose(Axis.YP.rotationDegrees(-90));
            case WEST -> ps.mulPose(Axis.YP.rotationDegrees(90));
            case UP -> ps.mulPose(Axis.XP.rotationDegrees(90));
            case DOWN -> ps.mulPose(Axis.XP.rotationDegrees(-90));
            default -> {}
        }
        ps.mulPose(Axis.ZP.rotationDegrees((float) -(angle % 360)));    // clockwise, as seen from in front
        ps.translate(-0.5, -0.5, -0.5);
        MachineRenderers.model(ps, buf, ARM, be.getBlockState(), light, overlay);
        ps.popPose();
    }
}
