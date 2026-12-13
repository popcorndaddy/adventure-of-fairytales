package com.aof.buddies.mind.storage;

/** How far its contents can be trusted: read moments ago, a while ago, long ago, or never. */
public enum Freshness {
    FRESH, AGING, STALE, UNKNOWN;

    public static final long FRESH_FOR = 100, AGING_FOR = 1200;      // ticks: 5 s, then a minute

    static Freshness of(long lastRead, long now) {
        if (lastRead == Long.MIN_VALUE) return UNKNOWN;
        long age = now - lastRead;
        return age < FRESH_FOR ? FRESH : age < AGING_FOR ? AGING : STALE;
    }
}
