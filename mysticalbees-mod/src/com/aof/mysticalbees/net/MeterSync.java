package com.aof.mysticalbees.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Server to owner: the player's Charge and Souls, for the HUD. */
public record MeterSync(int charge, int souls) {
    static void write(MeterSync m, FriendlyByteBuf b) { b.writeVarInt(m.charge); b.writeVarInt(m.souls); }
    static MeterSync read(FriendlyByteBuf b) { return new MeterSync(b.readVarInt(), b.readVarInt()); }
    static void handle(MeterSync m, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                () -> () -> com.aof.mysticalbees.client.MeterHud.receive(m.charge, m.souls)));
        ctx.get().setPacketHandled(true);
    }
}
