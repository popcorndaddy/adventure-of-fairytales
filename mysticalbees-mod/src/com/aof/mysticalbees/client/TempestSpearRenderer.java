package com.aof.mysticalbees.client;

import com.aof.mysticalbees.MysticalBees;
import com.aof.mysticalbees.storm.ThrownTempestSpear;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** The thrown Tempest Spear: its own item model, pointed along its flight the way a thrown trident is. */
public class TempestSpearRenderer extends EntityRenderer<ThrownTempestSpear> {
    private final ItemRenderer items;

    public TempestSpearRenderer(EntityRendererProvider.Context c) { super(c); items = c.getItemRenderer(); }

    @Override public void render(ThrownTempestSpear e, float yaw, float partial, PoseStack ps, MultiBufferSource buf, int light) {
        ps.pushPose();
        ps.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partial, e.yRotO, e.getYRot()) - 90.0f));
        ps.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partial, e.xRotO, e.getXRot()) - 90.0f));   // the model stands upright: turn its tip to the flight direction
        ps.scale(1.6f, 1.6f, 1.6f);
        ItemStack st = e.spear().isEmpty() ? new ItemStack(MysticalBees.TEMPEST_SPEAR.get()) : e.spear();
        items.renderStatic(st, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, ps, buf, e.level(), e.getId());
        ps.popPose();
        super.render(e, yaw, partial, ps, buf, light);
    }

    @Override public ResourceLocation getTextureLocation(ThrownTempestSpear e) { return net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS; }
}
