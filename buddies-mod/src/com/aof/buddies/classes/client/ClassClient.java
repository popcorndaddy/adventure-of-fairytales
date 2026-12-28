package com.aof.buddies.classes.client;

import com.aof.buddies.classes.ClassNetwork;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Collection;
import java.util.UUID;

/** Client side of the classes: opening the picker when the game is free, and refreshing name badges. */
public final class ClassClient {
    private static boolean pending, pendingFirst, pendingRebirth;

    /** Uses your path's signature ability, or its second ability while sneaking. Y by default; rebind under Controls, "AOF: Buddies and Bosses". */
    public static final KeyMapping ABILITY = new KeyMapping("key.aof_buddies.path_ability", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Y, "key.categories.aof_buddies");

    public static void keys(RegisterKeyMappingsEvent e) { e.register(ABILITY); e.register(RankUi.VIEW); }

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
            if (e.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            while (ABILITY.consumeClick()) if (mc.player != null && mc.screen == null) ClassNetwork.CH.sendToServer(new ClassNetwork.UseAbility(mc.player.isShiftKeyDown()));
            if (!pending) return;
            if (mc.player == null) { pending = false; return; }
            if (mc.screen == null && mc.getOverlay() == null) { pending = false; mc.setScreen(new ClassSelectScreen(pendingFirst, pendingRebirth)); }
        }
    }

    private ClassClient() {}
}
