package com.aof.buddies.cavedweller.client;

import com.aof.buddies.cavedweller.CaveDwellerEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class CaveDwellerRenderer extends GeoEntityRenderer<CaveDwellerEntity> {
    public CaveDwellerRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new CaveDwellerModel());
        this.shadowRadius = 1.1f;
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));   // its purple eyes glow in the dark
    }

    @Override
    protected float getDeathMaxRotation(CaveDwellerEntity entity) {
        return 0f;                                               // it collapses with its own death animation
    }
}
