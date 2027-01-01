package com.aof.industry.ward;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiPredicate;

/** The Weather Wards that are on, here and on the client, and the answer AOF Weather asks for: is this spot kept dry? */
public final class Wards {
    private Wards() {}
    /** Each ward's place, and how many chunks it covers on each side of its own (0, 1 or 2). */
    private static final Map<GlobalPos, Integer> SERVER = new ConcurrentHashMap<>(), CLIENT = new ConcurrentHashMap<>();
    static void set(Level l, BlockPos p, int reach) { (l.isClientSide ? CLIENT : SERVER).put(GlobalPos.of(l.dimension(), p), reach); }
    static void clear(Level l, BlockPos p) { (l.isClientSide ? CLIENT : SERVER).remove(GlobalPos.of(l.dimension(), p)); }
    public static boolean sheltered(Level l, BlockPos at) {
        var m = l.isClientSide ? CLIENT : SERVER; if (m.isEmpty()) return false;
        for (var e : m.entrySet()) if (e.getKey().dimension() == l.dimension() && Math.max(Math.abs((e.getKey().pos().getX() >> 4) - (at.getX() >> 4)), Math.abs((e.getKey().pos().getZ() >> 4) - (at.getZ() >> 4))) <= e.getValue()) return true;
        return false;
    }
    /** Tells AOF Weather who to ask (its hook is a plain field, so neither mod needs the other). */
    public static void hook() {
        try { Class.forName("com.aof.weather.WeatherHooks").getField("sheltered").set(null, (BiPredicate<Level, BlockPos>) Wards::sheltered); }
        catch (ReflectiveOperationException e) { com.mojang.logging.LogUtils.getLogger().info("AOF Weather isn't here (or is older), so Weather Wards have nothing to keep out"); }
    }
    public static void forget() { SERVER.clear(); CLIENT.clear(); }
}
