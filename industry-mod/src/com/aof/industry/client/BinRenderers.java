package com.aof.industry.client;

import com.aof.industry.bin.BinBlock;
import com.aof.industry.bin.BinBlockEntity;
import com.aof.industry.bin.BinControllerBlockEntity;
import com.aof.industry.bin.Drawer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** What each drawer holds and how many, flat on its front; the drawer just used slides out a little and back. */
final class BinRenderers {
    private BinRenderers() {}
    private static final float[][][] BOX = {{{2, 1.5f, 14, 14.5f}}, {{2, 8.5f, 14, 14.5f}, {2, 1.5f, 14, 7.5f}}, {{8.5f, 8.5f, 14, 14.5f}, {2, 8.5f, 7.5f, 14.5f}, {8.5f, 1.5f, 14, 7.5f}, {2, 1.5f, 7.5f, 7.5f}}};
    private static final float[][] PACKED = {{2, 1.5f, 14, 10.5f}};
    /** Drawer models by wood and number of drawers, for the one that's moving. */
    static ResourceLocation drawer(BlockState s, int i) {
        var id = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(s.getBlock()); return new ResourceLocation(id.getNamespace(), "block/" + id.getPath() + "_drawer" + i);
    }
    static java.util.List<ResourceLocation> models() {
        java.util.List<ResourceLocation> out = new java.util.ArrayList<>();
        for (var b : java.util.stream.Stream.concat(com.aof.industry.Registry.BINS.stream(), java.util.stream.Stream.of(com.aof.industry.Registry.COMPACTOR)).toList()) for (int i = 0; i < ((BinBlock) b.get()).drawers; i++) out.add(drawer(b.get().defaultBlockState(), i));
        return out;
    }

    static void front(PoseStack ps, Direction f) { ps.translate(0.5, 0, 0.5); ps.mulPose(Axis.YP.rotationDegrees(-MachineRenderers.yRot(f))); ps.translate(-0.5, 0, -0.5); }

    static final class Bin implements BlockEntityRenderer<BinBlockEntity> {
        private final Font font;
        Bin(BlockEntityRendererProvider.Context c) { font = c.getFont(); }
        @Override public void render(BinBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            BlockState s = be.getBlockState(); Direction f = s.getValue(BinBlock.FACING); int n = be.drawers.length, open = s.getValue(BinBlock.OPEN) - 1;
            int lit = be.getLevel() == null ? light : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().relative(f));
            float[][] at = ((BinBlock) s.getBlock()).packed ? PACKED : BOX[n == 1 ? 0 : n == 2 ? 1 : 2];
            ps.pushPose(); front(ps, f);
            for (int i = 0; i < n; i++) {
                float out = 0;
                if (i == open && be.getLevel() != null) { double t = Math.min(1, (be.getLevel().getGameTime() - be.openedAt + pt) / BinBlockEntity.SLIDE); out = (float) (2.2 * Math.sin(Math.PI * Math.pow(t, 0.7)) / 16); }
                ps.pushPose(); ps.translate(0, 0, -out);
                if (i == open) MachineRenderers.model(ps, buf, drawer(s, i), s, lit, overlay);
                Drawer d = be.drawers[i]; float[] b = at[i];
                // a 4-drawer Bin's drawings are laid out mirrored: its first drawer is on the left as you face it
                if (!d.kind.isEmpty()) face(ps, buf, d, (b[0] + b[2]) / 32, b[1] / 16, b[3] / 16, n == 4, lit, overlay, be);
                ps.popPose();
            }
            ps.popPose();
        }
        private void face(PoseStack ps, MultiBufferSource buf, Drawer d, float x, float y0, float y1, boolean small, int light, int overlay, BinBlockEntity be) {
            float h = y1 - y0, size = h * (h > 0.6 ? 0.55f : 0.5f);
            ps.pushPose(); ps.translate(x, y0 + 0.1 + (h - 0.2) / 2, -0.012); ps.mulPose(Axis.YP.rotationDegrees(180)); ps.scale(size, size, 0.01f);
            ps.last().normal().identity();
            Minecraft.getInstance().getItemRenderer().renderStatic(d.kind, ItemDisplayContext.GUI, light, overlay, ps, buf, be.getLevel(), 0);
            ps.popPose();
            if (Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(be.getBlockPos())) > 24 * 24) return;
            String t = com.aof.industry.power.PowerReading.number(d.count); float k = small ? 0.0065f : 0.0085f;
            ps.pushPose(); ps.translate(x, y0 + 0.1, -0.022); ps.mulPose(Axis.ZP.rotationDegrees(180)); ps.scale(k, k, k);
            font.drawInBatch(t, -font.width(t) / 2f + 0.5f, 0, d.count == 0 ? 0xFF8A7A68 : 0xFFFFF3DC, true, ps.last().pose(), buf, Font.DisplayMode.POLYGON_OFFSET, 0, light);
            if (d.locked) font.drawInBatch("\u2022", font.width(t) / 2f + 2, 0, 0xFFE8B048, false, ps.last().pose(), buf, Font.DisplayMode.POLYGON_OFFSET, 0, light);
            ps.popPose();
        }
        @Override public int getViewDistance() { return 48; }
    }

    /** The backpack on the controller's rack. */
    static final class Controller implements BlockEntityRenderer<BinControllerBlockEntity> {
        Controller(BlockEntityRendererProvider.Context c) {}
        @Override public void render(BinControllerBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            ItemStack b = be.bag(); if (b.isEmpty()) return;
            ps.pushPose(); front(ps, be.getBlockState().getValue(com.aof.industry.bin.BinControllerBlock.FACING)); ps.translate(0.5, 0.86, 0.8); ps.scale(0.62f, 0.62f, 0.62f);
            Minecraft.getInstance().getItemRenderer().renderStatic(b, ItemDisplayContext.FIXED, light, overlay, ps, buf, be.getLevel(), 0); ps.popPose();
        }
    }
}
