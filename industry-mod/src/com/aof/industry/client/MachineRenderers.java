package com.aof.industry.client;

import com.aof.industry.machine.HearthSmelterBlockEntity;
import com.aof.industry.machine.MachineBlock;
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

/** Moving parts: the smelter's gear is a separate model drawn here, smoothly between ticks. */
public final class MachineRenderers {
    private MachineRenderers() {}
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
