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
    private static final String VERSION = "2";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation(Industry.MODID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);

    static void init() {
        CHANNEL.registerMessage(0, Watch.class, Watch::write, Watch::new, Watch::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(1, Take.class, Take::write, Take::new, Take::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(2, Items.class, Items::write, Items::new, Items::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(3, AssemblerView.class, AssemblerView::write, AssemblerView::new, AssemblerView::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(4, AssemblerPick.class, AssemblerPick::write, AssemblerPick::new, AssemblerPick::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(5, AssemblerGhost.class, AssemblerGhost::write, AssemblerGhost::new, AssemblerGhost::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(6, AssemblerDone.class, AssemblerDone::write, AssemblerDone::new, AssemblerDone::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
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

    private static com.aof.industry.assembler.AssemblerMenu assembler(Supplier<NetworkEvent.Context> c, int id) {
        ServerPlayer p = c.get().getSender();
        return p != null && p.containerMenu instanceof com.aof.industry.assembler.AssemblerMenu m && m.containerId == id && m.stillValid(p) && !p.isSpectator() ? m : null;
    }

    /** Assembler: the plan and everything else its screen shows. */
    public record AssemblerView(int menu, com.aof.industry.assembler.AssemblerMenu.View view) {
        AssemblerView(FriendlyByteBuf b) { this(b.readVarInt(), com.aof.industry.assembler.AssemblerMenu.View.read(b)); }
        void write(FriendlyByteBuf b) { b.writeVarInt(menu); view.write(b); }
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> com.aof.industry.client.AssemblerScreen.view(menu, view)));
            c.get().setPacketHandled(true);
        }
    }
    /** Assembler: a recipe sent over from JEI's transfer button. */
    public record AssemblerPick(int menu, ResourceLocation recipe) {
        AssemblerPick(FriendlyByteBuf b) { this(b.readVarInt(), b.readResourceLocation()); }
        void write(FriendlyByteBuf b) { b.writeVarInt(menu); b.writeResourceLocation(recipe); }
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> { var m = Net.assembler(c, menu); if (m != null) m.pick(recipe); });
            c.get().setPacketHandled(true);
        }
    }
    /** Assembler: an item put in (or taken out of, when empty) a cell of the ghost grid. */
    public record AssemblerGhost(int menu, int cell, ItemStack item) {
        AssemblerGhost(FriendlyByteBuf b) { this(b.readVarInt(), b.readByte(), b.readItem()); }
        void write(FriendlyByteBuf b) { b.writeVarInt(menu); b.writeByte(cell); b.writeItem(item); }
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> { var m = Net.assembler(c, menu); if (m != null) m.setGhost(cell, item); });
            c.get().setPacketHandled(true);
        }
    }
    /** Assembler: a job is done (the pop-up). */
    public record AssemblerDone(ItemStack item, int count) {
        AssemblerDone(FriendlyByteBuf b) { this(b.readItem(), b.readVarInt()); }
        void write(FriendlyByteBuf b) { b.writeItem(item); b.writeVarInt(count); }
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> com.aof.industry.client.AssemblerToast.show(item, count)));
            c.get().setPacketHandled(true);
        }
    }
}
