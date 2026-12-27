package com.aof.industry.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * The player's own settings (config/aof_industry-client.toml). Only settings that do something today are here; effect
 * density and connection lines arrive with the effects and outlines that use them.
 */
public final class ClientConfig {
    private ClientConfig() {}

    public enum Detail { FULL, REDUCED }

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.EnumValue<Detail> DETAIL;
    public static final ForgeConfigSpec.IntValue EFFECT_DISTANCE;
    public static final ForgeConfigSpec.BooleanValue ANVIL_SPARKS, ANVIL_BEAT_TICK, COMPASS_HUM;
    public static final ForgeConfigSpec.DoubleValue COMPASS_HUM_VOLUME, CORE_SCREEN_SIZE;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        DETAIL = b.comment("How much machines move.",
                        "FULL: every motion, including the shudder when the press lands.",
                        "REDUCED: only the main motion, without the small extras. Good for slower computers.")
                .defineEnum("animationDetail", Detail.FULL);
        EFFECT_DISTANCE = b.comment("Machines further away than this many blocks only show their main motion.")
                .defineInRange("effectDistance", 32, 8, 128);
        ANVIL_SPARKS = b.comment("Sparks fly when you strike the Artificer's Anvil.").define("anvilSparks", true);
        ANVIL_BEAT_TICK = b.comment("A soft tick on each beat while metal lies on the Artificer's Anvil.").define("anvilBeatTick", true);
        COMPASS_HUM = b.comment("The Resonance Compass hums faster as you near a pocket.").define("compassHum", true);
        COMPASS_HUM_VOLUME = b.comment("How loud the compass hums.").defineInRange("compassHumVolume", 0.35, 0.0, 1.0);
        CORE_SCREEN_SIZE = b.comment("How large the Rune Core's screen is drawn, as a share of the most that fits on your screen.",
                        "1.0 fills as much as it can; the default draws it a little smaller.")
                .defineInRange("coreScreenSize", 0.82, 0.4, 1.0);
        SPEC = b.build();
    }

    /** Whether a machine at this position shows its small extras (Full detail, within the effect distance). */
    public static boolean fullDetail(BlockPos pos) {
        if (DETAIL.get() != Detail.FULL) return false;
        var cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double d = EFFECT_DISTANCE.get();
        return pos.distToCenterSqr(cam) <= d * d;
    }
}
