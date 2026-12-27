package com.aof.buddies.compat.iaf;

import com.aof.buddies.BuddiesMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.Supplier;

/** Tells players which rare skin a dragon they can see has (sent when they start seeing it, and when it changes). */
public final class IafSkinNet {
    private static final String V = "1";
    static final SimpleChannel CH = NetworkRegistry.newSimpleChannel(new ResourceLocation(BuddiesMod.MODID, "dragon_skin"), () -> V, v -> true, v -> true);
    record Skin(int entity, String skin) {
        void write(FriendlyByteBuf b) { b.writeVarInt(entity); b.writeUtf(skin == null ? "" : skin, 32); }
        static Skin read(FriendlyByteBuf b) { return new Skin(b.readVarInt(), b.readUtf(32)); }
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                var l = net.minecraft.client.Minecraft.getInstance().level;
                Entity e = l == null ? null : l.getEntity(entity);
                if (e != null) { if (skin.isEmpty()) e.getPersistentData().remove(DragonSkins.TAG); else e.getPersistentData().putString(DragonSkins.TAG, skin); }
            }));
            c.get().setPacketHandled(true);
        }
    }
    static void init() { CH.registerMessage(0, Skin.class, Skin::write, Skin::read, Skin::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT)); }
    static void sendTracking(Entity e, String skin) { CH.send(PacketDistributor.TRACKING_ENTITY.with(() -> e), new Skin(e.getId(), skin)); }
    static void sendTo(net.minecraft.server.level.ServerPlayer p, Entity e, String skin) { CH.send(PacketDistributor.PLAYER.with(() -> p), new Skin(e.getId(), skin)); }
    private IafSkinNet() {}
}
