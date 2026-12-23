package com.aof.mysticalbees.client;

import com.aof.mysticalbees.combos.MisterBlock;
import com.aof.mysticalbees.combos.MisterBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.model.data.ModelData;

/**
 * Spins the Mister's two spray arms (model block/mister_arms) while it works. They don't snap on and off: the speed
 * eases up over about a second when misting starts and winds down over about two when the pollen runs out, as a
 * real sprinkler does (owner's animation directive: eased starts and stops).
 */
public class MisterRenderer implements BlockEntityRenderer<MisterBlockEntity> {
    public static final ResourceLocation ARMS = new ResourceLocation("mysticalbees", "block/mister_arms");
    /** Full speed in degrees per tick (a turn every 2 seconds), and how much of the gap the speed closes each tick. */
    static final float TOP_SPEED = 9F, SPIN_UP = 0.08F, WIND_DOWN = 0.035F;

    public MisterRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(MisterBlockEntity be, float partial, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        var level = be.getLevel();
        if (level == null) return;
        boolean on = be.getBlockState().getValue(MisterBlock.MISTING);
        float target = on ? TOP_SPEED : 0F;
        float dt = Minecraft.getInstance().getDeltaFrameTime();   // ticks since the last frame
        be.armSpeed += (target - be.armSpeed) * Math.min(1F, (on ? SPIN_UP : WIND_DOWN) * dt);
        if (!on && be.armSpeed < 0.05F) be.armSpeed = 0;
        be.armAngle = (be.armAngle + be.armSpeed * dt) % 360F;

        BakedModel arms = Minecraft.getInstance().getModelManager().getModel(ARMS);
        ps.pushPose();
        ps.translate(0.5, 0, 0.5);
        ps.mulPose(Axis.YP.rotationDegrees(be.armAngle));
        ps.translate(-0.5, 0, -0.5);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ps.last(), buf.getBuffer(RenderType.cutout()),
                be.getBlockState(), arms, 1F, 1F, 1F, light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, RenderType.cutout());
        ps.popPose();
    }
}
