package com.aof.industry.client;

import com.aof.industry.resonance.ExtractorBlock;
import com.aof.industry.resonance.ExtractorBlockEntity;
import com.aof.industry.resonance.ResonanceFlow;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/**
 * The Extractor's draw, plainly visible (owner, 24 Dec: "needs way more visible extraction lines"): a steady violet thread from
 * every crystal it is drawing to the fork on top, following the same curve as the particles, with bright beads running along it
 * toward the fork and a soft glow where it leaves the crystal.
 */
public class ExtractorRenderer implements BlockEntityRenderer<ExtractorBlockEntity> {
    public ExtractorRenderer(BlockEntityRendererProvider.Context c) {}
    private static final int VIOLET = 0xC8A2FF, BEAD = 0xF2E6FF, STEPS = 10;

    @Override public void render(ExtractorBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        var level = be.getLevel(); if (level == null || !be.getBlockState().getValue(ExtractorBlock.DRAWING)) return;
        BlockPos o = be.getBlockPos(); double t = level.getGameTime() + pt;
        double[] fork = {o.getX() + 0.5, o.getY() + 1.45, o.getZ() + 0.5};
        int i = 0;
        for (BlockPos c : be.targets()) {
            double[] from = {c.getX() + 0.5, c.getY() + 0.5, c.getZ() + 0.5};
            Vec3 last = rel(ResonanceFlow.stream(from, fork, 0), o);
            for (int k = 1; k <= STEPS; k++) {                                 // the thread
                Vec3 next = rel(ResonanceFlow.stream(from, fork, k / (double) STEPS), o);
                CoreRenderers.beam(ps, buf, o, last, next, 0.05f, VIOLET, 190);
                last = next;
            }
            for (int b = 0; b < 3; b++) {                                      // beads running to the fork
                double u = ((t * 0.035 + b / 3.0 + i * 0.17) % 1.0);
                Vec3 p = rel(ResonanceFlow.stream(from, fork, u), o);
                RuneRenderers.halo(ps, buf, p.x, p.y, p.z, 0.22f, (int) (240 * Math.sin(Math.PI * u)), BEAD);
            }
            Vec3 start = rel(from, o);
            RuneRenderers.halo(ps, buf, start.x, start.y, start.z, 0.6f, 160, VIOLET);
            i++;
        }
        RuneRenderers.halo(ps, buf, 0.5, 1.45, 0.5, 0.55f, 190, VIOLET);
    }
    private static Vec3 rel(double[] p, BlockPos o) { return new Vec3(p[0] - o.getX(), p[1] - o.getY(), p[2] - o.getZ()); }
    @Override public boolean shouldRenderOffScreen(ExtractorBlockEntity be) { return true; }
    @Override public int getViewDistance() { return 64; }
}
