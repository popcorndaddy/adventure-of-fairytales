package com.aof.weather.mixin;

import com.aof.weather.client.BannerWind;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Banners stream out with the wind: vanilla sets the flag's gentle sway, then we lean and flutter it before it's drawn. */
@Mixin(value = BannerRenderer.class, remap = false)
public abstract class BannerWindMixin {
    @Shadow @Final private ModelPart f_112045_;

    @Inject(method = "m_6922_(Lnet/minecraft/world/level/block/entity/BannerBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/blockentity/BannerRenderer;m_112065_(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/model/geom/ModelPart;Lnet/minecraft/client/resources/model/Material;ZLjava/util/List;)V"),
            remap = false, require = 0)
    private void aofweather$wind(BannerBlockEntity be, float partial, com.mojang.blaze3d.vertex.PoseStack ps, net.minecraft.client.renderer.MultiBufferSource buf, int light, int overlay, CallbackInfo ci) {
        BannerWind.apply(be, f_112045_, partial);
    }
}
