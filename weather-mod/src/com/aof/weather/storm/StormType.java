package com.aof.weather.storm;

/**
 * The kinds of storm. Radius and life are ranges (owner, 26 Dec 20:38: a storm lasts 2 to 3 minutes at most, fades in included); {@code weight[sub]} is how likely the storm is in each of the twelve
 * sub-seasons (early spring .. late winter), 0 for never. {@code wind} is the wind strength the storm brings.
 */
public enum StormType {
    //               min r, max r, min life, max life (ticks), wind,  early spring .. late winter
    BLIZZARD   (150, 240, 2400, 3600, .75f, w(.25f, 0, 0,  0, 0, 0,  0, 0, .3f,  .8f, 1, .8f)),
    RAINSTORM  (130, 220, 2400, 3600, .55f, w(.6f, .8f, .9f, 1, 1, .9f, .6f, .4f, .3f, .1f, .1f, .2f)),
    HIGH_WIND  (200, 300, 2400, 3600, .9f,  w(.6f, .5f, .4f, .2f, .2f, .3f, .8f, 1, 1, .5f, .4f, .5f)),
    SANDSTORM  (140, 220, 2400, 3600, .8f,  w(.4f, .5f, .7f, .9f, 1, 1, .8f, .5f, .4f, .2f, .2f, .3f)),
    DUST_DEVIL (3, 5, 1800, 3000, .4f,       w(.2f, .4f, .6f, .8f, 1, 1, .7f, .4f, .2f, 0, 0, 0)),
    TORNADO    (7, 11, 2400, 3600, 1f,      w(0, .3f, .7f, 1, 1, .6f, .1f, 0, 0, 0, 0, 0));

    public final int minRadius, maxRadius, minLife, maxLife;
    public final float wind;
    private final float[] weight;

    StormType(int minR, int maxR, int minLife, int maxLife, float wind, float[] weight) {
        this.minRadius = minR; this.maxRadius = maxR; this.minLife = minLife; this.maxLife = maxLife; this.wind = wind; this.weight = weight;
    }
    private static float[] w(float... v) { return v; }

    /** How likely this storm is in a sub-season (0..11); without Serene Seasons, mid spring counts. */
    public float weight(int sub) { return weight[Math.floorMod(sub, 12)]; }
    /** Small storms that live inside a column rather than over a region. */
    public boolean column() { return this == DUST_DEVIL || this == TORNADO; }
    /** Storms that bring rain or snow with them. */
    public boolean wet() { return this == BLIZZARD || this == RAINSTORM || this == TORNADO; }
    public String key() { return name().toLowerCase(java.util.Locale.ROOT); }
    public static StormType byKey(String k) {
        for (StormType t : values()) if (t.key().equals(k)) return t;
        return null;
    }
}
