package com.aof.mysticalbees.client;

import com.aof.mysticalbees.sets.SetArmor;
import com.aof.mysticalbees.sets.SetRules.SetId;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;

/** For each set: its raised accent pieces over the worn armour, then its glow lines at full brightness with a slow pulse. */
public class SetGlowLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    /** One set's textures and accent parts (head, body, arms, knees, boots). */
    record Look(SetId set, ResourceLocation glow1, ResourceLocation glow2, ResourceLocation accents, ResourceLocation accentsGlow,
                ModelPart head, ModelPart body, ModelPart rightArm, ModelPart leftArm, ModelPart rightKnee, ModelPart leftKnee,
                ModelPart rightBoot, ModelPart leftBoot) {
        static ResourceLocation tex(String n) { return new ResourceLocation("mysticalbees", "textures/models/armor/" + n + ".png"); }
    }

    private final HumanoidModel<AbstractClientPlayer> inner, outer;
    private final Look[] looks;

    public SetGlowLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent, EntityModelSet models) {
        super(parent);
        inner = new HumanoidModel<>(models.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR));
        outer = new HumanoidModel<>(models.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR));
        StormAccents s = new StormAccents();
        SoulAccents o = new SoulAccents();
        StormAccents e = new StormAccents();   // its own parts, so the two sets never share a pose
        FrostAccents f = new FrostAccents();   // Frostforged has its own raised pieces (owner, 26 Dec)
        VerdantAccents v = new VerdantAccents();
        looks = new Look[]{
                new Look(SetId.STORM, Look.tex("stormforged_glow_1"), Look.tex("stormforged_glow_2"), Look.tex("stormforged_accents"), Look.tex("stormforged_accents_glow"),
                        s.head, s.body, s.rightArm, s.leftArm, s.rightKnee, s.leftKnee, s.rightBoot, s.leftBoot),
                new Look(SetId.SOUL, Look.tex("soulforged_glow_1"), Look.tex("soulforged_glow_2"), Look.tex("soulforged_accents"), Look.tex("soulforged_accents_glow"),
                        o.head, o.body, o.rightArm, o.leftArm, o.rightKnee, o.leftKnee, o.rightBoot, o.leftBoot),
                // Emberforged wears the Stormforged pieces' shapes (owner, 24 Dec: close to the other sets), recoloured to char and brass
                new Look(SetId.EMBER, Look.tex("emberforged_glow_1"), Look.tex("emberforged_glow_2"), Look.tex("emberforged_accents"), Look.tex("emberforged_accents_glow"),
                        e.head, e.body, e.rightArm, e.leftArm, e.rightKnee, e.leftKnee, e.rightBoot, e.leftBoot),
                // Frostforged: frosted silver with its own icicle crown, shoulder shards, chest snowflake and fur cuffs
                new Look(SetId.FROST, Look.tex("frostforged_glow_1"), Look.tex("frostforged_glow_2"), Look.tex("frostforged_accents"), Look.tex("frostforged_accents_glow"),
                        f.head, f.body, f.rightArm, f.leftArm, f.rightKnee, f.leftKnee, f.rightBoot, f.leftBoot),
                // Verdantforged: bark and leaf, its own design from the start
                new Look(SetId.VERDANT, Look.tex("verdantforged_glow_1"), Look.tex("verdantforged_glow_2"), Look.tex("verdantforged_accents"), Look.tex("verdantforged_accents_glow"),
                        v.head, v.body, v.rightArm, v.leftArm, v.rightKnee, v.leftKnee, v.rightBoot, v.leftBoot)};
    }

    private static boolean is(AbstractClientPlayer p, EquipmentSlot s, SetId set) {
        return p.getItemBySlot(s).getItem() instanceof SetArmor.Piece piece && piece.setId() == set;
    }

    private static void part(ModelPart part, ModelPart from, PoseStack pose, VertexConsumer vc, int light, int ov) {
        part.copyFrom(from); part.render(pose, vc, light, ov);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buf, int light, AbstractClientPlayer p, float limb, float limbAmt, float partial, float age, float yaw, float pitch) {
        PlayerModel<AbstractClientPlayer> m = getParentModel();
        int ov0 = net.minecraft.client.renderer.entity.LivingEntityRenderer.getOverlayCoords(p, 0f);
        for (Look k : looks) {
            if (SetArmor.pieces(p, k.set) == 0) continue;
            for (int pass = 0; pass < 2; pass++) {
                VertexConsumer vc = buf.getBuffer(pass == 0 ? RenderType.entityCutoutNoCull(k.accents) : RenderType.eyes(k.accentsGlow));
                int ov = pass == 0 ? ov0 : OverlayTexture.NO_OVERLAY, lt = pass == 0 ? light : 0xF000F0;
                if (is(p, EquipmentSlot.HEAD, k.set)) part(k.head, m.head, pose, vc, lt, ov);
                if (is(p, EquipmentSlot.CHEST, k.set)) { part(k.body, m.body, pose, vc, lt, ov); part(k.rightArm, m.rightArm, pose, vc, lt, ov); part(k.leftArm, m.leftArm, pose, vc, lt, ov); }
                if (is(p, EquipmentSlot.LEGS, k.set)) { part(k.rightKnee, m.rightLeg, pose, vc, lt, ov); part(k.leftKnee, m.leftLeg, pose, vc, lt, ov); }
                if (is(p, EquipmentSlot.FEET, k.set)) { part(k.rightBoot, m.rightLeg, pose, vc, lt, ov); part(k.leftBoot, m.leftLeg, pose, vc, lt, ov); }
            }
            float pulse = 0.65f + 0.35f * (float) Math.sin((p.tickCount + partial) * 0.12f);
            if (SetArmor.fullSet(p, k.set)) pulse = Math.min(1f, pulse + 0.15f);
            draw(pose, buf, p, EquipmentSlot.HEAD, k.set, outer, k.glow1, pulse);
            draw(pose, buf, p, EquipmentSlot.CHEST, k.set, outer, k.glow1, pulse);
            draw(pose, buf, p, EquipmentSlot.LEGS, k.set, inner, k.glow2, pulse);
            draw(pose, buf, p, EquipmentSlot.FEET, k.set, outer, k.glow1, pulse);
        }
    }

    private void draw(PoseStack pose, MultiBufferSource buf, AbstractClientPlayer p, EquipmentSlot slot, SetId set,
                      HumanoidModel<AbstractClientPlayer> model, ResourceLocation tex, float pulse) {
        if (!is(p, slot, set)) return;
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
