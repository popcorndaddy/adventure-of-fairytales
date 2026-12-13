package com.aof.industry.client;

import com.aof.industry.Registry;
import com.aof.industry.crate.ChannelStore;
import com.aof.industry.crate.SortingCrateBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The shared outline renderer (design §8, "outline/"): readable boxes with corner marks and connection lines with
 * moving dots, drawn on top of the world and never placing anything in it. Each state differs by pattern as well as
 * colour, so colour is never the only cue.
 *
 * First user: while a Tuning Fork is held, every Moonsilver crate within 48 blocks is boxed (tuned: solid gold;
 * not tuned: dotted grey), and crates on the same channel are joined by a line whose dots travel between them. The
 * outlines fade in and out over half a second.
 */
public final class OutlineRenderer {
    private OutlineRenderer() {}

    /** The fixed state colours (RGB). Valid (teal) and invalid (amber-red) arrive with the quarry and blueprints. */
    public static final int ACTIVE = 0xE8C872, OBSTRUCTED = 0x8C8C8C;
    private static final int RANGE = 48, FADE_TICKS = 10;

    private static float shown, shownPrev;               // 0..1 fade
    private static final List<SortingCrateBlockEntity> crates = new ArrayList<>();
    private static int rescan;

    /** Client tick: fade towards "fork held", and find the crates nearby twice a second while it's visible. */
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        Player p = mc.player;
        shownPrev = shown;
        boolean holding = p != null && (p.getMainHandItem().is(Registry.TUNING_FORK.get()) || p.getOffhandItem().is(Registry.TUNING_FORK.get()));
        shown = Math.max(0, Math.min(1, shown + (holding ? 1f : -1f) / FADE_TICKS));
        if (shown <= 0 || mc.level == null || p == null) { crates.clear(); return; }
        if (--rescan > 0) return;
        rescan = 10;
        crates.clear();
        int cx = p.blockPosition().getX() >> 4, cz = p.blockPosition().getZ() >> 4, r = RANGE >> 4;
        for (int x = cx - r; x <= cx + r; x++) for (int z = cz - r; z <= cz + r; z++) {
            if (!(mc.level.getChunk(x, z, ChunkStatus.FULL, false) instanceof LevelChunk ch)) continue;
            for (var be : ch.getBlockEntities().values())
                if (be instanceof SortingCrateBlockEntity c && c.tier() == com.aof.industry.crate.CrateTier.MOONSILVER
                        && c.getBlockPos().closerToCenterThan(p.position(), RANGE)) crates.add(c);
        }
    }

    public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || crates.isEmpty()) return;
        float pt = e.getPartialTick();
        float alpha = shownPrev + (shown - shownPrev) * pt;
        if (alpha <= 0) return;
        Minecraft mc = Minecraft.getInstance();
        Vec3 cam = e.getCamera().getPosition();
        PoseStack ps = e.getPoseStack();
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        VertexConsumer vc = buf.getBuffer(RenderType.lines());
        ps.pushPose();
        ps.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f m = ps.last().pose();
        var n = ps.last().normal();
        double time = (mc.level.getGameTime() + pt) / 20.0;

        Map<ChannelStore.Key, List<BlockPos>> byChannel = new HashMap<>();
        for (SortingCrateBlockEntity c : crates) {
            if (c.isRemoved()) continue;
            ChannelStore.Key ch = c.channel();
            BlockPos at = c.getBlockPos();
            if (ch != null) byChannel.computeIfAbsent(ch, k -> new ArrayList<>()).add(at);
            box(vc, m, n, at, ch != null ? ACTIVE : OBSTRUCTED, alpha, ch == null);
        }
        for (List<BlockPos> group : byChannel.values())
            for (int i = 1; i < group.size(); i++) link(vc, m, n, group.get(i - 1), group.get(i), ACTIVE, alpha, time);
        ps.popPose();
        buf.endBatch(RenderType.lines());
    }

    // ------------------------------------------------------------------ primitives

    /** An edge box around a block, slightly larger than it, with brighter corner marks. Dotted when {@code dotted}. */
    static void box(VertexConsumer vc, Matrix4f m, org.joml.Matrix3f n, BlockPos p, int rgb, float a, boolean dotted) {
        double g = 0.02, x0 = p.getX() - g, y0 = p.getY() - g, z0 = p.getZ() - g, x1 = p.getX() + 1 + g, y1 = p.getY() + 1 + g, z1 = p.getZ() + 1 + g;
        double[][] c = {{x0,y0,z0},{x1,y0,z0},{x1,y0,z1},{x0,y0,z1},{x0,y1,z0},{x1,y1,z0},{x1,y1,z1},{x0,y1,z1}};
        int[][] edges = {{0,1},{1,2},{2,3},{3,0},{4,5},{5,6},{6,7},{7,4},{0,4},{1,5},{2,6},{3,7}};
        for (int[] e : edges) {
            if (dotted) dashed(vc, m, n, c[e[0]], c[e[1]], rgb, a * 0.8f, 8);
            else line(vc, m, n, c[e[0]], c[e[1]], rgb, a * 0.55f);
            // corner marks: the outer fifth of each edge, at full strength
            line(vc, m, n, c[e[0]], lerp(c[e[0]], c[e[1]], 0.2), rgb, a);
            line(vc, m, n, lerp(c[e[0]], c[e[1]], 0.8), c[e[1]], rgb, a);
        }
    }

    /** A faint line between two block centres with three dots travelling from the first to the second. */
    static void link(VertexConsumer vc, Matrix4f m, org.joml.Matrix3f n, BlockPos from, BlockPos to, int rgb, float a, double time) {
        double[] s = {from.getX() + 0.5, from.getY() + 0.5, from.getZ() + 0.5}, e = {to.getX() + 0.5, to.getY() + 0.5, to.getZ() + 0.5};
        line(vc, m, n, s, e, rgb, a * 0.35f);
        double len = Math.sqrt(Math.pow(e[0] - s[0], 2) + Math.pow(e[1] - s[1], 2) + Math.pow(e[2] - s[2], 2));
        if (len < 1e-3) return;
        double dot = 0.25 / len;                              // each dot is a quarter-block streak
        for (int i = 0; i < 3; i++) {
            double t = ((time * 0.6 * 4 / Math.max(4, len)) + i / 3.0) % 1.0;  // the same speed in blocks per second at any length
            line(vc, m, n, lerp(s, e, t), lerp(s, e, Math.min(1, t + dot)), rgb, a);
        }
    }

    static void dashed(VertexConsumer vc, Matrix4f m, org.joml.Matrix3f n, double[] s, double[] e, int rgb, float a, int dashes) {
        for (int i = 0; i < dashes; i++) {
            double t0 = (double) i / dashes, t1 = t0 + 0.5 / dashes;
            line(vc, m, n, lerp(s, e, t0), lerp(s, e, t1), rgb, a);
        }
    }

    static void line(VertexConsumer vc, Matrix4f m, org.joml.Matrix3f n, double[] s, double[] e, int rgb, float a) {
        float dx = (float) (e[0] - s[0]), dy = (float) (e[1] - s[1]), dz = (float) (e[2] - s[2]);
        float l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (l < 1e-5f) return;
        dx /= l; dy /= l; dz /= l;
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255, al = Math.round(Math.max(0, Math.min(1, a)) * 255);
        vc.vertex(m, (float) s[0], (float) s[1], (float) s[2]).color(r, g, b, al).normal(n, dx, dy, dz).endVertex();
        vc.vertex(m, (float) e[0], (float) e[1], (float) e[2]).color(r, g, b, al).normal(n, dx, dy, dz).endVertex();
    }

    static double[] lerp(double[] a, double[] b, double t) {
        return new double[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
    }
}
