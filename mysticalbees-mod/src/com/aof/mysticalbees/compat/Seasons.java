package com.aof.mysticalbees.compat;

import net.minecraft.world.level.Level;

/**
 * Serene Seasons (phase 7a): the season feeds the climate check. Winter makes a place a step colder and summer a step
 * warmer, so a bee out of its climate works slower but never stops. Serene Seasons is asked by name, so this mod needs no
 * compile-time link to it and does nothing without it.
 */
public final class Seasons {
    private static java.lang.reflect.Method getState, getSeason;
    private static boolean tried;

    /** -1 in winter, +1 in summer, 0 otherwise or without Serene Seasons. */
    public static int shift(Level level) {
        String name = name(level);
        return name.equals("WINTER") ? -1 : name.equals("SUMMER") ? 1 : 0;
    }

    /** Serene Seasons' season (SPRING, SUMMER, AUTUMN, WINTER), or "" without it. */
    public static String name(Level level) {
        if (!net.minecraftforge.fml.ModList.get().isLoaded("sereneseasons")) return "";
        try {
            if (!tried) {
                tried = true;
                Class<?> helper = Class.forName("sereneseasons.api.season.SeasonHelper");
                getState = helper.getMethod("getSeasonState", Level.class);
                getSeason = Class.forName("sereneseasons.api.season.ISeasonState").getMethod("getSeason");
            }
            if (getState == null) return "";
            return String.valueOf(getSeason.invoke(getState.invoke(null, level)));
        } catch (ReflectiveOperationException | LinkageError e) {
            getState = null;
            return "";
        }
    }

    /** Spring: Serene Seasons' spring when it is installed, otherwise March to May (the Grove ritual's boost). */
    public static boolean spring(Level level) {
        String name = name(level);
        if (!name.isEmpty()) return name.equals("SPRING");
        var m = java.time.LocalDate.now().getMonth();
        return m == java.time.Month.MARCH || m == java.time.Month.APRIL || m == java.time.Month.MAY;
    }

    private Seasons() {}
}
