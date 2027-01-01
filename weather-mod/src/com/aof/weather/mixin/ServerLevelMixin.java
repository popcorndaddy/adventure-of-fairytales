package com.aof.weather.mixin;

import com.aof.weather.WeatherHooks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** A chunk under a Weather Ward is never "raining" when the server ticks it: no lightning, no snow settling, no cauldrons filling. */
@Mixin(value = ServerLevel.class, remap = false)
public abstract class ServerLevelMixin {
    @ModifyVariable(method = "m_8714_", at = @At("STORE"), ordinal = 0, remap = false, require = 0)
    private boolean aofweather$ward(boolean raining, LevelChunk chunk, int ticks) {
        return raining && !WeatherHooks.sheltered((ServerLevel) (Object) this, chunk.getPos().getMiddleBlockPosition(64));
    }
}
