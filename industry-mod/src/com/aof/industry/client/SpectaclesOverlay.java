package com.aof.industry.client;

import com.aof.industry.Net;
import com.aof.industry.conveyor.ConveyorBlock;
import com.aof.industry.conveyor.ConveyorBlockEntity;
import com.aof.industry.resonance.SpectaclesItem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.event.TickEvent;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.List;

/**
 * What the Inspector's Spectacles show while worn (walkthrough, 23 Dec): the Resonance crystals around you outlined through any block, each
 * with how much it holds (Budding Resonance in green); a faint violet outline on every storage block an Assembler near you reaches
 * (gold on the Assembler and the machines it uses); and small arrows over belts showing which way items go. Fades in and out.
 */
public final class SpectaclesOverlay {
    private SpectaclesOverlay() {}

    private static final int VIOLET = 0xB58CFF, GOLD = 0xE8C060, ARROW = 0x9FE6F2, CRYSTAL = 0xD7B4FF, BUDDING = 0x8CF0A0, DARK = 0x6E6480, FADE = 10;
    private static List<BlockPos> storage = List.of(), machines = List.of();
    private static List<com.aof.industry.resonance.Spectacles.Crystal> crystals = List.of();
    private static float shown, shownPrev;

    public static void view(List<BlockPos> s, List<BlockPos> m, List<com.aof.industry.resonance.Spectacles.Crystal> c) { storage = s; machines = m; crystals = c; }

    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        boolean on = mc.player != null && mc.level != null && SpectaclesItem.worn(mc.player);
        shownPrev = shown;
        shown = Math.max(0, Math.min(1, shown + (on ? 1f : -1f) / FADE));
        if (!on) { storage = List.of(); machines = List.of(); crystals = List.of(); }
    }

    // owner, 26 Dec: "they don't work through stone ... fully broken". With a shader pack (Oculus, Complementary) lines drawn into the
    // world, even with no depth test, end up under the shader's own passes and don't show. So the sight is worked out in the world
    // each frame and drawn on the screen, over everything, the way a name tag over a far player is.
    private record Seg(Vec3 a, Vec3 b, int rgb, float alpha) {}
    private record Label(Vec3 at, Component text, int rgb, float alpha) {}
    private static final List<Seg> segs = new java.util.ArrayList<>();
    private static final List<Label> labels = new java.util.ArrayList<>();
    private static final Matrix4f proj = new Matrix4f(), view = new Matrix4f();
    private static Vec3 eye = Vec3.ZERO;

    public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        segs.clear(); labels.clear();
        float alpha = shownPrev + (shown - shownPrev) * e.getPartialTick();
        Minecraft mc = Minecraft.getInstance();
        if (alpha <= 0 || mc.level == null || mc.player == null) return;
        proj.set(e.getProjectionMatrix()); view.set(e.getPoseStack().last().pose()); eye = e.getCamera().getPosition();

        // what the Assemblers reach, through walls; breathing slowly so it reads as a sight, not a selection box
        float breathe = 0.55f + 0.15f * (float) Math.sin((mc.level.getGameTime() + e.getPartialTick()) * 0.08);
        for (BlockPos p : storage) box(p, 0.03, VIOLET, alpha * breathe);
        for (BlockPos p : machines) box(p, 0.05, GOLD, alpha * breathe);
        // the crystals: a small outline round each, brighter the more it holds, and what each holds written over it (nearest 24)
        int shownLabels = 0;
        for (var c : crystals) {
            int rgb = c.budding() ? BUDDING : c.holds() > 0 ? CRYSTAL : DARK;
            box(c.pos(), -0.25, rgb, alpha * (0.6f + 0.4f * breathe));
            if (shownLabels++ >= 24) continue;
            Component label = c.budding() ? Component.translatable("spectacles.aof_industry.budding")
                    : c.holds() > 0 ? Component.translatable("spectacles.aof_industry.holds", com.aof.industry.power.PowerReading.number(c.holds())) : Component.translatable("spectacles.aof_industry.drained");
            labels.add(new Label(Vec3.atCenterOf(c.pos()).add(0, 0.6, 0), label, c.budding() ? BUDDING : c.holds() > 0 ? 0xF0E6FF : DARK, alpha * 0.86f));
        }
        // which way items go, over belts close by
        BlockPos at = mc.player.blockPosition();
        for (int cx = (at.getX() >> 4) - 1; cx <= (at.getX() >> 4) + 1; cx++) for (int cz = (at.getZ() >> 4) - 1; cz <= (at.getZ() >> 4) + 1; cz++) {
            LevelChunk chunk = mc.level.getChunkSource().getChunk(cx, cz, false);
            if (chunk == null) continue;
            for (BlockEntity be : chunk.getBlockEntities().values()) {
                BlockPos p = be.getBlockPos();
                if (!p.closerThan(at, 12)) continue;
                if (be instanceof ConveyorBlockEntity) arrow(p, 0.45, be.getBlockState().getValue(ConveyorBlock.FACING), alpha);
            }
        }
    }

    /** Draws the sight on the screen, after the world (and any shader pack) is done. */
    public static void hud(net.minecraftforge.client.event.RenderGuiEvent.Post e) {
        if (segs.isEmpty() && labels.isEmpty()) return;
        GuiGraphics g = e.getGuiGraphics(); int w = g.guiWidth(), h = g.guiHeight();
        Matrix4f m = g.pose().last().pose();
        com.mojang.blaze3d.systems.RenderSystem.enableBlend(); com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
        com.mojang.blaze3d.systems.RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionColorShader);
        var bb = com.mojang.blaze3d.vertex.Tesselator.getInstance().getBuilder();
        bb.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        float half = 0.6f;                                                            // lines 1.2 GUI pixels wide
        for (Seg s : segs) {
            org.joml.Vector4f a = toView(s.a()), b = toView(s.b());
            if (a.z > -0.05f && b.z > -0.05f) continue;                               // behind you
            if (a.z > -0.05f) a = cut(b, a); else if (b.z > -0.05f) b = cut(a, b);  // part behind you: cut it at your eye
            float[] pa = screen(a, w, h), pb = screen(b, w, h);
            float dx = pb[0] - pa[0], dy = pb[1] - pa[1], l = (float) Math.sqrt(dx * dx + dy * dy);
            if (l < 0.01f) continue;
            float nx = -dy / l * half, ny = dx / l * half;
            int r = s.rgb() >> 16 & 255, gr = s.rgb() >> 8 & 255, bl = s.rgb() & 255, al = Math.round(Math.max(0, Math.min(1, s.alpha())) * 255);
            bb.vertex(m, pa[0] + nx, pa[1] + ny, 0).color(r, gr, bl, al).endVertex();
            bb.vertex(m, pa[0] - nx, pa[1] - ny, 0).color(r, gr, bl, al).endVertex();
            bb.vertex(m, pb[0] - nx, pb[1] - ny, 0).color(r, gr, bl, al).endVertex();
            bb.vertex(m, pb[0] + nx, pb[1] + ny, 0).color(r, gr, bl, al).endVertex();
        }
        com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(bb.end());
        var font = Minecraft.getInstance().font;
        for (Label lb : labels) {
            org.joml.Vector4f v = toView(lb.at());
            if (v.z > -0.05f) continue;
            float[] p = screen(v, w, h);
            int a = Math.round(lb.alpha() * 255); if (a < 8) continue;
            g.drawString(font, lb.text(), Math.round(p[0] - font.width(lb.text()) / 2f), Math.round(p[1] - 4), (a << 24) | lb.rgb(), true);
        }
        com.mojang.blaze3d.systems.RenderSystem.disableBlend();
    }
    private static org.joml.Vector4f toView(Vec3 p) { return view.transform(new org.joml.Vector4f((float) (p.x - eye.x), (float) (p.y - eye.y), (float) (p.z - eye.z), 1f)); }
    /** The point on in-front→behind where it crosses just in front of your eye. */
    private static org.joml.Vector4f cut(org.joml.Vector4f in, org.joml.Vector4f out) {
        float t = (-0.05f - in.z) / (out.z - in.z);
        return new org.joml.Vector4f(in.x + (out.x - in.x) * t, in.y + (out.y - in.y) * t, -0.05f, 1f);
    }
    private static float[] screen(org.joml.Vector4f v, int w, int h) {
        org.joml.Vector4f c = proj.transform(new org.joml.Vector4f(v));
        return new float[]{(c.x / c.w * 0.5f + 0.5f) * w, (0.5f - c.y / c.w * 0.5f) * h};
    }

    /** A chevron lying flat over the block, pointing where items go. */
    private static void arrow(BlockPos p, double up, Direction d, float a) {
        double cx = p.getX() + 0.5, cy = p.getY() + up, cz = p.getZ() + 0.5;
        double fx = d.getStepX(), fz = d.getStepZ(), sx = -fz, sz = fx;   // forward and sideways
        Vec3 tip = new Vec3(cx + fx * 0.22, cy, cz + fz * 0.22);
        segs.add(new Seg(tip, new Vec3(cx - fx * 0.08 + sx * 0.2, cy, cz - fz * 0.08 + sz * 0.2), ARROW, a * 0.9f));
        segs.add(new Seg(tip, new Vec3(cx - fx * 0.08 - sx * 0.2, cy, cz - fz * 0.08 - sz * 0.2), ARROW, a * 0.9f));
    }

    /** The twelve edges of a block, grown a little so the outline sits just outside it. */
    private static void box(BlockPos p, double grow, int rgb, float a) {
        double x0 = p.getX() - grow, y0 = p.getY() - grow, z0 = p.getZ() - grow, x1 = p.getX() + 1 + grow, y1 = p.getY() + 1 + grow, z1 = p.getZ() + 1 + grow;
        Vec3[] c = {new Vec3(x0, y0, z0), new Vec3(x1, y0, z0), new Vec3(x1, y0, z1), new Vec3(x0, y0, z1), new Vec3(x0, y1, z0), new Vec3(x1, y1, z0), new Vec3(x1, y1, z1), new Vec3(x0, y1, z1)};
        int[][] edges = {{0, 1}, {1, 2}, {2, 3}, {3, 0}, {4, 5}, {5, 6}, {6, 7}, {7, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
        for (int[] e : edges) segs.add(new Seg(c[e[0]], c[e[1]], rgb, a));
    }
}
