package com.aof.mysticalbees.client;

import com.aof.mysticalbees.frost.ChakramMotion;
import com.aof.mysticalbees.frost.ThrownChakram;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

/** The thrown Frost Chakram: its own item model laid flat, turning about the up axis and banked into its flight (ChakramMotion). */
public class ChakramRenderer extends EntityRenderer<ThrownChakram> {
    private final ItemRenderer items;

    public ChakramRenderer(EntityRendererProvider.Context ctx) { super(ctx); items = ctx.getItemRenderer(); shadowRadius = 0.15f; }

    @Override public void render(ThrownChakram t, float yaw, float partial, PoseStack ps, MultiBufferSource buf, int light) {
        ps.pushPose();
        Vec3 v = t.getDeltaMovement();
        float heading = (float) Math.toDegrees(Math.atan2(v.x, v.z));
        ps.mulPose(Axis.YP.rotationDegrees(heading));                    // face along the flight
        ps.mulPose(Axis.ZP.rotationDegrees(ChakramMotion.BANK));        // banked into it
        ps.mulPose(Axis.YP.rotationDegrees(-Mth.lerp(partial, t.spinO, t.spin)));   // the spin, about the ring's own axis
        ps.mulPose(Axis.XP.rotationDegrees(90));                         // lie the flat item down
        ps.scale(0.85f, 0.85f, 0.85f);
        items.renderStatic(t.item(), ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, ps, buf, t.level(), t.getId());
        ps.popPose();
        super.render(t, yaw, partial, ps, buf, light);
    }

    @Override public ResourceLocation getTextureLocation(ThrownChakram t) { return TextureAtlas.LOCATION_BLOCKS; }
}
