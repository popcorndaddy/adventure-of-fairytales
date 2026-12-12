package com.aof.buddies.mind;

/** Drives that build up over time (0 = satisfied, 1 = desperate) and are met by behaviours. */
public enum Need {
    SAFETY, HUNGER, ENERGY, SOCIAL, PLAY, COMFORT, TERRITORY;

    public final String id = name().toLowerCase(java.util.Locale.ROOT);

    public static Need byId(String id) {
        for (Need n : values()) if (n.id.equals(id)) return n;
        return null;
    }
}
