package com.aof.buddies.book;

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

import java.util.Optional;
import java.util.function.Supplier;

/** The server sends the reader's pages and the client opens the book on them. The client can ask for them
 * (the Adventure Book's button for the Book of Creatures, so the reader doesn't need the item). */
public final class BookNetwork {
    private BookNetwork() {}

    private static final String V = "2";
    public static final SimpleChannel CH = NetworkRegistry.newSimpleChannel(new ResourceLocation(BuddiesMod.MODID, "creature_book"), () -> V, V::equals, V::equals);

    static void register() {
        CH.registerMessage(0, Open.class, Open::write, Open::read, Open::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CH.registerMessage(1, Request.class, (m, b) -> {}, b -> new Request(), Request::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    /** Client side: asks the server for the reader's Book of Creatures. Called by name from the book engine. */
    public static void request() { CH.sendToServer(new Request()); }

    public record Request() {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ServerPlayer p = ctx.get().getSender();
            ctx.get().enqueueWork(() -> { if (p != null) open(p); });
            ctx.get().setPacketHandled(true);
        }
    }

    public static void open(ServerPlayer p) {
        CH.send(PacketDistributor.PLAYER.with(() -> p), new Open(BookContents.build(p)));
    }

    public record Open(BookContents contents) {
        void write(FriendlyByteBuf b) { contents.write(b); }
        static Open read(FriendlyByteBuf b) { return new Open(BookContents.read(b)); }
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.aof.buddies.book.client.BookClient.open(contents)));
            ctx.get().setPacketHandled(true);
        }
    }
}
