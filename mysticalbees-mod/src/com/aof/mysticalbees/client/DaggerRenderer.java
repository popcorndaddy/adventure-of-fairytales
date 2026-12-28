package com.aof.mysticalbees.client;

import com.aof.mysticalbees.verdant.ThornfangDaggers;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * The Thornfang Daggers are one item that shows a dagger in each hand: the second dagger is drawn in the empty off hand, in
 * first person (as vanilla draws an off-hand item, with the same swing curve) and on the player model (as vanilla's held-item
 * layer does). Swings alternate hands: every other attack swings the off-hand dagger instead, using vanilla's own swing.
 */
public final class DaggerRenderer {
    private static boolean leftNext;

    static boolean daggers(net.minecraft.world.entity.LivingEntity e) {
        return e.getMainHandItem().getItem() instanceof ThornfangDaggers && e.getOffhandItem().isEmpty();
    }

    /** Every other attack with the daggers swings the off hand (the server is told, so others see it). */
    @SubscribeEvent
    public static void onAttack(InputEvent.InteractionKeyMappingTriggered e) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (!e.isAttack() || p == null || !daggers(p)) return;
        if (leftNext) { e.setSwingHand(false); p.swing(InteractionHand.OFF_HAND); }
        leftNext = !leftNext;
    }

    /** First person: the off-hand dagger, placed and swung the way vanilla places and swings an off-hand item. */
    @SubscribeEvent
    public static void onHand(RenderHandEvent e) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (e.getHand() != InteractionHand.OFF_HAND || p == null || !daggers(p)) return;
        e.setCanceled(true);
        PoseStack ps = e.getPoseStack();
        boolean right = p.getMainArm() == HumanoidArm.LEFT;   // the off hand is the right one for a left-handed player
        float side = right ? 1 : -1, swing = e.getSwingProgress(), equip = e.getEquipProgress();
        ps.pushPose();
        float s1 = Mth.sin(Mth.sqrt(swing) * (float) Math.PI);
        ps.translate(side * -0.4f * s1, 0.2f * Mth.sin(Mth.sqrt(swing) * (float) Math.PI * 2), -0.2f * Mth.sin(swing * (float) Math.PI));
        ps.translate(side * 0.56f, -0.52f + equip * -0.6f, -0.72f);                         // vanilla's arm placement
        float s0 = Mth.sin(swing * swing * (float) Math.PI);
        ps.mulPose(Axis.YP.rotationDegrees(side * (45 + s0 * -20)));                         // vanilla's attack swing
        ps.mulPose(Axis.ZP.rotationDegrees(side * s1 * -20));
        ps.mulPose(Axis.XP.rotationDegrees(s1 * -80));
        ps.mulPose(Axis.YP.rotationDegrees(side * -45));
        ItemStack st = p.getMainHandItem();
        Minecraft.getInstance().getEntityRenderDispatcher().getItemInHandRenderer().renderItem(p, st,
                right ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND, right ? false : true,
                ps, e.getMultiBufferSource(), e.getPackedLight());
        ps.popPose();
    }

    /** On the player model: the second dagger in the off-hand arm, placed as vanilla's held-item layer places an item. */
    public static class Layer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
        public Layer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) { super(parent); }

        @Override public void render(PoseStack ps, MultiBufferSource buf, int light, AbstractClientPlayer p, float limb, float limbAmt, float partial, float age, float yaw, float pitch) {
            if (!daggers(p)) return;
            HumanoidArm arm = p.getMainArm().getOpposite();
            boolean left = arm == HumanoidArm.LEFT;
            ps.pushPose();
            getParentModel().translateToHand(arm, ps);
            ps.mulPose(Axis.XP.rotationDegrees(-90));
            ps.mulPose(Axis.YP.rotationDegrees(180));
            ps.translate((left ? -1 : 1) / 16f, 0.125f, -0.625f);
            Minecraft.getInstance().getEntityRenderDispatcher().getItemInHandRenderer().renderItem(p, p.getMainHandItem(),
                    left ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, left, ps, buf, light);
            ps.popPose();
        }
    }

    private DaggerRenderer() {}
}
