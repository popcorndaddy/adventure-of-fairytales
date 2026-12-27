package com.aof.buddies.compat.dragons;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.loading.FMLLoader;

/**
 * Settings for how tamed Book of Dragons dragons behave in this pack (config/aof_buddies-dragons.toml). Holds no
 * Book of Dragons classes, so the mixins can ask {@link #active()} safely when that mod isn't installed.
 */
public final class DragonConfig {
    private DragonConfig() {}

    public static final ForgeConfigSpec SPEC;
    static final ForgeConfigSpec.BooleanValue ALWAYS_OBEY, TEAM_FRIENDLY, TEAM_COMMAND, PROTECT_TEAM;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.comment("Tamed dragons from Book of Dragons. Wild dragons are not changed by any of these.").push("dragons");
        ALWAYS_OBEY = b.comment("Tamed dragons always do what they're told, with the Rattlestaff or any other command,",
                "even when they're scared, hungry, angry or tired. Off = Book of Dragons' own obedience, which a dragon",
                "can refuse.").define("alwaysObey", true);
        TEAM_FRIENDLY = b.comment("Tamed dragons treat everyone on their owner's team as friends: calm around them,",
                "never warning, chasing or attacking them or the team's pets and dragons.").define("teamFriendly", true);
        TEAM_COMMAND = b.comment("Teammates can command the team's dragons with their own Rattlestaff, as if they",
                "were the owner.").define("teamCanCommand", true);
        PROTECT_TEAM = b.comment("Safety net: block any damage a tamed dragon would deal to its team or the team's",
                "pets and dragons, even if something else makes it attack.").define("protectTeam", true);
        b.pop();
        SPEC = b.build();
    }

    private static Boolean present;

    /** True when Book of Dragons' engine is installed. */
    public static boolean present() {
        if (present == null) {
            present = FMLLoader.getLoadingModList() != null && FMLLoader.getLoadingModList().getModFileById("faunaengine") != null;
        }
        return present;
    }

    private static boolean on(ForgeConfigSpec.BooleanValue v) {
        try { return present() && v.get(); } catch (IllegalStateException notLoadedYet) { return present() && v.getDefault(); }
    }

    public static boolean alwaysObey()   { return on(ALWAYS_OBEY); }
    public static boolean teamFriendly() { return on(TEAM_FRIENDLY); }
    public static boolean teamCommand()  { return on(TEAM_COMMAND); }
    public static boolean protectTeam()  { return on(PROTECT_TEAM); }
}
