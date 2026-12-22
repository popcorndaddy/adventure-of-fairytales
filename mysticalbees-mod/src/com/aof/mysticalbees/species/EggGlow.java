package com.aof.mysticalbees.species;

/**
 * When the batch 2 look-alikes' glowing parts flicker (owner, 22 Dec): which of a look-alike's two glow frames the
 * client draws full-bright this tick. Plain Java, so its rule test runs without Minecraft (tools/bench/javatest).
 * Prometheus's torch flame and the Phoenix's feathers flicker, the Headless Horseman's pumpkin burns steadily with a
 * brighter moment now and then, and Little Warden's heart beats twice, then rests, like a warden's.
 */
public final class EggGlow {
    /** Ticks in one of Little Warden's heartbeats: two short beats, then a rest. */
    public static final int HEARTBEAT = 30;

    /** 0 or 1 for the glow frame to draw, or -1 if this look-alike has no glow (the id staggers bees apart). */
    public static int frame(String egg, int tick, int id) {
        switch (egg) {
            case "prometheus": { int s = Math.floorMod(tick / 3 + id * 7, 7); return s == 2 || s == 5 ? 1 : 0; }
            case "phoenix": { int s = Math.floorMod(tick / 4 + id * 5, 5); return s == 1 || s == 3 ? 1 : 0; }
            case "headless_horseman": { int s = Math.floorMod(tick / 5 + id * 3, 9); return s == 4 ? 1 : 0; }
            case "little_warden": {
                int t = Math.floorMod(tick + id * 13, HEARTBEAT);
                return t < 3 || (t >= 6 && t < 9) ? 1 : 0;
            }
            default: return -1;
        }
    }

    private EggGlow() {}
}
