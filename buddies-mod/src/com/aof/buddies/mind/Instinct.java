package com.aof.buddies.mind;

/** Inborn tendencies a species may have. Only the listed ones exist for a species. */
public enum Instinct {
    PREDATOR, PREY, TERRITORIAL, PROTECTIVE, HUNTING, SOCIAL_BONDING, NESTING, MIGRATION, SCAVENGING, ESCAPE,
    CURIOSITY, EXPLORATION, PLAY, RESOURCE_GATHERING, MAGICAL, GROUP_COORDINATION, ENVIRONMENTAL_ADAPTATION;

    public final String id = name().toLowerCase(java.util.Locale.ROOT);

    public static Instinct byId(String id) {
        for (Instinct i : values()) if (i.id.equals(id)) return i;
        return null;
    }
}
