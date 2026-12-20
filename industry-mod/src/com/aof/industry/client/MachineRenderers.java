package com.aof.industry.client;

import com.aof.industry.machine.HearthSmelterBlockEntity;
import com.aof.industry.machine.MachineBlock;
import com.aof.industry.machine.MechanicalPressBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;

/** Moving parts: the press head and both machines' gears are separate models drawn here, smoothly between ticks. */
public final class MachineRenderers {
    private MachineRenderers() {}
    public static final ResourceLocation PRESS_HEAD = new ResourceLocation("aof_industry", "block/mechanical_press_head");
    public static final ResourceLocation PRESS_WHEEL = new ResourceLocation("aof_industry", "block/mechanical_press_wheel");
    public static final ResourceLocation SMELTER_GEAR = new ResourceLocation("aof_industry", "block/hearth_smelter_gear");

    static float yRot(Direction f) { return switch (f) { case EAST -> 90; case SOUTH -> 180; case WEST -> 270; default -> 0; }; }

    static void model(PoseStack pose, MultiBufferSource buf, ResourceLocation id, BlockState state, int light, int overlay) {
        BakedModel m = Minecraft.getInstance().getModelManager().getModel(id);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(pose.last(), buf.getBuffer(RenderType.cutout()),
                state, m, 1f, 1f, 1f, light, overlay, ModelData.EMPTY, RenderType.cutout());
    }

    /** A model drawn in pale tones, coloured {@code rgb} (its faces carry a tint index). */
    static void metal(PoseStack pose, MultiBufferSource buf, ResourceLocation id, BlockState state, float[] rgb, int light, int overlay) {
        BakedModel m = Minecraft.getInstance().getModelManager().getModel(id);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(pose.last(), buf.getBuffer(RenderType.cutout()),
                state, m, rgb[0], rgb[1], rgb[2], light, overlay, ModelData.EMPTY, RenderType.cutout());
    }

    /** Turn to the block's facing about the block centre (models are drawn facing north). */
    static void face(PoseStack pose, BlockState state) {
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-yRot(state.getValue(MachineBlock.FACING))));
        pose.translate(-0.5, 0, -0.5);
    }

    /** Spin a gear model about the X axis through (16, cy, cz) in model pixels. */
    static void spin(PoseStack pose, double cy, double cz, float degrees) {
        pose.translate(1, cy / 16, cz / 16);
        pose.mulPose(Axis.XP.rotationDegrees(degrees));
        pose.translate(-1, -cy / 16, -cz / 16);
    }

    public static final class Press implements BlockEntityRenderer<MechanicalPressBlockEntity> {
        public Press(BlockEntityRendererProvider.Context ctx) {}

        @Override
        public void render(MechanicalPressBlockEntity be, float pt, PoseStack pose, MultiBufferSource buf, int light, int overlay) {
            BlockState state = be.getBlockState();
            var mo = be.motion;
            float drop = (float) mo.ram(pt, 3);
            // the frame's shudder on impact is detail: only at Full detail and within the effect distance
            float shake = ClientConfig.fullDetail(be.getBlockPos()) ? (float) mo.shake(pt) : 0f;
            pose.pushPose();
            face(pose, state);
            pose.translate(shake / 16.0, 0, 0);          // the frame shudders for a moment on impact
            // the item resting on the bed, flattened once the head comes down on it
            ItemStack item = be.shownItem();
            if (!item.isEmpty()) {
                boolean squashed = mo.pressing(pt);
                pose.pushPose();
                pose.translate(8 / 16.0, 4.5 / 16.0 + 0.002, 8 / 16.0);
                pose.mulPose(Axis.XP.rotationDegrees(90));
                float sc = 0.42f;
                if (squashed) pose.scale(sc * 1.18f, sc * 1.18f, sc * 0.35f); else pose.scale(sc, sc, sc);
                Minecraft.getInstance().getItemRenderer().renderStatic(item, ItemDisplayContext.FIXED, light, overlay, pose, buf, be.getLevel(), 0);
                pose.popPose();
            }
            // head and its rod
            pose.pushPose();
            pose.translate(0, -drop / 16.0, 0);
            model(pose, buf, PRESS_HEAD, state, light, overlay);
            pose.popPose();
            // the hand-wheel on the screw is a flywheel: spins up, coasts down, stutters as the platen lands
            float angle = (float) mo.flywheel.angle(pt);
            pose.pushPose();
            pose.translate(0.5, 0, 0.5);
            pose.mulPose(Axis.YP.rotationDegrees(angle));
            pose.translate(-0.5, 0, -0.5);
            model(pose, buf, PRESS_WHEEL, state, light, overlay);
            pose.popPose();
            pose.popPose();
        }
    }

    public static final class Smelter implements BlockEntityRenderer<HearthSmelterBlockEntity> {
        public Smelter(BlockEntityRendererProvider.Context ctx) {}

        @Override
        public void render(HearthSmelterBlockEntity be, float pt, PoseStack pose, MultiBufferSource buf, int light, int overlay) {
            BlockState state = be.getBlockState();
            pose.pushPose();
            face(pose, state);
            spin(pose, 7, 8, (float) be.motion.flywheel.angle(pt));
            model(pose, buf, SMELTER_GEAR, state, light, overlay);
            pose.popPose();
        }
    }
}
