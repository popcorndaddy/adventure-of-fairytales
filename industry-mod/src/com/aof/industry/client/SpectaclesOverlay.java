package com.aof.industry.client;

import com.aof.industry.Net;
import com.aof.industry.arm.TransferArmBlock;
import com.aof.industry.arm.TransferArmBlockEntity;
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
 * What the Inspector's Spectacles show while worn: a faint violet outline, through walls, on every storage block an Assembler
 * near you reaches (gold on the Assembler and the machines it uses); small arrows over belts and Transfer Arms showing which
 * way items go; and beside the crosshair, a few plain lines on the machine or Budding Resonance you look at. Fades in and out.
 */
public final class SpectaclesOverlay {
    private SpectaclesOverlay() {}

    private static final int VIOLET = 0xB58CFF, GOLD = 0xE8C060, ARROW = 0x9FE6F2, FADE = 10;
    private static List<BlockPos> storage = List.of(), machines = List.of();
    private static BlockPos looking, readFor;
    private static List<Component> lines = List.of();
    private static int askAge;
    private static float shown, shownPrev;

    public static void view(List<BlockPos> s, List<BlockPos> m) { storage = s; machines = m; }
    public static void say(BlockPos pos, List<Component> l) { if (pos.equals(looking)) { readFor = pos; lines = l; } }

    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        boolean on = mc.player != null && mc.level != null && SpectaclesItem.worn(mc.player);
        shownPrev = shown;
        shown = Math.max(0, Math.min(1, shown + (on ? 1f : -1f) / FADE));
        if (!on) { storage = List.of(); machines = List.of(); looking = null; lines = List.of(); return; }
        BlockPos now = mc.hitResult instanceof BlockHitResult bh && bh.getType() == HitResult.Type.BLOCK ? bh.getBlockPos().immutable() : null;
        if (now == null) { looking = null; lines = List.of(); return; }
        if (!now.equals(looking)) { looking = now; lines = List.of(); askAge = 99; }
        if (++askAge >= 10) { askAge = 0; Net.toServer(new Net.SpectaclesAsk(now)); }   // twice a second, so readouts stay live
    }

    /** The readout, just right of the crosshair. */
    public static void hud(ForgeGui gui, GuiGraphics g, float pt, int w, int h) {
        Minecraft mc = Minecraft.getInstance();
        if (shown <= 0 || lines.isEmpty() || looking == null || !looking.equals(readFor) || mc.options.hideGui) return;
        int a = Math.round(255 * shown), y = h / 2 - lines.size() * 5;
        for (Component c : lines) { g.drawString(mc.font, c, w / 2 + 12, y, (a << 24) | 0xE6EEFF, true); y += 10; }
    }

    public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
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
        buf.endBatch(Xray.LINES);

        // which way items go, over belts and arms close by
        VertexConsumer vc = buf.getBuffer(RenderType.lines());
        BlockPos at = mc.player.blockPosition();
        for (int cx = (at.getX() >> 4) - 1; cx <= (at.getX() >> 4) + 1; cx++) for (int cz = (at.getZ() >> 4) - 1; cz <= (at.getZ() >> 4) + 1; cz++) {
            LevelChunk chunk = mc.level.getChunkSource().getChunk(cx, cz, false);
            if (chunk == null) continue;
            for (BlockEntity be : chunk.getBlockEntities().values()) {
                BlockPos p = be.getBlockPos();
                if (!p.closerThan(at, 12)) continue;
                if (be instanceof ConveyorBlockEntity) arrow(vc, m, n, p, 0.45, be.getBlockState().getValue(ConveyorBlock.FACING), alpha);
                else if (be instanceof TransferArmBlockEntity) arrow(vc, m, n, p, 1.15, be.getBlockState().getValue(TransferArmBlock.FACING), alpha);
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
