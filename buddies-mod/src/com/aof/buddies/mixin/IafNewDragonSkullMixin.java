package com.aof.buddies.mixin;

import com.aof.buddies.compat.iaf.dragon.DragonItems;
import com.aof.buddies.compat.iaf.dragon.DragonKind;
import com.github.alexthe666.iceandfire.entity.EntityDragonSkull;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A placed skull of our type gives back our skull item when picked up. */
@Mixin(value = EntityDragonSkull.class, remap = false)
public abstract class IafNewDragonSkullMixin {
    @Inject(method = "getDragonSkullItem", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void aof$item(CallbackInfoReturnable<Item> cir) {
        int type = ((EntityDragonSkull) (Object) this).getDragonType();
        if (type < 10) return;
        DragonKind k = DragonKind.byCode(type);
        if (k != null) cir.setReturnValue(DragonItems.of(k).skull.get());
    }
}
