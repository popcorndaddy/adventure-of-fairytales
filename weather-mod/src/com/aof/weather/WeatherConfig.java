package com.aof.weather;

import com.aof.weather.storm.StormType;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** config/aof_weather-common.toml: how often each storm comes and how hard it bites. */
public final class WeatherConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue WIND;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> DIMENSIONS;
    public static final ForgeConfigSpec.IntValue MOST_STORMS, CHECK_SECONDS;
    public static final Map<StormType, ForgeConfigSpec.BooleanValue> ON = new EnumMap<>(StormType.class);
    public static final Map<StormType, ForgeConfigSpec.DoubleValue> DAYS = new EnumMap<>(StormType.class);
    public static final ForgeConfigSpec.DoubleValue FREEZE_SECONDS, SAND_SLOW, TORNADO_THROW, FALL_DAMAGE_AFTER_THROW;
    public static final ForgeConfigSpec.IntValue SNOW_LAYERS, MOST_TUMBLEWEEDS;
    public static final ForgeConfigSpec.BooleanValue LIGHTNING, HELMET_STOPS_SAND;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("general");
        WIND = b.comment("A gentle wind that is always blowing: leaves drift from trees, banners and lanterns move.").define("wind", true);
        DIMENSIONS = b.comment("Dimensions with this weather.").defineListAllowEmpty("dimensions", List.of("minecraft:overworld"), o -> o instanceof String);
        MOST_STORMS = b.comment("The most storms at once in a dimension (dust devils and tornadoes included).").defineInRange("mostStorms", 4, 0, 16);
        CHECK_SECONDS = b.comment("How often, in seconds, each player's area is checked for a new storm.").defineInRange("checkSeconds", 120, 20, 1200);
        b.pop();

        b.comment("Each storm can be switched off. 'averageDays' is the average number of in-game days between storms of that kind",
                "in a place and season where it can happen (it is rarer out of season, and never where it can't happen).").push("storms");
        double[] days = {3, 2.5, 2, 3, .5, 30};
        for (StormType t : StormType.values()) {
            b.push(t.key());
            ON.put(t, b.define("enabled", true));
            DAYS.put(t, b.defineInRange("averageDays", days[t.ordinal()], .1, 1000));
            b.pop();
        }
        b.pop();

        b.comment("What storms do to you. They are meant to matter if you aren't ready, never to be a chore.").push("effects");
        FREEZE_SECONDS = b.comment("Seconds out in a full blizzard before you're frozen through (then you take vanilla freezing damage).",
                "Any leather armour piece, a heat source within 5 blocks, or a roof over you keeps you warm. 0 turns freezing off.").defineInRange("freezeSeconds", 60.0, 0, 600);
        SNOW_LAYERS = b.comment("How deep blizzards pile snow, in layers (0 for no extra snow).").defineInRange("snowLayers", 2, 0, 8);
        SAND_SLOW = b.comment("How much a full sandstorm slows you outside (0.1 = 10% slower).").defineInRange("sandstormSlow", .12, 0, .5);
        HELMET_STOPS_SAND = b.comment("Whether wearing a helmet keeps the sandstorm from slowing you.").define("helmetStopsSand", true);
        TORNADO_THROW = b.comment("How hard tornadoes throw things (1 = normal, 0 = they only spin around you).").defineInRange("tornadoThrow", 1.0, 0, 3);
        FALL_DAMAGE_AFTER_THROW = b.comment("Fall damage taken after a tornado or dust devil throws you, as a share of normal.").defineInRange("fallDamageAfterThrow", .5, 0, 1);
        LIGHTNING = b.comment("Lightning flashes and thunder in rainstorms. It never starts fires or hurts anyone.").define("lightning", true);
        MOST_TUMBLEWEEDS = b.comment("The most tumbleweeds rolling near each player in deserts and badlands.").defineInRange("mostTumbleweeds", 3, 0, 12);
        b.pop();
        SPEC = b.build();
    }
    private WeatherConfig() {}
}
