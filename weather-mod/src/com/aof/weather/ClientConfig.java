package com.aof.weather;

import net.minecraftforge.common.ForgeConfigSpec;

/** config/aof_weather-client.toml: how much of the weather your computer draws. */
public final class ClientConfig {
    public enum Preset { LOW, MEDIUM, HIGH }
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.EnumValue<Preset> PRESET;
    public static final ForgeConfigSpec.BooleanValue FROST, BREATH, LEAVES, LANTERNS, BANNERS, FOG, SEASON_LINE, PUSH;
    public static final ForgeConfigSpec.IntValue LANTERN_DISTANCE;
    public static final ForgeConfigSpec.DoubleValue VOLUME;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        PRESET = b.comment("LOW: fewest particles, no swaying lanterns. MEDIUM: the default. HIGH: the fullest weather.",
                "Particles also follow Minecraft's own Particles setting.").defineEnum("preset", Preset.MEDIUM);
        b.push("effects");
        FROST = b.comment("Frost creeping over the edges of the screen in blizzards.").define("frost", true);
        BREATH = b.comment("Cold breath in cold places.").define("coldBreath", true);
        LEAVES = b.comment("Leaves blowing off trees and across the land in the wind.").define("leaves", true);
        LANTERNS = b.comment("Hanging lanterns swaying in the wind (off on LOW).").define("swayingLanterns", true);
        LANTERN_DISTANCE = b.comment("How far away, in blocks, lanterns sway.").defineInRange("lanternDistance", 24, 4, 64);
        BANNERS = b.comment("Banners moving with the wind.").define("banners", true);
        FOG = b.comment("Storm fog (white in blizzards, sand-coloured in sandstorms, grey in rainstorms).").define("fog", true);
        PUSH = b.comment("Strong winds, dust devils and tornadoes push you.").define("windPush", true);
        SEASON_LINE = b.comment("The season under the minimap's coordinates (Xaero's Minimap).").define("seasonLine", true);
        VOLUME = b.comment("Volume of wind and storm sounds (they also follow the Weather volume slider).").defineInRange("volume", 1.0, 0, 2);
        b.pop();
        SPEC = b.build();
    }
    /** Share of the full particle count: preset times Minecraft's Particles setting. */
    public static float particles() {
        float p = switch (PRESET.get()) { case LOW -> .35f; case MEDIUM -> .7f; case HIGH -> 1f; };
        var o = net.minecraft.client.Minecraft.getInstance().options.particles().get();
        return p * switch (o) { case ALL -> 1f; case DECREASED -> .5f; case MINIMAL -> .2f; };
    }
    public static boolean lanterns() { return LANTERNS.get() && PRESET.get() != Preset.LOW; }
    private ClientConfig() {}
}
