package com.aof.mysticalbees.client;

import com.aof.mysticalbees.MysticalBees;
import cy.jdkdigital.productivebees.client.render.entity.ProductiveBeeRenderer;
import cy.jdkdigital.productivebees.common.entity.bee.ProductiveBee;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

/**
 * Our bees drawn exactly as Productive Bees draws its own: its model, its wing beat, its hover and its angry and
 * nectar looks (owner, 19 Dec: "i want all of our bees and animations to match that of productive bees"). Only the
 * texture comes from us: textures/entity/bee/<name>/bee[_angry][_nectar].png in the mysticalbees namespace, plus an
 * optional night glow (BeeGlowLayer).
 */
public class MysticalBeeRenderer extends ProductiveBeeRenderer {
    private static final Map<String, ResourceLocation> CACHE = new HashMap<>();

    public MysticalBeeRenderer(EntityRendererProvider.Context context) {
        super(context);
        addLayer(new BeeGlowLayer(this, context.bakeLayer(PB_DEFAULT_LAYER)));
        addLayer(new JebLayer(this, context.bakeLayer(PB_DEFAULT_LAYER)));
        addLayer(new EggLayer(this, context.getModelSet()));
    }

    @Override
    public ResourceLocation getTextureLocation(ProductiveBee bee) {
        String path = "textures/entity/bee/" + bee.getBeeName() + "/bee"
                + (bee.isAngry() ? "_angry" : "") + (bee.hasNectar() ? "_nectar" : "") + ".png";
        return CACHE.computeIfAbsent(path, p -> new ResourceLocation(MysticalBees.MODID, p));
    }
}
