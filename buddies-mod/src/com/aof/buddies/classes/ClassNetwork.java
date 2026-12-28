package com.aof.buddies.classes;

import com.aof.buddies.BuddiesMod;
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

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

/** Everyone's classes and "open the picker" (server to client); pick a class and use your ability (client to server). */
public final class ClassNetwork {
    private static final String V = "3";
    public static final SimpleChannel CH = NetworkRegistry.newSimpleChannel(new ResourceLocation(BuddiesMod.MODID, "classes"), () -> V, V::equals, V::equals);

    public static void register() {
        CH.registerMessage(0, Sync.class, Sync::write, Sync::read, Sync::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CH.registerMessage(1, Open.class, Open::write, Open::read, Open::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CH.registerMessage(2, Choose.class, Choose::write, Choose::read, Choose::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CH.registerMessage(3, UseAbility.class, (m, b) -> b.writeBoolean(m.second()), b -> new UseAbility(b.readBoolean()), UseAbility::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CH.registerMessage(4, Ranks.class, Ranks::write, Ranks::read, Ranks::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    /** Some players' classes (empty string = none yet). full=true replaces the client's whole list. */
    public record Sync(boolean full, Map<UUID, String> classes) {
        void write(FriendlyByteBuf b) { b.writeBoolean(full); b.writeMap(classes, FriendlyByteBuf::writeUUID, FriendlyByteBuf::writeUtf); }
        static Sync read(FriendlyByteBuf b) { return new Sync(b.readBoolean(), b.readMap(HashMap::new, FriendlyByteBuf::readUUID, FriendlyByteBuf::readUtf)); }
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                if (full) ClassData.KNOWN.clear();
                classes.forEach((u, id) -> { PlayerClass c = PlayerClass.byId(id); if (c == null) ClassData.KNOWN.remove(u); else ClassData.KNOWN.put(u, c); });
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.aof.buddies.classes.client.ClassClient.refreshNames(classes.keySet()));
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** Open the picker. rebirth = the player used an Effigy of Fate; firstTime = the welcome after joining. */
    public record Open(boolean firstTime, boolean rebirth) {
        void write(FriendlyByteBuf b) { b.writeBoolean(firstTime); b.writeBoolean(rebirth); }
        static Open read(FriendlyByteBuf b) { return new Open(b.readBoolean(), b.readBoolean()); }
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.aof.buddies.classes.client.ClassClient.open(firstTime, rebirth)));
            ctx.get().setPacketHandled(true);
        }
    }

    public record Choose(String id) {
        void write(FriendlyByteBuf b) { b.writeUtf(id); }
        static Choose read(FriendlyByteBuf b) { return new Choose(b.readUtf(32)); }
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ServerPlayer p = ctx.get().getSender();
            ctx.get().enqueueWork(() -> { if (p != null) ClassEvents.choose(p, PlayerClass.byId(id)); });
            ctx.get().setPacketHandled(true);
        }
    }

    /** The Path Ability key was pressed; second = while sneaking. */
    public record UseAbility(boolean second) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ServerPlayer p = ctx.get().getSender();
            ctx.get().enqueueWork(() -> { if (p != null && p.isAlive() && !p.isSpectator()) ClassAbilities.use(p, second); });
            ctx.get().setPacketHandled(true);
        }
    }

    /** Your own progress on every path (server to that player). */
    public record Ranks(Map<String, Integer> xp) {
        void write(FriendlyByteBuf b) { b.writeMap(xp, FriendlyByteBuf::writeUtf, FriendlyByteBuf::writeVarInt); }
        static Ranks read(FriendlyByteBuf b) { return new Ranks(b.readMap(HashMap::new, FriendlyByteBuf::readUtf, FriendlyByteBuf::readVarInt)); }
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                PathRanks.MINE.clear(); PathRanks.MINE.putAll(xp);
                net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> com.aof.buddies.classes.client.RankUi.received(xp));
            });
            ctx.get().setPacketHandled(true);
        }
    }

    static void toAll(Object msg) { CH.send(PacketDistributor.ALL.noArg(), msg); }
    static void to(ServerPlayer p, Object msg) { CH.send(PacketDistributor.PLAYER.with(() -> p), msg); }

    private ClassNetwork() {}
}
