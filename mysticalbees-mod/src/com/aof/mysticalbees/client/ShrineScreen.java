package com.aof.mysticalbees.client;

import com.aof.mysticalbees.MBConfig;
import com.aof.mysticalbees.shrine.ShrineRules;
import com.aof.mysticalbees.shrine.ShrineScenes;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * What a ritual does to the screen of a player standing near it (owner, 27 Dec: "make a small earthquake/ screenshake"):
 * the camera shakes, lightning flashes the screen white, and the Thunder storm's sky and the Wraith's dying light close the
 * fog in, as vanilla's Darkness effect does. The strength comes from ShrineScenes and falls away with distance: full within
 * 6 blocks, nothing past 16. Players can turn the shake and flash off in the config (ritualScreenEffects).
 */
public final class ShrineScreen {
    private ShrineScreen() {}

    record Running(String key, long started, long seen) {}
    private static final Map<BlockPos, Running> RUNNING = new HashMap<>();

    static void active(BlockPos pos, String key, long started) {
        var level = Minecraft.getInstance().level;
        if (level != null) RUNNING.put(pos.immutable(), new Running(key, started, level.getGameTime()));
    }

    @SubscribeEvent public static void onTick(TickEvent.ClientTickEvent e) {
        var level = Minecraft.getInstance().level;
        if (e.phase != TickEvent.Phase.END) return;
        if (level == null) { RUNNING.clear(); return; }
        RUNNING.values().removeIf(r -> level.getGameTime() - r.seen() > 3);
    }

    /** The strongest of each effect over the rituals nearby: shake, flash, dark. */
    private static double[] now(float partial) {
        var mc = Minecraft.getInstance();
        double[] out = new double[3];
        if (mc.level == null || mc.player == null || RUNNING.isEmpty()) return out;
        var eye = mc.player.getEyePosition(partial);
        for (var e : RUNNING.entrySet()) {
            double t = mc.level.getGameTime() - e.getValue().started() + partial;
            if (t < 0 || t > ShrineRules.LENGTH) continue;
            double d = Math.sqrt(e.getKey().getCenter().distanceToSqr(eye));
            double near = 1 - Mth.clamp((d - 6) / 10, 0, 1);
            if (near <= 0) continue;
            String k = e.getValue().key();
            out[0] = Math.max(out[0], ShrineScenes.shake(k, t) * near);
            out[1] = Math.max(out[1], ShrineScenes.flash(k, t) * near);
            out[2] = Math.max(out[2], ShrineScenes.dark(k, t) * near);
        }
        return out;
    }

    @SubscribeEvent public static void onCamera(ViewportEvent.ComputeCameraAngles e) {
        if (!MBConfig.RITUAL_SCREEN_EFFECTS.get()) return;
        double s = now((float) e.getPartialTick())[0];
        if (s <= 0.001) return;
        double time = Minecraft.getInstance().level.getGameTime() + e.getPartialTick();
        // two out-of-step waves per axis: a rumble rather than a regular wobble, at most about 2 degrees
        float pitch = (float) (s * 1.6 * (Math.sin(time * 2.9) * 0.6 + Math.sin(time * 5.3 + 1.7) * 0.4));
        float yaw = (float) (s * 1.2 * (Math.sin(time * 3.7 + 0.4) * 0.6 + Math.sin(time * 6.1 + 2.3) * 0.4));
        float roll = (float) (s * 1.0 * Math.sin(time * 4.3 + 0.9));
        e.setPitch(e.getPitch() + pitch); e.setYaw(e.getYaw() + yaw); e.setRoll(e.getRoll() + roll);
    }

    @SubscribeEvent public static void onFog(ViewportEvent.RenderFog e) {
        double d = now((float) e.getPartialTick())[2];
        if (d <= 0.001) return;
        e.setNearPlaneDistance((float) Mth.lerp(d, e.getNearPlaneDistance(), 0));
        e.setFarPlaneDistance((float) Mth.lerp(d, e.getFarPlaneDistance(), 14));
        e.setCanceled(true);
    }

    @SubscribeEvent public static void onFogColour(ViewportEvent.ComputeFogColor e) {
        double d = now((float) e.getPartialTick())[2];
        if (d <= 0.001) return;
        float k = (float) (1 - 0.85 * d);
        e.setRed(e.getRed() * k); e.setGreen(e.getGreen() * k); e.setBlue(e.getBlue() * k);
    }

    @SubscribeEvent public static void onOverlay(RenderGuiOverlayEvent.Post e) {
        if (e.getOverlay() != VanillaGuiOverlay.VIGNETTE.type() || !MBConfig.RITUAL_SCREEN_EFFECTS.get()) return;
        double f = now(e.getPartialTick())[1];
        if (f <= 0.01) return;
        var g = e.getGuiGraphics();
        g.fill(0, 0, g.guiWidth(), g.guiHeight(), ((int) (f * 200) << 24) | 0xFFFFFF);
    }
}
