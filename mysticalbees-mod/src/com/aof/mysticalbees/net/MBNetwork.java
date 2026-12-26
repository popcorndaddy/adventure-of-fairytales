package com.aof.mysticalbees.net;

import com.aof.mysticalbees.MysticalBees;
import com.aof.mysticalbees.Pollination;
import com.aof.mysticalbees.PollinationData;
import com.blakebr0.mysticalagriculture.api.crop.Crop;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.Supplier;

/** Tiny request/answer channel so Jade can show a crop's pollination and garden health on the client. */
public final class MBNetwork {
    private static final String VERSION = "7";
    public static SimpleChannel CHANNEL;

    public static void init() {
        CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation(MysticalBees.MODID, "main"),
                () -> VERSION, VERSION::equals, VERSION::equals);
        CHANNEL.registerMessage(0, Query.class, Query::write, Query::read, Query::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(1, Info.class, Info::write, Info::read, Info::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(2, Bolts.class, Bolts::write, Bolts::read, Bolts::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(3, MeterSync.class, MeterSync::write, MeterSync::read, MeterSync::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(4, StormDash.class, StormDash::write, StormDash::read, StormDash::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(5, EmberSpin.class, EmberSpin::write, EmberSpin::read, EmberSpin::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public record Query(BlockPos pos) {
        static void write(Query q, FriendlyByteBuf b) { b.writeBlockPos(q.pos); }
        static Query read(FriendlyByteBuf b) { return new Query(b.readBlockPos()); }
        static void handle(Query q, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null || p.distanceToSqr(q.pos.getCenter()) > 24 * 24) return;
                ServerLevel level = p.serverLevel();
                if (!level.isLoaded(q.pos)) return;
                Info info = infoFor(level, q.pos);
                if (info != null) CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), info);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /**
     * What Jade shows for the crop at {@code pos}, or null when it isn't one the bees tend.
     * {@code thriveLeft}: ticks of Thriving left (0 = Healthy). {@code vanilla}: a tagged vanilla crop, not a Mystical Agriculture one.
     */
    public static Info infoFor(ServerLevel level, BlockPos pos) {
        net.minecraft.world.level.block.state.BlockState state = level.getBlockState(pos);
        if (!Pollination.tendable(state)) return null;
        long now = level.getGameTime();
        long left = com.aof.mysticalbees.garden.GardenData.get(level).ticksLeft(pos, now);
        Crop crop = Pollination.crop(state);
        if (crop == null) return new Info(pos.immutable(), "", 0, left, true);
        PollinationData.Mark m = PollinationData.get(level).get(pos, now);
        return new Info(pos.immutable(), m == null ? "" : m.species, m == null ? 0 : m.visits, left, false);
    }

    public record Info(BlockPos pos, String species, int visits, long thriveLeft, boolean vanilla) {
        static void write(Info i, FriendlyByteBuf b) {
            b.writeBlockPos(i.pos); b.writeUtf(i.species); b.writeVarInt(i.visits);
            b.writeVarLong(i.thriveLeft); b.writeBoolean(i.vanilla);
        }
        static Info read(FriendlyByteBuf b) {
            return new Info(b.readBlockPos(), b.readUtf(), b.readVarInt(), b.readVarLong(), b.readBoolean());
        }
        static void handle(Info i, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> ClientCache.put(i));
            ctx.get().setPacketHandled(true);
        }
    }

    /** A burst of chain lightning: pairs of points the client draws jagged bolts between. */
    public record Bolts(java.util.List<net.minecraft.world.phys.Vec3[]> segs, long seed) {
        static void write(Bolts b, FriendlyByteBuf buf) {
            buf.writeVarInt(b.segs.size()); buf.writeLong(b.seed);
            for (net.minecraft.world.phys.Vec3[] s : b.segs) for (net.minecraft.world.phys.Vec3 v : s) { buf.writeFloat((float) v.x); buf.writeFloat((float) v.y); buf.writeFloat((float) v.z); }
        }
        static Bolts read(FriendlyByteBuf buf) {
            int n = Math.min(64, buf.readVarInt()); long seed = buf.readLong();
            java.util.List<net.minecraft.world.phys.Vec3[]> l = new java.util.ArrayList<>();
            for (int i = 0; i < n; i++) l.add(new net.minecraft.world.phys.Vec3[]{
                    new net.minecraft.world.phys.Vec3(buf.readFloat(), buf.readFloat(), buf.readFloat()),
                    new net.minecraft.world.phys.Vec3(buf.readFloat(), buf.readFloat(), buf.readFloat())});
            return new Bolts(l, seed);
        }
        static void handle(Bolts b, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                    () -> () -> com.aof.mysticalbees.client.BoltFx.receive(b.segs, b.seed)));
            ctx.get().setPacketHandled(true);
        }
    }

    public static void sendBolts(net.minecraft.server.level.ServerLevel level, net.minecraft.world.phys.Vec3 at, java.util.List<net.minecraft.world.phys.Vec3[]> segs) {
        if (segs.isEmpty() || CHANNEL == null) return;
        CHANNEL.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(at.x, at.y, at.z, 64, level.dimension())),
                new Bolts(segs, level.getRandom().nextLong()));
    }

    private MBNetwork() {}
}
