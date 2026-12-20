package com.aof.buddies.mixin;

import com.aof.buddies.compat.dragons.DragonConfig;
import com.aof.buddies.compat.dragons.DragonTeamwork;
import net.magister.liberanimalium.chassis.FaunaBase;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Book of Dragons' engine counts only the owner, riders and the owner's other dragons as friends when it fights;
 *  add everyone on the owner's team and the team's pets (owner, 19 Dec 22:45). */
@Mixin(targets = "net.magister.liberanimalium.chassis.FaunaBase", remap = false)
public abstract class FaunaFriendlyMixin {
    @Inject(method = "isFriendlyTarget", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
    private void aof$teamIsFriendly(Entity target, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() || !DragonConfig.teamFriendly()) return;
        if (DragonTeamwork.friendly((FaunaBase) (Object) this, target)) cir.setReturnValue(true);
    }
}
