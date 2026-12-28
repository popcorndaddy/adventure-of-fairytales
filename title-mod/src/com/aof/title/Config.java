package com.aof.title;

import net.minecraftforge.common.ForgeConfigSpec;

final class Config {
    static final ForgeConfigSpec SPEC;
    static final ForgeConfigSpec.BooleanValue ENABLED, PLAYER, DRAGON, SPARKS, SOUND;
    static final ForgeConfigSpec.DoubleValue VOLUME, WIND;
    static final ForgeConfigSpec.IntValue SMOOTHING;
    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("title_screen");
        ENABLED = b.comment("Show the campfire scene on the title screen. Off brings back Minecraft's own background.").define("enabled", true);
        PLAYER = b.comment("Show your character by the fire").define("showPlayer", true);
        DRAGON = b.comment("Show the dragon (needs Ice and Fire and AOF: Buddies and Bosses)").define("showDragon", true);
        SPARKS = b.comment("Show embers, sparks, smoke and fireflies").define("showParticles", true);
        WIND = b.comment("How much the plants and leaves move").defineInRange("wind", 1.0, 0.0, 2.0);
        SMOOTHING = b.comment("Edge smoothing for your character and the dragon: 1 is off, 2 is smooth. Lower it on a slow graphics card.").defineInRange("smoothing", 2, 1, 3);
        b.pop().push("sound");
        SOUND = b.comment("Play the campfire's crackle").define("fireSound", true);
        VOLUME = b.comment("Loudness of the crackle. Also follows the Ambient/Environment slider.").defineInRange("volume", 0.7, 0.0, 1.0);
        b.pop(); SPEC = b.build();
    }
    private Config() {}
}
