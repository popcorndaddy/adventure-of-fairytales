package com.aof.buddies.mixin;

import com.blackgear.platform.core.network.base.Packet;
import com.blackgear.platform.core.network.base.PacketHandler;
import net.minecraftforge.network.NetworkEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Method;

/** Platform (Vanilla Backport's library) uses the client player without checking it exists yet; wait for it instead. */
@Mixin(targets = "com.blackgear.platform.core.network.forge.PacketRegistryImpl", remap = false)
public abstract class PlatformPacketMixin {
    @Inject(method = "lambda$registerClientbound$1", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    @SuppressWarnings({"rawtypes"})
    private static void aof$waitForPlayer(NetworkEvent.Context ctx, PacketHandler handler, Packet packet, CallbackInfo ci) {
        if (ctx.getSender() != null || !ctx.getDirection().getReceptionSide().isClient() || !DeferredClientPackets.noPlayer()) return;
        ci.cancel();
        DeferredClientPackets.later("Platform", p -> rerun(ctx, handler, packet));
    }

    @SuppressWarnings("rawtypes")
    private static void rerun(NetworkEvent.Context ctx, PacketHandler handler, Packet packet) {
        try {
            Method m = Class.forName("com.blackgear.platform.core.network.forge.PacketRegistryImpl")
                .getDeclaredMethod("lambda$registerClientbound$1", NetworkEvent.Context.class, PacketHandler.class, Packet.class);
            m.setAccessible(true);
            m.invoke(null, ctx, handler, packet);
        } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }
}
