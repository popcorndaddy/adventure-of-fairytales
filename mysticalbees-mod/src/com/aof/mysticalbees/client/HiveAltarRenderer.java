package com.aof.mysticalbees.client;

import com.aof.mysticalbees.altar.HiveAltarBlockEntity;
import com.aof.mysticalbees.altar.HivePedestalBlockEntity;
import com.aof.mysticalbees.altar.StackHolder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import com.aof.mysticalbees.altar.HiveAltar;
import com.aof.mysticalbees.altar.HiveAltarBlock;
import com.aof.mysticalbees.altar.HiveAltarForming;
import com.aof.mysticalbees.altar.HivePedestalBlock;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.model.data.ModelData;
import org.joml.Matrix4f;

/**
 * The Hive Altar and its pedestals: each stack floats and turns slowly above the block.
 * While the altar works, three bees circle above it, faster as the craft nears its end.
 * While the upgrade plays (HiveAltarForming), it draws the blocks themselves as they reshape, the offering dissolving into
 * pollen, the Core, the bees flying in, the hex lines etching over the ground and the pulse.
 */
public class HiveAltarRenderer<T extends StackHolder> implements BlockEntityRenderer<T> {
    private static final ResourceLocation BEE = new ResourceLocation("textures/entity/bee/bee.png");
    private final ModelPart bee;

    public HiveAltarRenderer(BlockEntityRendererProvider.Context c) { bee = c.bakeLayer(ModelLayers.BEE); }

    @Override
    public void render(T be, float partial, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        var level = be.getLevel();
        if (level == null) return;
        float t = (level.getGameTime() % 72000L) + partial;
        if (be instanceof HiveAltarBlockEntity a && a.formingStart >= 0) { formingAltar(a, ps, buf, light, overlay, level.getGameTime() - a.formingStart + partial); return; }
        if (be instanceof HivePedestalBlockEntity p && p.formingStart >= 0) { formingPedestal(p, ps, buf, light, overlay, level.getGameTime() - p.formingStart + partial, t); return; }
        boolean altar = be instanceof HiveAltarBlockEntity;
        item(be.stack(), ps, buf, light, t, altar ? 1.15 : 1.3, be);
        if (be instanceof HiveAltarBlockEntity a) {
            if (!a.output().isEmpty()) item(a.output(), ps, buf, light, t * 1.5f, 1.55, be);
            if (a.progress() > 0) bees(ps, buf, light, t, a.progress() / (float) com.aof.mysticalbees.altar.HiveAltarRules.craftTicks(a.awakened()));
        }
    }

    private void item(ItemStack st, PoseStack ps, MultiBufferSource buf, int light, float t, double y, T be) {
        if (st.isEmpty()) return;
        ps.pushPose();
        ps.translate(0.5, y + 0.04 * Math.sin(t * 0.08), 0.5);
        ps.mulPose(Axis.YP.rotationDegrees(t * 2));
        ps.scale(0.45f, 0.45f, 0.45f);
        Minecraft.getInstance().getItemRenderer().renderStatic(st, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, ps, buf, be.getLevel(), (int) be.getBlockPos().asLong());
        ps.popPose();
    }

    private void bees(PoseStack ps, MultiBufferSource buf, int light, float t, float done) {
        float speed = 2.5f + 4f * Math.min(1f, done);
        var vc = buf.getBuffer(RenderType.entityCutoutNoCull(BEE));
        ModelPart body = bee.getChild("bone");
        float flap = (float) Math.sin(t * 2.2f) * 0.6f;
        body.getChild("right_wing").zRot = flap; body.getChild("left_wing").zRot = -flap;
        for (int i = 0; i < 3; i++) {
            double a = Math.toRadians(t * speed + i * 120);
            ps.pushPose();
            ps.translate(0.5 + Math.cos(a) * 1.3, 1.6 + 0.12 * Math.sin(t * 0.15 + i), 0.5 + Math.sin(a) * 1.3);
            ps.mulPose(Axis.YP.rotation((float) (-a)));   // face along the circle
            ps.scale(0.35f, -0.35f, -0.35f);
            bee.render(ps, vc, light, OverlayTexture.NO_OVERLAY);
            ps.popPose();
        }
    }

