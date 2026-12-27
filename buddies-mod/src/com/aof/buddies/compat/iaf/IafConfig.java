package com.aof.buddies.compat.iaf;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.loading.FMLLoader;

/** config/aof_buddies-iceandfire.toml: the rare dragon skins (owner, 26 Dec 2026). */
public final class IafConfig {
    public static final ForgeConfigSpec SPEC;
    static final ForgeConfigSpec.DoubleValue RARE, INHERIT, BREATH;
    static final ForgeConfigSpec.BooleanValue ON;
    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.comment("Rare skins for Ice and Fire's dragons: Obsidian and Sunforged fire dragons, Aurora and Glacier ice dragons,",
                "Stormcloud, Tempest and Thunder lightning dragons.").push("skins");
        ON = b.comment("Whether rare skins appear at all.").define("enabled", true);
        RARE = b.comment("Chance that a wild dragon has a rare skin.").defineInRange("wildChance", .1, 0, 1);
        INHERIT = b.comment("Chance that an egg from a rare-skinned parent hatches with that skin.").defineInRange("eggChance", .5, 0, 1);
        b.pop();
        b.comment("Our own dragon types on Ice and Fire's dragon: Dune, Astral, Thorn and Umbral.").push("newDragons");
        BREATH = b.comment("Breath damage, as a share of Ice and Fire's own fire breath damage (1.0 = the same).").defineInRange("breathDamage", 1.0, 0, 10);
        b.pop();
        SPEC = b.build();
    }
    private IafConfig() {}
    private static Boolean present;
    public static boolean present() {
        if (present == null) present = FMLLoader.getLoadingModList() != null && FMLLoader.getLoadingModList().getModFileById("iceandfire") != null;
        return present;
    }
    static double get(ForgeConfigSpec.DoubleValue v) { try { return v.get(); } catch (IllegalStateException e) { return v.getDefault(); } }
    public static double newDragonBreathDamage() { return get(BREATH); }
    static boolean on() { try { return present() && ON.get(); } catch (IllegalStateException e) { return present(); } }
}
