/*
 * Parts of this file (the eye layer drawing) are adapted from Ice and Fire's LayerDragonEyes
 * (https://github.com/AlexModGuy/Ice_and_Fire), licensed under the GNU Lesser General Public License v3.0. This file is
 * therefore also available under the LGPL v3.0. See CREDITS-ART.md.
 */
package com.aof.buddies.mixin;

import com.aof.buddies.compat.iaf.dragon.NewDragon;
import com.github.alexthe666.citadel.client.model.TabulaModel;
import com.github.alexthe666.iceandfire.client.render.entity.layer.LayerDragonEyes;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.enums.EnumDragonTextures;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The glowing eyes of our ice- and lightning-bodied dragons, drawn on that body's head shape (Ice and Fire picks the
 *  head by its own dragon classes, so ours would get the fire head). Fire-bodied ones are left to Ice and Fire. */
@Mixin(value = LayerDragonEyes.class, remap = false)
public abstract class IafNewDragonEyesMixin {
    @Shadow private TabulaModel iceHead;
    @Shadow private TabulaModel lightningHead;
    @Shadow public abstract void copyPositions(TabulaModel model, TabulaModel modelTo);

    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILcom/github/alexthe666/iceandfire/entity/EntityDragonBase;FFFFFF)V",
            at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void aof$eyes(PoseStack ps, MultiBufferSource buf, int light, EntityDragonBase dragon, float a, float b, float c, float d, float e, float f, CallbackInfo ci) {
        if (!(dragon instanceof NewDragon n) || n.body() == 0) return;
        TabulaModel head = n.body() == 1 ? iceHead : lightningHead;
        if (head == null) return;
        ci.cancel();
        if (!dragon.shouldRenderEyes()) return;
        LayerDragonEyes self = (LayerDragonEyes) (Object) this;
        copyPositions(head, (TabulaModel) self.getParentModel());
        head.renderToBuffer(ps, buf.getBuffer(RenderType.eyes(EnumDragonTextures.getEyeTextureFromDragon(dragon))), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
    }
}
