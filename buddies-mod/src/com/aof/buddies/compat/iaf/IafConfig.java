package com.aof.buddies.compat.iaf;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.loading.FMLLoader;

/** config/aof_buddies-iceandfire.toml: the rare dragon skins (owner, 26 Dec 2026). */
public final class IafConfig {
    public static final ForgeConfigSpec SPEC;
    static final ForgeConfigSpec.DoubleValue RARE, INHERIT, BREATH, SANDVIEW;
    static final ForgeConfigSpec.IntValue RIDE_VIEW;
    static final ForgeConfigSpec.BooleanValue ON, WEAPON, ROOSTS, SNUFF;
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
        RIDE_VIEW = b.comment("Ice and Fire's dragon riding camera to start on when you mount a dragon: 0 normal, 1 near, 2 middle (Ice and Fire's own choice), 3 far and cinematic. F7 still changes it while riding.").defineInRange("ridingCameraView", 3, 0, 3);
        SANDVIEW = b.comment("How far you can see, in blocks, while Sand-Blind from a Dune dragon's breath.").defineInRange("sandBlindView", 40.0, 4, 256);
        WEAPON = b.comment("Whether dragonsteel and blood-dipped bone weapons of our types have their special hit effects, like Ice and Fire's dragonWeaponFireAbility.").define("weaponAbility", true);
        SNUFF = b.comment("Whether an Umbral dragon's shadow breath puts out lights: torches and lanterns drop, candles and campfires go dark. Follows mob griefing like every breath.").define("umbralSnuffsLights", true);
        ROOSTS = b.comment("Whether our types' roosts generate in new chunks. How often follows Ice and Fire's own \"Generate Dragon Roost Chance\" and spacing settings, shared with its roosts.").define("roosts", true);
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
    public static double sandBlindView() { return get(SANDVIEW); }
    public static int ridingCameraView() { return SPEC.isLoaded() ? RIDE_VIEW.get() : 3; }
    public static boolean newDragonWeaponAbility() { try { return WEAPON.get(); } catch (IllegalStateException e) { return true; } }
    public static boolean umbralSnuffsLights() { try { return SNUFF.get(); } catch (IllegalStateException e) { return true; } }
    public static boolean roosts() { try { return ROOSTS.get(); } catch (IllegalStateException e) { return true; } }
    static boolean on() { try { return present() && ON.get(); } catch (IllegalStateException e) { return present(); } }
}
