package com.aof.weather.mixin;

import com.aof.weather.WeatherHooks;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** On the client, a rainstorm or blizzard you stand in makes it rain (or snow) where you are, even if the world's weather is clear. */
@Mixin(value = Level.class, remap = false)
public abstract class LevelRainMixin {
    @Inject(method = "m_46722_", at = @At("RETURN"), cancellable = true, remap = false)
    private void aofweather$rain(float partial, CallbackInfoReturnable<Float> cir) {
        var h = WeatherHooks.rain;
        if (h != null && ((Level) (Object) this).isClientSide) cir.setReturnValue(h.get(cir.getReturnValueF(), partial));
    }
    @Inject(method = "m_46661_", at = @At("RETURN"), cancellable = true, remap = false)
    private void aofweather$thunder(float partial, CallbackInfoReturnable<Float> cir) {
        var h = WeatherHooks.thunder;
        if (h != null && ((Level) (Object) this).isClientSide) cir.setReturnValue(h.get(cir.getReturnValueF(), partial));
    }
}
