package com.aof.mysticalbees.client;

import com.aof.mysticalbees.combos.GhostBee;
import net.minecraft.client.model.BeeModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

/**
 * The ghost bee (owner, 22 Dec: look B): the bee model in soul light with the Grave Bee's bones, drawn see-through
 * (the see-through is in the texture's own alpha) and full-bright, so it glows at night.
 */
public class GhostBeeRenderer extends MobRenderer<GhostBee, BeeModel<GhostBee>> {
    static final ResourceLocation TEX = new ResourceLocation("mysticalbees", "textures/entity/ghost_bee.png");
    /** Ars Nouveau's Summon Swarm: vanilla's bee brightened to warm gold (tools/quality/rework_b8/spell_art.py). */
    static final ResourceLocation CONJURED = new ResourceLocation("mysticalbees", "textures/entity/conjured_bee.png");

    public GhostBeeRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new BeeModel<>(ctx.bakeLayer(ModelLayers.BEE)), 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(GhostBee bee) { return bee.conjured() ? CONJURED : TEX; }

    @Override
    protected RenderType getRenderType(GhostBee bee, boolean visible, boolean translucent, boolean glowing) {
        return RenderType.entityTranslucent(getTextureLocation(bee));
    }

    @Override
    protected int getBlockLightLevel(GhostBee bee, BlockPos pos) { return 15; }
}
