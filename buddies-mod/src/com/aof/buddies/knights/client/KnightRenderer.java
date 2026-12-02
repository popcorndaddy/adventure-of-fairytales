package com.aof.buddies.knights.client;

import com.aof.buddies.BuddiesMod;
import com.aof.buddies.knights.KnightEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;

/** A knight is drawn like a player in Epic Knights armour (its own armour models load through Forge's armour hook). */
public class KnightRenderer extends HumanoidMobRenderer<KnightEntity, PlayerModel<KnightEntity>> {
    private static final ResourceLocation[] KNIGHT = new ResourceLocation[4], DESERTER = new ResourceLocation[2];
    static {
        for (int i = 0; i < 4; i++) KNIGHT[i] = new ResourceLocation(BuddiesMod.MODID, "textures/entity/knight/knight_" + i + ".png");
        for (int i = 0; i < 2; i++) DESERTER[i] = new ResourceLocation(BuddiesMod.MODID, "textures/entity/knight/deserter_" + i + ".png");
    }
    public KnightRenderer(EntityRendererProvider.Context c) {
        super(c, new PlayerModel<>(c.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
        addLayer(new HumanoidArmorLayer<>(this, new HumanoidModel<>(c.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidModel<>(c.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), c.getModelManager()));
    }
    @Override
    public ResourceLocation getTextureLocation(KnightEntity e) {
        return e.kind() == KnightEntity.Kind.DESERTER ? DESERTER[Math.floorMod(e.skin(), 2)] : KNIGHT[Math.floorMod(e.skin(), 4)];
    }
}
