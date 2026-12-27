package com.aof.buddies.mixin;

import com.github.alexthe666.citadel.client.model.TabulaModel;
import com.github.alexthe666.iceandfire.client.render.entity.RenderDragonSkull;
import com.github.alexthe666.iceandfire.entity.EntityDragonSkull;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Placed dragon skulls show the horns we added to Ice and Fire's dragons, in bone (owner, 26 Dec 23:19). Runs right
 *  after Ice and Fire draws the skull's Head, while its pose is still on the stack. */
@Mixin(value = RenderDragonSkull.class, remap = false)
public abstract class IafSkullRenderMixin {
    @Shadow @Final private TabulaModel fireDragonModel;
    @Shadow @Final private TabulaModel lightningDragonModel;
    @Shadow @Final private TabulaModel iceDragonModel;

    @Inject(method = "render(Lcom/github/alexthe666/iceandfire/entity/EntityDragonSkull;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", target = "Lcom/github/alexthe666/citadel/client/model/AdvancedModelBox;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;IIFFFF)V", shift = At.Shift.AFTER))
    private void aof$skullExtras(EntityDragonSkull skull, float yaw, float partial, PoseStack ps, MultiBufferSource buf, int light, CallbackInfo ci) {
        try {
            int type = skull.getDragonType();
            com.aof.buddies.compat.iaf.dragon.DragonKind k = com.aof.buddies.compat.iaf.dragon.DragonKind.byCode(type);
            int body = k != null ? k.body.iafInt() : type;          // our types: the skull of the body they borrow
            TabulaModel m = body == 2 ? lightningDragonModel : body == 1 ? iceDragonModel : fireDragonModel;
            String folder = k != null ? k.folder() : type == 2 ? "lightningdragon" : type == 1 ? "icedragon" : "firedragon";
            com.aof.buddies.compat.iaf.client.DragonExtras.skullHook(folder, m, ps, buf, light, skull.getDragonStage());
        } catch (Throwable t) { /* a skull must never fail to draw because of our extras */ }
    }
}
