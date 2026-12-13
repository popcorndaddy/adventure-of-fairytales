package com.aof.buddies.leafy.ledger;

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

/** The Storage Ledger's two messages: the server shows a snapshot; the client asks for one change. */
public final class LedgerNet {
    private LedgerNet() {}
    private static final String V = "1";
    static final SimpleChannel CH = NetworkRegistry.newSimpleChannel(new ResourceLocation("aof_buddies", "ledger"), () -> V, V::equals, V::equals);

    public static void register() {
        CH.registerMessage(0, Show.class, Show::write, Show::read, Show::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CH.registerMessage(1, Act.class, Act::write, Act::read, Act::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    static void show(ServerPlayer p, LedgerView v, boolean open, String message) { CH.send(PacketDistributor.PLAYER.with(() -> p), new Show(v, open, message == null ? "" : message)); }
    public static void ask(Act a) { CH.sendToServer(a); }

    /** {@code open}: open the screen (else only refresh it if it's open). */
    public record Show(LedgerView view, boolean open, String message) {
        void write(FriendlyByteBuf b) { view.write(b); b.writeBoolean(open); b.writeUtf(message, 128); }
        static Show read(FriendlyByteBuf b) { return new Show(LedgerView.read(b), b.readBoolean(), b.readUtf(128)); }
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.aof.buddies.leafy.client.LedgerScreen.show(view, open, message)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** One change the player asks for; what the numbers and text mean depends on the kind (see LedgerServer). */
    public record Act(int kind, int a, int b, long pos, String text) {
        void write(FriendlyByteBuf buf) { buf.writeVarInt(kind); buf.writeInt(a); buf.writeInt(b); buf.writeLong(pos); buf.writeUtf(text, 512); }
        static Act read(FriendlyByteBuf buf) { return new Act(buf.readVarInt(), buf.readInt(), buf.readInt(), buf.readLong(), buf.readUtf(512)); }
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ServerPlayer p = ctx.get().getSender();
            ctx.get().enqueueWork(() -> { if (p != null) LedgerServer.act(p, this); });
            ctx.get().setPacketHandled(true);
        }
    }
}
