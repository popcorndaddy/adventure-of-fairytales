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
    /** Arms posed like a player's: drawing a bow, winding or holding a crossbow, or just holding what he carries. */
    @Override
    public void render(KnightEntity e, float yaw, float pt, com.mojang.blaze3d.vertex.PoseStack ps, net.minecraft.client.renderer.MultiBufferSource buf, int light) {
        PlayerModel<KnightEntity> m = getModel();
        net.minecraft.world.item.ItemStack main = e.getMainHandItem(), off = e.getOffhandItem();
        HumanoidModel.ArmPose mp = main.isEmpty() ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM;
        boolean usingMain = e.isUsingItem() && e.getUsedItemHand() == net.minecraft.world.InteractionHand.MAIN_HAND;
        if (main.getItem() instanceof net.minecraft.world.item.BowItem && usingMain) mp = HumanoidModel.ArmPose.BOW_AND_ARROW;
        else if (main.getItem() instanceof net.minecraft.world.item.CrossbowItem) {
            if (usingMain) mp = HumanoidModel.ArmPose.CROSSBOW_CHARGE;
            else if (net.minecraft.world.item.CrossbowItem.isCharged(main)) mp = HumanoidModel.ArmPose.CROSSBOW_HOLD;
        }
        HumanoidModel.ArmPose op = off.isEmpty() ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM;
        if (e.isUsingItem() && e.getUsedItemHand() == net.minecraft.world.InteractionHand.OFF_HAND
                && off.getUseAnimation() == net.minecraft.world.item.UseAnim.BLOCK) op = HumanoidModel.ArmPose.BLOCK;   // shield raised
        if (mp.isTwoHanded()) op = off.isEmpty() ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM;
        if (e.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT) { m.rightArmPose = mp; m.leftArmPose = op; }
        else { m.leftArmPose = mp; m.rightArmPose = op; }
        super.render(e, yaw, pt, ps, buf, light);
    }

    @Override
    public ResourceLocation getTextureLocation(KnightEntity e) {
        return e.kind() == KnightEntity.Kind.DESERTER ? DESERTER[Math.floorMod(e.skin(), 2)] : KNIGHT[Math.floorMod(e.skin(), 4)];
    }
}
