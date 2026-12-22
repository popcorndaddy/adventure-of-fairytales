package com.aof.industry.client;

import com.aof.industry.Registry;
import com.aof.industry.resonance.ResonanceCompassItem;
import com.aof.industry.resonance.ResonanceRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;

/** The Resonance Compass on the client: its needle (vanilla's compass logic, aimed at the pocket) and its hum; the Phial's fill. */
public final class ResonanceClient {
    private ResonanceClient() {}

    private static int sinceChime;

    /** Called from client setup: the needle. With no pocket in reach the needle wanders, like a compass with no lodestone. */
    public static void setup() {
        ItemProperties.register(Registry.RESONANCE_COMPASS.get(), new ResourceLocation("angle"),
                new CompassItemPropertyFunction((level, stack, entity) -> ResonanceCompassItem.target(stack)));
        ItemProperties.register(Registry.RESONANCE_PHIAL.get(), new ResourceLocation("aof_industry", "fill"), (stack, level, entity, seed) ->
                com.aof.industry.resonance.ResonanceFlow.phialLevel(com.aof.industry.resonance.ResonancePhialItem.charge(stack),
                        com.aof.industry.resonance.ResonancePhialItem.capacity()) / 3f);
    }

    /** The hum: a soft amethyst chime, only while a compass with a pocket in reach is in your hotbar or off hand; every 2 seconds
     *  at the edge of reach, up to 5 a second on top of the pocket, rising in pitch. */
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        Player p = mc.player;
        if (p == null || mc.level == null || mc.isPaused() || !ClientConfig.COMPASS_HUM.get()) return;
        sinceChime++;
        double reach = com.aof.industry.ServerConfig.COMPASS_REACH.get() * 16.0, best = Double.MAX_VALUE;
        for (int i = 0; i <= 9; i++) {
            ItemStack s = i == 9 ? p.getOffhandItem() : p.getInventory().getItem(i);
            if (!s.is(Registry.RESONANCE_COMPASS.get())) continue;
            GlobalPos t = ResonanceCompassItem.target(s);
            if (t == null || !t.dimension().equals(mc.level.dimension())) continue;
            best = Math.min(best, Math.sqrt(t.pos().distToCenterSqr(p.getEyePosition())));
        }
        int every = ResonanceRules.humInterval(best, reach);
        if (every < 0 || sinceChime < every) return;
        sinceChime = 0;
        mc.level.playLocalSound(p.getX(), p.getEyeY(), p.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS,
                ClientConfig.COMPASS_HUM_VOLUME.get().floatValue(), ResonanceRules.humPitch(best, reach), false);
    }
}
