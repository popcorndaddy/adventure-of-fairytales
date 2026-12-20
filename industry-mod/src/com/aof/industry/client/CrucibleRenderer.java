package com.aof.industry.client;

import com.aof.industry.anim.CrucibleMotion;
import com.aof.industry.crucible.AlloyCrucibleBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** The pot, its lever and the metal, posed by anim/CrucibleMotion. The metal's surface stays level while the pot turns
 *  round it; it runs along the spout and falls off the front edge (Colten, 20 Dec). */
public class CrucibleRenderer implements BlockEntityRenderer<AlloyCrucibleBlockEntity> {
    static final ResourceLocation POT = id("pot"), MELT = id("melt"), FLOW = id("flow"), STREAM = id("stream"), CAST = id("cast");
    private static ResourceLocation id(String s) { return new ResourceLocation("aof_industry", "block/alloy_crucible_" + s); }
    private static final float[] HOT = {1f, .66f, .2f}, WARM = {.86f, .26f, .08f}, STEEL = {.47f, .53f, .6f}, EMBERBRASS = {.86f, .5f, .2f};
    private static final float PX = 1 / 16f;

    public CrucibleRenderer(BlockEntityRendererProvider.Context c) {}

    @Override public void render(AlloyCrucibleBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        var state = be.getBlockState(); double t = be.pouring(pt), a = CrucibleMotion.angle(t);
        ps.pushPose();
        MachineRenderers.face(ps, state);
        ps.pushPose();
        tip(ps, a);
        MachineRenderers.model(ps, buf, POT, state, light, overlay);
        double full = t < 0 ? be.melted(pt) : Math.max(0, be.potFill() - be.oneIngot() * (1 - CrucibleMotion.left(t)));
        if (full > 0.02) {
            double up = Math.max(0, Math.min(1, a / CrucibleMotion.FULL)), th = Math.toRadians(Math.max(0, a));
            double rest = 11.1 + 2.9 * full, front = rest + (15.25 - rest) * up, k = 1 + (0.25 + 0.75 * full - 1) * up;    // tipped, it always reaches the lip
            ps.pushPose();
            ps.translate(0, front * PX, 6 * PX);
            ps.mulPose(Axis.XP.rotation((float) Math.atan(Math.tan(th))));          // undo the tip, about its front edge: level again
            ps.scale(1, 1, (float) (k / Math.cos(th)));
            ps.translate(0, -14 * PX, -6 * PX);
            MachineRenderers.metal(ps, buf, MELT, state, HOT, LightTexture.FULL_BRIGHT, overlay);
            ps.popPose();
        }
        double run = CrucibleMotion.run(t); float thin = (float) CrucibleMotion.width(t);
        if (run > 0) {
            ps.pushPose();
            ps.translate(0.5, 0, 6 * PX); ps.scale(thin, 1, (float) run); ps.translate(-0.5, 0, -6 * PX);
            MachineRenderers.metal(ps, buf, FLOW, state, HOT, LightTexture.FULL_BRIGHT, overlay);
            ps.popPose();
        }
        ps.popPose();
        if (t >= CrucibleMotion.FALL && t < CrucibleMotion.STOP) {
            double r = Math.toRadians(a), y = 14 + 1.9 * Math.cos(r) - 6 * Math.sin(r), z = 8 - 6 * Math.cos(r) - 1.5 * Math.sin(r);   // the spout's front edge
            double low = Math.max(7.1, y - CrucibleMotion.fallen(t)), top = Math.max(low + 0.1, y - CrucibleMotion.tail(t));
            ps.pushPose();
            ps.translate(0.5, low * PX, (z - 0.7) * PX); ps.scale(thin, (float) ((top - low) / 4), 0.9f); ps.translate(-0.5, 0, 0);
            MachineRenderers.metal(ps, buf, STREAM, state, HOT, LightTexture.FULL_BRIGHT, overlay);
            ps.popPose();
        }
        boolean cold = t < 0 && !be.cast().isEmpty();                      // waiting in the mould to be popped out
        double mould = cold ? 1 : CrucibleMotion.mould(t);
        if (mould > 0) {
            float cool = cold ? 1 : (float) CrucibleMotion.cooled(t); float[] c = new float[3], metal = (cold ? be.cast() : be.molten()).is(com.aof.industry.Registry.EMBERBRASS_INGOT.get()) ? EMBERBRASS : STEEL;
            for (int i = 0; i < 3; i++) c[i] = cool < .5f ? HOT[i] + (WARM[i] - HOT[i]) * cool * 2 : WARM[i] + (metal[i] - WARM[i]) * (cool * 2 - 1);
            int glow = (int) (15 * (1 - cool)), lit = LightTexture.pack(Math.max(glow, LightTexture.block(light)), LightTexture.sky(light));
            ps.pushPose();
            ps.translate(0, -1.4 * (1 - mould) * PX, 0);
            MachineRenderers.metal(ps, buf, CAST, state, c, lit, overlay);
            ps.popPose();
        }
        ps.popPose();
    }
    /** Tip the pot forward (north) about its axle at y 14, z 8. */
    private static void tip(PoseStack ps, double deg) {
        ps.translate(0, 14 * PX, 0.5); ps.mulPose(Axis.XP.rotationDegrees((float) -deg)); ps.translate(0, -14 * PX, -0.5);
    }
}
