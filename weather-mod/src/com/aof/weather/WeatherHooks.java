package com.aof.weather;

/** Set by the client at start-up; the rain mixin asks it how much local storm rain to add. Null on a dedicated server. */
public final class WeatherHooks {
    public interface Level { float get(float vanilla, float partial); }
    public static volatile Level rain, thunder;
    private WeatherHooks() {}
}
