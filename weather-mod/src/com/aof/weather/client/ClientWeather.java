package com.aof.weather.client;

import com.aof.weather.ClientConfig;
import com.aof.weather.net.WeatherNet;
import com.aof.weather.storm.Storm;
import com.aof.weather.storm.StormType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * What the client knows of the weather: the wind and the storms near you, moved along between the server's once-a-second
 * updates, and what you feel where you stand (eased, so walking indoors fades a storm out over a second).
 * After you join, everything grows in from nothing over about 30 seconds ({@link #fade()}), so a storm can never hit a
 * freshly loaded world at full strength.
 */
public final class ClientWeather {
    private static float angle, strength, gust, shownAngle;
    private static final List<Storm> storms = new ArrayList<>();
    private static boolean active;
    private static int since;
    /** Felt here, eased: 0..1. */
    public static float blizzard, rain, sand, highWind, windFelt, exposure, tornadoNear, thunderDark;

    private ClientWeather() {}

    public static void receive(WeatherNet.Sync s) {
        active = !(s.strength() == 0 && s.gust() == 0 && s.time() == 0 && s.storms().isEmpty());
        if (!active) storms.clear();
        if (Math.abs(Mth.wrapDegrees((s.angle() - angle) * Mth.RAD_TO_DEG)) > 60) shownAngle = s.angle();
        angle = s.angle(); strength = s.strength(); gust = s.gust();
        storms.clear(); storms.addAll(s.storms());
    }
    /** A new world or dimension: forget everything and grow in again. */
    public static void reset() { WeatherParticles.alive = 0; storms.clear(); active = false; since = 0; blizzard = rain = sand = highWind = windFelt = exposure = tornadoNear = thunderDark = 0; strength = gust = 0; }

    public static boolean active() { return active; }
    public static List<Storm> storms() { return storms; }
    public static Storm storm(int id) { for (Storm s : storms) if (s.id == id) return s; return null; }
    public static float fade() { float f = Mth.clamp((since - 40) / 600f, 0, 1); return f * f * (3 - 2 * f); }
    public static float windAngle() { return shownAngle; }
    public static float dx() { return Mth.cos(shownAngle); }
    public static float dz() { return Mth.sin(shownAngle); }

    /** Wind at a spot right now, storms included, 0..1 (already faded in). */
    public static float windAtLocal(double x, double z) {
        float k = Mth.clamp(strength + gust * strength * .8f, 0, 1);
        for (Storm s : storms) if (!s.type.column()) k = Math.max(k, s.type.wind * s.at(x, z, 0));
        return k * fade();
    }
    public static float felt(StormType t, double x, double z) {
        float k = 0; for (Storm s : storms) if (s.type == t) k = Math.max(k, s.at(x, z, 0)); return k * fade();
    }

    /** Once a tick: storms move on, and what you feel where you stand is eased toward its new value. */
    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) { reset(); return; }
        if (mc.isPaused()) return;
        since++;
        for (var it = storms.iterator(); it.hasNext(); ) { Storm s = it.next(); s.x += s.vx; s.z += s.vz; s.age++; if (s.over()) it.remove(); }
        shownAngle += Mth.wrapDegrees((angle - shownAngle) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD * .02f;
        if (gust > 0) gust = Math.max(0, gust - .004f);
        Vec3 c = mc.gameRenderer.getMainCamera().getPosition();
        boolean ward = com.aof.weather.WeatherHooks.sheltered(mc.level, BlockPos.containing(c)), sky = mc.level.canSeeSky(BlockPos.containing(c)) && !ward; float in = ward ? 0 : 1;   // no storm reaches you inside a Weather Ward
        exposure = ease(exposure, sky ? 1 : 0, .06f);
        blizzard = ease(blizzard, in * felt(StormType.BLIZZARD, c.x, c.z), .03f);
        rain = ease(rain, in * Math.max(felt(StormType.RAINSTORM, c.x, c.z), felt(StormType.TORNADO, c.x, c.z) * .8f), .03f);
        sand = ease(sand, in * felt(StormType.SANDSTORM, c.x, c.z), .03f);
        highWind = ease(highWind, in * felt(StormType.HIGH_WIND, c.x, c.z), .03f);
        windFelt = ease(windFelt, windAtLocal(c.x, c.z), .05f);
        float near = 0;
        for (Storm s : storms) if (s.type == StormType.TORNADO) near = Math.max(near, (float) Math.max(0, 1 - Math.hypot(s.x - c.x, s.z - c.z) / 260) * s.strength(0));
        tornadoNear = ease(tornadoNear, near * fade(), .05f);
        thunderDark = ease(thunderDark, Math.max(rain * .9f, tornadoNear), .03f);
    }
    private static float ease(float v, float to, float k) { return v + (to - v) * k; }

    // ---- the rain mixin's answers ----
    /** Rain where you are: the world's own, or the storm you stand in, whichever is more. */
    public static float rainLevel(float vanilla, float partial) {
        if (!active) return vanilla;
        return Math.max(vanilla, Math.max(rain, blizzard));
    }
    public static float thunderLevel(float vanilla, float partial) {
        if (!active) return vanilla;
        return Math.max(vanilla, thunderDark);
    }
    public static boolean on() { return active && ClientConfig.SPEC.isLoaded(); }
}
