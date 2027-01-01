package com.aof.weather.mixin;

import com.aof.weather.WeatherHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** It isn't raining on a spot a Weather Ward keeps dry. Applied before Serene Seasons' own answer to the same question. */
@Mixin(value = Level.class, remap = false, priority = 500)
public abstract class RainingAtMixin {
    @Inject(method = "m_46758_", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void aofweather$dry(BlockPos p, CallbackInfoReturnable<Boolean> cir) { if (WeatherHooks.sheltered((Level) (Object) this, p)) cir.setReturnValue(false); }
}
