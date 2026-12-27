package com.aof.buddies.mixin;

import com.aof.buddies.compat.iaf.dragon.DragonKind;
import com.github.alexthe666.iceandfire.client.render.entity.layer.LayerDragonRider;
import com.github.alexthe666.iceandfire.entity.DragonType;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Riders sit where Ice and Fire seats them on the body our type borrows: on a lightning dragon's body, a little forward
 *  and lower, as Ice and Fire does for its lightning dragons. */
@Mixin(value = LayerDragonRider.class, remap = false)
public abstract class IafNewDragonRiderMixin {
    @Inject(method = "offsetPerDragonType", at = @At("HEAD"), remap = false, require = 0)
    private void aof$seat(DragonType type, PoseStack ps, CallbackInfo ci) {
        String n = type.getName();
        if ("fire".equals(n) || "ice".equals(n) || "lightning".equals(n)) return;
        DragonKind k = DragonKind.byType(type);
        if (k != null && k.body == DragonKind.Body.LIGHTNING) ps.translate(0.1f, -0.2f, -0.1f);
    }
}