    // ---------------------------------------------------------------- the upgrade
    private static final ResourceLocation HEX = new ResourceLocation(com.aof.mysticalbees.MysticalBees.MODID, "textures/block/hive_altar_hex.png");
    static final int FULL = 0xF000F0;

    /** A block drawn by hand while the upgrade plays: Mystical Agriculture's until it reshapes, then ours, squashed or
     *  stretched from its foot. */
    private static void block(BlockState state, double height, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        if (state == null) return;
        ps.pushPose();
        ps.scale(1, (float) height, 1);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, ps, buf, light, overlay, ModelData.EMPTY, null);
        ps.popPose();
    }

    /** Before it reshapes, the block it was made from (Mystical Agriculture's, or the Hive Altar's for the Awakened tier); after,
     *  its own block. */
    private static BlockState shapeState(HiveAltarForming.Shape s, String from, BlockState ours) {
        if (s.hive() || from.isEmpty()) return ours;
        var b = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new ResourceLocation(from));
        return b == null || b == net.minecraft.world.level.block.Blocks.AIR ? ours : b.defaultBlockState();
    }

    private void formingPedestal(HivePedestalBlockEntity be, PoseStack ps, MultiBufferSource buf, int light, int overlay, double ft, float t) {
        var f = HiveAltarForming.frame(ft);
        HiveAltarForming.Shape s = f.pedestals().get(Math.max(0, Math.min(7, be.ring)));
        block(shapeState(s, be.formingFrom, be.getBlockState().setValue(HivePedestalBlock.FORMING, false)), s.height(), ps, buf, light, overlay);
        HiveAltarForming.Item it = f.items().get(Math.max(0, Math.min(7, be.ring)));
        if (it.scale() > 0.01 && !be.offering.isEmpty()) {
            ps.pushPose();
            ps.translate(0.5, 1.3 + it.lift(), 0.5);
            ps.mulPose(Axis.YP.rotationDegrees(t * 2));
            ps.scale((float) (0.45 * it.scale()), (float) (0.45 * it.scale()), (float) (0.45 * it.scale()));
            Minecraft.getInstance().getItemRenderer().renderStatic(be.offering, ItemDisplayContext.FIXED, FULL, OverlayTexture.NO_OVERLAY, ps, buf, be.getLevel(), (int) be.getBlockPos().asLong());
            ps.popPose();
        }
    }

    private void formingAltar(HiveAltarBlockEntity be, PoseStack ps, MultiBufferSource buf, int light, int overlay, double ft) {
        var f = HiveAltarForming.frame(ft);
        block(shapeState(f.altar(), be.formingFrom, be.getBlockState().setValue(HiveAltarBlock.FORMING, false)), f.altar().height(), ps, buf, light, overlay);
        var core = f.core();
        if (core.scale() > 0.01) {
            ps.pushPose();
            ps.translate(0.5, core.y(), 0.5);
            ps.mulPose(Axis.YP.rotationDegrees((float) core.yaw()));
            ps.scale((float) (0.5 * core.scale()), (float) (0.5 * core.scale()), (float) (0.5 * core.scale()));
            Minecraft.getInstance().getItemRenderer().renderStatic(new ItemStack(HiveAltar.CORE.get()), ItemDisplayContext.FIXED, FULL, OverlayTexture.NO_OVERLAY, ps, buf, be.getLevel(), 0);
            ps.popPose();
        }
        // the hex cells on the ground (the floor's top is this block's bottom)
        VertexConsumer hex = buf.getBuffer(RenderType.entityTranslucentEmissive(HEX));
        Matrix4f m = ps.last().pose();
        for (var h : f.hexes()) {
            float x0 = (float) (h.x() - h.size()), x1 = (float) (h.x() + h.size()), z0 = (float) (h.z() - h.size()), z1 = (float) (h.z() + h.size()), y = 0.015f;
            int a = (int) (h.alpha() * 255);
            hex.vertex(m, x0, y, z0).color(255, 255, 255, a).uv(0, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL).normal(0, 1, 0).endVertex();
            hex.vertex(m, x0, y, z1).color(255, 255, 255, a).uv(0, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL).normal(0, 1, 0).endVertex();
            hex.vertex(m, x1, y, z1).color(255, 255, 255, a).uv(1, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL).normal(0, 1, 0).endVertex();
            hex.vertex(m, x1, y, z0).color(255, 255, 255, a).uv(1, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL).normal(0, 1, 0).endVertex();
        }
        // the pollen motes and the pulse: soft gold quads in vanilla's lightning (glow) render type, turned to the camera
        VertexConsumer glow = buf.getBuffer(RenderType.lightning());
        var cam = Minecraft.getInstance().gameRenderer.getMainCamera();
        org.joml.Vector3f left = cam.getLeftVector(), up = cam.getUpVector();
        // the Awakened tier's upgrade burns paler and brighter, like its glowing honey and gold
        int mr = 255, mg = be.awakened() ? 238 : 214, mb = be.awakened() ? 160 : 80;
        for (var mo : f.motes()) {
            float s = (float) mo.size();
            float x = (float) mo.x(), y = (float) mo.y(), z = (float) mo.z();
            float lx = left.x() * s, ly = left.y() * s, lz = left.z() * s, ux = up.x() * s, uy = up.y() * s, uz = up.z() * s;
            glow.vertex(m, x - lx - ux, y - ly - uy, z - lz - uz).color(mr, mg, mb, 220).endVertex();
            glow.vertex(m, x - lx + ux, y - ly + uy, z - lz + uz).color(mr, mg, mb, 220).endVertex();
            glow.vertex(m, x + lx + ux, y + ly + uy, z + lz + uz).color(mr, mg, mb, 220).endVertex();
            glow.vertex(m, x + lx - ux, y + ly - uy, z + lz - uz).color(mr, mg, mb, 220).endVertex();
        }
        if (f.pulseAlpha() > 0) {
            int a = (int) (f.pulseAlpha() * 230);
            float r0 = (float) Math.max(0, f.pulseRadius() - 0.18), r1 = (float) f.pulseRadius() + 0.18f, y = 0.04f;
            for (int k = 0; k < 48; k++) {
                double a0 = Math.PI * 2 * k / 48, a1 = Math.PI * 2 * (k + 1) / 48;
                float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0), c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
                glow.vertex(m, 0.5f + c0 * r0, y, 0.5f + s0 * r0).color(255, be.awakened() ? 246 : 232, be.awakened() ? 210 : 150, a).endVertex();
                glow.vertex(m, 0.5f + c0 * r1, y, 0.5f + s0 * r1).color(255, be.awakened() ? 246 : 232, be.awakened() ? 210 : 150, a).endVertex();
                glow.vertex(m, 0.5f + c1 * r1, y, 0.5f + s1 * r1).color(255, be.awakened() ? 246 : 232, be.awakened() ? 210 : 150, a).endVertex();
                glow.vertex(m, 0.5f + c1 * r0, y, 0.5f + s1 * r0).color(255, be.awakened() ? 246 : 232, be.awakened() ? 210 : 150, a).endVertex();
            }
        }
        // the bees: vanilla's bee model, as the working altar's circling bees are drawn
        var vc = buf.getBuffer(RenderType.entityCutoutNoCull(BEE));
        ModelPart body = bee.getChild("bone");
        float flap = (float) Math.sin(ft * 2.2) * 0.6f;
        body.getChild("right_wing").zRot = flap; body.getChild("left_wing").zRot = -flap;
        for (var b : f.bees()) {
            ps.pushPose();
            ps.translate(b.x(), b.y(), b.z());
            ps.mulPose(Axis.YP.rotationDegrees((float) -b.yaw()));
            float s = (float) (0.35 * b.scale());
            ps.scale(s, -s, -s);
            bee.render(ps, vc, light, OverlayTexture.NO_OVERLAY);
            ps.popPose();
        }
    }

    @Override public boolean shouldRenderOffScreen(T be) { return be instanceof HiveAltarBlockEntity; }

    public static void register(net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers e) {
        e.registerBlockEntityRenderer(com.aof.mysticalbees.altar.HiveAltar.ALTAR_BE.get(), HiveAltarRenderer<HiveAltarBlockEntity>::new);
        e.registerBlockEntityRenderer(com.aof.mysticalbees.altar.HiveAltar.PEDESTAL_BE.get(), HiveAltarRenderer<HivePedestalBlockEntity>::new);
    }
}
