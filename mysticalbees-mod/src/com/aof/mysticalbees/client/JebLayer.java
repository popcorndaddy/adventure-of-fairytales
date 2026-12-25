package com.aof.mysticalbees.client;

import com.mojang.blaze3d.vertex.PoseStack;
import cy.jdkdigital.productivebees.client.render.entity.model.ProductiveBeeModel;
import cy.jdkdigital.productivebees.common.entity.bee.ProductiveBee;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;

/**
 * Vanilla's jeb_ sheep joke for our bees (owner, 20 Dec): a bee named "jeb_" with a name tag fades through the dye
 * colours, drawn as a see-through coloured copy of the bee over itself. Only how it looks changes.
 */
public class JebLayer extends RenderLayer<ProductiveBee, ProductiveBeeModel<ProductiveBee>> {
    /** Ticks each colour lasts, as vanilla's sheep. */
    static final int STEP = 25;
    /** How strongly the colour shows over the bee. */
    static final float STRENGTH = 0.6F;

    private final ProductiveBeeModel<ProductiveBee> model;

    public JebLayer(RenderLayerParent<ProductiveBee, ProductiveBeeModel<ProductiveBee>> parent, ModelPart part) {
        super(parent);
        this.model = new ProductiveBeeModel<>(part, "default");
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, ProductiveBee bee, float limbSwing,
                       float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (bee.isInvisible() || !bee.hasCustomName() || !"jeb_".equals(bee.getName().getString())) return;
        int i = bee.tickCount / STEP + bee.getId();
        int n = DyeColor.values().length;
        float f = ((bee.tickCount % STEP) + partialTicks) / STEP;
        float[] a = rgb(DyeColor.byId(i % n)), b = rgb(DyeColor.byId((i + 1) % n));
        getParentModel().copyPropertiesTo(model);
        model.prepareMobModel(bee, limbSwing, limbSwingAmount, partialTicks);
        model.setupAnim(bee, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(getTextureLocation(bee))), light,
                LivingEntityRenderer.getOverlayCoords(bee, 0.0F),
                Mth.lerp(f, a[0], b[0]), Mth.lerp(f, a[1], b[1]), Mth.lerp(f, a[2], b[2]), STRENGTH);
    }

    private static float[] rgb(DyeColor c) {
        int v = c.getTextColor();
        return new float[]{((v >> 16) & 255) / 255F, ((v >> 8) & 255) / 255F, (v & 255) / 255F};
    }
}
