package com.aof.weather;

/** Set by the client at start-up; the rain mixin asks it how much local storm rain to add. Null on a dedicated server. */
public final class WeatherHooks {
    public interface Level { float get(float vanilla, float partial); }
    public static volatile Level rain, thunder;
    /** Set by other mods (Storage and Industry's Weather Ward): whether rain, storms and seasonal snow are kept off this spot. */
    public static volatile java.util.function.BiPredicate<net.minecraft.world.level.Level, net.minecraft.core.BlockPos> sheltered;
    public static boolean sheltered(net.minecraft.world.level.Level l, net.minecraft.core.BlockPos p) { var s = sheltered; return s != null && s.test(l, p); }
    private WeatherHooks() {}
}
