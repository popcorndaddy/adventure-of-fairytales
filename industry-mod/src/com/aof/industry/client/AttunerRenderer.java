package com.aof.industry.client;

import com.aof.industry.resonance.AttunerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/**
 * The one-block Attuner's moving parts (walkthrough, 23 Dec): the brass ring (block/resonance_attuner_ring) turns round the glass neck,
 * quickly while it attunes and slowly at rest; the crystal (block/resonance_attuner_crystal) floats over the collar, bobbing gently
 * and turning the other way, always lit.
 */
public class AttunerRenderer implements BlockEntityRenderer<AttunerBlockEntity> {
    public static final ResourceLocation RING = new ResourceLocation("aof_industry", "block/resonance_attuner_ring"),
            CRYSTAL = new ResourceLocation("aof_industry", "block/resonance_attuner_crystal");

    public AttunerRenderer(BlockEntityRendererProvider.Context c) {}

    @Override public void render(AttunerBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        if (be.getLevel() == null) return;
        float a = be.prevAngle + (be.angle - be.prevAngle) * pt, t = be.age + pt;
        ps.pushPose();
        ps.translate(0.5, 0, 0.5); ps.mulPose(Axis.YP.rotationDegrees(a)); ps.translate(-0.5, 0, -0.5);
        MachineRenderers.model(ps, buf, RING, be.getBlockState(), light, overlay);
        ps.popPose();
        ps.pushPose();
        ps.translate(0.5, Math.sin(t * 0.06) * 0.05, 0.5);                  // a slow bob of under a pixel each way
        ps.mulPose(Axis.YP.rotationDegrees(-a * 0.5f));
        ps.translate(-0.5, 0, -0.5);
        MachineRenderers.model(ps, buf, CRYSTAL, be.getBlockState(), LightTexture.FULL_BRIGHT, overlay);
        ps.popPose();
        stream(be, pt, ps, buf);
    }

    private static final int PALE = 0x9EE6F2, BEAD = 0xF4FFFF, STEPS = 10;
    /** The stream to its Cell, drawn like the Extractor's (owner, 25 Dec: it should match the other flows): a steady pale thread from
     *  the crystal to the Cell along the same curve, bright beads running toward the Cell, and a glow where it leaves the crystal. */
    private static void stream(AttunerBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf) {
        net.minecraft.core.BlockPos o = be.getBlockPos(), c = be.target();
        if (!be.sending() || c == null) return;
        double t = be.getLevel().getGameTime() + pt;
        double[] from = {o.getX() + 0.5, o.getY() + 1.15, o.getZ() + 0.5}, to = {c.getX() + 0.5, c.getY() + 0.85, c.getZ() + 0.5};
        net.minecraft.world.phys.Vec3 last = rel(com.aof.industry.resonance.ResonanceFlow.stream(from, to, 0), o);
        for (int k = 1; k <= STEPS; k++) {
            net.minecraft.world.phys.Vec3 next = rel(com.aof.industry.resonance.ResonanceFlow.stream(from, to, k / (double) STEPS), o);
            CoreRenderers.beam(ps, buf, o, last, next, 0.05f, PALE, 190);
            last = next;
        }
        for (int b = 0; b < 3; b++) {
            double u = (t * 0.035 + b / 3.0) % 1.0;
            net.minecraft.world.phys.Vec3 p = rel(com.aof.industry.resonance.ResonanceFlow.stream(from, to, u), o);
            RuneRenderers.halo(ps, buf, p.x, p.y, p.z, 0.22f, (int) (240 * Math.sin(Math.PI * u)), BEAD);
        }
        RuneRenderers.halo(ps, buf, 0.5, 1.15, 0.5, 0.55f, 190, PALE);
        net.minecraft.world.phys.Vec3 end = rel(to, o);
        RuneRenderers.halo(ps, buf, end.x, end.y, end.z, 0.45f, 150, PALE);
    }
    private static net.minecraft.world.phys.Vec3 rel(double[] p, net.minecraft.core.BlockPos o) { return new net.minecraft.world.phys.Vec3(p[0] - o.getX(), p[1] - o.getY(), p[2] - o.getZ()); }
    @Override public boolean shouldRenderOffScreen(AttunerBlockEntity be) { return true; }
    @Override public int getViewDistance() { return 64; }
}
