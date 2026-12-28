package com.aof.mysticalbees.decor.work;

/**
 * The world's wind, shared by the Bee Weathervane, the Comb Wind Chime and the Scarecrow so they always agree. It is a
 * pure function of the game time (which the server sends every client), so every player sees the vane point the same
 * way and the server and clients hear the same gusts without any packets. The direction wanders slowly over minutes;
 * the strength rises and falls over about a minute with short gusts on top; rain makes it stronger and a thunderstorm
 * makes it wild. Plain Java with no Minecraft types, so tools/bench/javatest can check it.
 */
public final class Wind {
    private Wind() {}

    /** Where the wind blows FROM, in degrees (0 = north, 90 = east), at a game time in ticks (with the partial tick). */
    public static float direction(double t) {
        double d = 200 + 70 * Math.sin(t / 2400.0) + 35 * Math.sin(t / 731.0 + 1.3) + 8 * Math.sin(t / 97.0 + 0.7);
        return (float) (((d % 360) + 360) % 360);
    }

    /** How hard it blows, 0 (still) to 1 (a gale). Rain adds half again, thunder blows near a gale with hard gusts. */
    public static float strength(double t, boolean rain, boolean thunder) {
        double base = 0.32 + 0.18 * Math.sin(t / 913.0 + 0.4) + 0.08 * Math.sin(t / 311.0 + 2.1);
        double gust = Math.max(0, Math.sin(t / 41.0 + 0.9) * Math.sin(t / 157.0 + 1.7));   // short gusts that come and go
        double s = base + 0.22 * gust * gust;
        if (rain) s *= 1.5;
        if (thunder) s = 0.8 + 0.2 * Math.abs(Math.sin(t / 23.0)) + 0.25 * gust;
        return (float) Math.max(0, Math.min(1, s));
    }

    /** A comparator or redstone level, 0 to 15, for a strength. */
    public static int signal(float strength) {
        return Math.max(0, Math.min(15, Math.round(strength * 15)));
    }
}
