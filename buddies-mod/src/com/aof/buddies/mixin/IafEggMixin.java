package com.aof.buddies.mixin;

import com.aof.buddies.compat.iaf.DragonSkins;
import com.aof.buddies.compat.iaf.IafSkins;
import com.github.alexthe666.iceandfire.entity.EntityDragonEgg;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A dragon egg keeps its rare skin: as an item when picked up, and where it sits when it hatches or freezes into ice. */
@Mixin(value = EntityDragonEgg.class, remap = false)
public abstract class IafEggMixin {
    @Inject(method = "updateEggCondition", at = @At("HEAD"), remap = false, require = 0)
    private void aofbuddies$waiting(CallbackInfo ci) { IafSkins.eggWaiting((EntityDragonEgg) (Object) this); }

    @Inject(method = "getItem", at = @At("RETURN"), remap = false, require = 0)
    private void aofbuddies$item(CallbackInfoReturnable<ItemStack> cir) {
        String s = IafSkins.skin((EntityDragonEgg) (Object) this);
        if (s != null && !cir.getReturnValue().isEmpty()) cir.getReturnValue().getOrCreateTag().putString(DragonSkins.TAG, s);
    }
}
