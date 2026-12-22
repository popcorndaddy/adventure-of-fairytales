package com.aof.industry.compat;

import com.aof.industry.Registry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/** Draws the spectacles on the face when they're in a Curios slot, exactly as the head slot does (vanilla's head-item pose). */
public final class CuriosClient {
    private CuriosClient() {}

    public static void init() { CuriosRendererRegistry.register(Registry.INSPECTORS_SPECTACLES.get(), Face::new); }

    private static final class Face implements ICurioRenderer {
        @Override
        public <T extends LivingEntity, M extends EntityModel<T>> void render(ItemStack stack, SlotContext slot, PoseStack ps, RenderLayerParent<T, M> parent,
                MultiBufferSource buffers, int light, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
            if (!(parent.getModel() instanceof HumanoidModel<?> model)) return;
            ps.pushPose();
            model.head.translateAndRotate(ps);
            ps.translate(0, -0.25, 0);                       // vanilla's CustomHeadLayer.translateToHead
            ps.mulPose(Axis.YP.rotationDegrees(180));
            ps.scale(0.625f, -0.625f, -0.625f);
            Minecraft.getInstance().getItemRenderer().renderStatic(slot.entity(), stack, ItemDisplayContext.HEAD, false, ps, buffers,
                    slot.entity().level(), light, OverlayTexture.NO_OVERLAY, 0);
            ps.popPose();
        }
    }
}
