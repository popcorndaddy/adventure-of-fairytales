package com.aof.industry.client;

import com.aof.industry.engine.EmberEngineBlock;
import com.aof.industry.engine.EmberEngineBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

/** The Ember Engine's moving parts: the flywheel sets everything, the beam and both rods follow it. Same linkage as
 *  tools/industry_art/engine/preview.py. Its belts are drawn by BeltRenderer. */
public final class EngineRenderer implements BlockEntityRenderer<EmberEngineBlockEntity> {
    private static ResourceLocation id(String s) { return new ResourceLocation("aof_industry", "block/ember_engine_" + s); }
    static final ResourceLocation WHEEL = id("wheel"), BEAM = id("beam"), ROD = id("rod"), COAL = id("coal"), EMBERS = id("embers");
    static final ResourceLocation[] MODELS = {WHEEL, BEAM, ROD, COAL, EMBERS};
    private static final float PX = 1 / 16f;
    private static final double CX = 5.2, CY = 8, CRANK = 2.6, PX0 = 9.5, PY0 = 14.4;
    public EngineRenderer(BlockEntityRendererProvider.Context c) {}

    @Override public void render(EmberEngineBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        if (be.getLevel() == null) return;
        BlockState st = be.getBlockState(); double a = be.angle(pt), th = Math.toRadians(a), tilt = -11 * Math.cos(th), k = Math.toRadians(tilt);
        ps.pushPose();
        MachineRenderers.face(ps, st);
        ps.pushPose();
        ps.translate(CX * PX, CY * PX, 0); ps.mulPose(Axis.ZP.rotationDegrees((float) (a % 360))); ps.translate(-0.5, -0.5, 0);
        MachineRenderers.model(ps, buf, WHEEL, st, light, overlay);
        ps.popPose();
        double lx = PX0 - 5.6 * Math.cos(k), ly = PY0 - 5.6 * Math.sin(k), rx = PX0 + 3.6 * Math.cos(k), ry = PY0 + 3.6 * Math.sin(k);
        rod(ps, buf, st, CX - CRANK * Math.sin(th), CY + CRANK * Math.cos(th), lx, ly, -0.7, light, overlay);
        rod(ps, buf, st, rx, 9.5, rx, ry, 0.6, light, overlay);
        ps.pushPose();
        ps.translate(PX0 * PX, PY0 * PX, 0); ps.mulPose(Axis.ZP.rotation((float) k)); ps.translate(-PX, 0, 0); ps.scale(0.86f, 1, 1); ps.translate(-0.5, -0.5, 0);
        MachineRenderers.model(ps, buf, BEAM, st, light, overlay);
        ps.popPose();
        boolean lit = st.getValue(EmberEngineBlock.LIT);
        if (lit || !be.fuel().isEmpty()) {                          // the heap shows how much is left
            ps.pushPose();
            ps.translate(0, 0.5 * PX, 0); ps.scale(1, Math.min(1, 0.35f + be.fuel().getCount() / 24f), 1); ps.translate(0, -0.5 * PX, 0);
            MachineRenderers.model(ps, buf, lit ? EMBERS : COAL, st, lit ? LightTexture.FULL_BRIGHT : light, overlay);
            ps.popPose();
        }
        ps.popPose();
        BeltRenderer.render(be, be, pt, ps, buf, overlay);
    }
    /** The rod, one pixel long as drawn, stretched from one joint to the other. */
    private static void rod(PoseStack ps, MultiBufferSource buf, BlockState st, double ax, double ay, double bx, double by, double z, int light, int overlay) {
        ps.pushPose();
        ps.translate(ax * PX, ay * PX, z * PX); ps.mulPose(Axis.ZP.rotation((float) (Math.atan2(by - ay, bx - ax) - Math.PI / 2))); ps.scale(1, (float) Math.hypot(bx - ax, by - ay), 1); ps.translate(-0.5, 0, 0);
        MachineRenderers.model(ps, buf, ROD, st, light, overlay);
        ps.popPose();
    }
    @Override public boolean shouldRenderOffScreen(EmberEngineBlockEntity be) { return !be.links().isEmpty(); }
    @Override public int getViewDistance() { return 96; }
}
