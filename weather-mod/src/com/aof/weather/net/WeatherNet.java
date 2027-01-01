package com.aof.weather.net;

import com.aof.weather.storm.Storm;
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

/** One packet: the wind and the storms near you, sent once a second (and at once when you join or a storm starts). */
public final class WeatherNet {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation("aof_weather", "main"),
            () -> VERSION, v -> true, v -> true);   // clients without the mod (or older) simply see vanilla weather

    public record Sync(float angle, float strength, float gust, long time, List<Storm> storms) {
        void write(FriendlyByteBuf b) {
            b.writeFloat(angle); b.writeFloat(strength); b.writeFloat(gust); b.writeLong(time);
            b.writeVarInt(storms.size()); for (Storm s : storms) s.write(b);
        }
        static Sync read(FriendlyByteBuf b) {
            float a = b.readFloat(), s = b.readFloat(), g = b.readFloat(); long t = b.readLong();
            int n = Math.min(64, b.readVarInt()); List<Storm> l = new ArrayList<>(n);
            for (int i = 0; i < n; i++) l.add(Storm.read(b));
            return new Sync(a, s, g, t, l);
        }
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.aof.weather.client.ClientWeather.receive(this)));
            c.get().setPacketHandled(true);
        }
    }

    public static void init() {
        CHANNEL.registerMessage(0, Sync.class, Sync::write, Sync::read, Sync::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }
    public static void send(ServerPlayer p, Sync s) {
        if (p instanceof net.minecraftforge.common.util.FakePlayer) return;          // a machine's stand-in has nobody to tell
        if (CHANNEL.isRemotePresent(p.connection.connection)) CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), s);
    }
    private WeatherNet() {}
}
