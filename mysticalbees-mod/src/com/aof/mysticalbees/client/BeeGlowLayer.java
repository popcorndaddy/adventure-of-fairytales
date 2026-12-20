package com.aof.mysticalbees.client;

import com.aof.mysticalbees.MysticalBees;
import com.mojang.blaze3d.vertex.PoseStack;
import cy.jdkdigital.productivebees.client.render.entity.model.ProductiveBeeModel;
import cy.jdkdigital.productivebees.common.entity.bee.ProductiveBee;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

/**
 * A soft glow drawn over some of our bees in the dark (owner, 20 Dec: "the glow bee should also slightly glow at
 * night"). The glowing parts are a second texture, textures/entity/bee/<name>/bee_glow.png, drawn full-bright on
 * Productive Bees' own body model, and faded out as the light around the bee rises, so it shows at night and in caves
 * but hardly in daylight.
 */
public class BeeGlowLayer extends RenderLayer<ProductiveBee, ProductiveBeeModel<ProductiveBee>> {
    /** Bees that glow, by their texture folder name. */
    private static final Map<String, ResourceLocation> GLOWING = Map.of(
            "glow", new ResourceLocation(MysticalBees.MODID, "textures/entity/bee/glow/bee_glow.png"));
    /** Glow strength in full daylight, as a share of the glow at night. */
    private static final float DAYLIGHT_GLOW = 0.15F;

    private final ProductiveBeeModel<ProductiveBee> model;

    public BeeGlowLayer(RenderLayerParent<ProductiveBee, ProductiveBeeModel<ProductiveBee>> parent, ModelPart part) {
        super(parent);
        this.model = new ProductiveBeeModel<>(part, "default");
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, ProductiveBee bee, float limbSwing,
                       float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        ResourceLocation tex = GLOWING.get(bee.getBeeName());
        if (tex == null || bee.isInvisible()) return;
        float lit = bee.level().getMaxLocalRawBrightness(bee.blockPosition()) / 15.0F;
        float glow = strength(lit);
        getParentModel().copyPropertiesTo(model);
        model.prepareMobModel(bee, limbSwing, limbSwingAmount, partialTicks);
        model.setupAnim(bee, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        model.renderToBuffer(pose, buffers.getBuffer(RenderType.eyes(tex)), light, OverlayTexture.NO_OVERLAY,
                glow, glow, glow, 1.0F);
    }

    /** Full glow in the dark, fading to {@link #DAYLIGHT_GLOW} in full light. */
    static float strength(float lit) {
        float l = Math.max(0.0F, Math.min(1.0F, lit));
        return 1.0F - (1.0F - DAYLIGHT_GLOW) * l;
    }
}
