package com.aof.weather.mixin;

import com.aof.weather.client.Lanterns;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tells the swaying lanterns when a block changes, so a lantern placed or broken anywhere shows up or goes at once. */
@Mixin(value = ClientLevel.class, remap = false)
public abstract class ClientLevelMixin {
    @Inject(method = "m_7260_", at = @At("HEAD"), remap = false, require = 0)
    private void aofweather$changed(BlockPos pos, BlockState old, BlockState now, int flags, CallbackInfo ci) {
        if (old != now && (Lanterns.swayable(old) || Lanterns.swayable(now))) Lanterns.changed(pos, now);
    }
}
