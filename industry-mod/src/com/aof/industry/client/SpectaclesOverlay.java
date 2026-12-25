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
import java.util.OptionalDouble;

/**
 * What the Inspector's Spectacles show while worn (walkthrough, 23 Dec): the Resonance crystals around you glowing through stone, each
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

    public static void render(RenderLevelStageEvent e) {
        // owner, 25 Dec: they must show through any block. Drawn last (after the weather), so nothing drawn later covers them: with
        // Fabulous graphics or a shader pack the translucent pass is merged with depth, which hid them behind some blocks
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_WEATHER) return;
        float alpha = shownPrev + (shown - shownPrev) * e.getPartialTick();
        Minecraft mc = Minecraft.getInstance();
        if (alpha <= 0 || mc.level == null || mc.player == null) return;
        Vec3 cam = e.getCamera().getPosition();
        PoseStack ps = e.getPoseStack();
        ps.pushPose();
        ps.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f m = ps.last().pose(); Matrix3f n = ps.last().normal();
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();

        // what the Assemblers reach, through walls; breathing slowly so it reads as a sight, not a selection box
        float breathe = 0.55f + 0.15f * (float) Math.sin((mc.level.getGameTime() + e.getPartialTick()) * 0.08);
        VertexConsumer xray = buf.getBuffer(Xray.LINES);
        for (BlockPos p : storage) box(xray, m, n, p, 0.03, VIOLET, alpha * breathe);
        for (BlockPos p : machines) box(xray, m, n, p, 0.05, GOLD, alpha * breathe);
        // the crystals: a small outline round each, brighter the more it holds
        for (var c : crystals) box(xray, m, n, c.pos(), -0.25, c.budding() ? BUDDING : c.holds() > 0 ? CRYSTAL : DARK, alpha * (0.6f + 0.4f * breathe));
        buf.endBatch(Xray.LINES);
        // and what each holds, written over it, through walls (the nearest 24)
        var font = mc.font; int shownLabels = 0;
        for (var c : crystals) {
            if (shownLabels++ >= 24) break;
            Component label = c.budding() ? Component.translatable("spectacles.aof_industry.budding")
                    : c.holds() > 0 ? Component.translatable("spectacles.aof_industry.holds", com.aof.industry.power.PowerReading.number(c.holds())) : Component.translatable("spectacles.aof_industry.drained");
            ps.pushPose();
            ps.translate(c.pos().getX() + .5, c.pos().getY() + 1.05, c.pos().getZ() + .5);
            ps.mulPose(e.getCamera().rotation()); ps.scale(-0.02f, -0.02f, 0.02f);
            int a = Math.round(220 * alpha);
            font.drawInBatch(label, -font.width(label) / 2f, 0, (a << 24) | (c.budding() ? BUDDING : c.holds() > 0 ? 0xF0E6FF : DARK), false, ps.last().pose(), buf,
                    net.minecraft.client.gui.Font.DisplayMode.SEE_THROUGH, 0, net.minecraft.client.renderer.LightTexture.FULL_BRIGHT);
            ps.popPose();
        }
        buf.endBatch();

        // which way items go, over belts close by
        VertexConsumer vc = buf.getBuffer(RenderType.lines());
        BlockPos at = mc.player.blockPosition();
        for (int cx = (at.getX() >> 4) - 1; cx <= (at.getX() >> 4) + 1; cx++) for (int cz = (at.getZ() >> 4) - 1; cz <= (at.getZ() >> 4) + 1; cz++) {
            LevelChunk chunk = mc.level.getChunkSource().getChunk(cx, cz, false);
            if (chunk == null) continue;
            for (BlockEntity be : chunk.getBlockEntities().values()) {
                BlockPos p = be.getBlockPos();
                if (!p.closerThan(at, 12)) continue;
                if (be instanceof ConveyorBlockEntity) arrow(vc, m, n, p, 0.45, be.getBlockState().getValue(ConveyorBlock.FACING), alpha);
            }
        }
        ps.popPose();
        buf.endBatch(RenderType.lines());
    }

    /** A chevron lying flat over the block, pointing where items go. */
    private static void arrow(VertexConsumer vc, Matrix4f m, Matrix3f n, BlockPos p, double up, Direction d, float a) {
        double cx = p.getX() + 0.5, cy = p.getY() + up, cz = p.getZ() + 0.5;
        double fx = d.getStepX(), fz = d.getStepZ(), sx = -fz, sz = fx;   // forward and sideways
        double[] tip = {cx + fx * 0.22, cy, cz + fz * 0.22};
        line(vc, m, n, tip, new double[]{cx - fx * 0.08 + sx * 0.2, cy, cz - fz * 0.08 + sz * 0.2}, ARROW, a * 0.9f);
        line(vc, m, n, tip, new double[]{cx - fx * 0.08 - sx * 0.2, cy, cz - fz * 0.08 - sz * 0.2}, ARROW, a * 0.9f);
    }

    /** The twelve edges of a block, grown a little so the outline sits just outside it. */
    private static void box(VertexConsumer vc, Matrix4f m, Matrix3f n, BlockPos p, double grow, int rgb, float a) {
        double x0 = p.getX() - grow, y0 = p.getY() - grow, z0 = p.getZ() - grow, x1 = p.getX() + 1 + grow, y1 = p.getY() + 1 + grow, z1 = p.getZ() + 1 + grow;
        double[][] c = {{x0, y0, z0}, {x1, y0, z0}, {x1, y0, z1}, {x0, y0, z1}, {x0, y1, z0}, {x1, y1, z0}, {x1, y1, z1}, {x0, y1, z1}};
        int[][] edges = {{0, 1}, {1, 2}, {2, 3}, {3, 0}, {4, 5}, {5, 6}, {6, 7}, {7, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
        for (int[] e : edges) line(vc, m, n, c[e[0]], c[e[1]], rgb, a);
    }

    private static void line(VertexConsumer vc, Matrix4f m, Matrix3f n, double[] s, double[] e, int rgb, float a) {
        float dx = (float) (e[0] - s[0]), dy = (float) (e[1] - s[1]), dz = (float) (e[2] - s[2]);
        float l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (l < 1e-5f) return;
        dx /= l; dy /= l; dz /= l;
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255, al = Math.round(Math.max(0, Math.min(1, a)) * 255);
        vc.vertex(m, (float) s[0], (float) s[1], (float) s[2]).color(r, g, b, al).normal(n, dx, dy, dz).endVertex();
        vc.vertex(m, (float) e[0], (float) e[1], (float) e[2]).color(r, g, b, al).normal(n, dx, dy, dz).endVertex();
    }

    /** Lines drawn over everything: vanilla's line shader with no depth test. */
    private static final class Xray extends RenderType {
        private Xray() { super("aof_industry_xray", DefaultVertexFormat.POSITION_COLOR_NORMAL, VertexFormat.Mode.LINES, 256, false, false, () -> {}, () -> {}); }
        static final RenderType LINES = create("aof_industry_xray_lines", DefaultVertexFormat.POSITION_COLOR_NORMAL, VertexFormat.Mode.LINES, 1024, false, false,
                CompositeState.builder().setShaderState(RENDERTYPE_LINES_SHADER).setLineState(new LineStateShard(OptionalDouble.of(2.0)))
                        .setLayeringState(VIEW_OFFSET_Z_LAYERING).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setOutputState(ITEM_ENTITY_TARGET)
                        .setWriteMaskState(COLOR_WRITE).setCullState(NO_CULL).setDepthTestState(NO_DEPTH_TEST).createCompositeState(false));
    }
}
