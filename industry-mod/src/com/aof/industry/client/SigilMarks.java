package com.aof.industry.client;

import com.aof.industry.machine.MachineBlockEntity;
import com.aof.industry.rune.SigilBound;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.client.event.RenderLevelStageEvent;

import java.util.ArrayList;
import java.util.List;

/** Sigils bound to machines (Ch 11): each one's mark glows on its face, breathing slowly; a Reach sigil's deliveries float in
 *  from storage the same way the Assembler's items do. Drawn for every machine near the camera, after the world's particles. */
public final class SigilMarks {
    private SigilMarks() {}
    static final int RANGE = 48;

    public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || SigilBound.CLIENT.isEmpty()) return;
        var mc = Minecraft.getInstance(); var level = mc.level; if (level == null) return;
        var cam = e.getCamera().getPosition(); float pt = e.getPartialTick();
        PoseStack ps = e.getPoseStack(); var buf = mc.renderBuffers().bufferSource();
        double now = level.getGameTime() + pt;
        for (MachineBlockEntity m : List.copyOf(SigilBound.CLIENT)) {
            if (m.isRemoved() || m.getLevel() != level) { SigilBound.CLIENT.remove(m); continue; }
            BlockPos p = m.getBlockPos();
            if (p.distToCenterSqr(cam) > RANGE * RANGE) continue;
            ps.pushPose();
            ps.translate(p.getX() - cam.x, p.getY() - cam.y, p.getZ() - cam.z);
            marks(m, ps, buf, now, p);
            flights(m, ps, buf, now, p);
            ps.popPose();
        }
        buf.endBatch();
    }

    /** A breath every 3 seconds, each mark a little out of step with the others so a row of machines doesn't pulse as one. */
    static int alpha(double now, BlockPos p, int i) {
        double phase = (p.asLong() * 0.37 + i * 1.9) % (2 * Math.PI);
        return (int) (165 + 70 * Math.sin(now * 2 * Math.PI / 60 + phase));
    }

    private static void marks(MachineBlockEntity m, PoseStack ps, net.minecraft.client.renderer.MultiBufferSource buf, double now, BlockPos p) {
        var vc = buf.getBuffer(RenderType.translucent());
        for (Direction d : Direction.values()) {
            List<MachineBlockEntity.Sigil> on = new ArrayList<>();
            for (var s : m.sigils()) if (s.face() == d) on.add(s);
            if (on.isEmpty()) continue;
            float size = on.size() == 1 ? .56f : .4f;
            for (int i = 0; i < on.size(); i++) {
                ps.pushPose();
                ps.translate(.5 + d.getStepX() * .503, .5 + d.getStepY() * .503, .5 + d.getStepZ() * .503);
                ps.mulPose(d.getRotation()); ps.mulPose(Axis.XP.rotationDegrees(-90));
                ps.translate((i - (on.size() - 1) / 2.0) * .44, 0, 0);
                var sprite = RuneRenderers.sprite(new ResourceLocation("aof_industry", "block/sigil_mark_" + on.get(i).type().id()));
                RuneRenderers.quad(ps, vc, sprite, size, 1, alpha(now, p, i + d.ordinal() * 3));
                ps.popPose();
            }
        }
    }

    private static void flights(MachineBlockEntity m, PoseStack ps, net.minecraft.client.renderer.MultiBufferSource buf, double now, BlockPos p) {
        if (m.flights().isEmpty()) return;
        var level = m.getLevel(); var items = Minecraft.getInstance().getItemRenderer();
        for (var f : m.flights()) {
            double t = now - f.start();
            var q = com.aof.industry.anim.TransitMotion.at(t, new double[]{f.from().x, f.from().y, f.from().z}, new double[]{f.to().x, f.to().y, f.to().z});
            if (t < 0 || q.gone()) continue;
            int light = LevelRenderer.getLightColor(level, BlockPos.containing(q.x(), q.y(), q.z()));
            ps.pushPose();
            ps.translate(q.x() - p.getX(), q.y() - p.getY(), q.z() - p.getZ());
            ps.pushPose();
            ps.mulPose(Axis.YP.rotationDegrees((float) q.yaw())); ps.mulPose(Axis.XP.rotationDegrees((float) q.pitch())); ps.mulPose(Axis.ZP.rotationDegrees((float) q.roll()));
            float k = (float) q.scale(); ps.scale(k, k, k);
            items.renderStatic(f.stack(), ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY, ps, buf, level, 0);
            ps.popPose();
            ps.popPose();
            RuneRenderers.halo(ps, buf, q.x() - p.getX(), q.y() - p.getY() + .1, q.z() - p.getZ(), (float) (.42 * q.scale()), (int) (150 * Math.min(1, q.glow())));
        }
    }
}
