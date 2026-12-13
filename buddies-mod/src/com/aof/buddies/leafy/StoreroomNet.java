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

/** Sends the marked chests and storerooms near a player holding the staff, so their client can outline them. */
public final class StoreroomNet {
    private StoreroomNet() {}
    private static final String V = "1";
    static final SimpleChannel CH = NetworkRegistry.newSimpleChannel(new ResourceLocation("aof_buddies", "storerooms"), () -> V, V::equals, V::equals);

    public static void register() {
        CH.registerMessage(0, Outlines.class, Outlines::write, Outlines::read, Outlines::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    static void send(ServerPlayer p, Outlines o) { CH.send(PacketDistributor.PLAYER.with(() -> p), o); }

    public record RoomBox(int room, String name, int x1, int y1, int z1, int x2, int y2, int z2) {}

    /** {@code corner}: the first corner waiting for its second, or Long.MIN_VALUE. */
    public record Outlines(List<Long> marks, List<RoomBox> boxes, long corner) {
        void write(FriendlyByteBuf b) {
            b.writeVarInt(marks.size()); for (long m : marks) b.writeLong(m);
            b.writeVarInt(boxes.size());
            for (RoomBox r : boxes) { b.writeVarInt(r.room); b.writeUtf(r.name, 64); b.writeInt(r.x1); b.writeInt(r.y1); b.writeInt(r.z1); b.writeInt(r.x2); b.writeInt(r.y2); b.writeInt(r.z2); }
            b.writeLong(corner);
        }
        static Outlines read(FriendlyByteBuf b) {
            int n = b.readVarInt(); List<Long> m = new ArrayList<>(n); for (int i = 0; i < n; i++) m.add(b.readLong());
            int k = b.readVarInt(); List<RoomBox> r = new ArrayList<>(k);
            for (int i = 0; i < k; i++) r.add(new RoomBox(b.readVarInt(), b.readUtf(64), b.readInt(), b.readInt(), b.readInt(), b.readInt(), b.readInt(), b.readInt()));
            return new Outlines(m, r, b.readLong());
        }
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.aof.buddies.leafy.client.StoreroomClient.set(this)));
            ctx.get().setPacketHandled(true);
        }
    }
}
