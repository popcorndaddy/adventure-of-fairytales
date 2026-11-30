package com.aof.buddies.classes.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Collection;
import java.util.UUID;

/** Client side of the classes: opening the picker when the game is free, and refreshing name badges. */
public final class ClassClient {
    private static boolean pending, pendingFirst, pendingRebirth;

    public static void open(boolean firstTime, boolean rebirth) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (mc.screen == null) mc.setScreen(new ClassSelectScreen(firstTime, rebirth));
        else { pending = true; pendingFirst = firstTime; pendingRebirth = rebirth; }   // wait until the open screen closes
    }

    public static void refreshNames(Collection<UUID> who) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        for (UUID u : who) {
            Player p = mc.level.getPlayerByUUID(u);
            if (p != null) p.refreshDisplayName();
        }
    }

    public static class Ticker {
        @SubscribeEvent
        public void onTick(TickEvent.ClientTickEvent e) {
            if (e.phase != TickEvent.Phase.END || !pending) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) { pending = false; return; }
            if (mc.screen == null && mc.getOverlay() == null) { pending = false; mc.setScreen(new ClassSelectScreen(pendingFirst, pendingRebirth)); }
        }
    }

    private ClassClient() {}
}
