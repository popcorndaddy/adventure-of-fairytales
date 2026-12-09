package com.aof.buddies.mixin;

import com.teamresourceful.resourcefullib.common.networking.base.Packet;
import com.teamresourceful.resourcefullib.common.networking.base.PacketHandler;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Method;

/** Resourceful Lib reads the client player on the network thread, before the world has made one; wait for it instead. */
@Mixin(targets = "com.teamresourceful.resourcefullib.common.networking.forge.PacketChannelHelperImpl", remap = false)
public abstract class ResourcefulPacketMixin {
    @Inject(method = "lambda$registerS2CPacket$3", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    @SuppressWarnings({"rawtypes"})
    private static void aof$waitForPlayer(PacketHandler handler, Packet packet, Player player, CallbackInfo ci) {
        if (player != null) return;
        ci.cancel();
        DeferredClientPackets.later("Resourceful Lib", p -> rerun(handler, packet, p));
    }

    @SuppressWarnings("rawtypes")
    private static void rerun(PacketHandler handler, Packet packet, Player p) {
        try {
            Method m = Class.forName("com.teamresourceful.resourcefullib.common.networking.forge.PacketChannelHelperImpl")
                .getDeclaredMethod("lambda$registerS2CPacket$3", PacketHandler.class, Packet.class, Player.class);
            m.setAccessible(true);
            m.invoke(null, handler, packet, p);
        } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }
}
