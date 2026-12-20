package com.aof.buddies.mixin;

import com.aof.buddies.compat.dragons.DragonConfig;
import net.magister.liberanimalium.chassis.FaunaBase;
import net.magister.liberanimalium.chassis.component.command.Stance;
import net.magister.liberanimalium.fauna.core.FaunaMind;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Tamed dragons always obey (owner, 19 Dec 22:45): the Rattlestaff is no longer refused when the dragon is scared,
 *  and other commands no longer pass through the dragon's own "willfulness" check. Wild dragons are unchanged. */
@Mixin(targets = "net.magister.liberanimalium.chassis.component.CommandComponent", remap = false)
public abstract class DragonCommandMixin {
    @Shadow(remap = false) protected FaunaBase body;

    @Redirect(method = "orderFromStaff", remap = false, require = 0, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/magister/liberanimalium/fauna/core/FaunaMind;threatFear()F"))
    private float aof$fearDoesNotRefuseTheStaff(FaunaMind mind) {
        return DragonConfig.alwaysObey() && aof$tame() ? 0f : mind.threatFear();
    }

    @Inject(method = "willfulnessObeys", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void aof$tamedAlwaysObeys(Stance stance, CallbackInfoReturnable<Boolean> cir) {
        if (DragonConfig.alwaysObey() && aof$tame()) cir.setReturnValue(true);
    }

    private boolean aof$tame() {
        return body != null && body.isTame() && body.getOwnerUUID() != null;
    }
}
