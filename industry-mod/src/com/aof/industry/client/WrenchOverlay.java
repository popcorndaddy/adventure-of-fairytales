package com.aof.industry.client;

import com.aof.industry.Registry;
import com.aof.industry.machine.MachineBlockEntity;
import com.aof.industry.wrench.FaceMode;
import com.aof.industry.wrench.FaceLabel;
import com.aof.industry.wrench.Wrenchable;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/**
 * While the Artificer's Wrench is held: a thin frame on every face of the block you look at, in its face's colour
 * (green Both, blue In, orange Out, grey Closed), and the face's mode above the hotbar. Fades over half a second.
 */
public final class WrenchOverlay {
    private WrenchOverlay() {}

    private static final int FADE_TICKS = 10;
    private static float shown, shownPrev;

    static boolean holding(Player p) {
        return p != null && (p.getMainHandItem().is(Registry.ARTIFICERS_WRENCH.get()) || p.getOffhandItem().is(Registry.ARTIFICERS_WRENCH.get()));
    }

    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        Player p = mc.player;
        shownPrev = shown;
        shown = Math.max(0, Math.min(1, shown + (holding(p) ? 1f : -1f) / FADE_TICKS));
        if (shown <= 0 || mc.level == null || p == null) return;
        // the face you're looking at and its mode, above the hotbar, kept up for as long as you look at it
        if (holding(p) && mc.hitResult instanceof BlockHitResult bh && bh.getType() == HitResult.Type.BLOCK
                && mc.level.getBlockEntity(bh.getBlockPos()) instanceof Wrenchable w)
            mc.gui.setOverlayMessage(FaceLabel.label(bh.getDirection(), w.face(bh.getDirection())), false);
        // the same for the pipe end you're looking at
        if (holding(p) && mc.hitResult instanceof BlockHitResult bh && bh.getType() == HitResult.Type.BLOCK
                && mc.level.getBlockEntity(bh.getBlockPos()) instanceof com.aof.industry.pipe.ItemPipeBlockEntity pipe) {
            Direction side = com.aof.industry.pipe.ItemPipeBlock.side(bh.getLocation(), bh.getBlockPos(), bh.getDirection());
            var text = com.aof.industry.wrench.PipesAndBelts.label(mc.level, bh.getBlockPos(), side, pipe.mode(side));
            if (text != null) mc.gui.setOverlayMessage(text, false);
        }
    }

    public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        float pt = e.getPartialTick();
        float alpha = shownPrev + (shown - shownPrev) * pt;
        Minecraft mc = Minecraft.getInstance();
        if (alpha <= 0 || mc.level == null) return;
        Vec3 cam = e.getCamera().getPosition();
        PoseStack ps = e.getPoseStack();
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        VertexConsumer vc = buf.getBuffer(RenderType.lines());
        ps.pushPose();
        ps.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f m = ps.last().pose();
        var n = ps.last().normal();

        HitResult hit = mc.hitResult;
        if (hit instanceof BlockHitResult bh && hit.getType() == HitResult.Type.BLOCK
                && mc.level.getBlockEntity(bh.getBlockPos()) instanceof Wrenchable w)
            for (Direction d : Direction.values()) frame(vc, m, n, bh.getBlockPos(), d, w.face(d).rgb, alpha * (d == bh.getDirection() ? 1f : 0.7f));
        ps.popPose();
        buf.endBatch(RenderType.lines());
    }

    /** A square frame just off one face, inset from its edges so neighbouring faces' frames don't touch. */
    private static void frame(VertexConsumer vc, Matrix4f m, org.joml.Matrix3f n, BlockPos p, Direction d, int rgb, float a) {
        double in = 0.12, off = 0.012;
        double[][] c = new double[4][];
        double[] u = {0, 0, 0}, v = {0, 0, 0}, o = {p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5};
        var nrm = d.getNormal();
        o[0] += nrm.getX() * (0.5 + off); o[1] += nrm.getY() * (0.5 + off); o[2] += nrm.getZ() * (0.5 + off);
        if (d.getAxis() == Direction.Axis.Y) { u[0] = 0.5 - in; v[2] = 0.5 - in; }
        else if (d.getAxis() == Direction.Axis.X) { u[2] = 0.5 - in; v[1] = 0.5 - in; }
        else { u[0] = 0.5 - in; v[1] = 0.5 - in; }
        int[][] s = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}};
        for (int i = 0; i < 4; i++)
            c[i] = new double[] {o[0] + s[i][0] * u[0] + s[i][1] * v[0], o[1] + s[i][0] * u[1] + s[i][1] * v[1], o[2] + s[i][0] * u[2] + s[i][1] * v[2]};
        for (int i = 0; i < 4; i++) line(vc, m, n, c[i], c[(i + 1) % 4], rgb, a);
    }

    private static void line(VertexConsumer vc, Matrix4f m, org.joml.Matrix3f n, double[] s, double[] e, int rgb, float a) {
        float dx = (float) (e[0] - s[0]), dy = (float) (e[1] - s[1]), dz = (float) (e[2] - s[2]);
        float l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (l < 1e-5f) return;
        dx /= l; dy /= l; dz /= l;
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255, al = Math.round(Math.max(0, Math.min(1, a)) * 255);
        vc.vertex(m, (float) s[0], (float) s[1], (float) s[2]).color(r, g, b, al).normal(n, dx, dy, dz).endVertex();
        vc.vertex(m, (float) e[0], (float) e[1], (float) e[2]).color(r, g, b, al).normal(n, dx, dy, dz).endVertex();
    }
}
