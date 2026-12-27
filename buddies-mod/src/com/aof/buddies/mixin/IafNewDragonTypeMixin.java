package com.aof.buddies.mixin;

import com.aof.buddies.compat.iaf.dragon.DragonKind;
import com.github.alexthe666.iceandfire.entity.DragonType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Ice and Fire's type numbers (0 fire, 1 ice, 2 lightning) know ours too (10 and up), so a Dune dragon is never taken
 *  for a fire dragon by the forge lure, and the forge screen's title reads "Dragonforge Dune Core". */
@Mixin(value = DragonType.class, remap = false)
public abstract class IafNewDragonTypeMixin {
    @Inject(method = "getIntFromType", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void aof$int(CallbackInfoReturnable<Integer> cir) {
        String n = ((DragonType) (Object) this).getName();
        if ("fire".equals(n) || "ice".equals(n) || "lightning".equals(n)) return;   // Ice and Fire's own: never touch our classes
        DragonKind k = DragonKind.byType((DragonType) (Object) this);
        if (k != null) cir.setReturnValue(k.code);
    }
    @Inject(method = "getNameFromInt", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void aof$name(int type, CallbackInfoReturnable<String> cir) {
        if (type < 10) return;                     // Ice and Fire's own numbers (called while its registries are built)
        DragonKind k = DragonKind.byCode(type);
        if (k != null) cir.setReturnValue(k.id);
    }
}
