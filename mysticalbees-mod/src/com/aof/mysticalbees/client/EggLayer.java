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
 * hammer crackles with lightning now and then), Jack Frost's scarf and the May Queen's flower crown; and batch 2's
 * (owner, 22 Dec): Prometheus's torch and circlet, the Phoenix's flame feathers, the Headless Horseman's pumpkin and
 * cloak, and Little Warden's tendrils and heart, whose glowing parts are drawn again full-bright (EggGlow).
 */
public class EggLayer extends RenderLayer<ProductiveBee, ProductiveBeeModel<ProductiveBee>> {
    /** glow: the two full-bright frames drawn over the look, or none. */
    private record Look(EggModel model, ResourceLocation texture, ResourceLocation[] glow) {
        Look(EggModel model, ResourceLocation texture) { this(model, texture, null); }
    }

    private static final ResourceLocation[] THOR_SPARKS = {
            new ResourceLocation(MysticalBees.MODID, "textures/entity/bee/thunder/thor_spark_0.png"),
            new ResourceLocation(MysticalBees.MODID, "textures/entity/bee/thunder/thor_spark_1.png")};

    private final Map<String, Look> looks;
    /** Every Dragon Bee's horns and spines (rework batch 6), coloured by its own textures/entity/bee/<name>/dragon_parts.png. */
    private final EggModel dragon;
    private final Map<String, ResourceLocation> dragonTex = new java.util.HashMap<>();

    public EggLayer(RenderLayerParent<ProductiveBee, ProductiveBeeModel<ProductiveBee>> parent, EntityModelSet models) {
        super(parent);
        dragon = new EggModel(models.bakeLayer(EggModel.DRAGON));
        looks = Map.ofEntries(
                Map.entry(EasterEggs.THOR, new Look(new EggModel(models.bakeLayer(EggModel.THOR)), tex("thunder", "thor"))),
                Map.entry(EasterEggs.JACK_FROST, new Look(new EggModel(models.bakeLayer(EggModel.JACK_FROST)), tex("frost", "jack_frost"))),
                Map.entry(EasterEggs.MAY_QUEEN, new Look(new EggModel(models.bakeLayer(EggModel.MAY_QUEEN)), tex("bloom", "may_queen"))),
                Map.entry(EasterEggs.PROMETHEUS, glowing(models, EggModel.PROMETHEUS, "cinder", "prometheus")),
                Map.entry(EasterEggs.PHOENIX, glowing(models, EggModel.PHOENIX, "ember", "phoenix")),
                Map.entry(EasterEggs.HEADLESS_HORSEMAN, glowing(models, EggModel.HEADLESS_HORSEMAN, "grave", "headless_horseman")),
                Map.entry(EasterEggs.LITTLE_WARDEN, glowing(models, EggModel.LITTLE_WARDEN, "echo", "little_warden")),
                Map.entry(EasterEggs.SLEEPYHEAD, new Look(new EggModel(models.bakeLayer(EggModel.SLEEPYHEAD)), tex("moon", "sleepyhead"))),
                Map.entry(EasterEggs.SNOW_QUEEN, new Look(new EggModel(models.bakeLayer(EggModel.SNOW_QUEEN)), tex("rime", "snow_queen"))),
                Map.entry(EasterEggs.MUMMY, new Look(new EggModel(models.bakeLayer(EggModel.MUMMY)), tex("ancient", "mummy"))),
                Map.entry(EasterEggs.GREEN_KNIGHT, new Look(new EggModel(models.bakeLayer(EggModel.GREEN_KNIGHT)), tex("grove", "green_knight"))),
                Map.entry(EasterEggs.BANSHEE, new Look(new EggModel(models.bakeLayer(EggModel.BANSHEE)), tex("wraith", "banshee"))),
                Map.entry(EasterEggs.ELDER_WYRM, new Look(new EggModel(models.bakeLayer(EggModel.ELDER_WYRM)),
                        new ResourceLocation(MysticalBees.MODID, "textures/entity/bee/elder_wyrm_crown.png"))));
    }

    private static Look glowing(EntityModelSet models, net.minecraft.client.model.geom.ModelLayerLocation layer, String bee, String egg) {
        return new Look(new EggModel(models.bakeLayer(layer)), tex(bee, egg),
                new ResourceLocation[]{tex(bee, egg + "_glow_0"), tex(bee, egg + "_glow_1")});
    }

    private static ResourceLocation tex(String bee, String egg) {
        return new ResourceLocation(MysticalBees.MODID, "textures/entity/bee/" + bee + "/" + egg + ".png");
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, ProductiveBee entity, float limbSwing,
                       float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!(entity instanceof MysticalBee bee) || bee.isInvisible()) return;
        if (bee.getBeeName().endsWith("_dragon")) {
            getParentModel().copyPropertiesTo(dragon);
            dragon.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
            dragon.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            ResourceLocation t = dragonTex.computeIfAbsent(bee.getBeeName(), n -> tex(n, "dragon_parts"));
            dragon.renderToBuffer(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(t)), light,
                    LivingEntityRenderer.getOverlayCoords(entity, 0.0F), 1.0F, 1.0F, 1.0F, 1.0F);
        }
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
        int glow = look.glow() == null ? -1 : com.aof.mysticalbees.species.EggGlow.frame(bee.egg(), bee.tickCount, bee.getId());
        if (glow >= 0) {   // torch flame, burning feathers, lit pumpkin, warden's tendrils and heart
            m.renderToBuffer(pose, buffers.getBuffer(RenderType.eyes(look.glow()[glow])), light,
                    OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
