package com.aof.mysticalbees.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Server to everyone in sight: this player let go of the Ember Greataxe's wind-up, so play the spin. */
public record EmberSpin(int entity) {
    static void write(EmberSpin m, FriendlyByteBuf b) { b.writeVarInt(m.entity); }
    static EmberSpin read(FriendlyByteBuf b) { return new EmberSpin(b.readVarInt()); }
    static void handle(EmberSpin m, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                () -> () -> com.aof.mysticalbees.client.AxeRenderer.spinStarted(m.entity)));
        ctx.get().setPacketHandled(true);
    }
}
