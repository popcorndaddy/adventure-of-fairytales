package com.aof.buddies.mixin;

import com.aof.buddies.compat.iaf.dragon.EntityNewDragonEgg;
import com.github.alexthe666.citadel.client.model.AdvancedEntityModel;
import com.github.alexthe666.citadel.client.model.AdvancedModelBox;
import com.github.alexthe666.iceandfire.client.model.ModelDragonEgg;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Our eggs rock while they warm, with exactly the sway Ice and Fire gives its own eggs in fire or rain. */
@Mixin(value = ModelDragonEgg.class, remap = false)
public abstract class IafNewDragonEggModelMixin {
    @Shadow public AdvancedModelBox Egg1;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"), remap = false, require = 0)
    private void aof$rock(LivingEntity entity, float f, float f1, float f2, float f3, float f4, CallbackInfo ci) {
        if (entity instanceof EntityNewDragonEgg egg && egg.isWarming()) {
            AdvancedEntityModel<?> m = (AdvancedEntityModel<?>) (Object) this;
            m.walk(Egg1, 0.3f, 0.3f, true, 1.0f, 0.0f, f2, 1.0f);
            m.flap(Egg1, 0.3f, 0.3f, false, 0.0f, 0.0f, f2, 1.0f);
        }
    }
}
