package com.aof.buddies.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Client only. Some libraries (Resourceful Lib, Platform) hand a packet to its handler together with "the player",
 * read the moment the packet arrives. While a world is still loading that can be nobody yet, and the handler crashes
 * the connection ("Cannot invoke Player.level() because player is null"). The mixins send those packets here instead;
 * they run on the first client tick that has a player, in the order they arrived. Dropped on disconnect or after 30 s.
 */
public final class DeferredClientPackets {
    private static final Logger LOG = LoggerFactory.getLogger("aof_buddies");
    private static final long GIVE_UP_MS = 30_000;
    private static final List<Consumer<Player>> PENDING = new ArrayList<>();
    private static long firstAt;
    private static boolean hooked;

    private DeferredClientPackets() {}

    /** True when there's no client player to give a packet to right now. */
    public static boolean noPlayer() { return Minecraft.getInstance().player == null; }

    public static synchronized void later(String from, Consumer<Player> run) {
        if (!hooked) {
            hooked = true;
            MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> { if (e.phase == TickEvent.Phase.END) flush(); });
            MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> clear());
        }
        if (PENDING.isEmpty()) firstAt = System.currentTimeMillis();
        PENDING.add(run);
        LOG.info("Held a {} packet that arrived before the player existed; it runs once the world has loaded", from);
    }

    private static void flush() {
        List<Consumer<Player>> now;
        synchronized (DeferredClientPackets.class) {
            if (PENDING.isEmpty()) return;
            Player p = Minecraft.getInstance().player;
            if (p == null) {
                if (System.currentTimeMillis() - firstAt > GIVE_UP_MS) { LOG.warn("Dropped {} held packet(s): no player after 30 s", PENDING.size()); PENDING.clear(); }
                return;
            }
            now = new ArrayList<>(PENDING);
            PENDING.clear();
        }
        Player p = Minecraft.getInstance().player;
        for (Consumer<Player> r : now) {
            try { r.accept(p); } catch (Exception ex) { LOG.warn("A held packet failed when it finally ran", ex); }
        }
    }

    private static synchronized void clear() { PENDING.clear(); }
}
