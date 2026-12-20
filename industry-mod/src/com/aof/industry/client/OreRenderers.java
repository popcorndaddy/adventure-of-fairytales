package com.aof.industry.client;

import com.aof.industry.ore.CrusherBlockEntity;
import com.aof.industry.ore.SifterBlockEntity;
import com.aof.industry.ore.SiftingTableBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** The moving parts of Chapter 6: the Crusher's drums, the Sifter's sieve, the ore on the Sifting Table, and the crushed ore
 *  lying in each, in the ore's own colour. Same poses as tools/industry_art/sifting/preview.py. */
public final class OreRenderers {
    private OreRenderers() {}
    private static ResourceLocation id(String s) { return new ResourceLocation("aof_industry", "block/" + s); }
    static final ResourceLocation DRUM = id("crusher_drum"), ORE = id("crusher_ore"), TRAY = id("tray_crushed"), SIEVE = id("sifter_sieve");
    static final ResourceLocation[] BED = {id("sifting_bed_0"), id("sifting_bed_1"), id("sifting_bed_2"), id("sifting_bed_3")};
    static final ResourceLocation[] MODELS = {DRUM, ORE, TRAY, SIEVE, BED[0], BED[1], BED[2], BED[3]};
    private static final float PX = 1 / 16f;

    private static void drum(PoseStack ps, MultiBufferSource buf, BlockState st, double x, double deg, int light, int overlay) {
        ps.pushPose();
        ps.translate(x * PX, 9 * PX, 0); ps.mulPose(Axis.ZP.rotationDegrees((float) deg)); ps.translate(-0.5, -0.5, 0);
        MachineRenderers.model(ps, buf, DRUM, st, light, overlay);
        ps.popPose();
    }
    /** Crushed ore in the front tray, between {@code x0} and {@code x1} pixels. */
    private static void tray(PoseStack ps, MultiBufferSource buf, BlockState st, ItemStack s, double x0, double x1, int light, int overlay) {
        if (s.isEmpty()) return;
        ps.pushPose();
        ps.translate(x0 * PX, 0, 0); ps.scale((float) ((x1 - x0) / 10), 1, 1); ps.translate(-3 * PX, 0, 0);
        MachineRenderers.metal(ps, buf, TRAY, st, MetalLook.tint(s), light, overlay);
        ps.popPose();
    }

    public static final class Crusher implements BlockEntityRenderer<CrusherBlockEntity> {
        public Crusher(BlockEntityRendererProvider.Context c) {}
        @Override public void render(CrusherBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            BlockState st = be.getBlockState(); double a = be.motion.flywheel.angle(pt);
            ps.pushPose();
            MachineRenderers.face(ps, st);
            drum(ps, buf, st, 4.75, -a, light, overlay); drum(ps, buf, st, 11.25, a + 22.5, light, overlay);          // both pull down between them
            if (!be.shown(0).isEmpty()) MachineRenderers.metal(ps, buf, ORE, st, MetalLook.tint(be.shown(0)), light, overlay);
            tray(ps, buf, st, be.shown(1), 3, 13, light, overlay);
            ps.popPose();
        }
    }

    public static final class Sifter implements BlockEntityRenderer<SifterBlockEntity> {
        public Sifter(BlockEntityRendererProvider.Context c) {}
        @Override public void render(SifterBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            BlockState st = be.getBlockState(); var w = be.motion.flywheel;
            double shake = 2.5 * w.spin() * Math.sin(Math.toRadians(w.angle(pt) * 12));          // a quick shake that dies away with the wheel
            ps.pushPose();
            MachineRenderers.face(ps, st);
            ps.pushPose();
            ps.translate(0, 10 * PX, 0.5); ps.mulPose(Axis.XP.rotationDegrees((float) -(9 + shake))); ps.translate(0, -10 * PX, -0.5);
            MachineRenderers.model(ps, buf, SIEVE, st, light, overlay);
            ps.popPose();
            tray(ps, buf, st, be.shown(1), 3, 7.5, light, overlay); tray(ps, buf, st, be.shown(2), 8.5, 13, light, overlay);
            ps.popPose();
        }
    }

    public static final class Table implements BlockEntityRenderer<SiftingTableBlockEntity> {
        /** Where nuggets show through, in pixels, with a turn each. The middle clears first. */
        private static final double[][] SPOTS = {{7.2, 7.6, 20}, {9.4, 8.8, 140}, {6.2, 9.9, 260}, {10.4, 5.8, 75}, {4.9, 6.3, 310}, {8.3, 11.3, 190}};
        public Table(BlockEntityRendererProvider.Context c) {}
        @Override public void render(SiftingTableBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            if (be.ore().isEmpty()) return;
            float[] c = MetalLook.tint(be.ore()).clone();
            for (int i = 0; i < 3; i++) c[i] = 1 - 0.4f * (1 - c[i]);                    // gravel, with a little of the ore's colour
            MachineRenderers.metal(ps, buf, BED[be.stage()], be.getBlockState(), c, light, overlay);
            if (be.nugget().isEmpty() || be.stage() < 2) return;
            for (int i = 0; i < (be.stage() == 2 ? 3 : SPOTS.length); i++) {
                ps.pushPose();
                ps.translate(SPOTS[i][0] * PX, 11.25 * PX, SPOTS[i][1] * PX);
                ps.mulPose(Axis.YP.rotationDegrees((float) SPOTS[i][2])); ps.mulPose(Axis.XP.rotationDegrees(90)); ps.scale(0.28f, 0.28f, 0.28f);
                Minecraft.getInstance().getItemRenderer().renderStatic(be.nugget(), ItemDisplayContext.FIXED, light, overlay, ps, buf, be.getLevel(), 0);
                ps.popPose();
            }
        }
    }
}
