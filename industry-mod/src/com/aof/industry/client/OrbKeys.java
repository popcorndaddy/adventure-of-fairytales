package com.aof.industry.client;

import com.aof.industry.Net;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import org.lwjgl.glfw.GLFW;

/** The Scrying Orb's key (Ch 15): Y by default, changeable in Controls; it opens the orb you carry or wear in a charm slot. */
public final class OrbKeys {
    private OrbKeys() {}
    public static final KeyMapping LOOK = new KeyMapping("key.aof_industry.scrying_orb", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Y, "key.categories.aof_industry");
    public static void register(RegisterKeyMappingsEvent e) { e.register(LOOK); }
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        while (LOOK.consumeClick()) Net.toServer(new Net.OrbKey());
    }
}
