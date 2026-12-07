package com.aof.mysticalbees.client;

import com.aof.mysticalbees.storm.StormArmor;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;

/** Draws the Stormforged lightning lines at full brightness over the worn armour, with a slow pulse. */
public class StormGlowLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation GLOW_1 = new ResourceLocation("mysticalbees", "textures/models/armor/stormforged_glow_1.png");
    private static final ResourceLocation GLOW_2 = new ResourceLocation("mysticalbees", "textures/models/armor/stormforged_glow_2.png");
    private static final ResourceLocation ACCENTS = new ResourceLocation("mysticalbees", "textures/models/armor/stormforged_accents.png");
    private static final ResourceLocation ACCENTS_GLOW = new ResourceLocation("mysticalbees", "textures/models/armor/stormforged_accents_glow.png");
    private final HumanoidModel<AbstractClientPlayer> inner, outer;
    private final StormAccents acc = new StormAccents();

    public StormGlowLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent, EntityModelSet models) {
        super(parent);
        inner = new HumanoidModel<>(models.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR));
        outer = new HumanoidModel<>(models.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR));
    }

    private static boolean is(AbstractClientPlayer p, EquipmentSlot s, Class<? extends Item> c) {
        return c.isInstance(p.getItemBySlot(s).getItem());
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buf, int light, AbstractClientPlayer p, float limb, float limbAmt, float partial, float age, float yaw, float pitch) {
        PlayerModel<AbstractClientPlayer> m = getParentModel();
        int ov0 = net.minecraft.client.renderer.entity.LivingEntityRenderer.getOverlayCoords(p, 0f);
        for (int pass = 0; pass < 2; pass++) {
        com.mojang.blaze3d.vertex.VertexConsumer vc = buf.getBuffer(pass == 0 ? RenderType.entityCutoutNoCull(ACCENTS) : RenderType.eyes(ACCENTS_GLOW));
        int ov = pass == 0 ? ov0 : OverlayTexture.NO_OVERLAY;
        if (pass == 1) light = 0xF000F0;
        if (is(p, EquipmentSlot.HEAD, StormArmor.Helmet.class)) { acc.head.copyFrom(m.head); acc.head.render(pose, vc, light, ov); }
        if (is(p, EquipmentSlot.CHEST, StormArmor.Chestplate.class)) {
            acc.body.copyFrom(m.body); acc.body.render(pose, vc, light, ov);
            acc.rightArm.copyFrom(m.rightArm); acc.rightArm.render(pose, vc, light, ov);
            acc.leftArm.copyFrom(m.leftArm); acc.leftArm.render(pose, vc, light, ov);
        }
        if (is(p, EquipmentSlot.LEGS, StormArmor.Leggings.class)) {
            acc.rightKnee.copyFrom(m.rightLeg); acc.rightKnee.render(pose, vc, light, ov);
            acc.leftKnee.copyFrom(m.leftLeg); acc.leftKnee.render(pose, vc, light, ov);
        }
        if (is(p, EquipmentSlot.FEET, StormArmor.Boots.class)) {
            acc.rightBoot.copyFrom(m.rightLeg); acc.rightBoot.render(pose, vc, light, ov);
            acc.leftBoot.copyFrom(m.leftLeg); acc.leftBoot.render(pose, vc, light, ov);
        }
        }
        float pulse = 0.65f + 0.35f * (float) Math.sin((p.tickCount + partial) * 0.12f);
        if (StormArmor.fullSet(p)) pulse = Math.min(1f, pulse + 0.15f);
        draw(pose, buf, p, EquipmentSlot.HEAD, StormArmor.Helmet.class, outer, GLOW_1, pulse);
        draw(pose, buf, p, EquipmentSlot.CHEST, StormArmor.Chestplate.class, outer, GLOW_1, pulse);
        draw(pose, buf, p, EquipmentSlot.LEGS, StormArmor.Leggings.class, inner, GLOW_2, pulse);
        draw(pose, buf, p, EquipmentSlot.FEET, StormArmor.Boots.class, outer, GLOW_1, pulse);
    }

    private void draw(PoseStack pose, MultiBufferSource buf, AbstractClientPlayer p, EquipmentSlot slot, Class<? extends Item> c,
                      HumanoidModel<AbstractClientPlayer> model, ResourceLocation tex, float pulse) {
        if (!is(p, slot, c)) return;
        getParentModel().copyPropertiesTo(model);
        model.setAllVisible(false);
        switch (slot) {
            case HEAD -> { model.head.visible = true; model.hat.visible = true; }
            case CHEST -> { model.body.visible = true; model.rightArm.visible = true; model.leftArm.visible = true; }
            case LEGS -> { model.body.visible = true; model.rightLeg.visible = true; model.leftLeg.visible = true; }
            case FEET -> { model.rightLeg.visible = true; model.leftLeg.visible = true; }
            default -> {}
        }
        model.renderToBuffer(pose, buf.getBuffer(RenderType.eyes(tex)), 0xF000F0, OverlayTexture.NO_OVERLAY, pulse, pulse, pulse, 1f);
    }
}
