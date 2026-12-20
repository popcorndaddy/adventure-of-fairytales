package com.aof.industry.client;

import com.aof.industry.Registry;
import com.aof.industry.crate.SortingCrateBlockEntity;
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
 * (green Both, blue In, orange Out, grey Closed), and a line from every crate within 16 blocks to each machine it
 * feeds, in the Tuning Fork's style (gold while items can flow, dotted grey where a face stops them). Fades over half
 * a second like the fork's outlines.
 */
public final class WrenchOverlay {
    private WrenchOverlay() {}

    private static final int RANGE = 16, FADE_TICKS = 10;
    private static float shown, shownPrev;
    private static final List<SortingCrateBlockEntity> crates = new ArrayList<>();
    private static int rescan;

    static boolean holding(Player p) {
        return p != null && (p.getMainHandItem().is(Registry.ARTIFICERS_WRENCH.get()) || p.getOffhandItem().is(Registry.ARTIFICERS_WRENCH.get()));
    }

    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        Player p = mc.player;
        shownPrev = shown;
        shown = Math.max(0, Math.min(1, shown + (holding(p) ? 1f : -1f) / FADE_TICKS));
        if (shown <= 0 || mc.level == null || p == null) { crates.clear(); return; }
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
        if (--rescan > 0) return;
        rescan = 10;
        crates.clear();
        int cx = p.blockPosition().getX() >> 4, cz = p.blockPosition().getZ() >> 4, r = (RANGE >> 4) + 1;
        for (int x = cx - r; x <= cx + r; x++) for (int z = cz - r; z <= cz + r; z++) {
            if (!(mc.level.getChunk(x, z, ChunkStatus.FULL, false) instanceof LevelChunk ch)) continue;
            for (var be : ch.getBlockEntities().values())
                if (be instanceof SortingCrateBlockEntity c && c.getBlockPos().closerToCenterThan(p.position(), RANGE)) crates.add(c);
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
        double time = (mc.level.getGameTime() + pt) / 20.0;

        for (SortingCrateBlockEntity c : crates) {
            if (c.isRemoved()) continue;
            for (Direction d : Direction.values()) {
                BlockPos at = c.getBlockPos().relative(d);
                if (!(mc.level.getBlockEntity(at) instanceof MachineBlockEntity mach) || !c.feeds(at)) continue;
                boolean flows = FaceMode.flows(c.face(d), mach.face(d.getOpposite())) || FaceMode.flows(mach.face(d.getOpposite()), c.face(d));
                if (flows) OutlineRenderer.link(vc, m, n, c.getBlockPos(), at, OutlineRenderer.ACTIVE, alpha, time);
                else OutlineRenderer.dashed(vc, m, n, centre(c.getBlockPos()), centre(at), OutlineRenderer.OBSTRUCTED, alpha * 0.8f, 6);
            }
        }
        HitResult hit = mc.hitResult;
        if (hit instanceof BlockHitResult bh && hit.getType() == HitResult.Type.BLOCK
                && mc.level.getBlockEntity(bh.getBlockPos()) instanceof Wrenchable w)
            for (Direction d : Direction.values()) frame(vc, m, n, bh.getBlockPos(), d, w.face(d).rgb, alpha * (d == bh.getDirection() ? 1f : 0.7f));
        ps.popPose();
        buf.endBatch(RenderType.lines());
    }

    private static double[] centre(BlockPos p) { return new double[] {p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5}; }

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
        for (int i = 0; i < 4; i++) OutlineRenderer.line(vc, m, n, c[i], c[(i + 1) % 4], rgb, a);
    }
}
