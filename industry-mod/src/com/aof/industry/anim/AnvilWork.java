package com.aof.industry.anim;

/**
 * The Artificer's Anvil's rules, without Minecraft: how many points a strike is worth, when a strike is on the beat,
 * which flattening step the metal shows, and the three hammers (design: 2026-12-19-industry-chapter1-design.md).
 */
public final class AnvilWork {
    private AnvilWork() {}

    /** Points that turn an ingot into a plate. */
    public static final int POINTS = 6;
    /** Ticks between beats (0.8 s), and how long the coals glow on each. */
    public static final int BEAT = 16, GLOW_TICKS = 4;

    public enum Hammer {
        IRON(8, 256, 1), EMBERBRASS(5, 640, 1), MOONSILVER(5, 1500, 2);
        /** Ticks between strikes, uses before it breaks, points per strike off the beat. */
        public final int cooldown, uses, power;
        Hammer(int cooldown, int uses, int power) { this.cooldown = cooldown; this.uses = uses; this.power = power; }
    }

    /** On the beat: while the coals glow, plus one tick of grace just before (a player reacting to the glow is late). */
    public static boolean onBeat(long gameTime) {
        long k = Math.floorMod(gameTime, BEAT);
        return k < GLOW_TICKS || k == BEAT - 1;
    }

    public static int points(Hammer h, boolean beat) { return h.power * (beat ? 2 : 1); }

    /** Which of the five shapes (0 ingot .. 4 plate) the metal shows after this many points. */
    public static int step(int points) {
        if (points <= 0) return 0;
        if (points >= POINTS - 1) return IngotShape.STEPS.length - 1;
        return Math.min(IngotShape.STEPS.length - 2, points);        // 1, 2, 3, 4 points -> steps 1, 2, 3, 3
    }
}
