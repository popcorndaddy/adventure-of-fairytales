package com.aof.industry;

import com.aof.industry.crate.CrateMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/** The mod's own messages between the game and the server. */
public final class Net {
    private Net() {}
    private static final String VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation(Industry.MODID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);

    static void init() {
        CHANNEL.registerMessage(0, Watch.class, Watch::write, Watch::new, Watch::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(1, Take.class, Take::write, Take::new, Take::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(2, Items.class, Items::write, Items::new, Items::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }
    public static void toServer(Object m) { CHANNEL.sendToServer(m); }
    public static void to(ServerPlayer p, Object m) { CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), m); }

    private static CrateMenu menu(Supplier<NetworkEvent.Context> c, int id) {
        ServerPlayer p = c.get().getSender();
        return p != null && p.containerMenu instanceof CrateMenu m && m.containerId == id && m.stillValid(p) && !p.isSpectator() ? m : null;
    }

    /** Crate search: start or stop sending what the touching crates hold. */
    public record Watch(int menu, boolean on) {
        Watch(FriendlyByteBuf b) { this(b.readVarInt(), b.readBoolean()); }
        void write(FriendlyByteBuf b) { b.writeVarInt(menu); b.writeBoolean(on); }
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> { CrateMenu m = Net.menu(c, menu); if (m != null) m.watchDepot(on); });
            c.get().setPacketHandled(true);
        }
    }

    /** Crate search: a click on a found item ({@code how}: {@link CrateMenu#FOUND_STACK} and the others). */
    public record Take(int menu, ItemStack item, int how) {
        Take(FriendlyByteBuf b) { this(b.readVarInt(), b.readItem(), b.readByte()); }
        void write(FriendlyByteBuf b) { b.writeVarInt(menu); b.writeItem(item); b.writeByte(how); }
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> { CrateMenu m = Net.menu(c, menu); if (m != null) m.takeFound(c.get().getSender(), item, how); });
            c.get().setPacketHandled(true);
        }
    }

    /** Crate search: everything the touching crates hold, one entry for each kind of item. */
    public record Items(int menu, List<CrateMenu.Found> found) {
        Items(FriendlyByteBuf b) { this(b.readVarInt(), read(b)); }
        private static List<CrateMenu.Found> read(FriendlyByteBuf b) {
            int n = b.readVarInt(); List<CrateMenu.Found> out = new ArrayList<>();
            for (int i = 0; i < n; i++) out.add(new CrateMenu.Found(b.readItem(), b.readVarInt(), b.readVarInt()));
            return out;
        }
        void write(FriendlyByteBuf b) {
            b.writeVarInt(menu); b.writeVarInt(found.size());
            for (CrateMenu.Found f : found) { b.writeItem(f.item()); b.writeVarInt(f.count()); b.writeVarInt(f.crates()); }
        }
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> com.aof.industry.client.CrateScreen.found(menu, found)));
            c.get().setPacketHandled(true);
        }
    }
}
