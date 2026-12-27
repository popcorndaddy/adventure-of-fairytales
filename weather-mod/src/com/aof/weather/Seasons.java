package com.aof.weather;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;

import java.lang.reflect.Method;

/**
 * Serene Seasons, read through its API by reflection so the mod also runs without it (then every day counts as
 * mid spring with no season line). Sub-season index 0..11: early spring .. late winter.
 */
public final class Seasons {
    public enum Season { SPRING, SUMMER, AUTUMN, WINTER }
    public record Now(Season season, int sub, boolean known) {
        /** 0 early, 1 mid, 2 late. */
        public int part() { return sub % 3; }
    }
    private static final Now UNKNOWN = new Now(Season.SPRING, 1, false);
    private static Method state, subSeason, tropical, tropicalSeason, usesTropical;
    private static boolean tried, present;

    private Seasons() {}

    private static boolean load() {
        if (tried) return present;
        tried = true;
        try {
            Class<?> helper = Class.forName("sereneseasons.api.season.SeasonHelper");
            Class<?> st = Class.forName("sereneseasons.api.season.ISeasonState");
            state = helper.getMethod("getSeasonState", Level.class);
            usesTropical = helper.getMethod("usesTropicalSeasons", Holder.class);
            subSeason = st.getMethod("getSubSeason");
            tropicalSeason = st.getMethod("getTropicalSeason");
            present = true;
        } catch (Throwable t) { present = false; }
        return present;
    }

    public static boolean present() { return load(); }

    public static Now now(Level level) {
        if (!load()) return UNKNOWN;
        try {
            Object s = state.invoke(null, level);
            Enum<?> sub = (Enum<?>) subSeason.invoke(s);
            int i = sub.ordinal();                                   // EARLY_SPRING .. LATE_WINTER
            return new Now(Season.values()[Math.min(3, i / 3)], i, true);
        } catch (Throwable t) { return UNKNOWN; }
    }

    /** True where Serene Seasons uses wet and dry seasons instead of four (jungles and the like). */
    public static boolean tropical(Level level, BlockPos pos) {
        if (!load()) return false;
        try { return (Boolean) usesTropical.invoke(null, level.getBiome(pos)); } catch (Throwable t) { return false; }
    }

    /** The season line under the minimap: its text and colour. */
    public record Line(String text, int color) {}
    // owner, 26 Dec 20:10: "blue for winter, green for summer, brown/amber for fall", and "Summer: Day 1 of 30"
    private static final int[] COLOR = {0xF4A6CF, 0x6FD34E, 0xE0A040, 0x8CC8FF};          // spring blossom, summer, autumn, winter
    private static final int WET = 0x5FC8C0, DRY = 0xE8C66A;
    private static Method cycleTicks, subDur, dayDur, seasonDur;

    /** "Winter: Day 3 of 24" (or "Wet Season: Day 5 of 48" in the tropics); null without Serene Seasons. */
    public static Line line(Level level, BlockPos pos) {
        if (!load()) return null;
        try {
            Object st = state.invoke(null, level);
            if (cycleTicks == null) {
                Class<?> c = Class.forName("sereneseasons.api.season.ISeasonState");
                cycleTicks = c.getMethod("getSeasonCycleTicks"); subDur = c.getMethod("getSubSeasonDuration");
                dayDur = c.getMethod("getDayDuration"); seasonDur = c.getMethod("getSeasonDuration");
            }
            int time = (Integer) cycleTicks.invoke(st), sub = (Integer) subDur.invoke(st), day = Math.max(1, (Integer) dayDur.invoke(st));
            int s = Math.floorMod(time / Math.max(1, sub), 12);
            if (tropical(level, pos)) {
                int half = half(s), back = 0, len = 0;
                while (back < 11 && half(Math.floorMod(s - back - 1, 12)) == half) back++;
                for (int i = 0; i < 12; i++) if (half(i) == half) len++;
                int into = back * sub + Math.floorMod(time, sub);
                return new Line((half == 0 ? "Dry Season" : "Wet Season") + ": Day " + (into / day + 1) + " of " + Math.max(1, len * sub / day), half == 0 ? DRY : WET);
            }
            int season = s / 3, length = (Integer) seasonDur.invoke(st);
            int into = Math.floorMod(time, Math.max(1, length));
            String name = cap(Season.values()[season].name());
            return new Line(name + ": Day " + (into / day + 1) + " of " + Math.max(1, length / day), COLOR[season]);
        } catch (Throwable t) { return null; }
    }
    /** Serene Seasons' own sum: dry (0) or wet (1) for a sub-season. */
    private static int half(int s) { return (((s + 11) / 2 + 5) % 6) / 3; }
    private static String cap(String w) { return w.charAt(0) + w.substring(1).toLowerCase(java.util.Locale.ROOT); }
}
