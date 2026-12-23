package com.aof.mysticalbees.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client to server: the player double-tapped jump in the air. The server checks the set, Charge and cooldown itself. */
public record StormDash() {
    static void write(StormDash d, FriendlyByteBuf b) {}
    static StormDash read(FriendlyByteBuf b) { return new StormDash(); }
    static void handle(StormDash d, Supplier<NetworkEvent.Context> ctx) {
        var p = ctx.get().getSender();
        if (p != null) ctx.get().enqueueWork(() -> com.aof.mysticalbees.storm.StormSet.dash(p));
        ctx.get().setPacketHandled(true);
    }
}
