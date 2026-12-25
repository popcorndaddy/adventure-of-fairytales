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

/**
 * The Hive Altar and its pedestals: each stack floats and turns slowly above the block.
 * While the altar works, three bees circle above it, faster as the craft nears its end.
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
        boolean altar = be instanceof HiveAltarBlockEntity;
        item(be.stack(), ps, buf, light, t, altar ? 1.15 : 1.25, be);
        if (be instanceof HiveAltarBlockEntity a) {
            if (!a.output().isEmpty()) item(a.output(), ps, buf, light, t * 1.5f, 1.55, be);
            if (a.progress() > 0) bees(ps, buf, light, t, a.progress());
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

    private void bees(PoseStack ps, MultiBufferSource buf, int light, float t, int progress) {
        float speed = 2.5f + 4f * Math.min(1f, progress / 100f);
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

    @Override public boolean shouldRenderOffScreen(T be) { return be instanceof HiveAltarBlockEntity; }

    public static void register(net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers e) {
        e.registerBlockEntityRenderer(com.aof.mysticalbees.altar.HiveAltar.ALTAR_BE.get(), HiveAltarRenderer<HiveAltarBlockEntity>::new);
        e.registerBlockEntityRenderer(com.aof.mysticalbees.altar.HiveAltar.PEDESTAL_BE.get(), HiveAltarRenderer<HivePedestalBlockEntity>::new);
    }
}
