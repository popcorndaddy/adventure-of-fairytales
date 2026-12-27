package com.aof.buddies.mixin;

import com.aof.buddies.compat.iaf.IafSkins;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.EntityDragonEgg;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Bred eggs carry a parent's rare skin. */
@Mixin(value = EntityDragonBase.class, remap = false)
public abstract class IafBreedMixin {
    @Inject(method = "createEgg", at = @At("RETURN"), remap = false, require = 0)
    private void aofbuddies$egg(EntityDragonBase partner, CallbackInfoReturnable<EntityDragonEgg> cir) {
        if (cir.getReturnValue() != null) IafSkins.eggLaid(cir.getReturnValue(), (EntityDragonBase) (Object) this, partner);
    }
}
