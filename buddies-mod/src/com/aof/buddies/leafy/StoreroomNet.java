package com.aof.buddies.leafy;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/** Sends the marked chests near a player holding the staff, so their client can outline them. */
public final class StoreroomNet {
    private StoreroomNet() {}
    private static final String V = "2";
    static final SimpleChannel CH = NetworkRegistry.newSimpleChannel(new ResourceLocation("aof_buddies", "storerooms"), () -> V, V::equals, V::equals);

    public static void register() {
        CH.registerMessage(0, Outlines.class, Outlines::write, Outlines::read, Outlines::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    static void send(ServerPlayer p, Outlines o) { CH.send(PacketDistributor.PLAYER.with(() -> p), o); }

    public record Outlines(List<Long> marks) {
        void write(FriendlyByteBuf b) { b.writeVarInt(marks.size()); for (long m : marks) b.writeLong(m); }
        static Outlines read(FriendlyByteBuf b) {
            int n = b.readVarInt(); List<Long> m = new ArrayList<>(n); for (int i = 0; i < n; i++) m.add(b.readLong());
            return new Outlines(m);
        }
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.aof.buddies.leafy.client.StoreroomClient.set(this)));
            ctx.get().setPacketHandled(true);
        }
    }
}
