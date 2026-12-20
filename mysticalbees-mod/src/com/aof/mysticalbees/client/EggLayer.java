package com.aof.mysticalbees.client;

import com.aof.mysticalbees.MysticalBees;
import com.aof.mysticalbees.species.EasterEggs;
import com.aof.mysticalbees.species.MysticalBee;
import com.mojang.blaze3d.vertex.PoseStack;
import cy.jdkdigital.productivebees.client.render.entity.model.ProductiveBeeModel;
import cy.jdkdigital.productivebees.common.entity.bee.ProductiveBee;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

/**
 * Draws a look-alike's accessories over Productive Bees' own bee (owner, 20 Dec): Thor's helmet, cape and hammer (the
 * hammer crackles with lightning now and then), Jack Frost's scarf and the May Queen's flower crown.
 */
public class EggLayer extends RenderLayer<ProductiveBee, ProductiveBeeModel<ProductiveBee>> {
    private record Look(EggModel model, ResourceLocation texture) {}

    private static final ResourceLocation[] THOR_SPARKS = {
            new ResourceLocation(MysticalBees.MODID, "textures/entity/bee/thunder/thor_spark_0.png"),
            new ResourceLocation(MysticalBees.MODID, "textures/entity/bee/thunder/thor_spark_1.png")};

    private final Map<String, Look> looks;

    public EggLayer(RenderLayerParent<ProductiveBee, ProductiveBeeModel<ProductiveBee>> parent, EntityModelSet models) {
        super(parent);
        looks = Map.of(
                EasterEggs.THOR, new Look(new EggModel(models.bakeLayer(EggModel.THOR)), tex("thunder", "thor")),
                EasterEggs.JACK_FROST, new Look(new EggModel(models.bakeLayer(EggModel.JACK_FROST)), tex("frost", "jack_frost")),
                EasterEggs.MAY_QUEEN, new Look(new EggModel(models.bakeLayer(EggModel.MAY_QUEEN)), tex("bloom", "may_queen")));
    }

    private static ResourceLocation tex(String bee, String egg) {
        return new ResourceLocation(MysticalBees.MODID, "textures/entity/bee/" + bee + "/" + egg + ".png");
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, ProductiveBee entity, float limbSwing,
                       float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!(entity instanceof MysticalBee bee) || bee.isInvisible()) return;
        Look look = looks.get(bee.egg());
        if (look == null) return;
        EggModel m = look.model();
        getParentModel().copyPropertiesTo(m);
        m.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
        m.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        m.renderToBuffer(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(look.texture())), light,
                LivingEntityRenderer.getOverlayCoords(entity, 0.0F), 1.0F, 1.0F, 1.0F, 1.0F);
        int spark = EasterEggs.THOR.equals(bee.egg()) ? MysticalBee.thorSparkTick(bee.tickCount, bee.getId()) : -1;
        if (spark >= 0) {   // the hammer's crackle, full-bright, alternating its two frames
            m.renderToBuffer(pose, buffers.getBuffer(RenderType.eyes(THOR_SPARKS[(spark / 2) % 2])), light,
                    OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
