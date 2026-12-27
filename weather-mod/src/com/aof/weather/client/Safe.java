package com.aof.weather.client;

import com.aof.weather.WeatherMod;

import java.util.HashSet;
import java.util.Set;

/** Runs one weather effect; if it ever throws, it's logged once and switched off for the session, so a bug can't crash the game. */
public final class Safe {
    private static final Set<String> OFF = new HashSet<>();
    private Safe() {}
    public static void run(String effect, Runnable r) {
        if (OFF.contains(effect)) return;
        try { r.run(); }
        catch (Throwable t) { OFF.add(effect); WeatherMod.LOG.error("AOF Weather: the '{}' effect failed and is switched off until restart", effect, t); }
    }
    public static boolean off(String effect) { return OFF.contains(effect); }
}
