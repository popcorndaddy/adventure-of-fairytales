package com.aof.weather.client;

import com.aof.weather.ClientConfig;
import com.aof.weather.WeatherMod;
import com.aof.weather.storm.Storm;
import com.aof.weather.storm.StormType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

import java.util.function.Supplier;

/** The weather's sound: a wind bed that rises with the wind, the howl of a blizzard, the hiss of a sandstorm, a tornado's roar. */
public final class Sounds {
    private static Loop wind, blizzard, sand, tornado;
    private static float lastWind;
    private static final RandomSource R = RandomSource.create();
    private Sounds() {}

    /** A looping sound whose volume (and pitch) follow the weather each tick, fading out and stopping when it's not needed. */
    static final class Loop extends AbstractTickableSoundInstance {
        private final Supplier<float[]> level;
        private int quiet;
        Loop(SoundEvent e, Supplier<float[]> level) {
            super(e, SoundSource.WEATHER, SoundInstance.createUnseededRandom());
            this.level = level; looping = true; delay = 0; volume = .001f; relative = true; attenuation = Attenuation.NONE;
        }
        @Override public void tick() {
            float[] v = level.get();
            float want = Mth.clamp(v[0] * (float) (double) ClientConfig.VOLUME.get(), 0, 2);
            volume += (want - volume) * .05f; pitch = v[1];
            if (v.length > 4) { relative = false; x = v[2]; y = v[3]; z = v[4]; attenuation = Attenuation.LINEAR; }
            if (volume < .005f) { if (++quiet > 100) stop(); } else quiet = 0;
        }
        @Override public boolean canStartSilent() { return true; }
        boolean done() { return isStopped(); }
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !ClientWeather.active()) return;
        float out = .25f + .75f * ClientWeather.exposure;
        float w = ClientWeather.windFelt;
        wind = keep(mc, wind, WeatherMod.WIND.get(), w > .12f, () -> new float[]{(float) Math.pow(w, 1.6) * .7f * out, .85f + w * .3f});
        blizzard = keep(mc, blizzard, WeatherMod.BLIZZARD.get(), ClientWeather.blizzard > .05f, () -> new float[]{ClientWeather.blizzard * .8f * out, 1});
        sand = keep(mc, sand, WeatherMod.SANDSTORM.get(), ClientWeather.sand > .05f, () -> new float[]{ClientWeather.sand * .7f * out, 1});
        tornado = keep(mc, tornado, WeatherMod.TORNADO.get(), ClientWeather.tornadoNear > .02f, () -> {
            Storm s = nearestTornado(mc);
            return s == null ? new float[]{0, 1} : new float[]{ClientWeather.tornadoNear * 1.4f, .8f, (float) s.x, (float) mc.player.getY(), (float) s.z};
        });
        if (w - lastWind > .08f && w > .4f && ClientWeather.exposure > .5f)          // a gust you hear arrive
            mc.getSoundManager().play(new SimpleSoundInstance(WeatherMod.GUST.get().getLocation(), SoundSource.WEATHER, Math.min(1, w) * .6f * (float) (double) ClientConfig.VOLUME.get(),
                    .9f + R.nextFloat() * .2f, SoundInstance.createUnseededRandom(), false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
        lastWind = w;
    }
    private static Storm nearestTornado(Minecraft mc) {
        Storm best = null; double bd = 1e9;
        for (Storm s : ClientWeather.storms()) if (s.type == StormType.TORNADO) { double d = Math.hypot(s.x - mc.player.getX(), s.z - mc.player.getZ()); if (d < bd) { bd = d; best = s; } }
        return best;
    }
    private static Loop keep(Minecraft mc, Loop l, SoundEvent e, boolean needed, Supplier<float[]> level) {
        if (l != null && !l.done()) return l;
        if (!needed) return null;
        Loop n = new Loop(e, level);
        mc.getSoundManager().play(n);
        return n;
    }
}
