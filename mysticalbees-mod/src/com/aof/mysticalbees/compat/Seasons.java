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
        if (!net.minecraftforge.fml.ModList.get().isLoaded("sereneseasons")) return 0;
        try {
            if (!tried) {
                tried = true;
                Class<?> helper = Class.forName("sereneseasons.api.season.SeasonHelper");
                getState = helper.getMethod("getSeasonState", Level.class);
                getSeason = Class.forName("sereneseasons.api.season.ISeasonState").getMethod("getSeason");
            }
            if (getState == null) return 0;
            Object season = getSeason.invoke(getState.invoke(null, level));
            String name = String.valueOf(season);
            return name.equals("WINTER") ? -1 : name.equals("SUMMER") ? 1 : 0;
        } catch (ReflectiveOperationException | LinkageError e) {
            getState = null;
            return 0;
        }
    }

    private Seasons() {}
}
