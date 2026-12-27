package com.aof.buddies.welcome;

import com.aof.buddies.BuddiesMod;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * The first-join "Welcome to Fairytale" title card. The server decides when (KubeJS story script, once per player per
 * world) and runs {@code /aof_welcomecard <player>}; the player's own game draws the card and plays the fanfare at the
 * listener, so the music moves with them instead of staying where they spawned.
 */
public final class Welcome {
    private Welcome() {}
    private static final String V = "1";
    public static final SimpleChannel CH = NetworkRegistry.newSimpleChannel(new ResourceLocation(BuddiesMod.MODID, "welcome"), () -> V, V::equals, V::equals);

    public static void init() {
        CH.registerMessage(0, Show.class, (m, b) -> {}, b -> new Show(), Show::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        MinecraftForge.EVENT_BUS.addListener(Welcome::commands);
    }

    public static void show(ServerPlayer p) { CH.send(PacketDistributor.PLAYER.with(() -> p), new Show()); }

    private static void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("aof_welcomecard").requires(s -> s.hasPermission(2))
                .then(Commands.argument("targets", EntityArgument.players()).executes(ctx -> {
                    var ps = EntityArgument.getPlayers(ctx, "targets");
                    ps.forEach(Welcome::show);
                    return ps.size();
                })));
    }

    public record Show() {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.aof.buddies.welcome.client.WelcomeCard.start()));
            ctx.get().setPacketHandled(true);
        }
    }
}
