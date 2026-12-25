package com.aof.mysticalbees.client;

import com.aof.mysticalbees.net.MBNetwork;
import com.aof.mysticalbees.net.StormDash;
import com.aof.mysticalbees.sets.SetArmor;
import com.aof.mysticalbees.sets.SetRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Storm Dash input: jump, then press jump again within half a second while still in the air. The server decides the rest. */
public class StormDashInput {
    private static final int WINDOW = 10;
    private boolean wasDown;
    private int lastPress = -100;

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.screen != null) { wasDown = false; return; }
        boolean down = mc.options.keyJump.isDown();
        if (down && !wasDown) {
            boolean air = !p.onGround() && !p.isInWater() && !p.getAbilities().flying && !p.isFallFlying() && !p.isPassenger();
            if (air && p.tickCount - lastPress <= WINDOW && SetArmor.fullSet(p, SetRules.SetId.STORM)) {
                if (MBNetwork.CHANNEL != null) MBNetwork.CHANNEL.sendToServer(new StormDash());
                lastPress = -100;
            } else lastPress = p.tickCount;
        }
        wasDown = down;
    }
}
