package com.aof.industry.client;

import com.aof.industry.anim.ArmMotion;
import com.aof.industry.arm.TransferArmBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.BlockState;

/** The Transfer Arm's moving parts, posed by {@link ArmMotion} (the approved beat sheet), every frame. Pixel maths follow
 *  tools/industry_art/arm/preview.py so the game matches the preview. */
public final class TransferArmRenderer implements BlockEntityRenderer<TransferArmBlockEntity> {
    private static ResourceLocation m(String n) { return new ResourceLocation("aof_industry", "block/transfer_arm_" + n); }
    public static final ResourceLocation TURRET = m("turret"), GEAR = m("gear"), UPPER = m("upper"), KNUCKLE = m("knuckle"), FORE = m("fore"),
            HOUSING = m("housing"), JAW = m("jaw"), CYLINDER = m("cylinder"), ROD = m("rod");
    public static final ResourceLocation[] MODELS = {TURRET, GEAR, UPPER, KNUCKLE, FORE, HOUSING, JAW, CYLINDER, ROD};
    public TransferArmRenderer(BlockEntityRendererProvider.Context c) {}
    @Override public int getViewDistance() { return 64; }

    @Override public void render(TransferArmBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        var level = be.getLevel(); if (level == null) return;
        BlockState st = be.getBlockState(); float t = be.swing(pt);
        ArmMotion.Pose p = t < 0 ? ArmMotion.idle(level.getGameTime(), pt) : ArmMotion.at(t);
        ps.pushPose();
        ps.translate(0.5, 0, 0.5); ps.mulPose(Axis.YP.rotationDegrees(180 - be.front().toYRot()));      // its front to the model's north
        ps.mulPose(Axis.YP.rotationDegrees((float) -p.yaw())); ps.translate(-0.5, 0, -0.5);              // the turret's turn
        MachineRenderers.model(ps, buf, TURRET, st, light, overlay);

        double sh = Math.toRadians(p.shoulder()), el = Math.toRadians(p.elbow());
        double[] S = {8, ArmMotion.SHOULDER_Y + 1, 8};
        double[] E = {8, S[1] + ArmMotion.UPPER * Math.sin(sh), S[2] - ArmMotion.UPPER * Math.cos(sh)};
        double[] W = {8, E[1] + ArmMotion.FORE * Math.sin(el), E[2] - ArmMotion.FORE * Math.cos(el)};
        for (int side = -1; side <= 1; side += 2) part(ps, buf, GEAR, st, light, overlay, 8 + side * 4.75, S[1], S[2], p.shoulder() * 2, 0, false);
        part(ps, buf, UPPER, st, light, overlay, S[0], S[1], S[2], p.shoulder(), 0, false);
        // the steam piston, from the back of the turret to the underside of the upper arm
        double[] a0 = {8, 6, 11}, a1 = {8, S[1] - 1.5 * Math.cos(sh) + 5 * Math.sin(sh), S[2] - 1.5 * Math.sin(sh) - 5 * Math.cos(sh)};
        double dy = a1[1] - a0[1], dz = a1[2] - a0[2], L = Math.hypot(dy, dz), pitch = Math.toDegrees(Math.atan2(dy, -dz));
        stretch(ps, buf, CYLINDER, st, light, overlay, a0, pitch, L * 0.55);
        stretch(ps, buf, ROD, st, light, overlay, a0, pitch, L);
        part(ps, buf, KNUCKLE, st, light, overlay, E[0], E[1], E[2], p.shoulder(), 0, false);
        part(ps, buf, FORE, st, light, overlay, E[0], E[1], E[2], p.elbow(), 0, false);
        // the wrist hangs from the forearm: it swings against each turn and tips as it rises and falls (ArmMotion's follow-through)
        ps.pushPose(); ps.translate(W[0] / 16, W[1] / 16, W[2] / 16);
        ps.mulPose(Axis.ZP.rotationDegrees((float) p.sway())); ps.mulPose(Axis.XP.rotationDegrees((float) p.tilt()));
        ps.translate(-W[0] / 16, -W[1] / 16, -W[2] / 16);
        part(ps, buf, HOUSING, st, light, overlay, W[0], W[1], W[2], 0, 0, false);
        for (int side = -1; side <= 1; side += 2) part(ps, buf, JAW, st, light, overlay, W[0], W[1] - 3.5, W[2] + side * 1.6, -side * p.jaws(), 0, side < 0);
        if (!be.held().isEmpty()) {
            ps.pushPose(); ps.translate(W[0] / 16, (W[1] - 3.5 - ArmMotion.HAND * 0.6) / 16, W[2] / 16);
            ps.mulPose(Axis.YP.rotationDegrees(90)); ps.scale(0.3f, 0.3f, 0.3f);
            Minecraft.getInstance().getItemRenderer().renderStatic(be.held(), ItemDisplayContext.FIXED, light, overlay, ps, buf, level, 0);
            ps.popPose();
        }
        ps.popPose();
        ps.popPose();
    }
    /** A part whose pivot (model 8,8,8) sits at x,y,z pixels, pitched about x; {@code mirror} turns it round to face the other way. */
    private static void part(PoseStack ps, MultiBufferSource buf, ResourceLocation id, BlockState st, int light, int overlay, double x, double y, double z, double pitch, double unused, boolean mirror) {
        ps.pushPose(); ps.translate(x / 16, y / 16, z / 16);
        ps.mulPose(Axis.XP.rotationDegrees((float) pitch)); if (mirror) ps.mulPose(Axis.YP.rotationDegrees(180));
        ps.translate(-0.5, -0.5, -0.5); MachineRenderers.model(ps, buf, id, st, light, overlay); ps.popPose();
    }
    /** A 16-long part laid from {@code from}, pitched up by {@code pitch}, stretched to {@code len} pixels. */
    private static void stretch(PoseStack ps, MultiBufferSource buf, ResourceLocation id, BlockState st, int light, int overlay, double[] from, double pitch, double len) {
        ps.pushPose(); ps.translate(from[0] / 16, from[1] / 16, from[2] / 16);
        ps.mulPose(Axis.XP.rotationDegrees((float) pitch)); ps.scale(1, 1, (float) (len / 16));
        ps.translate(-0.5, -0.5, -0.5); MachineRenderers.model(ps, buf, id, st, light, overlay); ps.popPose();
    }
}
