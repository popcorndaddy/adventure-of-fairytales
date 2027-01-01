package com.aof.industry.client;

import com.aof.industry.turning.ShaftBlock;
import com.aof.industry.turning.ShaftBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** Shafts and the Flywheel (their models run along x), and the belts hooked onto any turning part. */
final class ShaftRenderer implements BlockEntityRenderer<ShaftBlockEntity> {
    ShaftRenderer(BlockEntityRendererProvider.Context c) {}
    private static ResourceLocation id(String n) { return new ResourceLocation("aof_industry", "block/" + n); }
    static final ResourceLocation WOOD = id("wooden_shaft"), IRON = id("iron_shaft"), WHEEL = id("flywheel");
    static final ResourceLocation[] MODELS = {WOOD, IRON, WHEEL};

    @Override public void render(ShaftBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        double turn = be.angle(pt); var state = be.getBlockState(); Direction.Axis a = be.axis();
        if (be.kind() != ShaftBlock.Kind.GEARBOX) {
            ps.pushPose();
            ps.translate(0.5, 0.5, 0.5);
            if (a == Direction.Axis.Y) ps.mulPose(Axis.ZP.rotationDegrees(90)); else if (a == Direction.Axis.Z) ps.mulPose(Axis.YP.rotationDegrees(-90));
            ps.mulPose(Axis.XP.rotationDegrees((float) (turn % 360)));
            ps.translate(-0.5, -0.5, -0.5);
            var b = state.getBlock();
            MachineRenderers.model(ps, buf, be.kind() == ShaftBlock.Kind.FLYWHEEL ? WHEEL : b == com.aof.industry.Registry.IRON_SHAFT.get() ? IRON : WOOD, state, light, overlay);
            ps.popPose();
        }
        if (!be.links().isEmpty()) BeltRenderer.render(be, axle(a), turn / BeltRenderer.GEAR, be.speed(pt), pt, ps, buf, overlay);
    }
    /** Which way a part's axle points, for belts to turn in step with it. */
    static Vec3 axle(Direction.Axis a) { return a == Direction.Axis.X ? new Vec3(1, 0, 0) : new Vec3(0, 0, 1); }
    @Override public boolean shouldRenderOffScreen(ShaftBlockEntity be) { return !be.links().isEmpty(); }
    @Override public int getViewDistance() { return 96; }
}
