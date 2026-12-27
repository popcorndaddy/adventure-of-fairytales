package com.aof.weather.storm;

import net.minecraft.world.phys.Vec3;

/**
 * How a tornado or dust devil moves what it catches: it pulls in, carries you around (anticlockwise, seen from above),
 * lifts you near the core, and once you're high enough flings you out. Never touches blocks. Same maths on the server
 * (mobs, items) and on your own client (you).
 */
public final class Whirl {
    private Whirl() {}

    /**
     * @param h      height above the ground under the thing
     * @param thrw   the config's throw strength (0 = spin only)
     * @param step   ticks since the last push (blends the change so 1 and 2 look alike)
     * @return the new motion, or null when out of reach
     */
    public static Vec3 push(Storm s, double x, double h, double z, Vec3 v, float thrw, int step) {
        double dx = x - s.x, dz = z - s.z, d = Math.sqrt(dx * dx + dz * dz), reach = s.reach();
        if (d >= reach || d < 1e-3) return null;
        boolean big = s.type == StormType.TORNADO;
        double k = s.strength(0) * Math.pow(1 - d / reach, 1.4);
        if (k < .02) return null;
        double nx = dx / d, nz = dz / d;                                    // outward
        double core = s.radius, top = (big ? 14 : 3.5) * thrw;            // 0: carried round at ground level, never lifted
        double spin = (big ? .55 : .35) * k, pull = (d > core * .5 ? (big ? .10 : .06) : 0) * k;
        double tx = -nz * spin - nx * pull, tz = nx * spin - nz * pull, ty = v.y;
        if (d < core * 1.5 && top > 0) {
            if (h < top) ty = (big ? .32 : .16) * k * (1 - h / (top * 1.25));
            else {                                                          // flung out of the funnel
                double out = (big ? .9 : .35) * k * thrw;
                tx += nx * out; tz += nz * out; ty = .2 * k;
            }
        }
        double b = Math.min(1, .18 * step);
        return new Vec3(v.x + (tx - v.x) * b, v.y + (ty - v.y) * b, v.z + (tz - v.z) * b);
    }
}
