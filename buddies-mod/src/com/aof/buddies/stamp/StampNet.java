package com.aof.buddies.stamp;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/** Marks travel to clients by chunk: all of a chunk's marks when a player starts watching it, single changes after. */
public final class StampNet {
    private StampNet() {}
    private static final String V = "1";
    static final SimpleChannel CH = NetworkRegistry.newSimpleChannel(new ResourceLocation("aof_buddies", "stamps"), () -> V, V::equals, V::equals);

    static void register() {
        CH.registerMessage(0, Chunk.class, Chunk::write, Chunk::read, Chunk::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CH.registerMessage(1, One.class, One::write, One::read, One::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    static void sendChunk(ServerPlayer p, ServerLevel level, ChunkPos c) {
        Map<Long, Mark> in = new HashMap<>();
        StampStore.get(level).all().forEach((pos, m) -> { BlockPos b = BlockPos.of(pos); if (b.getX() >> 4 == c.x && b.getZ() >> 4 == c.z) in.put(pos, m); });
        CH.send(PacketDistributor.PLAYER.with(() -> p), new Chunk(c.x, c.z, in));     // even empty: clears stale marks there
    }
    static void sendOne(ServerLevel level, BlockPos p, Mark m) {
        CH.send(PacketDistributor.TRACKING_CHUNK.with(() -> level.getChunkAt(p)), new One(p.asLong(), m));
    }

    public record Chunk(int x, int z, Map<Long, Mark> marks) {
        void write(FriendlyByteBuf b) { b.writeInt(x); b.writeInt(z); b.writeMap(marks, FriendlyByteBuf::writeLong, (bb, m) -> m.write(bb)); }
        static Chunk read(FriendlyByteBuf b) { return new Chunk(b.readInt(), b.readInt(), b.readMap(HashMap::new, FriendlyByteBuf::readLong, Mark::read)); }
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.aof.buddies.stamp.client.StampClient.chunk(x, z, marks)));
            ctx.get().setPacketHandled(true);
        }
    }
    public record One(long pos, Mark mark) {
        void write(FriendlyByteBuf b) { b.writeLong(pos); b.writeBoolean(mark != null); if (mark != null) mark.write(b); }
        static One read(FriendlyByteBuf b) { long p = b.readLong(); return new One(p, b.readBoolean() ? Mark.read(b) : null); }
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.aof.buddies.stamp.client.StampClient.one(pos, mark)));
            ctx.get().setPacketHandled(true);
        }
    }
}
